package pageUIs.pim;

/** The screens of one employee. A section is a table with its heading and Add button; its form opens inside the page. */
public class ProfilePUI {
    public static final String SECTION_ADD = "xpath=//h6[normalize-space()=\"%s\"]/ancestor::div[contains(@class,'orangehrm-action-header')][1]"
            + "//button[normalize-space()=\"Add\"]";
    public static final String BUTTON_AFTER = "xpath=(//h6[normalize-space()=\"%s\"]/following::button[normalize-space()=\"%s\"])[1]";
    public static final String NAME = "css=.orangehrm-edit-employee-name h6";
    public static final String TABS = "css=.orangehrm-tabs-item";
    public static final String TAB = "xpath=//a[contains(@class,'orangehrm-tabs-item')][normalize-space()=\"%s\"]";
    public static final String PICTURE = "css=.orangehrm-edit-employee-image img, .employee-image";
    public static final String PICTURE_LINK = "css=.orangehrm-edit-employee-image-wrapper";
    public static final String FILE_INPUT = "css=input[type='file']";
    public static final String DELETE_PICTURE = "css=.employee-image-action, .orangehrm-employee-picture-actions button";
    public static final String ROW_CELLS = "xpath=//div[contains(@class,'oxd-table-card')][.//div[contains(@class,'oxd-table-cell')]"
            + "[normalize-space()=\"%s\"]]//div[contains(@class,'oxd-table-cell')]";
    public static final String STATE_EXEMPTIONS = "xpath=(//label[normalize-space()=\"Exemptions\"]/ancestor::div[contains(concat(' ',@class,' '),"
            + "' oxd-input-group ')][1]//input)[2]";
}
