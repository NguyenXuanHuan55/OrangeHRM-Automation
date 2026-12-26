package pageUIs.pim;

/** The form of an employee report and the report itself. */
public class ReportPUI {
    public static final String PLUS_AFTER = "xpath=//label[normalize-space()=\"%s\"]/ancestor::div[contains(@class,'orangehrm-report-criteria')][1]"
            + "//i[contains(@class,'bi-plus')]/ancestor::button[1]";
    public static final String SELECTED_CRITERIA = "css=.orangehrm-report-criteria-name";
    public static final String SELECTED_GROUPS = "css=.orangehrm-report-field-name";
    public static final String CHIPS = "css=.oxd-multiselect-chips-selected";
    public static final String CHIP_REMOVE = "xpath=//*[contains(@class,'oxd-multiselect-chips-selected')][normalize-space()=\"%s\"]//i";
    public static final String CRITERION_REMOVE = "xpath=//*[contains(@class,'orangehrm-report-criteria-name')][normalize-space()=\"%s\"]"
            + "/preceding-sibling::button";
    public static final String CELLS = "css=.rgCell";
    public static final String HEADERS = "css=.rgHeaderCell";
    public static final String TITLE = "css=.orangehrm-main-title";
    public static final String COUNT = "css=.oxd-text--count";
    public static final String LINK = "xpath=//*[contains(@class,'rgCell')]/descendant-or-self::*[text()[normalize-space()=\"%s\"]]";
}
