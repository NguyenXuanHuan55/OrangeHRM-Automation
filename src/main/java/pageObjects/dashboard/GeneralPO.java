package pageObjects.dashboard;

import commons.GlobalConstants;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import io.qameta.allure.model.Parameter.Mode;
import org.openqa.selenium.WebDriver;
import pageObjects.OrangeBasePage;
import pageUIs.dashboard.GeneralPUI;

import java.util.List;

/** Dashboard, Directory and Maintenance. */
public class GeneralPO extends OrangeBasePage {
    public GeneralPO(WebDriver driver) {
        super(driver);
    }

    // ==================== DASHBOARD ====================

    public List<String> widgets() {
        waitForElementVisible(GeneralPUI.WIDGETS);
        waitUntilIdle();
        return texts(GeneralPUI.WIDGETS);
    }

    /** The text of a widget; waits a moment for the expected part. */
    public String widgetText(String title, String expected) {
        holds(d -> String.join(" ", texts(GeneralPUI.WIDGET_BODY, title)).contains(expected), GlobalConstants.SHORT_TIMEOUT);
        return String.join(" ", texts(GeneralPUI.WIDGET_BODY, title));
    }

    /** "(1) Timesheet to Approve" */
    public List<String> actions() {
        waitUntilIdle();
        return texts(GeneralPUI.ACTIONS);
    }

    @Step("Open the pending action {text}")
    public void openAction(String text) {
        clickWhenReady(GeneralPUI.ACTION, text);
    }

    public List<String> quickLaunch() {
        waitForElementVisible(GeneralPUI.QUICK_LAUNCH);
        return texts(GeneralPUI.QUICK_LAUNCH);
    }

    @Step("Quick launch: {title}")
    public void launch(String title) {
        clickWhenReady(GeneralPUI.QUICK_LAUNCH_BUTTON, title);
    }

    @Step("Click the stopwatch")
    public void clickStopwatch() {
        clickWhenReady(GeneralPUI.STOPWATCH);
    }

    public boolean hasLeaveSettings() {
        return !getListElements(GeneralPUI.LEAVE_SETTINGS).isEmpty();
    }

    @Step("Open the settings of \"Employees on Leave Today\"")
    public void openLeaveSettings() {
        clickWhenReady(GeneralPUI.LEAVE_SETTINGS);
        waitForElementVisible(GeneralPUI.DIALOG_SWITCH);
        waitUntilIdle();
    }

    @Step("Click the switch of the dialog")
    public void clickDialogSwitch() {
        clickWhenReady(GeneralPUI.DIALOG_SWITCH);
    }

    public boolean isDialogSwitchOn() {
        return isElementSelected(GeneralPUI.DIALOG_SWITCH_STATE);
    }

    // ==================== DIRECTORY ====================

    public List<String> cards() {
        waitUntilIdle();
        return texts(GeneralPUI.CARD_NAMES);
    }

    @Step("Open the card of {name}")
    public void openCard(String name) {
        clickWhenReady(GeneralPUI.CARD, name);
        waitForElementVisible(GeneralPUI.CARD_DETAILS);
        waitUntilIdle();
    }

    /** The open card; waits a moment for the expected part. */
    public String cardDetails(String expected) {
        holds(d -> String.join(" ", texts(GeneralPUI.CARD_DETAILS)).contains(expected), GlobalConstants.SHORT_TIMEOUT);
        return String.join(" ", texts(GeneralPUI.CARD_DETAILS));
    }

    // ==================== MAINTENANCE ====================

    @Step("Confirm the access with the password")
    public void confirmAccess(@Param(mode = Mode.MASKED) String password) {
        waitForElementVisible(GeneralPUI.ACCESS_PASSWORD);
        clearElementByKeyboard(GeneralPUI.ACCESS_PASSWORD);
        sendSensitiveKeyToElement(GeneralPUI.ACCESS_PASSWORD, password);
        clickButton("Confirm");
    }
}
