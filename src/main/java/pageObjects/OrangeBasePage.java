package pageObjects;

import api.core.CallRecord;
import commons.BasePage;
import commons.Environment;
import commons.GlobalConstants;
import io.qameta.allure.Step;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import pageUIs.OrangeBasePUI;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * What every screen of OrangeHRM shares: the menus, the form fields (found by their label), the tables, the toast and the delete
 * dialog. A screen's page object says what the user does there in terms of these.
 */
public class OrangeBasePage extends BasePage {
    private static final long HINT_SECONDS = 15;
    private static final String EMPTY_LIST = "No Records Found";

    public OrangeBasePage(WebDriver driver) {
        super(driver);
    }

    // ==================== PAGE ====================

    /** Opens a screen by its address: "pim/viewPersonalDetails/empNumber/%s", 7. */
    @Step("Open {path} {values}")
    public void openScreen(String path, Object... values) {
        openPageUrl(Environment.appUrl("test") + String.format(path, values));
        waitUntilLoaded();
    }

    /** Waits until the screen is drawn and its data has come, and records the screen for the coverage. */
    public void waitUntilLoaded() {
        waitForElementPresence(OrangeBasePUI.ANY_CONTENT);
        waitUntilIdle();
        String url = getPageURL();
        int start = url.indexOf("index.php/");
        CallRecord.screen(start < 0 ? url : url.substring(start + "index.php/".length()).replaceAll("[?#].*", ""));
    }

    /** No loader on the page for a moment: a screen often shows one loader after the other. */
    protected void waitUntilIdle() {
        long[] quietSince = {0};
        longWait().ignoring(StaleElementReferenceException.class).until(d -> {
            // The page behind a dialog may load until the dialog is answered
            boolean loading = steady(() -> getListElements(isDialogOpen() ? OrangeBasePUI.DIALOG_LOADERS : OrangeBasePUI.LOADERS).stream()
                    .anyMatch(WebElement::isDisplayed));
            long now = System.currentTimeMillis();
            if (loading) {
                quietSince[0] = 0;
                return false;
            }
            if (quietSince[0] == 0) {
                quietSince[0] = now;
            }
            return now - quietSince[0] >= 300;
        });
    }

    /** True when a loader is still turning after some seconds: the page got stuck. */
    public boolean isLoadingForEver() {
        return !holds(d -> getListElements(OrangeBasePUI.LOADERS).stream().noneMatch(WebElement::isDisplayed), 5);
    }

    /** The address after index.php/: "dashboard/index". */
    public String currentScreen() {
        return getPageURL().replaceAll(".*index\\.php/", "").replaceAll("[?#].*", "");
    }

    /** True when the page moves to an address that contains the text; false when it does not in time. */
    public boolean isOnScreen(String part) {
        return holds(d -> d.getCurrentUrl().contains(part), GlobalConstants.SHORT_TIMEOUT);
    }

    protected void waitForScreen(String part) {
        longWait().until(d -> d.getCurrentUrl().contains(part));
        waitUntilLoaded();
    }

    public List<String> headings() {
        return texts(OrangeBasePUI.HEADINGS);
    }

    public boolean isTextShown(String text) {
        return holds(d -> getListElements(OrangeBasePUI.TEXT_ON_PAGE, text).stream().anyMatch(WebElement::isDisplayed),
                GlobalConstants.SHORT_TIMEOUT);
    }

    public String alertMessage() {
        waitForElementVisible(OrangeBasePUI.ALERT);
        return getElementText(OrangeBasePUI.ALERT);
    }

    // ==================== MENU ====================

    public List<String> menuItems() {
        waitForElementVisible(OrangeBasePUI.MENU_ITEMS);
        return texts(OrangeBasePUI.MENU_ITEMS);
    }

    @Step("Open {item} in the side menu")
    public void openMenu(String item) {
        clickWhenReady(OrangeBasePUI.MENU_ITEM, item);
        waitUntilLoaded();
    }

    @Step("Search the side menu for {text}")
    public void searchMenu(String text) {
        type(OrangeBasePUI.MENU_SEARCH, text);
    }

    public List<String> tabs() {
        return texts(OrangeBasePUI.TABS);
    }

    /** "Job", "Job Titles", or one tab alone. */
    @Step("Open the tab {path}")
    public void openTab(String... path) {
        clickWhenReady(OrangeBasePUI.TAB, path[0]);
        if (path.length > 1) {
            clickWhenReady(OrangeBasePUI.TAB_MENU_ITEM, path[1]);
        }
        waitUntilLoaded();
    }

    /** The entries of a tab that opens a list. */
    public List<String> tabEntries(String tab) {
        clickWhenReady(OrangeBasePUI.TAB, tab);
        waitForElementVisible(OrangeBasePUI.TAB_MENU_ITEMS);
        List<String> entries = texts(OrangeBasePUI.TAB_MENU_ITEMS);
        clickWhenReady(OrangeBasePUI.TAB, tab);
        return entries;
    }

    public String loggedInName() {
        waitForElementVisible(OrangeBasePUI.USER_NAME);
        return getElementText(OrangeBasePUI.USER_NAME);
    }

    @Step("Open {link} in the user menu")
    public void openUserMenu(String link) {
        clickWhenReady(OrangeBasePUI.USER_MENU);
        clickWhenReady(OrangeBasePUI.USER_MENU_LINK, link);
    }

    // ==================== FORM ====================

    private String root() {
        return getListElements(OrangeBasePUI.DIALOG).isEmpty() ? "" : OrangeBasePUI.DIALOG_ROOT;
    }

    @Step("{label}: enter \"{value}\"")
    public void enter(String label, String value) {
        type(OrangeBasePUI.INPUT, value, root(), label);
    }

    /** A password never reaches the log or the report. */
    @Step("{label}: enter a password")
    public void enterPassword(String label, @io.qameta.allure.Param(mode = io.qameta.allure.model.Parameter.Mode.MASKED) String password) {
        waitForElementVisible(OrangeBasePUI.INPUT, root(), label);
        clearElementByKeyboard(OrangeBasePUI.INPUT, root(), label);
        sendSensitiveKeyToElement(OrangeBasePUI.INPUT, password, root(), label);
    }

    @Step("Field {name}: enter \"{value}\"")
    public void enterByName(String name, String value) {
        type(OrangeBasePUI.INPUT_BY_NAME, value, name);
    }

    /** A date or a time: typed, its calendar or clock closed, the field left (which is when its rules are checked). */
    @Step("{label}: enter {value}")
    public void enterDate(String label, String value) {
        type(OrangeBasePUI.INPUT, value, root(), label);
        steady(() -> {
            getElement(OrangeBasePUI.INPUT, root(), label).sendKeys(Keys.ESCAPE);
            return true;
        });
        // Not TAB: it would open the list of a neighbour field
        clickWhenReady(OrangeBasePUI.LABEL, root(), label);
        holds(d -> getListElements(OrangeBasePUI.CALENDAR).isEmpty(), 2);
    }

    protected void type(String locator, String value, String... parameters) {
        waitForElementVisible(locator, parameters);
        steady(() -> {
            clearElementByKeyboard(locator, parameters);
            if (!value.isEmpty()) {
                sendKeyToElement(locator, value, parameters);
            }
            return true;
        });
    }

    public String valueOf(String label) {
        waitForElementPresence(OrangeBasePUI.FIELD, root(), label);
        return getListElements(OrangeBasePUI.SELECT, root(), label).isEmpty()
                ? getElementProperty(OrangeBasePUI.INPUT, "value", root(), label)
                : getElementText(OrangeBasePUI.SELECT, root(), label);
    }

    /** Waits for a value the server fills in later; returns what is there in the end. */
    public String valueOf(String label, String expected) {
        holds(d -> valueOf(label).equals(expected), GlobalConstants.SHORT_TIMEOUT);
        return valueOf(label);
    }

    public String valueByName(String name) {
        return getElementProperty(OrangeBasePUI.INPUT_BY_NAME, "value", name);
    }

    /** The text a field shows instead of a box, "Leave Balance" for example; waits a moment for the expected one. */
    public String textOf(String label, String expected) {
        holds(d -> texts(OrangeBasePUI.TEXT_OF_FIELD, root(), label).contains(expected), GlobalConstants.SHORT_TIMEOUT);
        return String.join(" ", texts(OrangeBasePUI.TEXT_OF_FIELD, root(), label));
    }

    public boolean isFieldEnabled(String label) {
        return isElementEnabled(OrangeBasePUI.INPUT, root(), label)
                && !"true".equals(getElementProperty(OrangeBasePUI.INPUT, "readOnly", root(), label));
    }

    public boolean isFieldShown(String label) {
        return !isElementUndisplayed(OrangeBasePUI.FIELD, root(), label);
    }

    @Step("{label}: select \"{option}\"")
    public void select(String label, String option) {
        openList(label);
        clickWhenReady(OrangeBasePUI.OPTION, option);
        waitForAllElementsInvisible(OrangeBasePUI.OPTIONS);
    }

    public List<String> optionsOf(String label) {
        openList(label);
        List<String> options = texts(OrangeBasePUI.OPTIONS);
        clickWhenReady(OrangeBasePUI.SELECT, root(), label);
        waitForAllElementsInvisible(OrangeBasePUI.OPTIONS);
        return options;
    }

    /** A list that already has the focus opens and closes again on the first click, so a second one may be needed. */
    private void openList(String label) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            clickWhenReady(OrangeBasePUI.SELECT, root(), label);
            if (holds(d -> !getListElements(OrangeBasePUI.OPTIONS).isEmpty(), 3)) {
                return;
            }
        }
        waitForElementVisible(OrangeBasePUI.OPTIONS);
    }

    /** Types a part of a name and picks the suggestion. */
    @Step("{label}: search \"{hint}\" and pick \"{option}\"")
    public void pick(String label, String hint, String option) {
        type(OrangeBasePUI.INPUT, hint, root(), label);
        waitFor(HINT_SECONDS).withMessage(() -> "No suggestion \"" + option + "\" for " + label + ", but " + texts(OrangeBasePUI.HINT_OPTIONS))
                .until(d -> !getListElements(OrangeBasePUI.HINT_OPTION, option).isEmpty());
        clickWhenReady(OrangeBasePUI.HINT_OPTION, option);
        waitForAllElementsInvisible(OrangeBasePUI.HINT_OPTIONS);
    }

    public void pick(String label, String option) {
        pick(label, option, option);
    }

    /** The suggestions for a text, once "Searching...." is gone. */
    public List<String> suggestions(String label, String hint) {
        type(OrangeBasePUI.INPUT, hint, root(), label);
        holds(d -> {
            List<String> shown = texts(OrangeBasePUI.HINT_OPTIONS);
            return !shown.isEmpty() && shown.stream().noneMatch(text -> text.startsWith("Searching"));
        }, HINT_SECONDS);
        return texts(OrangeBasePUI.HINT_OPTIONS);
    }

    public List<String> chips(String label) {
        return texts(OrangeBasePUI.MULTISELECT_CHIPS, root(), label);
    }

    @Step("{label}: remove \"{chip}\"")
    public void removeChip(String label, String chip) {
        clickWhenReady(OrangeBasePUI.MULTISELECT_CHIP_REMOVE, root(), label, chip);
    }

    @Step("{label}: attach {fileName}")
    public void attach(String label, String fileName) {
        uploadFilesToInput(castParameter(OrangeBasePUI.FILE_INPUT, root(), label), fileName);
    }

    @Step("Choose \"{option}\"")
    public void chooseRadio(String option) {
        clickWhenReady(OrangeBasePUI.RADIO, root(), option);
    }

    public boolean isRadioChosen(String option) {
        return isElementSelected(OrangeBasePUI.RADIO_STATE, root(), option);
    }

    @Step("Click the check box \"{text}\"")
    public void clickCheckbox(String text) {
        clickWhenReady(OrangeBasePUI.CHECKBOX, root(), text);
    }

    @Step("Click the switch \"{text}\"")
    public void clickSwitch(String text) {
        clickWhenReady(OrangeBasePUI.SWITCH_BY_TEXT, text);
    }

    public boolean isSwitchOn(String text) {
        waitForElementPresence(OrangeBasePUI.SWITCH_STATE, text);
        return isElementSelected(OrangeBasePUI.SWITCH_STATE, text);
    }

    /** The message under a field, "" when there is none; waits a moment for the expected one. */
    public String errorOf(String label, String expected) {
        holds(d -> expected.equals(shownError(label)), 5);
        return shownError(label);
    }

    private String shownError(String label) {
        List<String> shown = texts(OrangeBasePUI.FIELD_ERROR, root(), label);
        return shown.isEmpty() ? "" : shown.get(0);
    }

    /** True when the field has no message, or loses it within a few seconds. */
    public boolean isErrorGone(String label) {
        return holds(d -> getListElements(OrangeBasePUI.FIELD_ERROR, root(), label).isEmpty(), 3);
    }

    public List<String> errors() {
        holds(d -> !getListElements(OrangeBasePUI.ERRORS).isEmpty(), 3);
        return texts(OrangeBasePUI.ERRORS);
    }

    public List<String> requiredFields() {
        waitForElementVisible(OrangeBasePUI.LABELS);
        return texts(OrangeBasePUI.REQUIRED_LABELS);
    }

    @Step("Click \"{text}\"")
    public void clickButton(String text) {
        clickWhenReady(OrangeBasePUI.BUTTON, root(), text);
    }

    /** For a page with several forms, whose last one is the file or comment to add. */
    @Step("Click the last \"{text}\"")
    public void clickLastButton(String text) {
        clickWhenReady(OrangeBasePUI.LAST_BUTTON, root(), text);
    }

    public String saveLast() {
        clickLastButton("Save");
        return toast();
    }

    @Step("Click Add beside \"{heading}\"")
    public void addUnder(String heading) {
        clickWhenReady(OrangeBasePUI.BUTTON_AFTER, heading, "Add");
        waitUntilIdle();
    }

    public boolean isButtonShown(String text) {
        return !isElementUndisplayed(OrangeBasePUI.BUTTON, root(), text);
    }

    @Step("Search")
    public void search() {
        clickButton("Search");
        waitUntilIdle();
    }

    @Step("Reset the search")
    public void resetSearch() {
        clickButton("Reset");
        waitUntilIdle();
    }

    /** Clicks Save and returns the toast that answers. */
    public String save() {
        clickButton("Save");
        return toast();
    }

    // ==================== TOAST, DIALOG ====================

    /** The text of the toast, which is closed after it was read so the next one cannot be mixed up with it. */
    public String toast() {
        // Looks often: some forms leave the page at once, and the toast with it. An empty list says so in a toast too
        String message = longWait().pollingEvery(Duration.ofMillis(100)).ignoring(StaleElementReferenceException.class).withMessage("No toast")
                .until(d -> texts(OrangeBasePUI.TOAST_MESSAGE).stream().filter(text -> !text.equals(EMPTY_LIST)).findFirst().orElse(null));
        log.info("Toast: {}", message);
        closeToasts();
        waitUntilIdle();
        return message;
    }

    private void closeToasts() {
        longWait().ignoring(StaleElementReferenceException.class, ElementClickInterceptedException.class).until(d -> {
            List<WebElement> open = getListElements(OrangeBasePUI.TOAST_CLOSE);
            if (!open.isEmpty() && open.get(0).isDisplayed()) {
                open.get(0).click();
            }
            return getListElements(OrangeBasePUI.TOAST).isEmpty();
        });
    }

    /** True when a toast comes within a few seconds. */
    public boolean isToastShown() {
        return holds(d -> texts(OrangeBasePUI.TOAST_MESSAGE).stream().anyMatch(text -> !text.equals(EMPTY_LIST)), 2);
    }

    public String dialogText() {
        waitForElementVisible(OrangeBasePUI.DIALOG);
        return getElementText(OrangeBasePUI.DIALOG);
    }

    public boolean isDialogOpen() {
        return !getListElements(OrangeBasePUI.DIALOG).isEmpty();
    }

    @Step("Confirm the deletion")
    public String confirmDelete() {
        clickButton("Yes, Delete");
        return toast();
    }

    /** The box of a comment dialog has no label. */
    @Step("Enter the comment \"{comment}\" in the dialog")
    public void enterComment(String comment) {
        type(OrangeBasePUI.DIALOG_TEXTAREA, comment);
    }

    @Step("Cancel the deletion")
    public void cancelDelete() {
        clickButton("No, Cancel");
        waitForAllElementsInvisible(OrangeBasePUI.DIALOG);
    }

    // ==================== TABLE ====================

    /** The heads of all columns, "" for the one of the check boxes: the position of a head is the position of its cells. */
    public List<String> headers() {
        waitForElementVisible(OrangeBasePUI.HEADERS);
        return steady(() -> getListElements(OrangeBasePUI.HEADERS).stream()
                .map(header -> header.getText().lines().findFirst().orElse("").trim()).toList());
    }

    /** "(3) Records Found", "No Records Found". */
    public String recordCount() {
        waitUntilIdle();
        List<String> shown = texts(OrangeBasePUI.RECORD_COUNT);
        return shown.isEmpty() ? "" : shown.get(0);
    }

    public int rowCount() {
        waitUntilIdle();
        return getElementCount(OrangeBasePUI.ROWS);
    }

    /** The texts of one column, top to bottom. */
    public List<String> column(String header) {
        waitUntilIdle();
        return steady(() -> {
            int index = headers().indexOf(header);
            if (index < 0) {
                throw new IllegalArgumentException("No column \"" + header + "\" in " + headers());
            }
            List<String> values = new ArrayList<>();
            for (WebElement row : getListElements(OrangeBasePUI.ROWS)) {
                values.add(row.findElements(getByLocator(OrangeBasePUI.CELLS_IN_ROW)).get(index).getText().trim());
            }
            return values;
        });
    }

    /** One cell of the row that has the text in any cell. */
    public String cell(String rowText, String header) {
        waitForElementVisible(OrangeBasePUI.ROW_WITH_TEXT, rowText);
        return steady(() -> getElement(OrangeBasePUI.ROW_WITH_TEXT, rowText).findElements(getByLocator(OrangeBasePUI.CELLS_IN_ROW))
                .get(headers().indexOf(header)).getText().trim());
    }

    public boolean isRowShown(String rowText) {
        waitUntilIdle();
        return !getListElements(OrangeBasePUI.ROW_WITH_TEXT, rowText).isEmpty();
    }

    @Step("Edit the row \"{rowText}\"")
    public void editRow(String rowText) {
        clickRowIcon(rowText, OrangeBasePUI.ICON_EDIT);
        waitUntilLoaded();
    }

    @Step("Click delete in the row \"{rowText}\"")
    public void clickDeleteInRow(String rowText) {
        clickRowIcon(rowText, OrangeBasePUI.ICON_DELETE);
        waitForElementVisible(OrangeBasePUI.DIALOG);
    }

    /** For a record in use, which is refused without a question. */
    @Step("Click delete in the row \"{rowText}\" of a record in use")
    public String deleteRowInUse(String rowText) {
        clickRowIcon(rowText, OrangeBasePUI.ICON_DELETE);
        return toast();
    }

    public void clickRowIcon(String rowText, String icon) {
        clickWhenReady(OrangeBasePUI.ROW_ICON, rowText, icon);
    }

    public boolean hasRowIcon(String rowText, String icon) {
        return !getListElements(OrangeBasePUI.ROW_ICON, rowText, icon).isEmpty();
    }

    @Step("Click \"{button}\" in the row \"{rowText}\"")
    public void clickRowButton(String rowText, String button) {
        clickWhenReady(OrangeBasePUI.ROW_BUTTON, rowText, button);
    }

    @Step("Click the switch in the row \"{rowText}\"")
    public void clickSwitchInRow(String rowText) {
        clickWhenReady(OrangeBasePUI.ROW_SWITCH, rowText);
        waitUntilIdle();
    }

    public boolean isSwitchOnInRow(String rowText) {
        waitForElementPresence(OrangeBasePUI.ROW_SWITCH_STATE, rowText);
        return isElementSelected(OrangeBasePUI.ROW_SWITCH_STATE, rowText);
    }

    @Step("Choose \"{item}\" in the menu of the row \"{rowText}\"")
    public void chooseInRowMenu(String rowText, String item) {
        clickWhenReady(OrangeBasePUI.ROW_MENU, rowText);
        clickWhenReady(OrangeBasePUI.ROW_MENU_ITEM, item);
    }

    @Step("Tick the rows {rowTexts}")
    public void tickRows(String... rowTexts) {
        for (String rowText : rowTexts) {
            clickWhenReady(OrangeBasePUI.ROW_CHECKBOX, rowText);
        }
    }

    @Step("Tick every row")
    public void tickAllRows() {
        clickWhenReady(OrangeBasePUI.ALL_ROWS_CHECKBOX);
    }

    @Step("Click \"Delete Selected\"")
    public void clickDeleteSelected() {
        clickButton("Delete Selected");
        waitForElementVisible(OrangeBasePUI.DIALOG);
    }

    /** direction: Ascending or Descending. */
    @Step("Sort by {header}, {direction}")
    public void sortBy(String header, String direction) {
        clickWhenReady(OrangeBasePUI.SORT_ICON, header);
        clickWhenReady(OrangeBasePUI.SORT_CHOICE, header, direction);
        waitUntilIdle();
    }

    public int pageCount() {
        return Math.max(1, getElementCount(OrangeBasePUI.PAGE_BUTTONS));
    }

    @Step("Go to page {page}")
    public void goToPage(int page) {
        clickWhenReady(OrangeBasePUI.PAGE_BUTTON, String.valueOf(page));
        waitUntilIdle();
    }

    @Step("Go to the next page")
    public void nextPage() {
        clickWhenReady(OrangeBasePUI.NEXT_PAGE);
        waitUntilIdle();
    }

    // ==================== HELPERS ====================

    /** A real click, tried again while a loader, a toast or a closing list still covers the element. */
    protected void clickWhenReady(String locator, String... parameters) {
        waitUntilIdle();
        longWait().ignoring(StaleElementReferenceException.class).withMessage(() -> "Cannot click " + castParameter(locator, parameters))
                .until(d -> {
                    WebElement element = getElement(locator, parameters);
                    if (!element.isDisplayed() || !element.isEnabled()) {
                        return false;
                    }
                    try {
                        element.click();
                        return true;
                    } catch (ElementClickInterceptedException e) {
                        // Scrolled under the fixed top bar: the middle of the window is free
                        scrollToElementCenterByJS(locator, parameters);
                        return false;
                    }
                });
    }

    /** The visible texts of the elements, read again when the page redraws them meanwhile. */
    protected List<String> texts(String locator, String... parameters) {
        return steady(() -> getListElements(locator, parameters).stream().map(element -> element.getText().trim())
                .filter(text -> !text.isEmpty()).toList());
    }

    protected <T> T steady(Supplier<T> read) {
        for (int attempt = 1; ; attempt++) {
            try {
                return read.get();
            } catch (WebDriverException | IndexOutOfBoundsException e) {
                boolean redrawn = !(e instanceof WebDriverException) || e instanceof StaleElementReferenceException
                        || String.valueOf(e.getMessage()).contains("does not belong to the document");
                if (attempt == 5 || !redrawn) {
                    throw e;
                }
            }
        }
    }

    protected boolean holds(ExpectedCondition<Boolean> condition, long seconds) {
        try {
            return waitFor(seconds).ignoring(StaleElementReferenceException.class).until(condition);
        } catch (TimeoutException e) {
            return false;
        }
    }
}
