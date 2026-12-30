package orangehrm.api.pim;

import api.core.ApiResponse;
import api.core.JsonBody;
import api.core.Resource;
import io.qameta.allure.Feature;
import orangehrm.api.ApiBaseTest;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utils.TestNames;

import java.util.List;
import java.util.Map;

/** Skills, licenses, memberships and languages of an employee: each entry of the catalogue once per employee. */
@Feature("API: qualifications of an employee")
public class QualificationApiTest extends ApiBaseTest {
    private int employee;
    private int first;
    private int second;

    @BeforeClass(alwaysRun = true)
    public void prepareEmployee() {
        employee = people.employee().empNumber();
    }

    private int catalogue(Resource list) {
        int id = list.create(JsonBody.of("name", TestNames.unique("QU"))).id();
        cleanup.add(() -> list.delete(id));
        return id;
    }

    /** One kind: its name, the catalogue, the records of the employee, what is still offered, the id field, a record and a change. */
    @DataProvider(name = "kinds")
    public Object[][] kinds() {
        return new Object[][]{
                {"skill", administration().skills(), pim().skills(employee), pim().allowedSkills(employee), "skillId",
                        Map.of("yearsOfExperience", 3, "comments", "Daily"), "yearsOfExperience", 100},
                {"license", administration().licenses(), pim().licenses(employee), pim().allowedLicenses(employee), "licenseId",
                        Map.of("licenseNo", "L-100", "issuedDate", "2024-01-01", "expiryDate", "2028-01-01"), "licenseNo", "x".repeat(51)},
                {"membership", administration().memberships(), pim().memberships(employee), null, "membershipId",
                        Map.of("subscriptionFee", "100", "subscriptionPaidBy", "Company", "currencyTypeId", "USD", "subscriptionCommenceDate",
                                "2026-01-01", "subscriptionRenewalDate", "2027-01-01"), "subscriptionPaidBy", "Nobody"}};
    }

    @Test(dataProvider = "kinds", description = "API-PIM-020 A qualification is added, changed and deleted; one with an own list is offered and saved once only")
    public void qualification(String kind, Resource catalogue, Resource records, Resource offered, String idField, Map<String, Object> values,
                              String limitedField, Object invalid) {
        first = catalogue(catalogue);
        second = catalogue(catalogue);
        ApiResponse added = records.create(JsonBody.with(values, idField, first));
        verifyStatus(added, 200);
        Object id = kind.equals("membership") ? added.id() : first;
        verifyStatus(records.get(id), 200);
        records.create(JsonBody.with(values, idField, second)).orFail();
        verifyEquals(records.list().total(), 2, "records");
        if (offered != null) {
            List<String> left = offered.list("limit", 0).column("id");
            verifyFalse(left.contains(String.valueOf(first)), "The " + kind + " of the employee is offered again");
            records.create(JsonBody.with(values, idField, first));
            verifyEquals(records.list().total(), 2, "records after the same " + kind + " was sent again");
        }
        Map<String, Object> change = kind.equals("membership") ? JsonBody.with(values, idField, first) : values;
        verifyRefuses(records.update(id, JsonBody.with(change, limitedField, invalid)), limitedField);
        verifyStatus(records.update(id, change), 200);
        verifyStatus(records.delete(id), 200);
        verifyEquals(records.list().total(), 1, "records after the deletion");
    }

    @Test(description = "API-PIM-021 A language is saved for each skill of it: writing, speaking, reading")
    public void language() {
        int language = catalogue(administration().languages());
        Resource records = pim().languages(employee);
        for (int fluency = 1; fluency <= 3; fluency++) {
            verifyStatus(records.create(JsonBody.of("languageId", language, "fluencyId", fluency, "competencyId", 2, "comment", "")), 200);
        }
        verifyEquals(records.list().column("fluency.name").stream().sorted().toList(), List.of("Reading", "Speaking", "Writing"), "skills");
        verifyFalse(pim().allowedLanguages(employee).list("limit", 0).column("id").contains(String.valueOf(language)),
                "A language with all three skills is offered again");
        verifyTrue(records.create(JsonBody.of("languageId", language, "fluencyId", 1, "competencyId", 2)).status() >= 400, "The same skill twice is refused");
        Resource speaking = pim().fluencies(employee, language);
        verifyStatus(speaking.update(2, JsonBody.of("competencyId", 4, "comment", "Mother tongue")), 200);
        verifyEquals(speaking.get(2).field("competency.id"), "4", "competency");
        ApiResponse deleted = api.core.ApiRequest.of(admin(), "DELETE", "pim/employees/{empNumber}/languages", employee)
                .body(JsonBody.of("ids", List.of(Map.of("languageId", language, "fluencyId", 1)))).send();
        verifyStatus(deleted, 200);
        verifyEquals(records.list().column("fluency.id").stream().sorted().toList(), List.of("2", "3"), "skills after one was deleted");
    }

    @Test(description = "API-PIM-022 Ends before the start are refused: license, membership, education, work experience")
    public void endBeforeStart() {
        int license = catalogue(administration().licenses());
        int education = catalogue(administration().educations());
        verifyRefuses(pim().licenses(employee).create(JsonBody.of("licenseId", license, "licenseNo", "1", "issuedDate", "2026-01-02",
                "expiryDate", "2026-01-01")), "expiryDate");
        verifyRefuses(pim().educations(employee).create(JsonBody.of("educationId", education, "startDate", "2026-01-02", "endDate", "2026-01-01")),
                "endDate");
        verifyRefuses(pim().workExperiences(employee).create(JsonBody.of("company", "A", "jobTitle", "B", "fromDate", "2026-01-02", "toDate",
                "2026-01-01")), "toDate");
        int membership = catalogue(administration().memberships());
        verifyRefuses(pim().memberships(employee).create(JsonBody.of("membershipId", membership, "subscriptionPaidBy", null, "subscriptionFee", null,
                "currencyTypeId", null, "subscriptionCommenceDate", "2026-01-02", "subscriptionRenewalDate", "2026-01-01")), "subscriptionRenewalDate");
    }
}
