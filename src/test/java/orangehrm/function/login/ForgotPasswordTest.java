package orangehrm.function.login;

import api.core.ApiSession;
import api.core.JsonBody;
import database.Database;
import io.qameta.allure.Feature;
import orangehrm.UiBaseTest;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pageObjects.PageGenerator;
import pageObjects.ResetPasswordPO;
import pojo.Person;
import utils.Mailbox;
import utils.TestNames;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Feature("Login: forgotten password")
public class ForgotPasswordTest extends UiBaseTest {
    private static final Pattern LINK = Pattern.compile("resetPassword/resetCode/([^\\s\"<]+)");
    private ResetPasswordPO reset;

    @Override
    protected void firstLogin() {
        reset = PageGenerator.getResetPasswordPage(getDriver());
    }

    @Override
    protected boolean logInAgainWhenTheSessionIsLost() {
        return false;
    }

    private String emailOf(Person person) {
        String address = "auto." + TestNames.id().toLowerCase() + "@example.com";
        pim().contactDetails(person.empNumber()).replace(JsonBody.of("street1", "", "street2", "", "city", "", "province", "", "zipCode", "",
                "countryCode", null, "homeTelephone", "", "workTelephone", "", "mobile", "", "workEmail", address, "otherEmail", null)).orFail();
        return address;
    }

    private String codeSentTo(Person person) {
        String address = emailOf(person);
        reset.askFor(person.username());
        verifyTrue(page.isTextShown("Reset Password link sent successfully"), "The page says the link was sent");
        Mailbox.Email email = Mailbox.waitForEmailTo(address).orElseThrow(() -> new AssertionError("No email came to " + address));
        verifyTrue(email.subject().contains("Reset"), "subject: " + email.subject());
        Matcher link = LINK.matcher(email.text());
        if (!link.find()) {
            throw new AssertionError("No link in the email: " + email.text());
        }
        return link.group(1);
    }

    @Test(description = "LG-010 Forgot password opens from the login page; the username is required, Cancel leads back")
    public void formOfTheRequest() {
        loginPage().open().clickForgotPassword();
        page.clickButton("Reset Password");
        verifyError("Username", "Required");
        page.clickButton("Cancel");
        verifyTrue(page.isOnScreen("auth/login"), "Cancel leads to the login page");
    }

    @Test(description = "LG-011 The link of the email sets a new password, and works once")
    public void newPasswordByEmail() {
        Person person = people.employeeWithAccount();
        String code = codeSentTo(person);
        reset.openLink(code);
        verifyEquals(page.valueOf("Username"), person.username(), "username in the form");
        reset.choose("Other@Test456", "Other@Test456");
        verifyTrue(page.isOnScreen("auth/login"), "Save leads to the login page");
        verifyTrue(ApiSession.canLogIn(person.username(), "Other@Test456"), "The new password works");
        verifyFalse(ApiSession.canLogIn(person.username(), person.password()), "The old password still works");
        reset.openLink(code);
        verifyTrue(page.isTextShown("The user account cannot be found or the reset password token has expired"), "A used link is refused");
    }

    @DataProvider(name = "unsuitable")
    public Object[][] unsuitable() {
        return new Object[][]{{"Other@Test456", "Other@Test457", "Confirm Password", "Passwords do not match"},
                {"Short1@", "Short1@", "New Password", "Should have at least 8 characters"},
                {"alllowercase1@", "alllowercase1@", "New Password", "Your password must contain minimum 1 upper-case letter"},
                {"NoSpecial123", "NoSpecial123", "New Password", "Your password must contain minimum 1 special character"}};
    }

    @Test(dataProvider = "unsuitable", description = "LG-012 A new password that is weak or typed differently is refused")
    public void unsuitablePassword(String password, String confirmation, String field, String message) {
        Person person = people.employeeWithAccount();
        reset.openLink(codeSentTo(person));
        reset.choose(password, confirmation);
        verifyError(field, message);
        verifyTrue(ApiSession.canLogIn(person.username(), person.password()), "The old password still works");
    }

    @Test(description = "LG-013 An unknown username gets the same answer as a known one, so nobody can guess usernames")
    public void unknownUsername() {
        reset.askFor("auto.nobody");
        verifyTrue(page.isTextShown("Reset Password link sent successfully"), "The page gives the username away");
    }

    @Test(description = "LG-014 A link with a wrong code is refused")
    public void wrongCode() {
        reset.openLink("bm90IGEgY29kZQ");
        verifyTrue(page.isTextShown("The user account cannot be found or the reset password token has expired"), "A wrong link is refused");
    }

    @Test(description = "LG-015 A second request closes the link of the first one")
    public void secondRequest() {
        Person person = people.employeeWithAccount();
        String first = codeSentTo(person);
        reset.askFor(person.username());
        page.isTextShown("Reset Password link sent successfully");
        reset.openLink(first);
        verifyTrue(page.isTextShown("The user account cannot be found or the reset password token has expired"), "The first link is closed");
    }

    @Test(description = "LG-016 A weak password from before the rules has to be changed at the login")
    public void weakPasswordAtLogin() {
        Person person = people.employeeWithAccount();
        Database.giveOldPassword(person.userId());
        loginPage().open().tryLogIn(person.username(), Database.OLD_PASSWORD);
        verifyTrue(page.isOnScreen("auth/changeWeakPassword/resetCode/"), "The login leads to the form for a new password");
        page.waitUntilLoaded();
        verifyEquals(page.alertMessage(), "Your current password is weak. Please choose a stronger password.", "message");
        page.enterPassword("Current Password", Database.OLD_PASSWORD);
        page.enterPassword("New Password", "weak5678");
        verifyError("New Password", "Your password must contain minimum 1 upper-case letter");
        reset.choose("Other@Test456", "Other@Test456");
        verifyTrue(page.isOnScreen("auth/login"), "Save leads to the login page");
        verifyTrue(ApiSession.canLogIn(person.username(), "Other@Test456"), "The new password works");
        verifyFalse(ApiSession.canLogIn(person.username(), Database.OLD_PASSWORD), "The weak password still works");
    }

    @Test(description = "LG-017 The pages after a request say whether the email was sent, without naming anyone")
    public void answersToARequest() {
        page.openScreen("auth/sendPasswordReset");
        verifyTrue(page.isTextShown("Reset Password link sent successfully"), "The page after a request");
        page.openScreen("auth/sendPasswordResetFailure");
        verifyTrue(page.isTextShown("Reset password link was not sent"), "The page without a mail server, but it has " + page.headings());
    }
}
