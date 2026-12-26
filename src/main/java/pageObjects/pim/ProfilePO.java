package pageObjects.pim;

import io.qameta.allure.Step;
import org.openqa.selenium.WebDriver;
import pageObjects.OrangeBasePage;
import pageUIs.OrangeBasePUI;
import pageUIs.pim.ProfilePUI;

import java.util.List;

/** The screens of one employee: My Info and PIM > Employee List > an employee. */
public class ProfilePO extends OrangeBasePage {
    public ProfilePO(WebDriver driver) {
        super(driver);
    }

    /** screen: "viewPersonalDetails", "contactDetails"... */
    public void open(String screen, int empNumber) {
        openScreen("pim/%s/empNumber/%s", screen, empNumber);
    }

    public String employeeName() {
        waitForElementVisible(ProfilePUI.NAME);
        return getElementText(ProfilePUI.NAME);
    }

    public List<String> profileTabs() {
        waitForElementVisible(ProfilePUI.TABS);
        return texts(ProfilePUI.TABS);
    }

    @Step("Open the profile tab {tab}")
    public void openProfileTab(String tab) {
        clickWhenReady(ProfilePUI.TAB, tab);
        waitUntilLoaded();
    }

    @Step("Click Add beside \"{section}\"")
    public void add(String section) {
        clickWhenReady(ProfilePUI.SECTION_ADD, section);
        waitUntilIdle();
    }

    public boolean canAdd(String section) {
        return !getListElements(ProfilePUI.SECTION_ADD, section).isEmpty();
    }

    /** Clicks the Save that follows a heading, for the screens with several forms; returns the toast. */
    @Step("Click Save under \"{heading}\"")
    public String saveUnder(String heading) {
        clickWhenReady(ProfilePUI.BUTTON_AFTER, heading, "Save");
        return toast();
    }

    @Step("Click \"{button}\" under \"{heading}\"")
    public void clickUnder(String heading, String button) {
        clickWhenReady(ProfilePUI.BUTTON_AFTER, heading, button);
    }

    /** The texts of the row that has this text in a cell, the empty ones left out; no texts when there is no such row. */
    public List<String> row(String rowText) {
        waitUntilIdle();
        return texts(ProfilePUI.ROW_CELLS, rowText);
    }

    @Step("Choose the picture {fileName}")
    public void choosePicture(String fileName) {
        uploadFilesToInput(ProfilePUI.FILE_INPUT, fileName);
    }

    /** The address of the picture at the top of the profile. */
    public String pictureAddress() {
        return getElementAttribute(ProfilePUI.PICTURE, "src");
    }

    @Step("Open the picture screen")
    public void openPicture() {
        clickWhenReady(ProfilePUI.PICTURE_LINK);
        waitUntilLoaded();
    }

    @Step("Attach {fileName}")
    public void attachFile(String fileName, String comment) {
        add("Attachments");
        attach("Select File", fileName);
        enter("Comment", comment);
    }

    public boolean hasPencil(String rowText) {
        return hasRowIcon(rowText, OrangeBasePUI.ICON_EDIT);
    }

    /** The second box called "Exemptions" on the tax screen. */
    @Step("State exemptions: enter {value}")
    public void enterStateExemptions(String value) {
        type(ProfilePUI.STATE_EXEMPTIONS, value);
    }
}
