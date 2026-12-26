package pageUIs;

/** The parts every screen of OrangeHRM is made of. In the form locators %1$s is the open dialog (or nothing) and %2$s the label. */
public class OrangeBasePUI {
    // Page
    public static final String LOADERS = "css=.oxd-form-loader, .oxd-loading-spinner, .oxd-circle-loader, .oxd-table-loader";
    public static final String DIALOG_LOADERS = "css=.oxd-dialog-container-default .oxd-form-loader, .oxd-dialog-container-default .oxd-loading-spinner";
    public static final String ANY_CONTENT = "css=.oxd-layout-context > *, .orangehrm-login-layout, .orangehrm-card-container, .oxd-sheet, .orangehrm-container";
    public static final String MODULE_TITLE = "css=.oxd-topbar-header-breadcrumb-module";
    public static final String HEADINGS = "css=.oxd-layout-context h5, .oxd-layout-context h6, .orangehrm-card-container h6, .orangehrm-container h5";
    public static final String MENU_ITEMS = "css=.oxd-main-menu-item";
    public static final String MENU_ITEM = "xpath=//a[contains(@class,'oxd-main-menu-item')][normalize-space()=\"%s\"]";
    public static final String MENU_SEARCH = "css=.oxd-main-menu-search input";
    public static final String TABS = "css=.oxd-topbar-body-nav-tab";
    public static final String TAB = "xpath=//li[contains(@class,'oxd-topbar-body-nav-tab')][normalize-space()=\"%s\"]/*";
    public static final String TAB_MENU_ITEMS = "css=.oxd-topbar-body-nav .oxd-dropdown-menu li";
    public static final String TAB_MENU_ITEM = "xpath=//ul[contains(@class,'oxd-dropdown-menu')]//a[normalize-space()=\"%s\"]";
    public static final String USER_MENU = "css=.oxd-userdropdown-tab";
    public static final String USER_NAME = "css=.oxd-userdropdown-name";
    public static final String USER_MENU_LINK = "xpath=//ul[contains(@class,'oxd-dropdown-menu')]//a[normalize-space()=\"%s\"]";
    public static final String TEXT_ON_PAGE = "xpath=//*[text()[normalize-space()=\"%s\"]]";
    public static final String ALERT = "css=.oxd-alert-content-text";
    public static final String CARD_MESSAGE = "css=.orangehrm-card-container .card-center-content, .orangehrm-forbidden, .orangehrm-card-container p";

    // Toast
    public static final String TOAST = "css=#oxd-toaster_1 .oxd-toast";
    public static final String TOAST_MESSAGE = "css=#oxd-toaster_1 .oxd-text--toast-message";
    public static final String TOAST_CLOSE = "css=#oxd-toaster_1 .oxd-toast-close";

    // Form
    public static final String DIALOG = "css=.oxd-dialog-container-default, .oxd-dialog-container";
    public static final String DIALOG_ROOT = "//div[contains(@class,'oxd-dialog-container')]";
    public static final String DIALOG_TEXTAREA = "css=.oxd-dialog-container-default textarea";
    private static final String GROUP = "%1$s//label[normalize-space()=\"%2$s\"]/ancestor::div[contains(concat(' ',@class,' '),' oxd-input-group ')][1]";
    public static final String FIELD = "xpath=" + GROUP;
    public static final String LABEL = "xpath=%1$s//label[normalize-space()=\"%2$s\"]";
    public static final String LABELS = "css=label.oxd-label";
    public static final String REQUIRED_LABELS = "css=label.oxd-input-field-required";
    public static final String INPUT = "xpath=(" + GROUP + "//*[self::input[not(@type='file')] or self::textarea])[1]";
    public static final String INPUT_BY_NAME = "xpath=//*[@name=\"%s\"]";
    public static final String TEXT_OF_FIELD = "xpath=(" + GROUP + "//p)[1]";
    public static final String FILE_INPUT = "xpath=" + GROUP + "//input[@type='file']";
    public static final String FILE_NAME = "xpath=" + GROUP + "//div[contains(@class,'oxd-file-input-div')]";
    public static final String SELECT = "xpath=" + GROUP + "//div[contains(@class,'oxd-select-text-input')]";
    public static final String OPTIONS = "css=.oxd-select-dropdown .oxd-select-option";
    public static final String OPTION = "xpath=//div[contains(@class,'oxd-select-dropdown')]//div[@role='option'][normalize-space()=\"%s\"]";
    public static final String MULTISELECT_CHIPS = "xpath=" + GROUP + "//*[contains(@class,'chips-selected')]";
    public static final String MULTISELECT_CHIP_REMOVE = "xpath=" + GROUP
            + "//*[contains(@class,'chips-selected')][normalize-space()=\"%3$s\"]//i";
    public static final String HINT_OPTIONS = "css=.oxd-autocomplete-dropdown .oxd-autocomplete-option";
    public static final String HINT_OPTION = "xpath=//div[contains(@class,'oxd-autocomplete-dropdown')]//div[@role='option'][normalize-space()=\"%s\"]";
    public static final String HINT_SELECTED = "xpath=" + GROUP + "//*[contains(@class,'oxd-autocomplete-text-input')]//input";
    public static final String SWITCH = "xpath=" + GROUP + "//span[contains(@class,'oxd-switch-input')]";
    /** The text stands before the switch, or inside its label. */
    private static final String AT_TEXT = "xpath=(//*[text()[normalize-space()=\"%1$s\"]]//%2$s | //*[text()[normalize-space()=\"%1$s\"]]/following::%2$s)[1]";
    public static final String SWITCH_BY_TEXT = AT_TEXT.replace("%2$s", "span[contains(@class,'oxd-switch-input')]");
    public static final String SWITCH_STATE = AT_TEXT.replace("%2$s", "input[@type='checkbox']");
    public static final String RADIO = "xpath=%1$s//div[contains(@class,'oxd-radio-wrapper')]//label[normalize-space()=\"%2$s\"]";
    public static final String RADIO_STATE = "xpath=%1$s//div[contains(@class,'oxd-radio-wrapper')]//label[normalize-space()=\"%2$s\"]//input";
    public static final String CHECKBOX = "xpath=%1$s//div[contains(@class,'oxd-checkbox-wrapper')]//label[normalize-space()=\"%2$s\"]//span";
    public static final String CHECKBOX_OF_FIELD = "xpath=" + GROUP + "//span[contains(@class,'oxd-checkbox-input')]";
    public static final String FIELD_ERROR = "xpath=" + GROUP + "//span[contains(@class,'oxd-input-field-error-message')]";
    public static final String ERRORS = "css=.oxd-input-field-error-message";
    public static final String BUTTON = "xpath=%1$s//button[normalize-space()=\"%2$s\"]";
    public static final String LAST_BUTTON = "xpath=(%1$s//button[normalize-space()=\"%2$s\"])[last()]";
    public static final String BUTTON_AFTER = "xpath=(//*[text()[normalize-space()=\"%s\"]]/following::button[normalize-space()=\"%s\"])[1]";
    public static final String BUTTONS = "css=button";
    public static final String CALENDAR = "css=.oxd-calendar-wrapper";

    // Table. Cells are found by the position of their header
    public static final String TABLE = "css=.oxd-table";
    public static final String RECORD_COUNT = "css=.orangehrm-horizontal-padding .oxd-text--span";
    public static final String HEADERS = "css=.oxd-table-header .oxd-table-header-cell";
    public static final String ROWS = "css=.oxd-table-body .oxd-table-card";
    public static final String CELLS_IN_ROW = "css=.oxd-table-cell";
    public static final String ROW_WITH_TEXT = "xpath=//div[contains(@class,'oxd-table-card')][.//div[contains(@class,'oxd-table-cell')]"
            + "[normalize-space()=\"%1$s\"]]";
    public static final String ROW_ICON = ROW_WITH_TEXT + "//i[contains(@class,\"%2$s\")]/ancestor::button[1]";
    public static final String ROW_BUTTON = ROW_WITH_TEXT + "//button[normalize-space()=\"%2$s\" or @title=\"%2$s\"]";
    public static final String ROW_SWITCH = ROW_WITH_TEXT + "//span[contains(@class,'oxd-switch-input')]";
    public static final String ROW_SWITCH_STATE = ROW_WITH_TEXT + "//input[@type='checkbox']";
    public static final String ROW_CHECKBOX = ROW_WITH_TEXT + "//span[contains(@class,'oxd-checkbox-input')]";
    public static final String ROW_MENU = ROW_WITH_TEXT + "//i[contains(@class,'bi-three-dots-vertical')]/ancestor::button[1]";
    public static final String ROW_MENU_ITEM = "xpath=//ul[contains(@class,'oxd-dropdown-menu')]//*[text()[normalize-space()=\"%s\"]]";
    public static final String ALL_ROWS_CHECKBOX = "css=.oxd-table-header .oxd-checkbox-input";
    public static final String SORT_ICON = "xpath=//div[contains(@class,'oxd-table-header-cell')][contains(normalize-space(),\"%s\")]"
            + "//i[contains(@class,'oxd-table-header-sort-icon')]";
    public static final String SORT_CHOICE = "xpath=//div[contains(@class,'oxd-table-header-cell')][contains(normalize-space(),\"%s\")]"
            + "//li[normalize-space()=\"%s\"]";
    public static final String PAGE_BUTTONS = "css=.oxd-pagination-page-item--page";
    public static final String PAGE_BUTTON = "xpath=//button[contains(@class,'oxd-pagination-page-item--page')][normalize-space()=\"%s\"]";

    public static final String NEXT_PAGE = "css=.oxd-pagination-page-item--previous-next .bi-chevron-right";
    public static final String ICON_EDIT = "bi-pencil-fill";
    public static final String ICON_DELETE = "bi-trash";
}
