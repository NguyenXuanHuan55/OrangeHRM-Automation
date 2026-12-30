package orangehrm.function.pim;

import api.clients.People;
import api.core.ApiSession;
import io.qameta.allure.Feature;
import orangehrm.UiBaseTest;
import org.testng.annotations.Test;
import pageObjects.PageGenerator;
import pageObjects.pim.ProfilePO;
import pojo.Person;

import java.util.List;

@Feature("My Info")
public class MyInfoTest extends UiBaseTest {
    private Person person;
    private ProfilePO profile;

    @Override
    protected void firstLogin() {
        person = people.employeeWithAccount();
        logInAs(person);
        profile = PageGenerator.getProfilePage(getDriver());
    }

    @Test(description = "MI-001 My Info opens the employee's own profile")
    public void ownProfile() {
        profile.openMenu("My Info");
        verifyEquals(profile.currentScreen(), "pim/viewPersonalDetails/empNumber/" + person.empNumber(), "screen");
        verifyEquals(profile.employeeName(), person.shortName(), "name");
    }

    @Test(description = "MI-002 An employee cannot change the id, the licence number or the date of birth of the profile")
    public void lockedFields() {
        profile.open("viewPersonalDetails", person.empNumber());
        for (String field : List.of("Employee Id", "Driver's License Number", "Date of Birth")) {
            verifyFalse(profile.isFieldEnabled(field), "An employee can change " + field);
        }
        verifyTrue(profile.isFieldEnabled("Other Id"), "An employee can change the other id");
    }

    @Test(description = "MI-003 An employee changes the contact details of the profile")
    public void ownContact() {
        profile.open("contactDetails", person.empNumber());
        profile.enter("City", "Hue");
        verifyEquals(profile.saveUnder("Contact Details"), "Successfully Updated", "toast");
        verifyEquals(pim().contactDetails(person.empNumber()).list().field("city"), "Hue", "city the administrator sees");
    }

    @Test(description = "MI-004 Job, salary and supervisors are only to look at for an employee")
    public void readOnlyScreens() {
        profile.open("viewJobDetails", person.empNumber());
        verifyFalse(profile.isButtonShown("Save"), "Save on the job screen");
        verifyFalse(profile.isButtonShown("Terminate Employment"), "Terminate on the job screen");
        profile.open("viewSalaryList", person.empNumber());
        verifyFalse(profile.canAdd("Assigned Salary Components"), "Add on the salary screen");
        profile.open("viewReportToDetails", person.empNumber());
        verifyFalse(profile.canAdd("Assigned Supervisors"), "Add on the report-to screen");
    }

    @Test(description = "MI-005 An employee adds an emergency contact and removes it")
    public void ownEmergencyContact() {
        profile.open("viewEmergencyContacts", person.empNumber());
        profile.add("Assigned Emergency Contacts");
        profile.enter("Name", "Mai");
        profile.enter("Relationship", "Sister");
        profile.enter("Mobile", "0901234567");
        verifyEquals(profile.save(), "Successfully Saved", "toast");
        profile.clickDeleteInRow("Mai");
        verifyEquals(profile.confirmDelete(), "Successfully Deleted", "toast");
        verifyFalse(profile.isRowShown("Mai"), "The deleted contact is listed");
    }

    @Test(description = "MI-006 The password is not changed with a wrong current password or a different confirmation")
    public void refusedPassword() {
        profile.openScreen("pim/updatePassword");
        profile.clickButton("Save");
        verifyError("Current Password", "Required");
        profile.enterPassword("Password", "Changed@Test1");
        profile.enterPassword("Confirm Password", "Changed@Test2");
        verifyError("Confirm Password", "Passwords do not match");
        profile.enterPassword("Confirm Password", "Changed@Test1");
        profile.enterPassword("Current Password", "Wrong@Test123");
        verifyEquals(profile.save(), "Current Password is Incorrect", "toast");
        verifyTrue(ApiSession.canLogIn(person.username(), person.password()), "The old password still works");
    }

    @Test(description = "MI-007 After a change of the password only the new one works")
    public void changePassword() {
        Person other = people.employeeWithAccount();
        logInAs(other);
        profile.openUserMenu("Change Password");
        profile.waitUntilLoaded();
        profile.enterPassword("Current Password", People.PASSWORD);
        profile.enterPassword("Password", "Changed@Test1");
        profile.enterPassword("Confirm Password", "Changed@Test1");
        profile.clickButton("Save");
        verifyTrue(profile.isOnScreen("auth/login"), "The user has to log in again");
        verifyFalse(ApiSession.canLogIn(other.username(), People.PASSWORD), "The old password works");
        verifyTrue(ApiSession.canLogIn(other.username(), "Changed@Test1"), "The new password works");
    }
}
