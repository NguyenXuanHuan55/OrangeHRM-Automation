package pageUIs.buzz;

/** Buzz: the box for a new post and the posts, each found by its text. */
public class BuzzPUI {
    public static final String NEW_POST = "css=.orangehrm-buzz-create-post textarea";
    public static final String POST_BUTTON = "css=.orangehrm-buzz-create-post button[type=submit]";
    public static final String DIALOG_TEXT = "css=.oxd-dialog-container-default .oxd-buzz-post textarea";
    public static final String DIALOG_FILE = "css=.oxd-dialog-container-default input[type=file]";
    public static final String DIALOG_PHOTOS = "css=.oxd-dialog-container-default .orangehrm-buzz-photos-item img";
    public static final String DIALOG_ALERT = "css=.oxd-dialog-container-default .oxd-alert-content-text";
    public static final String DIALOG_SUBMIT = "css=.oxd-dialog-container-default button[type=submit]";
    private static final String POST = "xpath=(//div[contains(concat(' ',@class,' '),' orangehrm-buzz ')]"
            + "[.//div[contains(@class,'orangehrm-buzz-post-body')]//p[normalize-space()=\"%1$s\"]])[1]";
    public static final String AUTHOR = POST + "//p[contains(@class,'orangehrm-buzz-post-emp-name')]";
    public static final String MENU = POST + "//i[contains(@class,'three-dots')]/ancestor::button[1]";
    public static final String MENU_ITEM = "xpath=//li[contains(@class,'orangehrm-buzz-post-header-config-item')][normalize-space()=\"%s\"]";
    public static final String LIKE = POST + "//*[@id='heart-svg']";
    public static final String COMMENT = POST + "//div[contains(@class,'orangehrm-buzz-post-actions')]//button[1]";
    public static final String SHARE = POST + "//div[contains(@class,'orangehrm-buzz-post-actions')]//button[2]";
    public static final String STATS = POST + "//div[contains(@class,'orangehrm-buzz-stats-row')]";
    public static final String LIKES = POST + "//div[contains(@class,'orangehrm-buzz-stats-row')][1]//p";
    public static final String LIKED_BY = "css=.orangehrm-buzz-stats-modal-employee-name";
    public static final String COMMENT_BOX = POST + "//div[contains(@class,'orangehrm-buzz-comment-add')]//input";
    public static final String COMMENTS = POST + "//*[contains(@class,'orangehrm-post-comment-text')]";
    private static final String ONE_COMMENT = POST + "//div[contains(@class,'orangehrm-comment-wrapper')][.//*[normalize-space()=\"%2$s\"]]";
    public static final String COMMENT_ACTION = ONE_COMMENT + "//p[contains(@class,'orangehrm-post-comment-action')][normalize-space()=\"%3$s\"]";
    public static final String COMMENT_EDIT_BOX = POST + "//div[contains(@class,'orangehrm-comment-wrapper')]//input";
    public static final String COMMENT_LIKES = ONE_COMMENT + "//div[contains(@class,'orangehrm-post-comment-stats')]";
    public static final String PHOTO = POST + "//div[contains(@class,'orangehrm-buzz-post-body-picture')]";
    public static final String PHOTOS = POST + "//div[contains(@class,'orangehrm-buzz-photos-item')]//img";
    public static final String VIDEO = POST + "//iframe";
    public static final String CAROUSEL_PHOTO = "css=.orangehrm-photo-carousel-image img, .orangehrm-photo-carousel img";
    public static final String PHOTO_CLOSE = "css=.orangehrm-photo-viewer-close";
    public static final String POST_TEXTS = "css=.orangehrm-buzz-newsfeed-posts .orangehrm-buzz-post-body-text, .orangehrm-buzz .orangehrm-buzz-post-body-text";
}
