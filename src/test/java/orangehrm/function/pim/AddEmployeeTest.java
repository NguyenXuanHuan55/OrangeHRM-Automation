package orangehrm.function.pim;

import api.core.ApiSession;
import database.Database;
import io.qameta.allure.Feature;
import orangehrm.UiBaseTest;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pageObjects.PageGenerator;
import pageObjects.pim.ProfilePO;
import pageUIs.OrangeBasePUI;
import utils.TestNames;
import utils.UploadFiles;

import java.util.List;

@Feature("PIM: add an employee")
public class AddEmployeeTest extends UiBaseTest {
    private static final String LOGIN_SWITCH = "Create Login Details";
    private ProfilePO profile;

    @BeforeMethod(alwaysRun = true)
    public void openForm() {
        profile = PageGenerator.getProfilePage(getDriver());
        page.openScreen("pim/addEmployee");
    }

    private void deleteLater(String employeeId) {
        cleanup.add(() -> pim().employees().deleteAll(pim().employees().list("employeeId", employeeId).column("empNumber")));
    }

    private void enterName(String first, String middle, String last) {
        page.enterByName("firstName", first);
        page.enterByName("middleName", middle);
        page.enterByName("lastName", last);
    }

    @Test(description = "PIM-067 A double click on Save adds the employee once")
    public void doubleClickOnSave() {
        String id = TestNames.id();
        deleteLater(id);
        enterName("Auto" + id, "", "Double");
        page.enter("Employee Id", id);
        page.doubleClickToElement(OrangeBasePUI.LAST_BUTTON, "", "Save");
        verifyEquals(page.toast(), "Successfully Saved", "toast");
        verifyTrue(page.isOnScreen("pim/viewPersonalDetails/empNumber/"), "Save leads to the new employee");
        verifyEquals(Database.count("hs_hr_employee", "emp_firstname = ?", "Auto" + id), 1, "employees in the database");
    }

    @Test(description = "PIM-010 An employee with a picture is saved and opens on Personal Details")
    public void addWithPicture() {
        String id = TestNames.id();
        deleteLater(id);
        enterName("Auto" + id, "Mid", "Dle");
        page.enter("Employee Id", id);
        profile.choosePicture(UploadFiles.PICTURE);
        verifyEquals(page.save(), "Successfully Saved", "toast");
        verifyTrue(page.isOnScreen("pim/viewPersonalDetails/empNumber/"), "Save leads to the new employee");
        page.waitUntilLoaded();
        verifyEquals(profile.employeeName(), "Auto" + id + " Dle", "name on the profile");
        verifyEquals(page.valueByName("middleName"), "Mid", "middle name");
        String empNumber = Database.value("select emp_number from hs_hr_employee where employee_id = ?", id);
        verifyEquals(Database.value("select epic_filename from hs_hr_emp_picture where emp_number = ?", empNumber), "picture.png", "picture");
    }

    @Test(description = "PIM-011 An employee with login details can log in at once")
    public void addWithLogin() {
        String id = TestNames.id();
        String username = "auto." + id.toLowerCase();
        deleteLater(id);
        enterName("Auto" + id, "", "Login");
        page.enter("Employee Id", id);
        page.clickSwitch(LOGIN_SWITCH);
        page.enter("Username", username);
        page.enterPassword("Password", "Auto@Test123");
        page.enterPassword("Confirm Password", "Auto@Test123");
        verifyEquals(page.save(), "Successfully Saved", "toast");
        verifyTrue(ApiSession.canLogIn(username, "Auto@Test123"), "The new employee logs in");
    }

    @Test(description = "PIM-012 A disabled account is saved but cannot log in")
    public void addWithDisabledLogin() {
        String id = TestNames.id();
        String username = "auto." + id.toLowerCase();
        deleteLater(id);
        enterName("Auto" + id, "", "Login");
        page.enter("Employee Id", id);
        page.clickSwitch(LOGIN_SWITCH);
        page.chooseRadio("Disabled");
        page.enter("Username", username);
        page.enterPassword("Password", "Auto@Test123");
        page.enterPassword("Confirm Password", "Auto@Test123");
        page.save();
        verifyFalse(ApiSession.canLogIn(username, "Auto@Test123"), "The disabled account logs in");
        verifyEquals(Database.count("ohrm_user", "user_name = ? and status = 0", username), 1, "disabled accounts in the database");
    }

    @Test(description = "PIM-013 First and last name are required, and so are the login details once they are switched on")
    public void required() {
        page.clickButton("Save");
        verifyEquals(page.errors(), List.of("Required", "Required"), "messages for first and last name");
        page.clickSwitch(LOGIN_SWITCH);
        page.clickButton("Save");
        for (String field : List.of("Username", "Password")) {
            verifyError(field, "Required");
        }
    }

    @DataProvider(name = "invalidLogins")
    public Object[][] invalidLogins() {
        return new Object[][]{{"Username", "abcd", "Should be at least 5 characters"},
                {"Username", "x".repeat(41), "Should not exceed 40 characters"}, {"Username", "Admin", "Username already exists"},
                {"Password", "Short1@", "Should have at least 8 characters"},
                {"Password", "alllowercase1@", "Your password must contain minimum 1 upper-case letter"},
                {"Password", "NoNumber@@", "Your password must contain minimum 1 number"},
                {"Password", "NoSpecial123", "Your password must contain minimum 1 special character"}};
    }

    @Test(dataProvider = "invalidLogins", description = "PIM-014 An unsuitable username or password is refused with the reason")
    public void invalidLogin(String field, String value, String message) {
        page.clickSwitch(LOGIN_SWITCH);
        page.enter(field, value);
        verifyError(field, message);
    }

    @Test(description = "PIM-015 The confirmation must repeat the password")
    public void confirmation() {
        page.clickSwitch(LOGIN_SWITCH);
        page.enterPassword("Password", "Auto@Test123");
        page.enterPassword("Confirm Password", "Auto@Test124");
        verifyError("Confirm Password", "Passwords do not match");
    }

    @Test(description = "PIM-016 An employee id in use is refused; an id has at most 10 characters")
    public void employeeId() {
        page.enter("Employee Id", people.employee().employeeId());
        verifyError("Employee Id", "Employee Id already exists");
        page.enter("Employee Id", "12345678901");
        verifyError("Employee Id", "Should not exceed 10 characters");
    }

    @Test(description = "PIM-017 A name has at most 30 characters")
    public void longName() {
        enterName("x".repeat(31), "x".repeat(31), "x".repeat(31));
        verifyEquals(page.errors(), List.of("Should not exceed 30 characters", "Should not exceed 30 characters", "Should not exceed 30 characters"),
                "messages");
        enterName("x".repeat(30), "x".repeat(30), "x".repeat(30));
        verifyTrue(page.errors().isEmpty(), "A name of 30 characters is refused: " + page.errors());
    }

    @Test(description = "PIM-018 A picture of the wrong type or above 1 MB is refused")
    public void unsuitablePicture() {
        profile.choosePicture(UploadFiles.TEXT);
        verifyEquals(page.errors(), List.of("File type not allowed"), "message for a text file");
        profile.choosePicture(UploadFiles.large("png"));
        verifyEquals(page.errors(), List.of("Attachment Size Exceeded"), "message for a large picture");
    }

    @Test(description = "PIM-019 The form proposes the next employee id; Cancel leads to the list and saves nothing")
    public void proposedIdAndCancel() {
        verifyFalse(page.valueOf("Employee Id").isEmpty(), "No employee id is proposed");
        String id = TestNames.id();
        enterName("Auto" + id, "", "Cancelled");
        page.clickButton("Cancel");
        verifyTrue(page.isOnScreen("pim/viewEmployeeList"), "Cancel leads to the list");
        verifyEquals(Database.count("hs_hr_employee", "emp_firstname = ?", "Auto" + id), 0, "employees saved");
    }
}
