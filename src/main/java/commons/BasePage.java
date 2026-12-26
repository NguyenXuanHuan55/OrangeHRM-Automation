package commons;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.Color;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Project-independent base class of every page object. Locators are strings in the form "css=...", "xpath=...",
 * "id=...", "name=...", "classname=..." or "tagname=...", and may contain %s placeholders filled by the varargs parameters.
 * <p>
 * Technical actions (click, type, select...) are logged at DEBUG here; page objects log business steps
 * with Allure {@code @Step} (logged at INFO by reportConfigs.StepLogListener).
 * Project specific helpers (toast, menus...) belong in a subclass such as pageObjects.OrangeBasePage.
 */
public class BasePage {
    private static final String FIRST_FILE_INPUT = "css=input[type='file']";
    private static final String MASK = "****";

    protected final WebDriver driver;
    // getClass() so the log shows the real page object (e.g. LoginPO), not BasePage
    protected final Logger log = LogManager.getLogger(getClass());

    public BasePage(WebDriver driver) {
        this.driver = driver;
    }

    // ==================== BROWSER ====================

    public void openPageUrl(String url) {
        log.debug("Open URL {}", url);
        driver.get(url);
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public String getPageURL() {
        return driver.getCurrentUrl();
    }

    public String getPageSource() {
        return driver.getPageSource();
    }

    public void backToPage() {
        driver.navigate().back();
    }

    public void forwardToPage() {
        driver.navigate().forward();
    }

    public void refreshPage() {
        log.debug("Refresh page");
        driver.navigate().refresh();
    }

    public Set<Cookie> getAllCookies() {
        return driver.manage().getCookies();
    }

    public void setCookies(Set<Cookie> cookies) {
        cookies.forEach(cookie -> driver.manage().addCookie(cookie));
    }

    // ==================== ALERT / FRAME ====================

    public Alert waitAlertPresent() {
        return waitFor(GlobalConstants.SHORT_TIMEOUT).until(ExpectedConditions.alertIsPresent());
    }

    public void acceptToAlert() {
        waitAlertPresent().accept();
    }

    public void cancelToAlert() {
        waitAlertPresent().dismiss();
    }

    public String getAlertText() {
        return waitAlertPresent().getText();
    }

    public void sendKeyToAlert(String keyToSends) {
        waitAlertPresent().sendKeys(keyToSends);
    }

    public void switchToFrame(String locator, String... restParameter) {
        driver.switchTo().frame(getElement(locator, restParameter));
    }

    public void switchFromFrameToDefault() {
        driver.switchTo().defaultContent();
    }

    // ==================== LOCATOR ====================

    public String castParameter(String locator, String... restParameter) {
        if (restParameter == null || restParameter.length == 0) {
            return locator;
        }
        return String.format(locator, (Object[]) restParameter);
    }

    private String describe(String locator, String... restParameter) {
        return castParameter(locator, restParameter);
    }

    public By getByLocator(String prefixLocator) {
        int separator = prefixLocator.indexOf('=');
        if (separator < 0) {
            throw new IllegalArgumentException("Locator must look like 'type=value': " + prefixLocator);
        }
        String type = prefixLocator.substring(0, separator).trim().toLowerCase(Locale.ROOT);
        String value = prefixLocator.substring(separator + 1);
        switch (type) {
            case "css":
                return By.cssSelector(value);
            case "xpath":
                return By.xpath(value);
            case "id":
                return By.id(value);
            case "name":
                return By.name(value);
            case "classname":
                return By.className(value);
            case "tagname":
                return By.tagName(value);
            default:
                throw new IllegalArgumentException("Locator type is not supported: " + prefixLocator);
        }
    }

    public WebElement getElement(String locator, String... restParameter) {
        return driver.findElement(getByLocator(castParameter(locator, restParameter)));
    }

    public List<WebElement> getListElements(String locator, String... restParameter) {
        return driver.findElements(getByLocator(castParameter(locator, restParameter)));
    }

    public int getElementCount(String locator, String... restParameter) {
        return getListElements(locator, restParameter).size();
    }

    public Dimension getElementDimension(String locator, String... restParameter) {
        return getElement(locator, restParameter).getSize();
    }

    // ==================== ACTIONS ====================

    public void clickToElement(String locator, String... restParameter) {
        log.debug("Click {}", describe(locator, restParameter));
        getElement(locator, restParameter).click();
    }

    // For debugging only: a test clicks like a user, never through JavaScript
    public void clickToElementByJS(String locator, String... restParameter) {
        log.debug("Click by JS {}", describe(locator, restParameter));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", getElement(locator, restParameter));
    }

    public void sendKeyToElement(String locator, String keysToSend, String... restParameter) {
        log.debug("Type '{}' into {}", keysToSend, describe(locator, restParameter));
        typeInto(getElement(locator, restParameter), keysToSend);
    }

    // Same as sendKeyToElement but the value never reaches the log (passwords, tokens...).
    public void sendSensitiveKeyToElement(String locator, String keysToSend, String... restParameter) {
        log.debug("Type '{}' into {}", MASK, describe(locator, restParameter));
        typeInto(getElement(locator, restParameter), keysToSend);
    }

    // Empties a field the way a user does (select all + Backspace). WebElement.clear() alone may not reach the state of
    // frameworks like React, so a prefilled value would come back. Ctrl+A: Windows / Linux.
    public void clearElementByKeyboard(String locator, String... restParameter) {
        log.debug("Clear {}", describe(locator, restParameter));
        getElement(locator, restParameter).sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
    }

    private void typeInto(WebElement element, String keysToSend) {
        element.clear();
        element.sendKeys(keysToSend);
    }

    // <input type="date"> typed via sendKeys depends on the browser locale, so set an ISO value (yyyy-MM-dd)
    // through the native setter and fire the events React listens to.
    public void sendDateToElement(String locator, String isoDate, String... restParameter) {
        log.debug("Set date '{}' into {}", isoDate, describe(locator, restParameter));
        ((JavascriptExecutor) driver).executeScript(
                "const input = arguments[0];"
                        + "Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, 'value').set.call(input, arguments[1]);"
                        + "input.dispatchEvent(new Event('input', { bubbles: true }));"
                        + "input.dispatchEvent(new Event('change', { bubbles: true }));",
                getElement(locator, restParameter), isoDate);
    }

    public void checkToCheckBoxOrRadio(String locator, String... restParameter) {
        WebElement element = getElement(locator, restParameter);
        if (!element.isSelected()) {
            element.click();
        }
    }

    public void unCheckToCheckBox(String locator, String... restParameter) {
        WebElement element = getElement(locator, restParameter);
        if (element.isSelected()) {
            element.click();
        }
    }

    // Uploads into the first file input of the page; prefer uploadFilesToInput when the page has more than one.
    public void uploadMultipleFiles(String... fileNames) {
        uploadFilesToInput(FIRST_FILE_INPUT, fileNames);
    }

    // File inputs are usually hidden, so wait for presence (not visibility) and never clear() them.
    public void uploadFilesToInput(String fileInputLocator, String... fileNames) {
        StringBuilder paths = new StringBuilder();
        for (String file : fileNames) {
            if (paths.length() > 0) {
                paths.append("\n");
            }
            paths.append(GlobalConstants.UPLOAD_PATH).append(file);
        }

        log.debug("Upload {} into {}", String.join(", ", fileNames), fileInputLocator);
        waitForElementPresence(fileInputLocator);
        getElement(fileInputLocator).sendKeys(paths.toString());
    }

    // ==================== DROPDOWN ====================

    public void selectItemInDropDown(String locator, String textItem, String... restParameter) {
        log.debug("Select '{}' in {}", textItem, describe(locator, restParameter));
        waitForOption(locator, option -> option.getText().trim().equals(textItem), "text '" + textItem + "'", restParameter)
                .selectByVisibleText(textItem);
    }

    public void selectItemByValueInDropDown(String locator, String value, String... restParameter) {
        log.debug("Select value '{}' in {}", value, describe(locator, restParameter));
        waitForOption(locator, option -> value.equals(option.getDomAttribute("value")), "value '" + value + "'", restParameter)
                .selectByValue(value);
    }

    // The options of a <select> are often loaded from the server after the select itself is shown:
    // wait until the wanted option exists instead of failing at once on a slow network
    private Select waitForOption(String locator, Predicate<WebElement> isWanted, String wanted, String... restParameter) {
        try {
            return longWait().ignoring(StaleElementReferenceException.class).until(d -> {
                Select select = new Select(getElement(locator, restParameter));
                return select.getOptions().stream().anyMatch(isWanted) ? select : null;
            });
        } catch (TimeoutException e) {
            // list what the dropdown does offer, so a renamed option is visible in the report at once
            throw new NoSuchElementException("No option with " + wanted + " in " + describe(locator, restParameter)
                    + " after " + GlobalConstants.LONG_TIMEOUT + "s. Available: " + getOptionTexts(locator, restParameter), e);
        }
    }

    private List<String> getOptionTexts(String locator, String... restParameter) {
        try {
            return new Select(getElement(locator, restParameter)).getOptions().stream()
                    .map(option -> option.getText().trim()).toList();
        } catch (RuntimeException e) {
            return List.of("<could not read the options: " + e.getClass().getSimpleName() + ">");
        }
    }

    public String getSelectedItemInDropdown(String locator, String... restParameter) {
        return new Select(getElement(locator, restParameter)).getFirstSelectedOption().getText();
    }

    public boolean isDropdownMultiple(String locator, String... restParameter) {
        return new Select(getElement(locator, restParameter)).isMultiple();
    }

    // For dropdowns built from div/li instead of a <select>.
    public void selectItemInCustomDropdown(String parentLocator, String childItemLocator, String expectedItem) {
        log.debug("Select '{}' in custom dropdown {}", expectedItem, parentLocator);
        waitForElementClickable(parentLocator);
        clickToElement(parentLocator);

        List<WebElement> allItems = waitFor(GlobalConstants.SHORT_TIMEOUT)
                .until(ExpectedConditions.presenceOfAllElementsLocatedBy(getByLocator(childItemLocator)));

        for (WebElement item : allItems) {
            // innerText also works for items that are not visible yet
            if (item.getAttribute("innerText").trim().equals(expectedItem)) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(false);", item);
                item.click();
                return;
            }
        }
        throw new IllegalArgumentException("Item not found in custom dropdown: " + expectedItem);
    }

    // ==================== GET DATA ====================

    public String getElementText(String locator, String... restParameter) {
        return getElement(locator, restParameter).getText();
    }

    public String getElementAttribute(String locator, String attributeName, String... restParameter) {
        return getElement(locator, restParameter).getAttribute(attributeName);
    }

    public String getElementProperty(String locator, String propertyName, String... restParameter) {
        Object value = ((JavascriptExecutor) driver).executeScript("return arguments[0][arguments[1]];",
                getElement(locator, restParameter), propertyName);
        return value == null ? "" : value.toString();
    }

    public String getCssValue(String locator, String propertyName, String... restParameter) {
        return getElement(locator, restParameter).getCssValue(propertyName);
    }

    // Text -> colour (CSS "color" as the browser computes it) of each element the locator finds; empty texts left out
    public java.util.Map<String, String> getTextColours(String locator, String... restParameter) {
        java.util.Map<String, String> colours = new java.util.LinkedHashMap<>();
        for (WebElement element : getListElements(locator, restParameter)) {
            try {
                String text = element.getAttribute("textContent").trim();
                if (!text.isEmpty()) {
                    colours.put(text, element.getCssValue("color"));
                }
            } catch (StaleElementReferenceException ignored) {
                // drawn again meanwhile: the next read takes it
            }
        }
        return colours;
    }

    // A red-looking CSS colour: rgb()/rgba() with red well above green and blue, or lab() / oklab() / oklch() on the red side
    // (Tailwind 4 colours come back as lab(), e.g. text-red-600 = "lab(55.4814 75.0732 48.8528)"; black text "rgb(24, 24, 27)")
    public static boolean isReddish(String css) {
        String colour = css == null ? "" : css.trim().toLowerCase(Locale.ROOT);
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("^rgba?\\(\\s*([\\d.]+)[,\\s]+([\\d.]+)[,\\s]+([\\d.]+)").matcher(colour);
        if (m.find()) {
            double r = Double.parseDouble(m.group(1)), g = Double.parseDouble(m.group(2)), b = Double.parseDouble(m.group(3));
            return r >= 150 && r - g >= 60 && r - b >= 60;
        }
        m = java.util.regex.Pattern.compile("^(ok)?lab\\(\\s*([\\d.]+)%?\\s+(-?[\\d.]+)\\s+(-?[\\d.]+)").matcher(colour);
        if (m.find()) {
            double a = Double.parseDouble(m.group(3));
            return m.group(1) == null ? a >= 30 : a >= 0.08;
        }
        m = java.util.regex.Pattern.compile("^oklch\\(\\s*([\\d.]+)%?\\s+([\\d.]+)\\s+([\\d.]+)").matcher(colour);
        if (m.find()) {
            double c = Double.parseDouble(m.group(2)), h = Double.parseDouble(m.group(3));
            return c >= 0.08 && (h <= 45 || h >= 330);
        }
        return false;
    }

    public String getHexColorRGBA(String rgbaValue) {
        return Color.fromString(rgbaValue).asHex().toUpperCase(Locale.ROOT);
    }

    public String getElementValidationMessage(String locator, String... restParameter) {
        return (String) ((JavascriptExecutor) driver).executeScript("return arguments[0].validationMessage;",
                getElement(locator, restParameter));
    }

    public boolean isImageLoaded(String locator, String... restParameter) {
        return (boolean) ((JavascriptExecutor) driver).executeScript("return arguments[0].complete "
                + "&& typeof arguments[0].naturalWidth != 'undefined' && arguments[0].naturalWidth > 0",
                getElement(locator, restParameter));
    }

    // ==================== ELEMENT STATE ====================

    public boolean isElementDisplayed(String locator, String... restParameter) {
        return getElement(locator, restParameter).isDisplayed();
    }

    // True when the element is not in the DOM or not visible (no waiting).
    public boolean isElementUndisplayed(String locator, String... restParameter) {
        List<WebElement> elements = getListElements(locator, restParameter);
        return elements.isEmpty() || !elements.get(0).isDisplayed();
    }

    public boolean isElementSelected(String locator, String... restParameter) {
        return getElement(locator, restParameter).isSelected();
    }

    public boolean isElementEnabled(String locator, String... restParameter) {
        return getElement(locator, restParameter).isEnabled();
    }

    // ==================== MOUSE / KEYBOARD ====================

    public void hoverMouseToElement(String locator, String... restParameter) {
        new Actions(driver).moveToElement(getElement(locator, restParameter)).perform();
    }

    public void rightClickToElement(String locator, String... restParameter) {
        new Actions(driver).contextClick(getElement(locator, restParameter)).perform();
    }

    public void doubleClickToElement(String locator, String... restParameter) {
        new Actions(driver).doubleClick(getElement(locator, restParameter)).perform();
    }

    public void clickAndHoldToElement(String locator, String... restParameter) {
        new Actions(driver).clickAndHold(getElement(locator, restParameter)).perform();
    }

    public void releaseLeftMouse() {
        new Actions(driver).release().perform();
    }

    public void dragAndDropToElement(String sourceLocator, String targetLocator) {
        new Actions(driver).dragAndDrop(getElement(sourceLocator), getElement(targetLocator)).perform();
    }

    public void pressKeyToElement(String locator, Keys keyToSend, String... restParameter) {
        new Actions(driver).sendKeys(getElement(locator, restParameter), keyToSend).perform();
    }

    // ==================== SCROLL / DOM ====================

    public void scrollToElement(String locator, String... restParameter) {
        new Actions(driver).scrollToElement(getElement(locator, restParameter)).perform();
    }

    public void scrollToElementOnTopByJS(String locator, String... restParameter) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", getElement(locator, restParameter));
    }

    // Middle of the screen: away from anything fixed or sticky at the top or bottom edge that could cover it
    public void scrollToElementCenterByJS(String locator, String... restParameter) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", getElement(locator, restParameter));
    }

    public void scrollToElementOnDownByJS(String locator, String... restParameter) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(false);", getElement(locator, restParameter));
    }

    public void scrollToBottomPageByJS() {
        ((JavascriptExecutor) driver).executeScript("window.scrollBy(0,document.body.scrollHeight)");
    }

    public void setAttributeInDOM(String locator, String attributeName, String attributeValue, String... restParameter) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].setAttribute(arguments[1], arguments[2]);",
                getElement(locator, restParameter), attributeName, attributeValue);
    }

    public void removeAttributeInDOM(String locator, String attributeName, String... restParameter) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].removeAttribute(arguments[1]);",
                getElement(locator, restParameter), attributeName);
    }

    public String getAttributeInDOMByJS(String locator, String attributeName, String... restParameter) {
        return (String) ((JavascriptExecutor) driver).executeScript("return arguments[0].getAttribute(arguments[1]);",
                getElement(locator, restParameter), attributeName);
    }

    // Debug helper: flashes a red border around the element.
    public void highLightElement(String locator, String... restParameter) {
        WebElement element = getElement(locator, restParameter);
        String originalStyle = element.getAttribute("style");
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].setAttribute('style', arguments[1])", element, "border: 2px solid red; border-style: dashed;");
        sleepInSeconds(1);
        js.executeScript("arguments[0].setAttribute('style', arguments[1])", element, originalStyle);
    }

    // Only for debugging; tests must use the explicit waits below.
    public void sleepInSeconds(long timeInSeconds) {
        try {
            Thread.sleep(timeInSeconds * 1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    // ==================== WAIT ====================

    protected WebDriverWait waitFor(long timeoutInSeconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutInSeconds));
    }

    protected WebDriverWait longWait() {
        return waitFor(GlobalConstants.LONG_TIMEOUT);
    }

    public void waitForElementVisible(String locator, String... restParameter) {
        longWait().until(ExpectedConditions.visibilityOfElementLocated(getByLocator(castParameter(locator, restParameter))));
    }

    public void waitForElementInvisible(String locator, String... restParameter) {
        longWait().until(ExpectedConditions.invisibilityOfElementLocated(getByLocator(castParameter(locator, restParameter))));
    }

    public void waitForElementClickable(String locator, String... restParameter) {
        longWait().until(ExpectedConditions.elementToBeClickable(getByLocator(castParameter(locator, restParameter))));
    }

    public void waitForElementPresence(String locator, String... restParameter) {
        longWait().until(ExpectedConditions.presenceOfElementLocated(getByLocator(castParameter(locator, restParameter))));
    }

    public void waitForElementSelected(String locator, String... restParameter) {
        longWait().until(ExpectedConditions.elementToBeSelected(getByLocator(castParameter(locator, restParameter))));
    }

    public void waitForElementAttributeVisible(String locator, String attributeName, String attributeValue, String... restParameter) {
        longWait().until(ExpectedConditions.attributeToBe(getByLocator(castParameter(locator, restParameter)), attributeName, attributeValue));
    }

    public List<WebElement> waitForListElementVisible(String locator, String... restParameter) {
        return longWait().until(ExpectedConditions.visibilityOfAllElementsLocatedBy(getByLocator(castParameter(locator, restParameter))));
    }

    public List<WebElement> waitForListElementPresence(String locator, String... restParameter) {
        return longWait().until(ExpectedConditions.presenceOfAllElementsLocatedBy(getByLocator(castParameter(locator, restParameter))));
    }

    // Looks the elements up again on every poll, so it also works when the list is re-rendered.
    public void waitForAllElementsInvisible(String locator, String... restParameter) {
        longWait().until(d -> d.findElements(getByLocator(castParameter(locator, restParameter))).stream()
                .noneMatch(WebElement::isDisplayed));
    }

    // ==================== SORT ====================

    public boolean isDataStringSortedAscending(String locator, String... restParameter) {
        List<String> actual = getTextOfElements(locator, restParameter);
        List<String> expected = new ArrayList<>(actual);
        Collections.sort(expected);
        return expected.equals(actual);
    }

    public boolean isDataStringSortedDescending(String locator, String... restParameter) {
        List<String> actual = getTextOfElements(locator, restParameter);
        List<String> expected = new ArrayList<>(actual);
        expected.sort(Collections.reverseOrder());
        return expected.equals(actual);
    }

    private List<String> getTextOfElements(String locator, String... restParameter) {
        List<String> texts = new ArrayList<>();
        for (WebElement element : getListElements(locator, restParameter)) {
            texts.add(element.getText());
        }
        return texts;
    }

    // Returns false instead of throwing when the URL does not become the expected one in time.
    public boolean waitForUrlToBe(String expectedUrl) {
        try {
            return waitFor(GlobalConstants.SHORT_TIMEOUT).until(ExpectedConditions.urlToBe(expectedUrl));
        } catch (TimeoutException e) {
            return false;
        }
    }
}
