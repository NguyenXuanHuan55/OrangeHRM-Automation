package pageObjects;

import commons.Accounts;
import commons.Environment;
import commons.SessionKeeper;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import io.qameta.allure.model.Parameter.Mode;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import pageUIs.LoginPUI;
import pageUIs.OrangeBasePUI;

import java.util.List;

public class LoginPO extends OrangeBasePage {
    public static final String PATH = "auth/login";

    public LoginPO(WebDriver driver) {
        super(driver);
    }

    public LoginPO open() {
        openScreen(PATH);
        waitForElementVisible(LoginPUI.USERNAME);
        return this;
    }

    /**
     * Ends the session of the browser. It leaves the page for a picture first: a request of the old page that is answered after the
     * login page was opened would replace the session of that page, and the login would be refused (about once in 200 logins).
     */
    @Step("Forget the session")
    public LoginPO forgetSession() {
        openPageUrl(Environment.appUrl("test").replace("index.php/", "dist/favicon.ico"));
        driver.manage().deleteAllCookies();
        return this;
    }

    @Step("Enter the username \"{username}\"")
    public void enterUsername(String username) {
        type(LoginPUI.USERNAME, username);
    }

    @Step("Enter the password")
    public void enterLoginPassword(@Param(mode = Mode.MASKED) String password) {
        waitForElementVisible(LoginPUI.PASSWORD);
        clearElementByKeyboard(LoginPUI.PASSWORD);
        sendSensitiveKeyToElement(LoginPUI.PASSWORD, password);
    }

    @Step("Click Login")
    public void clickLogin() {
        clickWhenReady(LoginPUI.LOGIN_BUTTON);
    }

    /** Fills in the form and clicks Login, whatever the answer. */
    @Step("Try to log in as \"{username}\"")
    public void tryLogIn(String username, @Param(mode = Mode.MASKED) String password) {
        waitForElementVisible(LoginPUI.USERNAME);
        enterUsername(username);
        enterLoginPassword(password);
        clickLogin();
    }

    /** Logs in and waits for the first screen. */
    @Step("Log in as \"{username}\"")
    public void logIn(String username, @Param(mode = Mode.MASKED) String password) {
        SessionKeeper.tried(username, password);
        tryLogIn(username, password);
        longWait().withMessage(() -> "The login stops at " + getPageURL() + " with " + texts(OrangeBasePUI.ALERT)).until(d -> !SessionKeeper.isLoginPage(d.getCurrentUrl()) && !d.getCurrentUrl().contains("auth/validate"));
        waitUntilLoaded();
        SessionKeeper.sawPageInside(getPageURL());
    }

    public void logInAsAdmin() {
        logIn(Accounts.adminUsername(), Accounts.adminPassword());
    }

    /** For BaseTest, when the session was lost between two tests. */
    @Step("Log in again as {who}")
    public void logInAgain(String username, @Param(mode = Mode.MASKED) String password, String who) {
        logIn(username, password);
    }

    @Step("Click \"Forgot your password?\"")
    public void clickForgotPassword() {
        clickWhenReady(LoginPUI.FORGOT_PASSWORD);
        waitForScreen("auth/requestPasswordResetCode");
    }

    public String passwordInputType() {
        return getElementAttribute(LoginPUI.PASSWORD, "type");
    }

    public List<String> socialLinks() {
        return getListElements(LoginPUI.SOCIAL_LINKS).stream().map((WebElement link) -> link.getAttribute("href")).toList();
    }

    public String versionText() {
        return getElementText(LoginPUI.VERSION);
    }

    @Step("Log in with the provider {name}")
    public void clickProvider(String name) {
        clickWhenReady(LoginPUI.PROVIDER_BUTTON, name);
    }

    public boolean isProviderShown(String name) {
        return !getListElements(LoginPUI.PROVIDER_BUTTON, name).isEmpty();
    }
}
