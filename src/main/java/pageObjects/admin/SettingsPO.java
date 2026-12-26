package pageObjects.admin;

import io.qameta.allure.Step;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import pageObjects.OrangeBasePage;
import pageUIs.admin.SettingsPUI;

import java.util.List;

/** Admin: the organization structure and the configuration pages that are no plain form. */
public class SettingsPO extends OrangeBasePage {
    public SettingsPO(WebDriver driver) {
        super(driver);
    }

    // ==================== ORGANIZATION STRUCTURE ====================

    @Step("Add a unit under the organization")
    public void addTopUnit() {
        clickWhenReady(SettingsPUI.ADD_TOP_UNIT);
    }

    @Step("Add a unit under {unit}")
    public void addUnitUnder(String unit) {
        clickWhenReady(SettingsPUI.UNIT_ICON, unit, SettingsPUI.ICON_ADD);
    }

    @Step("Edit the unit {unit}")
    public void editUnit(String unit) {
        clickWhenReady(SettingsPUI.UNIT_ICON, unit, SettingsPUI.ICON_EDIT);
        waitUntilIdle();
    }

    @Step("Delete the unit {unit}")
    public void clickDeleteUnit(String unit) {
        clickWhenReady(SettingsPUI.UNIT_ICON, unit, SettingsPUI.ICON_DELETE);
    }

    @Step("Open or close the units under {unit}")
    public void toggleUnit(String unit) {
        clickWhenReady(SettingsPUI.UNIT_TOGGLE, unit);
    }

    public List<String> units() {
        waitUntilIdle();
        return texts(SettingsPUI.UNITS);
    }

    public boolean canEditUnits() {
        return !isElementUndisplayed(SettingsPUI.ADD_TOP_UNIT);
    }

    // ==================== BRANDING ====================

    @Step("{label}: {hexColor}")
    public void enterColor(String label, String hexColor) {
        clickWhenReady(SettingsPUI.COLOR_PREVIEW, label);
        type(SettingsPUI.COLOR_HEX, hexColor);
        getElement(SettingsPUI.COLOR_HEX).sendKeys(Keys.TAB);
        clickWhenReady(SettingsPUI.COLOR_PREVIEW, label);
        waitForAllElementsInvisible(SettingsPUI.COLOR_HEX);
    }

    /** "rgba(0, 85, 170, 1)" */
    public String colorOf(String label) {
        return getCssValue(SettingsPUI.COLOR_PREVIEW, "background-color", label);
    }

    // ==================== LANGUAGES ====================

    @Step("Translate \"{source}\" as \"{text}\"")
    public void translate(String source, String text) {
        type(SettingsPUI.TRANSLATION, text, source);
    }

    public String translationOf(String source) {
        waitForElementVisible(SettingsPUI.TRANSLATION, source);
        return getElementProperty(SettingsPUI.TRANSLATION, "value", source);
    }

    /** The message under a translation; waits a moment, the server is asked. */
    public String translationError(String source) {
        holds(d -> !getListElements(SettingsPUI.TRANSLATION_ERROR, source).isEmpty(), 5);
        return String.join("", texts(SettingsPUI.TRANSLATION_ERROR, source));
    }

    // ==================== LDAP, OPENID ====================

    @Step("Data mapping, {field}: {attribute}")
    public void enterMapping(String field, String attribute) {
        type(SettingsPUI.BOX_AFTER_TEXT, attribute, field);
    }

    public List<String> connectionTest() {
        waitForElementVisible(SettingsPUI.TEST_RESULTS);
        return texts(SettingsPUI.TEST_RESULTS);
    }

    /** The provider asks for a name and takes the claims as JSON; the application reads "email". */
    @Step("Sign in at the provider as {email}")
    public void signInAtProvider(String email) {
        type(SettingsPUI.PROVIDER_USER, "tester");
        type(SettingsPUI.PROVIDER_CLAIMS, "{\"email\": \"" + email + "\"}");
        clickWhenReady(SettingsPUI.PROVIDER_SIGN_IN);
    }
}
