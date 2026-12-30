package orangehrm.api.pim;

import api.core.ApiResponse;
import api.core.Attachment;
import api.core.JsonBody;
import api.core.Resource;
import com.fasterxml.jackson.databind.JsonNode;
import database.Database;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import orangehrm.api.ApiBaseTest;
import org.testng.annotations.Test;
import pojo.Person;
import utils.TestNames;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Feature("API: PIM configuration and reports")
public class PimConfigurationApiTest extends ApiBaseTest {
    private static final String CSV_HEADER = "first_name,middle_name,last_name,employee_id,other_id,driver's_license_no,license_expiry_date,"
            + "gender,marital_status,nationality,date_of_birth,address_street_1,address_street_2,city,state/province,zip/postal_code,country,"
            + "home_telephone,mobile,work_telephone,work_email,other_email";

    private static Map<String, Object> customField(String name, int type, String extra) {
        return JsonBody.of("fieldName", name, "fieldType", type, "screen", "personal", "extraData", extra);
    }

    @Test(description = "API-PIM-030 A custom field is made, filled in for an employee, renamed and deleted")
    public void customField() {
        String name = TestNames.unique("CF");
        int id = pim().customFields().create(customField(name, 1, "Red,Green")).id();
        try {
            verifyTrue(pim().customFields().list().column("fieldName").contains(name), "The field is listed");
            Person person = people.employee();
            verifyStatus(pim().employeeCustomFields(person.empNumber()).replace(JsonBody.of("custom" + id, "Green")), 200);
            verifyEquals(pim().employeeCustomFields(person.empNumber()).list("screen", "personal").field("custom" + id), "Green", "value");
            verifyRefuses(pim().employeeCustomFields(person.empNumber()).replace(JsonBody.of("custom" + id, "x".repeat(251))), "custom" + id);
            verifyStatus(pim().customFields().update(id, customField(name + "B", 1, "Red,Green,Blue")), 200);
            verifyEquals(pim().customFields().get(id).field("extraData"), "Red,Green,Blue", "choices");
            verifyStatus(pim().customFields().delete(id), 400);
            pim().employees().delete(person.empNumber()).orFail();
        } finally {
            verifyStatus(pim().customFields().delete(id), 200);
        }
        verifyEquals(Database.count("hs_hr_custom_fields", "field_num = ?", id), 0, "fields in the database");
    }

    @Issue("BUG-005")
    @Test(groups = KNOWN_BUG_GROUP, description = "API-PIM-036 The server refuses a custom field name the form calls already used")
    public void repeatedCustomField() {
        String name = TestNames.unique("CF");
        int first = pim().customFields().create(customField(name, 0, "")).id();
        cleanup.add(() -> pim().customFields().delete(first));
        ApiResponse second = pim().customFields().create(customField(name, 0, ""));
        if (second.status() == 200) {
            cleanup.add(() -> pim().customFields().delete(second.id()));
        }
        verifyRefuses(second, "fieldName");
    }

    private JsonNode switchOptionalFields(boolean on) {
        JsonNode before = pim().optionalFields().list().data();
        verifyStatus(pim().optionalFields().replace(JsonBody.of("pimShowDeprecatedFields", on, "showSSN", on, "showSIN", on,
                "showTaxExemptions", on)), 200);
        return before;
    }

    private void restore(JsonNode optionalFields) {
        Map<String, Object> old = new HashMap<>();
        optionalFields.fields().forEachRemaining(field -> old.put(field.getKey(), field.getValue().asBoolean()));
        pim().optionalFields().replace(old).orFail();
    }

    @Test(description = "API-PIM-031 The optional fields are switched on and off")
    public void optionalFields() {
        JsonNode before = switchOptionalFields(true);
        try {
            verifyEquals(pim().optionalFields().list().field("showSSN"), "true", "SSN shown");
            switchOptionalFields(false);
            verifyEquals(pim().optionalFields().list().field("showSSN"), "false", "SSN shown");
        } finally {
            restore(before);
        }
    }

    @Test(description = "API-PIM-038 The fields that are switched on take their longest text and refuse a longer one")
    public void limitsOfOptionalFields() {
        Person person = people.employee();
        Resource details = pim().personalDetails(person.empNumber());
        Map<String, Object> body = JsonBody.of("lastName", person.lastName(), "firstName", person.firstName(), "middleName", "", "employeeId", "",
                "otherId", "", "drivingLicenseNo", "", "drivingLicenseExpiredDate", null, "gender", 1, "maritalStatus", "Single", "birthday", null,
                "nationalityId", null, "nickname", "", "smoker", false, "militaryService", "", "ssnNumber", "", "sinNumber", "");
        JsonNode before = switchOptionalFields(true);
        try {
            for (String field : List.of("nickname", "militaryService", "ssnNumber", "sinNumber")) {
                verifyRefuses(details.replace(JsonBody.with(body, field, "x".repeat(101))), field);
                verifyStatus(details.replace(JsonBody.with(body, field, "y".repeat(100))), 200);
                verifyEquals(details.list().field(field), "y".repeat(100), field);
            }
            verifyRefuses(details.replace(JsonBody.with(body, "smoker", "maybe")), "smoker");
            verifyStatus(details.replace(JsonBody.with(body, "smoker", true)), 200);
            verifyEquals(details.list().field("smoker"), "true", "smoker");
            verifyRefuses(pim().taxExemption(person.empNumber()).replace(JsonBody.of("stateExemptions", 100)), "stateExemptions");
            verifyStatus(pim().taxExemption(person.empNumber()).replace(JsonBody.of("federalExemptions", 99, "stateExemptions", 0)), 200);
            verifyEquals(pim().taxExemption(person.empNumber()).list().field("federalExemptions"), "99", "federal exemptions");
        } finally {
            restore(before);
        }
        verifyRefuses(details.replace(body), "nickname");
    }

    @Issue("BUG-035")
    @Test(groups = KNOWN_BUG_GROUP, description = "API-PIM-037 A negative number of tax exemptions is refused, as the form does")
    public void negativeExemptions() {
        Person person = people.employee();
        JsonNode before = switchOptionalFields(true);
        try {
            verifyRefuses(pim().taxExemption(person.empNumber()).replace(JsonBody.of("federalExemptions", -1)), "federalExemptions");
            verifyRefuses(pim().taxExemption(person.empNumber()).replace(JsonBody.of("stateExemptions", -1)), "stateExemptions");
        } finally {
            restore(before);
        }
    }

    @Test(description = "API-PIM-035 The tax exemptions are saved while their optional field is on")
    public void taxExemptions() {
        Person person = people.employee();
        JsonNode before = switchOptionalFields(true);
        try {
            verifyStatus(pim().taxExemption(person.empNumber()).replace(JsonBody.of("federalStatus", "M", "federalExemptions", 2,
                    "taxStateCode", "AK", "stateStatus", "S", "stateExemptions", 1, "unemploymentStateCode", "AK", "workStateCode", "AK")), 200);
            ApiResponse read = pim().taxExemption(person.empNumber()).list();
            verifyEquals(read.field("federalExemptions"), "2", "federal exemptions");
            verifyRefuses(pim().taxExemption(person.empNumber()).replace(JsonBody.of("federalExemptions", 100)), "federalExemptions");
        } finally {
            restore(before);
        }
        verifyStatus(pim().taxExemption(person.empNumber()).list(), 403);
    }

    private static Map<String, Object> csv(String name, String... lines) {
        return JsonBody.of("attachment", Attachment.of(name, "text/csv", (CSV_HEADER + "\n" + String.join("\n", lines) + "\n")
                .getBytes(StandardCharsets.UTF_8)));
    }

    private static String line(String firstName, String employeeId, String birthday) {
        return firstName + ",,Import," + employeeId + ",,,,Female,Single,Vietnamese," + birthday + ",1 Main Street,,Hanoi,,10000,Viet Nam,"
                + "0241234567,,,,";
    }

    @Test(description = "API-PIM-032 A CSV file brings its valid lines, and the answer names the ones it left out")
    public void csvImport() {
        String id = TestNames.id();
        ApiResponse answer = pim().csvImport().create(csv("import.csv", line("Good" + id, id, "1990-01-31"), line("", "", ""),
                line("Twice" + id, id, "1990-01-31")));
        verifyStatus(answer, 200);
        verifyEquals(answer.meta().path("total").asInt(), 3, "lines");
        verifyEquals(answer.meta().path("failedRows").toString(), "[3,4]", "lines left out: no name, repeated id");
        verifyEquals(answer.meta().path("success").asInt(), 1, "imported lines");
        ApiResponse found = pim().employees().list("employeeId", id);
        verifyEquals(found.column("firstName"), List.of("Good" + id), "imported employee");
        String empNumber = found.column("empNumber").get(0);
        cleanup.add(() -> pim().employees().delete(empNumber));
        verifyEquals(pim().personalDetails(empNumber).list().field("birthday"), "1990-01-31", "birthday");
        verifyEquals(pim().contactDetails(empNumber).list().field("city"), "Hanoi", "city");
    }

    @Test(description = "API-PIM-033 A file without the right columns is refused")
    public void csvWithWrongColumns() {
        ApiResponse answer = pim().csvImport().create(JsonBody.of("attachment", Attachment.of("wrong.csv", "text/csv",
                "name,age\nAnna,30\n".getBytes(StandardCharsets.UTF_8))));
        verifyTrue(answer.status() == 400 || answer.status() == 422, "The file is refused: " + answer);
        verifyRefuses(pim().csvImport().create(JsonBody.of("attachment", Attachment.pdf("a.pdf"))), "attachment");
    }

    @Test(description = "API-PIM-034 A report is defined, run, changed and deleted")
    public void definedReport() {
        Person person = people.employee();
        String name = TestNames.unique("RE");
        // Field group 1 is Personal; 10 and 11 are the last and first name; criterion 8 is the employee name
        Map<String, Object> body = JsonBody.of("name", name, "include", "onlyCurrent",
                "criteria", Map.of("8", Map.of("x", String.valueOf(person.empNumber()), "y", "", "operator", "eq")),
                "fieldGroup", Map.of("1", Map.of("fields", List.of(10, 11), "includeHeader", true)));
        int id = pim().definedReports().create(body).id();
        cleanup.add(() -> pim().definedReports().delete(id));
        verifyTrue(pim().definedReports().list("name", name).column("id").contains(String.valueOf(id)), "The report is listed");
        verifyEquals(pim().reports().list("name", "pim_defined", "reportId", id).status(), 200, "headers");
        ApiResponse data = pim().reportData().list("name", "pim_defined", "reportId", id);
        verifyEquals(data.data().size(), 1, "rows");
        verifyTrue(data.data().toString().contains(person.firstName()), "The report has the employee: " + data);
        verifyStatus(pim().definedReports().update(id, JsonBody.with(body, "name", name + "B")), 200);
        verifyEquals(pim().definedReports().get(id).field("name"), name + "B", "name");
        verifyRefuses(pim().definedReports().create(JsonBody.without(body, "fieldGroup")), "fieldGroup");
        verifyStatus(pim().definedReports().delete(id), 200);
        verifyStatus(pim().definedReports().get(id), 404);
    }
}
