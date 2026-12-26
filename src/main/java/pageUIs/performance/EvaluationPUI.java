package pageUIs.performance;

/** The evaluation of a review: a form per person ("Self Evaluation by", "Supervisor Evaluation by"), then the final rating. */
public class EvaluationPUI {
    private static final String FORM = "xpath=(//div[contains(@class,'orangehrm-evaluation ')][./*[normalize-space()=\"%1$s\"]]";
    public static final String RATING = FORM + "//input)[1]";
    public static final String COMMENT = FORM + "//textarea)[1]";
    public static final String GENERAL_COMMENT = FORM + "//*[text()[normalize-space()='General Comment']]/following::textarea)[1]";
    public static final String ERRORS = FORM + "//span[contains(@class,'oxd-input-field-error-message')])";
    public static final String TOGGLE = FORM + "//div[@class='orangehrm-evaluation-header']/*[self::button or self::i])[last()]";
    public static final String FINAL_BOX = "xpath=(//*[text()[normalize-space()='Review Finalization']]/following::*[text()[normalize-space()=\"%s\"]]/following::*[self::input or self::textarea])[1]";
    public static final String FINAL_TEXT = "xpath=(//*[text()[normalize-space()='Review Finalization']]/following::*[text()[normalize-space()=\"%s\"]]/following::div[@class='orangehrm-performance-review-read'])[1]";
    public static final String SUMMARY = "xpath=(//div[@class='orangehrm-performance-review-summary']//*[text()[normalize-space()=\"%s\"]]/following-sibling::*)[1]";
    // Tracker logs
    public static final String LOG_MENU = "xpath=//div[@class='orangehrm-employee-tracker-log'][.//h6[normalize-space()=\"%s\"]]//button";
    public static final String LOG_TITLES = "css=.orangehrm-employee-tracker-log-title-text";
    public static final String LOG_COUNTS = "css=.orangehrm-employee-tracker-ratings-text";
}
