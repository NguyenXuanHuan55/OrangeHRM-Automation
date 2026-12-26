package pageUIs.admin;

/** The parts of the module Admin that are no plain form: the tree of units, colors, translations, the login page of a provider. */
public class SettingsPUI {
    // Organization structure
    private static final String UNIT = "xpath=//div[contains(@class,'org-structure-card')][.//div[@class='org-name'][normalize-space()=\"%s\"]]";
    public static final String UNIT_ICON = UNIT + "//i[contains(@class,\"%s\")]/ancestor::button[1]";
    public static final String UNIT_TOGGLE = "xpath=(//div[@class='org-name'][normalize-space()=\"%s\"]/ancestor::li[1]//span[@class='oxd-tree-node-toggle']/button)[1]";
    public static final String UNITS = "css=.org-structure-card .org-name";
    public static final String ADD_TOP_UNIT = "css=.org-structure-add";
    public static final String ICON_DELETE = "bi-trash-fill";
    public static final String ICON_EDIT = "bi-pencil-fill";
    public static final String ICON_ADD = "bi-plus";
    // Corporate branding
    private static final String COLOR = "xpath=//label[normalize-space()=\"%s\"]/following-sibling::div[contains(@class,'oxd-color-input')]";
    public static final String COLOR_PREVIEW = COLOR + "//div[contains(@class,'oxd-color-input-preview')]";
    public static final String COLOR_HEX = "css=.oxd-color-picker input.oxd-input";
    // Language packages: the box beside a source text
    public static final String TRANSLATION = "xpath=//p[@title=\"%s\"]/following::input[1]";
    public static final String TRANSLATION_ERROR = TRANSLATION + "/ancestor::div[contains(@class,'oxd-input-group')][1]//span";
    // LDAP
    public static final String BOX_AFTER_TEXT = "xpath=//p[normalize-space()=\"%s\"]/following::input[1]";
    public static final String TEST_RESULTS = "css=.orangehrm-ldap-test-row";
    // The login page of the OpenID provider of the test installation
    public static final String PROVIDER_USER = "css=form input[name=username]";
    public static final String PROVIDER_CLAIMS = "css=form textarea[name=claims]";
    public static final String PROVIDER_SIGN_IN = "css=form input[type=submit]";
}
