package orangehrm.function.login;

import io.qameta.allure.Feature;
import orangehrm.UiBaseTest;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pageObjects.LoginPO;
import pojo.Person;

import java.util.List;

@Feature("Login")
public class LoginTest extends UiBaseTest {
    private LoginPO login;

    @Override
    protected void firstLogin() {
        login = loginPage();
    }

    @Override
    protected boolean logInAgainWhenTheSessionIsLost() {
        return false;
    }

    @BeforeMethod(alwaysRun = true)
    public void startAsVisitor() {
        loginPage().forgetSession();
        login.open();
    }

    @Test(groups = SMOKE_GROUP, description = "LG-001 A valid administrator lands on the dashboard")
    public void validLogin() {
        login.logInAsAdmin();
        verifyEquals(page.currentScreen(), "dashboard/index", "first screen");
        verifyTrue(page.menuItems().contains("Admin"), "The administrator has the Admin menu");
    }

    @DataProvider(name = "wrongLogins")
    public Object[][] wrongLogins() {
        return new Object[][]{{"a wrong password", "Admin", "Wrong@Test123"}, {"an unknown user", "auto.nobody", "Admin@Test123"},
                {"a password in the wrong case", "Admin", "admin@test123"}, {"SQL in the username", "' or '1'='1", "x"}};
    }

    @Test(dataProvider = "wrongLogins", description = "LG-002 A wrong login says \"Invalid credentials\" and nothing more")
    public void wrongLogin(String what, String username, String password) {
        login.tryLogIn(username, password);
        verifyEquals(page.alertMessage(), "Invalid credentials", "message for " + what);
        verifyEquals(page.currentScreen(), "auth/login", "screen");
    }

    @DataProvider(name = "missing")
    public Object[][] missing() {
        return new Object[][]{{"", "x", "Username"}, {"Admin", "", "Password"}};
    }

    @Test(dataProvider = "missing", description = "LG-003 Username and password are required")
    public void required(String username, String password, String missingField) {
        login.enterUsername(username);
        login.enterLoginPassword(password);
        login.clickLogin();
        verifyError(missingField, "Required");
        verifyEquals(page.errors().size(), 1, "messages");
    }

    @Test(description = "LG-004 The username ignores case, the password does not show its characters")
    public void usernameCase() {
        verifyEquals(login.passwordInputType(), "password", "type of the password field");
        login.logIn("aDMIN", commons.GlobalConstants.ADMIN_PASSWORD);
        verifyEquals(page.currentScreen(), "dashboard/index", "first screen");
    }

    @Test(description = "LG-005 Logout ends the session: the way back asks for the login")
    public void logout() {
        login.logInAsAdmin();
        page.openUserMenu("Logout");
        verifyTrue(page.isOnScreen("auth/login"), "Logout leads to the login page");
        page.backToPage();
        page.refreshPage();
        verifyTrue(page.isOnScreen("auth/login"), "The page before the logout stays closed");
    }

    @Test(description = "LG-006 A screen opened without a login leads to the login page")
    public void directAddress() {
        page.openPageUrl(commons.Environment.appUrl("test") + "pim/viewEmployeeList");
        verifyTrue(page.isOnScreen("auth/login"), "The visitor is sent to the login page");
    }

    @Test(description = "LG-007 A disabled account and a former employee cannot log in, and are told why")
    public void closedAccounts() {
        Person disabled = people.employeeWithAccount();
        administration().users().update(disabled.userId(), api.core.JsonBody.of("username", disabled.username(), "password", "", "changePassword",
                false, "status", false, "userRoleId", api.clients.People.ROLE_ESS, "empNumber", disabled.empNumber())).orFail();
        login.tryLogIn(disabled.username(), disabled.password());
        verifyEquals(page.alertMessage(), "Account disabled", "message for a disabled account");
        Person former = people.formerEmployee();
        login.tryLogIn(former.username(), former.password());
        verifyEquals(page.alertMessage(), "Employee is terminated", "message for a former employee");
    }

    @Test(description = "LG-008 The footer has the version and the four links of OrangeHRM")
    public void footer() {
        verifyTrue(login.versionText().contains("5.8.1"), "version in " + login.versionText());
        verifyEquals(login.socialLinks().size(), 4, "links " + login.socialLinks());
    }

    @Test(description = "LG-009 An employee without a role of administration sees only their own menus")
    public void employeeMenu() {
        Person employee = people.employeeWithAccount();
        login.logIn(employee.username(), employee.password());
        List<String> menu = page.menuItems();
        verifyEquals(menu, List.of("Leave", "Time", "My Info", "Performance", "Dashboard", "Directory", "Claim", "Buzz"), "menu");
        verifyEquals(page.loggedInName(), employee.shortName(), "name at the top");
    }
}
