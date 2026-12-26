package pageUIs.dashboard;

/** Dashboard, Directory, Maintenance and the pages behind the user menu. */
public class GeneralPUI {
    public static final String WIDGETS = "css=.orangehrm-dashboard-widget-name p";
    private static final String WIDGET = "xpath=//div[contains(@class,'orangehrm-dashboard-widget')][./div[contains(@class,'orangehrm-dashboard-widget-header')]"
            + "[normalize-space()=\"%s\"]]";
    public static final String WIDGET_BODY = WIDGET + "/div[contains(@class,'orangehrm-dashboard-widget-body')]";
    public static final String LEAVE_SETTINGS = "css=.orangehrm-leave-card-icon";
    public static final String ACTIONS = "css=.orangehrm-todo-list-item p";
    public static final String ACTION = "xpath=//div[contains(@class,'orangehrm-todo-list-item')]//p[contains(normalize-space(),\"%s\")]";
    public static final String QUICK_LAUNCH = "css=.orangehrm-quick-launch-heading";
    public static final String QUICK_LAUNCH_BUTTON = "css=.orangehrm-quick-launch-icon[title=\"%s\"]";
    public static final String STOPWATCH = "css=.orangehrm-attendance-card-action";
    public static final String DIALOG_SWITCH = "css=.oxd-dialog-container-default .oxd-switch-input";
    public static final String DIALOG_SWITCH_STATE = "css=.oxd-dialog-container-default input[type=checkbox]";
    // Directory
    public static final String CARD_NAMES = "css=.orangehrm-directory-card-header";
    public static final String CARD = "xpath=//div[contains(@class,'orangehrm-directory-card')][.//p[contains(@class,'orangehrm-directory-card-header')]"
            + "[normalize-space()=\"%s\"]]";
    public static final String CARD_DETAILS = "css=.orangehrm-corporate-directory-sidebar";
    public static final String QR_CODE = "css=.orangehrm-corporate-directory-sidebar canvas, .orangehrm-corporate-directory-sidebar .orangehrm-qr-code *";
    // Maintenance
    public static final String ACCESS_PASSWORD = "css=.orangehrm-admin-access-container input[name=password]";
}
