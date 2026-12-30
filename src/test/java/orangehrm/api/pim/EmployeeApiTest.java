package orangehrm.api.pim;

import api.clients.People;
import api.clients.PimApi;
import api.core.ApiResponse;
import api.core.ApiSession;
import api.core.Attachment;
import api.core.JsonBody;
import api.core.Resource;
import com.fasterxml.jackson.databind.JsonNode;
import database.Database;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import orangehrm.api.ApiBaseTest;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pojo.Person;
import utils.TestNames;

import java.util.List;
import java.util.Map;

@Feature("API: employees")
public class EmployeeApiTest extends ApiBaseTest {
    private Person person;

    @BeforeClass(alwaysRun = true)
    public void prepareEmployee() {
        person = people.employee();
    }

    private Map<String, Object> personalDetails(Person who) {
        return JsonBody.of("lastName", who.lastName(), "firstName", who.firstName(), "middleName", "Q", "employeeId", who.employeeId(),
                "otherId", "O-1", "drivingLicenseNo", "D-1", "drivingLicenseExpiredDate", "2030-01-31", "gender", 2, "maritalStatus", "Single",
                "birthday", "1995-05-20", "nationalityId", 1);
    }

    private static Map<String, Object> contactDetails() {
        return JsonBody.of("street1", "1 Main Street", "street2", "", "city", "Hanoi", "province", "Hanoi", "zipCode", "10000", "countryCode", "VN",
                "homeTelephone", "024 1234 567", "workTelephone", "", "mobile", "0901 234 567", "workEmail", null, "otherEmail", null);
    }

    @Test(description = "API-PIM-001 The employee list is filtered by name, id, job title, status, unit and past employment")
    public void employeeFilters() {
        int job = administration().jobTitles().create(JsonBody.of("title", TestNames.unique("JT"), "description", "", "specification", null,
                "note", "")).id();
        cleanup.add(() -> administration().jobTitles().delete(job));
        Person own = people.employee();
        int status = administration().employmentStatuses().create(JsonBody.of("name", TestNames.unique("ES"))).id();
        cleanup.add(() -> administration().employmentStatuses().delete(status));
        int unit = administration().subunits().create(JsonBody.of("name", TestNames.unique("SU"), "unitId", "", "description", "", "parentId", 1)).id();
        cleanup.add(() -> administration().subunits().deleteOne(unit));
        pim().jobDetails(own.empNumber()).replace(JsonBody.with(jobDetails(null, job), "empStatusId", status, "subunitId", unit)).orFail();
        List<String> only = List.of(String.valueOf(own.empNumber()));
        verifyEquals(pim().employees().list("nameOrId", own.firstName()).column("empNumber"), only, "by name");
        verifyEquals(pim().employees().list("nameOrId", own.employeeId()).column("empNumber"), only, "by name or id");
        verifyEquals(pim().employees().list("employeeId", own.employeeId()).column("empNumber"), only, "by employee id");
        verifyEquals(pim().employees().list("jobTitleId", job).column("empNumber"), only, "by job title");
        verifyEquals(pim().employees().list("empStatusId", status).column("empNumber"), only, "by status");
        verifyEquals(pim().employees().list("subunitId", unit).column("empNumber"), only, "by unit");
        verifyEquals(pim().employees().list("nameOrId", own.firstName(), "includeEmployees", "onlyPast").data().size(), 0, "past employees");
        verifyEquals(pim().employeeCount().list("jobTitleId", job).field("count"), "1", "count by job title");
        verifyEquals(pim().employees().list("nameOrId", own.firstName(), "model", "detailed").column("jobTitle.id"), List.of(String.valueOf(job)),
                "job title in the detailed list");
        verifyRefuses(pim().employees().list("includeEmployees", "everybody"), "includeEmployees");
    }

    private static Map<String, Object> jobDetails(Object joined, Object jobTitle) {
        return JsonBody.of("joinedDate", joined, "jobTitleId", jobTitle, "empStatusId", null, "jobCategoryId", null, "subunitId", null,
                "locationId", null);
    }

    @Test(description = "API-PIM-002 Personal details are saved")
    public void personalDetails() {
        ApiResponse saved = pim().personalDetails(person.empNumber()).replace(personalDetails(person));
        verifyStatus(saved, 200);
        JsonNode read = pim().personalDetails(person.empNumber()).list().data();
        verifyEquals(read.path("birthday").asText() + " " + read.path("maritalStatus").asText() + " " + read.path("nationality").path("id").asText(),
                "1995-05-20 Single 1", "details");
        verifyEquals(Database.value("select emp_birthday from hs_hr_employee where emp_number = ?", person.empNumber()), "1995-05-20",
                "birthday in the database");
    }

    @Issue("BUG-017")
    @Test(groups = KNOWN_BUG_GROUP, description = "API-PIM-014 The employee id of a colleague is refused in the personal details")
    public void repeatedEmployeeId() {
        Person other = people.employee();
        verifyRefuses(pim().personalDetails(other.empNumber()).replace(JsonBody.with(personalDetails(other), "employeeId", person.employeeId())),
                "employeeId");
        verifyEquals(Database.count("hs_hr_employee", "employee_id = ?", person.employeeId()), 1, "employees with this id");
    }

    @Issue("BUG-015")
    @Test(groups = KNOWN_BUG_GROUP, description = "API-PIM-015 An unknown nationality is refused, not answered with a server error")
    public void unknownNationality() {
        verifyRefuses(pim().personalDetails(person.empNumber()).replace(JsonBody.with(personalDetails(person), "nationalityId", 99_999_999)),
                "nationalityId");
    }

    @DataProvider(name = "invalidPersonalDetails")
    public Object[][] invalidPersonalDetails() {
        return new Object[][]{{"firstName", ""}, {"lastName", ""}, {"firstName", "x".repeat(31)}, {"middleName", "x".repeat(31)},
                {"lastName", "x".repeat(31)}, {"employeeId", "x".repeat(51)}, {"otherId", "x".repeat(101)}, {"birthday", "1995-02-30"},
                {"gender", 5}};
    }

    @Test(dataProvider = "invalidPersonalDetails", description = "API-PIM-003 An invalid personal detail is refused and names the field")
    public void invalidPersonalDetail(String field, Object value) {
        verifyRefuses(pim().personalDetails(person.empNumber()).replace(JsonBody.with(personalDetails(person), field, value)), field);
    }

    @Test(description = "API-PIM-004 Contact details are saved; an email in use by a colleague is refused")
    public void saveContactDetails() {
        String email = "auto." + TestNames.id().toLowerCase() + "@example.com";
        verifyStatus(pim().contactDetails(person.empNumber()).replace(JsonBody.with(contactDetails(), "workEmail", email)), 200);
        JsonNode read = pim().contactDetails(person.empNumber()).list().data();
        verifyEquals(read.path("city").asText() + " " + read.path("countryCode").asText() + " " + read.path("workEmail").asText(),
                "Hanoi VN " + email, "contact details");
        Person other = people.employee();
        verifyEquals(pim().workEmailCheck(other.empNumber()).list("workEmail", email).field("valid"), "false", "work email in use is free");
        verifyEquals(pim().workEmailCheck(person.empNumber()).list("workEmail", email).field("valid"), "true", "an employee keeps the own email");
        verifyEquals(pim().otherEmailCheck(other.empNumber()).list("otherEmail", email).field("valid"), "false", "other email in use is free");
        verifyRefuses(pim().contactDetails(other.empNumber()).replace(JsonBody.with(contactDetails(), "workEmail", email)), "workEmail");
    }

    @DataProvider(name = "invalidContactDetails")
    public Object[][] invalidContactDetails() {
        return new Object[][]{{"street1", "x".repeat(101)}, {"city", "x".repeat(101)}, {"zipCode", "1".repeat(21)}, {"countryCode", "XX"},
                {"homeTelephone", "call me"}, {"mobile", "1".repeat(26)}, {"workEmail", "not an email"}, {"otherEmail", "a@b@c"}};
    }

    @Test(dataProvider = "invalidContactDetails", description = "API-PIM-005 An invalid contact detail is refused and names the field")
    public void invalidContactDetail(String field, Object value) {
        verifyRefuses(pim().contactDetails(person.empNumber()).replace(JsonBody.with(contactDetails(), field, value)), field);
    }

    @Test(description = "API-PIM-006 Job details and the contract with its file are saved")
    public void jobAndContract() {
        Person own = people.employee();
        verifyStatus(pim().jobDetails(own.empNumber()).replace(jobDetails("2024-03-01", null)), 200);
        verifyEquals(pim().jobDetails(own.empNumber()).list().field("joinedDate"), "2024-03-01", "joined date");
        Resource contract = pim().contract(own.empNumber());
        verifyStatus(contract.replace(JsonBody.of("startDate", "2024-03-01", "endDate", "2026-02-28", "currentContractAttachment", null,
                "contractAttachment", Attachment.pdf("contract.pdf"))), 200);
        ApiResponse read = contract.list();
        verifyEquals(read.field("startDate") + " " + read.field("endDate") + " " + read.field("contractAttachment.filename"),
                "2024-03-01 2026-02-28 contract.pdf", "contract");
        verifyStatus(contract.replace(JsonBody.of("startDate", "2024-03-01", "endDate", "2026-02-28", "currentContractAttachment",
                "deleteCurrent")), 200);
        verifyEquals(contract.list().field("contractAttachment.filename"), "", "file after its deletion");
        verifyRefuses(contract.replace(JsonBody.of("startDate", "2024-03-01", "endDate", "2023-02-28", "currentContractAttachment", null)), "startDate");
    }

    @Test(description = "API-PIM-007 The picture of an employee is replaced; a text file is refused")
    public void picture() {
        verifyStatus(pim().picture(person.empNumber()).replace(JsonBody.of("empPicture", Attachment.png("me.png"))), 200);
        verifyEquals(Database.value("select epic_filename from hs_hr_emp_picture where emp_number = ?", person.empNumber()), "me.png", "file");
        verifyStatus(pim().picture(person.empNumber()).replace(JsonBody.of("empPicture", Attachment.png("me-2.png"))), 200);
        verifyEquals(Database.value("select epic_filename from hs_hr_emp_picture where emp_number = ?", person.empNumber()), "me-2.png", "second file");
        verifyStatus(pim().picture(person.empNumber()).list(), 200);
        verifyRefuses(pim().picture(person.empNumber()).replace(JsonBody.of("empPicture", Attachment.text("me.txt"))), "empPicture");
    }

    @Test(description = "API-PIM-008 Files of a profile screen are added, given a new description and deleted, apart from the other screens")
    public void attachments() {
        Resource files = pim().attachments(person.empNumber(), "job");
        int id = files.create(JsonBody.of("attachment", Attachment.text("offer.txt"), "description", "Offer")).id();
        verifyEquals(files.list().column("filename"), List.of("offer.txt"), "files");
        verifyEquals(pim().attachments(person.empNumber(), "salary").list().data().size(), 0, "files of another screen");
        verifyStatus(files.update(id, JsonBody.of("description", "Signed offer")), 200);
        verifyEquals(files.get(id).field("description"), "Signed offer", "description");
        verifyRefuses(files.create(JsonBody.of("attachment", Attachment.tooLarge("big.txt"), "description", "")), "attachment");
        verifyRefuses(files.create(JsonBody.of("attachment", Attachment.forbiddenType(), "description", "")), "attachment");
        verifyRefuses(files.create(JsonBody.of("attachment", Attachment.text("a.txt"), "description", "x".repeat(201))), "description");
        verifyStatus(files.delete(id), 200);
        verifyEquals(files.list().data().size(), 0, "files left");
    }

    @Test(description = "API-PIM-009 Terminate: the account is closed and the employee is a past one; the termination is taken back")
    public void termination() {
        Person own = people.employeeWithAccount();
        int reason = Integer.parseInt(pim().terminationReasons().list("limit", 1).column("id").get(0));
        ApiResponse terminated = pim().terminations(own.empNumber()).create(JsonBody.of("terminationReasonId", reason, "date", "2026-01-31",
                "note", "Moved away"));
        verifyStatus(terminated, 200);
        verifyFalse(ApiSession.canLogIn(own.username(), own.password()), "A terminated employee logs in");
        verifyEquals(pim().employees().list("nameOrId", own.firstName(), "includeEmployees", "onlyPast").column("empNumber"),
                List.of(String.valueOf(own.empNumber())), "past employees");
        verifyStatus(pim().terminations(own.empNumber()).update(terminated.id(), JsonBody.of("terminationReasonId", reason, "date", "2026-02-28",
                "note", "Changed")), 200);
        verifyEquals(pim().terminations(own.empNumber()).get(terminated.id()).field("date"), "2026-02-28", "date");
        verifyStatus(pim().terminations(own.empNumber()).remove(), 200);
        verifyTrue(ApiSession.canLogIn(own.username(), own.password()), "The employee logs in again");
        verifyRefuses(pim().terminations(own.empNumber()).create(JsonBody.of("terminationReasonId", reason)), "date");
    }

    @Test(description = "API-PIM-010 Supervisors and subordinates mirror each other")
    public void reportTo() {
        Person boss = people.employee();
        Person worker = people.employee();
        verifyStatus(pim().supervisors(worker.empNumber()).create(JsonBody.of("empNumber", boss.empNumber(), "reportingMethodId", 1)), 200);
        verifyEquals(pim().subordinates(boss.empNumber()).list().column("subordinate.empNumber"), List.of(String.valueOf(worker.empNumber())),
                "subordinates of the boss");
        verifyEquals(pim().supervisors(worker.empNumber()).list().column("supervisor.empNumber"), List.of(String.valueOf(boss.empNumber())),
                "supervisors of the worker");
        verifyStatus(pim().supervisors(worker.empNumber()).update(boss.empNumber(), JsonBody.of("reportingMethodId", 2)), 200);
        verifyEquals(pim().supervisors(worker.empNumber()).get(boss.empNumber()).field("reportingMethod.id"), "2", "reporting method");
        verifyStatus(pim().supervisors(worker.empNumber()).delete(boss.empNumber()), 200);
        verifyEquals(pim().subordinates(boss.empNumber()).list().data().size(), 0, "subordinates left");

        verifyStatus(pim().subordinates(boss.empNumber()).create(JsonBody.of("empNumber", worker.empNumber(), "reportingMethodId", 1)), 200);
        verifyStatus(pim().subordinates(boss.empNumber()).update(worker.empNumber(), JsonBody.of("reportingMethodId", 2)), 200);
        verifyEquals(pim().subordinates(boss.empNumber()).get(worker.empNumber()).field("reportingMethod.id"), "2", "reporting method");
        List<String> offered = pim().allowedReportTo(boss.empNumber()).list("nameOrId", "Auto", "limit", 0).column("empNumber");
        verifyFalse(offered.contains(String.valueOf(worker.empNumber())), "The subordinate is offered again");
        verifyFalse(offered.contains(String.valueOf(boss.empNumber())), "The employee is offered to themselves");
        verifyStatus(pim().subordinates(boss.empNumber()).delete(worker.empNumber()), 200);
    }

    @Issue("BUG-018")
    @Test(groups = KNOWN_BUG_GROUP, description = "API-PIM-016 Nobody reports to themselves")
    public void reportToOneself() {
        Person boss = people.employee();
        ApiResponse self = pim().supervisors(boss.empNumber()).create(JsonBody.of("empNumber", boss.empNumber(), "reportingMethodId", 1));
        verifyTrue(self.status() >= 400 && self.status() < 500, "Reporting to oneself is refused: " + self);
    }

    @Test(description = "API-PIM-011 An employee changes their own contact details, not their own job or salary")
    public void ownProfile() {
        Person own = people.employeeWithAccount();
        PimApi asEmployee = new PimApi(People.logIn(own));
        verifyEquals(asEmployee.myself().list().field("empNumber"), String.valueOf(own.empNumber()), "who am I");
        verifyStatus(asEmployee.employees().get(own.empNumber()), 200);
        verifyStatus(asEmployee.contactDetails(own.empNumber()).replace(contactDetails()), 200);
        verifyStatus(asEmployee.jobDetails(own.empNumber()).list(), 200);
        verifyStatus(asEmployee.workShift(own.empNumber()).list(), 200);
        verifyTrue(asEmployee.jobDetails(own.empNumber()).replace(jobDetails("2020-01-01", null)).status() >= 400, "Changing the own job is refused");
        verifyTrue(asEmployee.salaryComponents(own.empNumber()).create(JsonBody.of("salaryComponent", "Bonus", "currencyId", "USD",
                "salaryAmount", "1000000")).status() >= 400, "Adding an own salary is refused");
    }

    @Test(description = "API-PIM-012 The password is changed with the current one only")
    public void changePassword() {
        Person own = people.employeeWithAccount();
        PimApi asEmployee = new PimApi(People.logIn(own));
        verifyRefuses(asEmployee.updatePassword().replace(JsonBody.of("currentPassword", "Wrong@Pass123", "newPassword", "Other@Test456")),
                "currentPassword");
        verifyRefuses(asEmployee.updatePassword().replace(JsonBody.of("currentPassword", own.password(), "newPassword", "short")), "newPassword");
        verifyRefuses(asEmployee.updatePassword().replace(JsonBody.of("currentPassword", own.password(), "newPassword", TestNames.strongPassword(65))),
                "newPassword");
        verifyStatus(asEmployee.updatePassword().replace(JsonBody.of("currentPassword", own.password(), "newPassword", "Other@Test456")), 200);
        verifyFalse(ApiSession.canLogIn(own.username(), own.password()), "The old password still works");
        verifyTrue(ApiSession.canLogIn(own.username(), "Other@Test456"), "The new password works");
        String longest = TestNames.strongPassword(64);
        PimApi again = new PimApi(ApiSession.logIn(own.username(), "Other@Test456"));
        verifyStatus(again.updatePassword().replace(JsonBody.of("currentPassword", "Other@Test456", "newPassword", longest)), 200);
        verifyTrue(ApiSession.canLogIn(own.username(), longest), "A password of 64 characters works");
        String hash = Database.value("select user_password from ohrm_user where user_name = ?", own.username());
        verifyTrue(hash.startsWith("$2y$") && !hash.contains(longest), "The password is saved hashed");
    }

    @Issue("BUG-051")
    @Test(groups = KNOWN_BUG_GROUP, description = "API-PIM-039 An employee who had to change a weak password at the login can be deleted")
    public void deleteAfterWeakPassword() {
        Person own = people.employeeWithAccount();
        Database.giveOldPassword(own.userId());
        ApiSession.canLogIn(own.username(), Database.OLD_PASSWORD);
        verifyEquals(Database.count("ohrm_enforce_password", "user_id = ?", own.userId()), 1, "requests to change the password");
        verifyStatus(pim().employees().delete(own.empNumber()), 200);
    }

    @Test(description = "API-PIM-013 A deleted employee cannot log in, and the record and the account are gone from the database")
    public void deleteEmployee() {
        Person own = people.employeeWithAccount();
        verifyStatus(pim().employees().delete(own.empNumber()), 200);
        verifyFalse(ApiSession.canLogIn(own.username(), own.password()), "The deleted employee logs in");
        verifyEquals(Database.count("hs_hr_employee", "emp_number = ?", own.empNumber()), 0, "employees in the database");
        verifyEquals(Database.count("ohrm_user", "id = ?", own.userId()), 0, "accounts in the database");
    }
}
