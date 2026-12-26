package pageObjects;

import commons.Environment;
import io.qameta.allure.Step;
import org.openqa.selenium.WebDriver;

/** "Forgot your password?" and the page its email leads to. */
public class ResetPasswordPO extends OrangeBasePage {
    public ResetPasswordPO(WebDriver driver) {
        super(driver);
    }

    @Step("Ask for a new password as \"{username}\"")
    public void askFor(String username) {
        openScreen("auth/requestPasswordResetCode");
        enter("Username", username);
        clickButton("Reset Password");
    }

    @Step("Open the link of the email")
    public void openLink(String resetCode) {
        openPageUrl(Environment.appUrl("test") + "auth/resetPassword/resetCode/" + resetCode);
        waitUntilLoaded();
    }

    @Step("Choose a new password")
    public void choose(@io.qameta.allure.Param(mode = io.qameta.allure.model.Parameter.Mode.MASKED) String password,
                       @io.qameta.allure.Param(mode = io.qameta.allure.model.Parameter.Mode.MASKED) String confirmation) {
        enterPassword("New Password", password);
        enterPassword("Confirm Password", confirmation);
        clickButton("Save");
    }
}
