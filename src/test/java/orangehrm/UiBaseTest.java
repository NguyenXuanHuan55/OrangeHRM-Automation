package orangehrm;

import api.clients.FirstRun;
import api.clients.People;
import commons.BaseTest;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;
import pageObjects.LoginPO;
import pageObjects.OrangeBasePage;
import pageObjects.PageGenerator;
import pageUIs.OrangeBasePUI;
import pojo.Person;
import utils.Cleanup;
import utils.UploadFiles;

import java.util.Objects;

/**
 * What every UI test shares: one browser for the class, logged in as the person logInAs() names. The records a test needs are made
 * through the API; what the test is about is done in the browser.
 */
public abstract class UiBaseTest extends BaseTest implements Clients {
    /** The few tests that also run on Edge and Firefox. */
    protected static final String SMOKE_GROUP = "smoke";
    protected final Cleanup cleanup = new Cleanup();
    protected final People people = new People(cleanup);
    /** The parts every screen has: menus, fields, tables, toast. */
    protected OrangeBasePage page;
    /** Who is logged in now and at the start of the class; null for the administrator. */
    private Person current;
    private Person usual;

    @BeforeSuite(alwaysRun = true)
    public void setUpApplication() {
        FirstRun.prepare();
    }

    @Parameters({"server", "browser"})
    @BeforeClass(alwaysRun = true)
    public void openBrowser(@Optional("test") String server, @Optional("chrome") String browser) {
        getBrowserDriver(server, browser);
        page = PageGenerator.getAnyPage(getDriver());
        firstLogin();
        usual = current;
    }

    /** A test that logged in as someone else, or stopped halfway, leaves nothing to undo. */
    @BeforeMethod(alwaysRun = true)
    public void backToUsualPerson() {
        if (Objects.equals(current, usual)) {
            return;
        }
        if (usual == null) {
            logInAsAdminAgain();
        } else {
            logInAs(usual);
        }
    }

    /** The administrator logs in; a class about something else says what happens first. */
    protected void firstLogin() {
        logInAsAdmin();
    }

    protected LoginPO loginPage() {
        return PageGenerator.getLoginPage(getDriver());
    }

    protected void logInAs(Person person) {
        loginPage().forgetSession().open().logIn(person.username(), person.password());
        current = person;
    }

    protected void logInAsAdminAgain() {
        loginPage().forgetSession().open().logInAsAdmin();
        current = null;
    }

    @AfterClass(alwaysRun = true)
    public void closeBrowser() {
        try {
            closeBrowserDriver();
        } finally {
            cleanup.run();
        }
    }

    /** The message under a field; it may follow another one, as some rules ask the server first. */
    protected void verifyError(String field, String expected) {
        verifyEquals(page.errorOf(field, expected), expected, "message under " + field);
    }

    /** The part "Attachments" that vacancies, interviews and claims share: a list with Add, a form with a file and a comment. */
    protected void verifyLifeOfAttachment() {
        page.addUnder("Attachments");
        page.attach("Select File", UploadFiles.TEXT);
        page.enter("Comment", "First version");
        verifyEquals(page.saveLast(), "Successfully Saved", "toast for a new file");
        verifyTrue(page.isRowShown(UploadFiles.TEXT), "The file is listed");
        page.clickRowIcon(UploadFiles.TEXT, OrangeBasePUI.ICON_EDIT);
        verifyEquals(page.valueOf("Comment", "First version"), "First version", "comment in the form");
        page.enter("Comment", "Second version");
        String changed = page.saveLast();
        verifyTrue(changed.equals("Successfully Updated") || changed.equals("Successfully Saved"), "toast for a changed file: " + changed);
        verifyTrue(page.isRowShown("Second version"), "The new comment is listed");
        page.clickDeleteInRow(UploadFiles.TEXT);
        verifyEquals(page.confirmDelete(), "Successfully Deleted", "toast for a deleted file");
        verifyFalse(page.isRowShown(UploadFiles.TEXT), "The deleted file is listed");
    }

    /** No file, a forbidden type and more than 1 MB. */
    protected void verifyUnsuitableFiles(String forbidden) {
        page.addUnder("Attachments");
        page.clickLastButton("Save");
        verifyError("Select File", "Required");
        page.attach("Select File", forbidden);
        verifyError("Select File", "File type not allowed");
        page.attach("Select File", UploadFiles.large("txt"));
        verifyError("Select File", "Attachment Size Exceeded");
    }
}
