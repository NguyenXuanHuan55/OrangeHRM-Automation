package pageObjects.performance;

import commons.GlobalConstants;
import io.qameta.allure.Step;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import pageObjects.OrangeBasePage;
import pageUIs.OrangeBasePUI;
import pageUIs.performance.EvaluationPUI;

import java.util.List;

/** Performance: the evaluation of a review, and the logs of a tracker. */
public class EvaluationPO extends OrangeBasePage {
    public static final String SELF = "Self Evaluation by";
    public static final String SUPERVISOR = "Supervisor Evaluation by";

    public EvaluationPO(WebDriver driver) {
        super(driver);
    }

    @Step("{form}: rating {rating}, comment \"{comment}\"")
    public void rate(String form, String rating, String comment) {
        type(EvaluationPUI.RATING, rating, form);
        type(EvaluationPUI.COMMENT, comment, form);
    }

    @Step("{form}: general comment \"{comment}\"")
    public void enterGeneralComment(String form, String comment) {
        type(EvaluationPUI.GENERAL_COMMENT, comment, form);
    }

    public String ratingOf(String form) {
        waitForElementPresence(EvaluationPUI.RATING, form);
        return getElementProperty(EvaluationPUI.RATING, "value", form);
    }

    public boolean isEditable(String form) {
        waitForElementPresence(EvaluationPUI.RATING, form);
        return isElementEnabled(EvaluationPUI.RATING, form);
    }

    public boolean isOpen(String form) {
        return !getListElements(EvaluationPUI.RATING, form).isEmpty();
    }

    @Step("Open or close {form}")
    public void toggle(String form) {
        clickWhenReady(EvaluationPUI.TOGGLE, form);
    }

    /** The messages of one form; waits a moment for the first. */
    public List<String> errorsOf(String form) {
        holds(d -> !getListElements(EvaluationPUI.ERRORS, form).isEmpty(), 3);
        return texts(EvaluationPUI.ERRORS, form);
    }

    /** "Date of Completion", "Final Rating", "Final Comments". */
    @Step("{name}: {value}")
    public void enterFinal(String name, String value) {
        type(EvaluationPUI.FINAL_BOX, value, name);
        if (name.startsWith("Date")) {
            getElement(EvaluationPUI.FINAL_BOX, name).sendKeys(Keys.ESCAPE);
            holds(d -> getListElements(OrangeBasePUI.CALENDAR).isEmpty(), 2);
        }
    }

    public String finalText(String name) {
        waitForElementPresence(EvaluationPUI.FINAL_TEXT, name);
        return getElementText(EvaluationPUI.FINAL_TEXT, name);
    }

    /** The status in the summary; waits a moment for the expected one. */
    public String reviewStatus(String expected) {
        holds(d -> String.join("", texts(EvaluationPUI.SUMMARY, "Review Status")).equals(expected), GlobalConstants.SHORT_TIMEOUT);
        return String.join("", texts(EvaluationPUI.SUMMARY, "Review Status"));
    }

    // ==================== TRACKER ====================

    @Step("Choose \"{item}\" in the menu of the log \"{log}\"")
    public void chooseInLogMenu(String log, String item) {
        clickWhenReady(EvaluationPUI.LOG_MENU, log);
        clickWhenReady(OrangeBasePUI.ROW_MENU_ITEM, item);
    }

    public boolean hasLogMenu(String log) {
        return !getListElements(EvaluationPUI.LOG_MENU, log).isEmpty();
    }

    public List<String> logs() {
        waitUntilIdle();
        return texts(EvaluationPUI.LOG_TITLES);
    }

    /** "1 Positive", "2 Negative" as the head of the page shows them; waits a moment for the expected ones. */
    public List<String> logCounts(List<String> expected) {
        holds(d -> texts(EvaluationPUI.LOG_COUNTS).equals(expected), GlobalConstants.SHORT_TIMEOUT);
        return texts(EvaluationPUI.LOG_COUNTS);
    }
}
