package orangehrm.function.pim;

import api.core.ApiSession;
import api.core.JsonBody;
import database.Database;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import orangehrm.UiBaseTest;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pageObjects.PageGenerator;
import pageObjects.pim.ProfilePO;
import pojo.Person;
import utils.TestNames;
import utils.UploadFiles;

import java.util.List;
import java.util.Map;

@Feature("PIM: profile of an employee")
public class ProfileTest extends UiBaseTest {
    private static final String PERSONAL = "viewPersonalDetails";
    private static final String CONTACT = "contactDetails";
    private ProfilePO profile;

    @BeforeClass(alwaysRun = true, dependsOnMethods = "openBrowser")
    public void prepareProfile() {
        profile = PageGenerator.getProfilePage(getDriver());
    }

    @Test(description = "PIM-020 Personal details are saved and still there after a reload")
    public void personalDetails() {
        Person person = people.employee();
        profile.open(PERSONAL, person.empNumber());
        profile.enterByName("middleName", "Mid");
        profile.enter("Other Id", "O-1");
        profile.enter("Driver's License Number", "D-1");
        profile.enterDate("License Expiry Date", "2030-01-31");
        profile.select("Nationality", "Vietnamese");
        profile.select("Marital Status", "Married");
        profile.enterDate("Date of Birth", "1995-05-20");
        profile.chooseRadio("Female");
        verifyEquals(profile.saveUnder("Personal Details"), "Successfully Updated", "toast");
        profile.refreshPage();
        profile.waitUntilLoaded();
        verifyEquals(profile.valueOf("Other Id", "O-1"), "O-1", "other id");
        verifyEquals(profile.valueByName("middleName"), "Mid", "middle name");
        verifyEquals(profile.valueOf("License Expiry Date"), "2030-01-31", "license expiry date");
        verifyEquals(profile.valueOf("Nationality"), "Vietnamese", "nationality");
        verifyEquals(profile.valueOf("Marital Status"), "Married", "marital status");
        verifyEquals(profile.valueOf("Date of Birth"), "1995-05-20", "date of birth");
        verifyTrue(profile.isRadioChosen("Female"), "The gender is chosen");
    }

    @DataProvider(name = "personalLimits")
    public Object[][] personalLimits() {
        return new Object[][]{{"Employee Id", 10}, {"Other Id", 30}, {"Driver's License Number", 30}};
    }

    @Test(dataProvider = "personalLimits", description = "PIM-021 A personal detail above its limit is refused")
    public void personalLimit(String field, int limit) {
        profile.open(PERSONAL, people.employee().empNumber());
        profile.enter(field, "x".repeat(limit + 1));
        verifyError(field, "Should not exceed " + limit + " characters");
    }

    @Test(description = "PIM-022 A date that does not exist is refused with the format")
    public void impossibleDate() {
        profile.open(PERSONAL, people.employee().empNumber());
        for (String date : List.of("1995-02-30", "20/05/1995", "abc")) {
            profile.enterDate("Date of Birth", date);
            verifyError("Date of Birth", "Should be a valid date in yyyy-mm-dd format");
        }
    }

    @Test(description = "PIM-023 The employee id of a colleague is refused in the personal details")
    public void repeatedEmployeeId() {
        // The form knows the first 50 employees by last name only (BUG-030)
        verifyIdRefused(people.employee("Auto" + TestNames.id(), "", "Aaa"));
    }

    private void verifyIdRefused(Person colleague) {
        profile.open(PERSONAL, people.employee().empNumber());
        profile.enter("Employee Id", colleague.employeeId());
        verifyError("Employee Id", "Employee Id already exists");
        profile.clickUnder("Personal Details", "Save");
        verifyFalse(profile.isToastShown(), "The id of a colleague was saved");
        verifyEquals(Database.count("hs_hr_employee", "employee_id = ?", colleague.employeeId()), 1, "employees with the same id");
    }

    @Issue("BUG-030")
    @Test(groups = KNOWN_BUG_GROUP, description = "PIM-066 The employee id of a colleague is refused in a company of more than 50 people too")
    public void repeatedEmployeeIdInLargeCompany() {
        for (int i = 0; i < 50; i++) {
            people.employee("Auto" + TestNames.id(), "", "Aaa");
        }
        verifyIdRefused(people.employee("Auto" + TestNames.id(), "", "Zzz"));
        attachBugEvidence("BUG-030", "the id of a colleague is saved without a message");
    }

    @Test(description = "PIM-024 Contact details are saved and still there after a reload")
    public void contactDetails() {
        Person person = people.employee();
        String email = "auto." + TestNames.id().toLowerCase() + "@example.com";
        profile.open(CONTACT, person.empNumber());
        profile.enter("Street 1", "1 Main Street");
        profile.enter("City", "Hanoi");
        profile.enter("Zip/Postal Code", "10000");
        profile.select("Country", "Viet Nam");
        profile.enter("Mobile", "+84 901 234 567");
        profile.enter("Work Email", email);
        verifyEquals(profile.saveUnder("Contact Details"), "Successfully Updated", "toast");
        profile.refreshPage();
        profile.waitUntilLoaded();
        verifyEquals(profile.valueOf("Street 1", "1 Main Street"), "1 Main Street", "street");
        verifyEquals(profile.valueOf("City"), "Hanoi", "city");
        verifyEquals(profile.valueOf("Country"), "Viet Nam", "country");
        verifyEquals(profile.valueOf("Mobile"), "+84 901 234 567", "mobile");
        verifyEquals(profile.valueOf("Work Email"), email, "work email");
    }

    @DataProvider(name = "invalidContacts")
    public Object[][] invalidContacts() {
        return new Object[][]{{"Street 1", "x".repeat(71), "Should not exceed 70 characters"},
                {"City", "x".repeat(71), "Should not exceed 70 characters"}, {"Zip/Postal Code", "x".repeat(11), "Should not exceed 10 characters"},
                {"Home", "call me", "Allows numbers and only + - / ( )"}, {"Mobile", "1".repeat(26), "Should not exceed 25 characters"},
                {"Work Email", "anna", "Expected format: admin@example.com"}, {"Other Email", "a@b", "Expected format: admin@example.com"}};
    }

    @Test(dataProvider = "invalidContacts", description = "PIM-025 An invalid contact detail is refused with the reason")
    public void invalidContact(String field, String value, String message) {
        profile.open(CONTACT, people.employee().empNumber());
        profile.enter(field, value);
        verifyError(field, message);
    }

    @Test(description = "PIM-026 A work email in use by a colleague is refused")
    public void repeatedEmail() {
        String email = "auto." + TestNames.id().toLowerCase() + "@example.com";
        pim().contactDetails(people.employee().empNumber()).replace(JsonBody.of("street1", "", "street2", "", "city", "", "province", "", "zipCode", "",
                "countryCode", null, "homeTelephone", "", "workTelephone", "", "mobile", "", "workEmail", email, "otherEmail", null)).orFail();
        profile.open(CONTACT, people.employee().empNumber());
        profile.enter("Work Email", email);
        verifyError("Work Email", "Already exists");
    }

    @Test(description = "PIM-027 Job details and the contract with its file are saved")
    public void jobAndContract() {
        String title = TestNames.unique("JT");
        int job = administration().jobTitles().create(JsonBody.of("title", title, "description", "", "specification", null, "note", "")).id();
        cleanup.add(() -> administration().jobTitles().delete(job));
        Person person = people.employee();
        profile.open("viewJobDetails", person.empNumber());
        profile.enterDate("Joined Date", "2024-03-01");
        profile.select("Job Title", title);
        profile.clickSwitch("Include Employment Contract Details");
        profile.enterDate("Contract Start Date", "2024-03-01");
        profile.enterDate("Contract End Date", "2024-02-01");
        verifyError("Contract End Date", "End date should be after Start date");
        profile.enterDate("Contract End Date", "2026-02-28");
        profile.attach("Contract Details", UploadFiles.PDF);
        verifyEquals(profile.saveUnder("Job Details"), "Successfully Updated", "toast");
        profile.refreshPage();
        profile.waitUntilLoaded();
        verifyEquals(profile.valueOf("Joined Date", "2024-03-01"), "2024-03-01", "joined date");
        verifyEquals(profile.valueOf("Job Title"), title, "job title");
        verifyEquals(Database.value("select econ_extend_end_date from hs_hr_emp_contract_extend where emp_number = ?", person.empNumber())
                .substring(0, 10), "2026-02-28", "end of the contract in the database");
        verifyEquals(pim().contract(person.empNumber()).list().field("contractAttachment.filename"), UploadFiles.PDF, "file of the contract");
    }

    @Test(description = "PIM-028 Terminate closes the account and marks the employee; Activate takes it back")
    public void terminateAndActivate() {
        Person person = people.employeeWithAccount();
        String reason = pim().terminationReasons().list("limit", 1).column("name").get(0);
        profile.open("viewJobDetails", person.empNumber());
        profile.clickButton("Terminate Employment");
        profile.clickButton("Save");
        verifyError("Termination Date", "Required");
        verifyError("Termination Reason", "Required");
        profile.enterDate("Termination Date", "2026-01-31");
        profile.select("Termination Reason", reason);
        profile.enter("Note", "Moved away");
        verifyEquals(profile.save(), "Successfully Updated", "toast");
        verifyFalse(ApiSession.canLogIn(person.username(), person.password()), "The former employee logs in");
        profile.open("viewJobDetails", person.empNumber());
        verifyTrue(profile.isTextShown("Terminated on: 2026-01-31"), "The job screen shows the date of the termination");
        profile.clickButton("Activate Employment");
        verifyEquals(profile.toast(), "Successfully Updated", "toast");
        verifyTrue(ApiSession.canLogIn(person.username(), person.password()), "The employee logs in again");
    }

    @Test(description = "PIM-029 A supervisor and a subordinate are assigned, changed and removed")
    public void reportTo() {
        Person person = people.employee();
        Person boss = people.employee();
        Person helper = people.employee();
        profile.open("viewReportToDetails", person.empNumber());
        profile.add("Assigned Supervisors");
        profile.clickButton("Save");
        verifyError("Name", "Required");
        profile.pick("Name", boss.firstName(), boss.shortName());
        profile.select("Reporting Method", "Direct");
        verifyEquals(profile.save(), "Successfully Saved", "toast for the supervisor");
        verifyEquals(profile.row(boss.shortName()), List.of(boss.shortName(), "Direct"), "row of the supervisor");
        profile.add("Assigned Subordinates");
        profile.pick("Name", helper.firstName(), helper.shortName());
        profile.select("Reporting Method", "Indirect");
        verifyEquals(profile.save(), "Successfully Saved", "toast for the subordinate");
        verifyEquals(profile.row(helper.shortName()), List.of(helper.shortName(), "Indirect"), "row of the subordinate");
        profile.editRow(boss.shortName());
        profile.select("Reporting Method", "Indirect");
        verifyEquals(profile.save(), "Successfully Updated", "toast for the change");
        verifyEquals(profile.row(boss.shortName()), List.of(boss.shortName(), "Indirect"), "row after the change");
        profile.clickDeleteInRow(boss.shortName());
        verifyEquals(profile.confirmDelete(), "Successfully Deleted", "toast for the removal");
        verifyFalse(profile.isRowShown(boss.shortName()), "The removed supervisor is listed");
        verifyEquals(Database.count("hs_hr_emp_reportto", "erep_sub_emp_number = ?", person.empNumber()), 0, "supervisors in the database");
    }

    @Test(description = "PIM-030 The picture is changed; a file of the wrong type is refused")
    public void picture() {
        Person person = people.employee();
        profile.open("viewPhotograph", person.empNumber());
        profile.choosePicture(UploadFiles.PDF);
        verifyEquals(profile.errors(), List.of("File type not allowed"), "message for a PDF");
        profile.choosePicture(UploadFiles.PICTURE);
        verifyEquals(profile.save(), "Successfully Updated", "toast");
        verifyEquals(Database.value("select epic_filename from hs_hr_emp_picture where emp_number = ?", person.empNumber()), "picture.png",
                "picture in the database");
    }

    @DataProvider(name = "screens")
    public Object[] screens() {
        return new Object[]{PERSONAL, CONTACT, "viewEmergencyContacts", "viewDependents", "viewImmigration", "viewJobDetails", "viewSalaryList",
                "viewReportToDetails", "viewQualifications", "viewMemberships"};
    }

    @Test(dataProvider = "screens", description = "PIM-031 A file attached on one screen of the profile stays on that screen")
    public void attachmentsOfScreen(String screen) {
        Person person = people.employee();
        profile.open(screen, person.empNumber());
        profile.attachFile(UploadFiles.TEXT, "Only here");
        verifyEquals(profile.saveUnder("Add Attachment"), "Successfully Saved", "toast");
        verifyTrue(profile.isRowShown(UploadFiles.TEXT), "The file is listed");
        profile.open(screen.equals(CONTACT) ? PERSONAL : CONTACT, person.empNumber());
        verifyFalse(profile.isRowShown(UploadFiles.TEXT), "The file is listed on another screen too");
    }

    @Test(description = "PIM-032 A file of a forbidden type or above 1 MB is refused")
    public void unsuitableAttachment() {
        profile.open("viewDependents", people.employee().empNumber());
        profile.attachFile(UploadFiles.PROGRAM, "");
        verifyError("Select File", "File type not allowed");
        profile.attach("Select File", UploadFiles.large("txt"));
        verifyError("Select File", "Attachment Size Exceeded");
    }

    @Test(description = "PIM-033 The tabs of the profile lead to the ten screens")
    public void profileTabs() {
        profile.open(PERSONAL, people.employee().empNumber());
        verifyEquals(profile.profileTabs(), List.of("Personal Details", "Contact Details", "Emergency Contacts", "Dependents", "Immigration", "Job",
                "Salary", "Report-to", "Qualifications", "Memberships"), "tabs");
        Map<String, String> screens = Map.of("Contact Details", "contactDetails", "Emergency Contacts", "viewEmergencyContacts", "Dependents",
                "viewDependents", "Immigration", "viewImmigration", "Job", "viewJobDetails", "Salary", "viewSalaryList", "Report-to",
                "viewReportToDetails", "Qualifications", "viewQualifications", "Memberships", "viewMemberships", "Personal Details", PERSONAL);
        screens.forEach((tab, screen) -> {
            profile.openProfileTab(tab);
            verifyTrue(profile.isOnScreen("pim/" + screen), tab + " leads to " + profile.currentScreen());
        });
    }
}
