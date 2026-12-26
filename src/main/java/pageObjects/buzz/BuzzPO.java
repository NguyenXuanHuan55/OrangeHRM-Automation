package pageObjects.buzz;

import commons.GlobalConstants;
import io.qameta.allure.Step;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import pageObjects.OrangeBasePage;
import pageUIs.OrangeBasePUI;
import pageUIs.buzz.BuzzPUI;

import java.util.List;

/** Buzz: posts with photos and videos, likes, comments, shares. A post is found by its text. */
public class BuzzPO extends OrangeBasePage {
    public BuzzPO(WebDriver driver) {
        super(driver);
    }

    public void open() {
        openScreen("buzz/viewBuzz");
        waitForElementVisible(BuzzPUI.NEW_POST);
        waitUntilIdle();
    }

    @Step("Write the post \"{text}\"")
    public void writePost(String text) {
        type(BuzzPUI.NEW_POST, text);
    }

    @Step("Click Post")
    public String post() {
        clickWhenReady(BuzzPUI.POST_BUTTON);
        return toast();
    }

    public void clickPost() {
        clickWhenReady(BuzzPUI.POST_BUTTON);
    }

    @Step("Text in the dialog: \"{text}\"")
    public void enterDialogText(String text) {
        type(BuzzPUI.DIALOG_TEXT, text);
    }

    @Step("Add the photo {fileName}")
    public void addPhoto(String fileName) {
        uploadFilesToInput(BuzzPUI.DIALOG_FILE, fileName);
    }

    /** Waits for the number of photos in the dialog. */
    public int photosInDialog(int expected) {
        holds(d -> getElementCount(BuzzPUI.DIALOG_PHOTOS) == expected, GlobalConstants.SHORT_TIMEOUT);
        return getElementCount(BuzzPUI.DIALOG_PHOTOS);
    }

    public String dialogAlert() {
        waitForElementVisible(BuzzPUI.DIALOG_ALERT);
        return getElementText(BuzzPUI.DIALOG_ALERT);
    }

    @Step("Send the dialog")
    public String submitDialog() {
        clickWhenReady(BuzzPUI.DIALOG_SUBMIT);
        String message = toast();
        waitForAllElementsInvisible(OrangeBasePUI.DIALOG);
        return message;
    }

    public boolean isPostShown(String text) {
        return holds(d -> !getListElements(BuzzPUI.AUTHOR, text).isEmpty(), 5);
    }

    public boolean isPostGone(String text) {
        return holds(d -> getListElements(BuzzPUI.AUTHOR, text).isEmpty(), 5);
    }

    public String authorOf(String text) {
        waitForElementVisible(BuzzPUI.AUTHOR, text);
        return getElementText(BuzzPUI.AUTHOR, text);
    }

    public boolean hasMenu(String text) {
        return !getListElements(BuzzPUI.MENU, text).isEmpty();
    }

    @Step("Post \"{text}\": {item}")
    public void chooseInPostMenu(String text, String item) {
        clickWhenReady(BuzzPUI.MENU, text);
        clickWhenReady(BuzzPUI.MENU_ITEM, item);
    }

    @Step("Click the heart of \"{text}\"")
    public void like(String text) {
        clickWhenReady(BuzzPUI.LIKE, text);
    }

    /** "1 Like", "2 Comments, 1 Share"; waits a moment for the expected text. */
    public boolean showsStats(String text, String expected) {
        return holds(d -> String.join(" ", texts(BuzzPUI.STATS, text)).replace(' ', ' ').contains(expected), GlobalConstants.SHORT_TIMEOUT);
    }

    @Step("Show who likes \"{text}\"")
    public List<String> likedBy(String text) {
        clickWhenReady(BuzzPUI.LIKES, text);
        waitForElementVisible(BuzzPUI.LIKED_BY);
        return texts(BuzzPUI.LIKED_BY);
    }

    @Step("Open the comments of \"{text}\"")
    public void openComments(String text) {
        clickWhenReady(BuzzPUI.COMMENT, text);
        waitForElementVisible(BuzzPUI.COMMENT_BOX, text);
    }

    @Step("Comment \"{text}\" with \"{comment}\"")
    public void comment(String text, String comment) {
        type(BuzzPUI.COMMENT_BOX, comment, text);
        getElement(BuzzPUI.COMMENT_BOX, text).sendKeys(Keys.ENTER);
    }

    public List<String> commentsOf(String text) {
        waitUntilIdle();
        return texts(BuzzPUI.COMMENTS, text);
    }

    @Step("Comment \"{comment}\": {action}")
    public void actOnComment(String text, String comment, String action) {
        clickWhenReady(BuzzPUI.COMMENT_ACTION, text, comment, action);
    }

    public boolean canActOnComment(String text, String comment, String action) {
        return !getListElements(BuzzPUI.COMMENT_ACTION, text, comment, action).isEmpty();
    }

    @Step("Change the comment to \"{comment}\"")
    public void changeComment(String text, String comment) {
        // The box of the new comment is outside the list of comments
        type(BuzzPUI.COMMENT_EDIT_BOX, comment, text);
        getElement(BuzzPUI.COMMENT_EDIT_BOX, text).sendKeys(Keys.ENTER);
    }

    public String commentLikes(String text, String comment) {
        waitForElementVisible(BuzzPUI.COMMENT_LIKES, text, comment);
        return getElementText(BuzzPUI.COMMENT_LIKES, text, comment);
    }

    @Step("Share \"{text}\"")
    public void clickShare(String text) {
        clickWhenReady(BuzzPUI.SHARE, text);
    }

    public int photosOf(String text, int expected) {
        holds(d -> getElementCount(BuzzPUI.PHOTOS, text) == expected, GlobalConstants.SHORT_TIMEOUT);
        return getElementCount(BuzzPUI.PHOTOS, text);
    }

    @Step("Open the photo of \"{text}\"")
    public void openPhoto(String text) {
        clickWhenReady(BuzzPUI.PHOTO, text);
        waitForElementVisible(BuzzPUI.PHOTO_CLOSE);
    }

    @Step("Close the photo")
    public void closePhoto() {
        clickWhenReady(BuzzPUI.PHOTO_CLOSE);
        waitForAllElementsInvisible(BuzzPUI.PHOTO_CLOSE);
    }

    public String videoOf(String text) {
        waitForElementPresence(BuzzPUI.VIDEO, text);
        return getElementAttribute(BuzzPUI.VIDEO, "src", text);
    }

    /** The texts of the posts in the order they are shown. */
    public List<String> posts() {
        waitUntilIdle();
        return steady(() -> getListElements(BuzzPUI.POST_TEXTS).stream().map(WebElement::getText).map(String::trim).distinct().toList());
    }
}
