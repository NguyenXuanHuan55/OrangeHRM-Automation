package orangehrm.function.pim;

import api.core.JsonBody;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import orangehrm.UiBaseTest;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pageObjects.PageGenerator;
import pageObjects.pim.ProfilePO;
import pojo.Person;
import utils.TestNames;

/** Settings for the whole application: these tests run alone, and put the settings back. */
@Feature("PIM: optional and custom fields")
public class PimOptionsTest extends UiBaseTest {
    private static final String NONE = "pim/configurePim";
    private Person person;
    private ProfilePO profile;

    @BeforeClass(alwaysRun = true, dependsOnMethods = "openBrowser")
    public void prepareEmployee() {
        person = people.employee();
        profile = PageGenerator.getProfilePage(getDriver());
        restoreOptions();
    }

    @AfterMethod(alwaysRun = true)
    public void restoreOptions() {
        pim().optionalFields().replace(JsonBody.of("pimShowDeprecatedFields", false, "showSIN", false, "showSSN", false, "showTaxExemptions",
                false)).orFail();
    }

    private void switchOn(String option) {
        profile.openScreen(NONE);
        profile.clickSwitch(option);
        verifyEquals(profile.save(), "Successfully Saved", "toast");
        profile.refreshPage();
        profile.waitUntilLoaded();
        verifyTrue(profile.isSwitchOn(option), "The switch is still on after a reload");
        profile.open("viewPersonalDetails", person.empNumber());
    }

    @Test(description = "PIM-060 Nick name, smoker and military service are shown once they are switched on")
    public void deprecatedFields() {
        profile.open("viewPersonalDetails", person.empNumber());
        verifyFalse(profile.isFieldShown("Nickname"), "Nickname while the option is off");
        switchOn("Show Nick Name, Smoker and Military Service in Personal Details");
        verifyTrue(profile.isTextShown("Smoker"), "Smoker is shown");
        profile.enter("Nickname", "Bee");
        profile.enter("Military Service", "Navy");
        profile.saveUnder("Personal Details");
        verifyEquals(pim().personalDetails(person.empNumber()).list().field("nickname"), "Bee", "nickname");
    }

    @Test(description = "PIM-061 The SSN and SIN numbers are shown once they are switched on")
    public void countryNumbers() {
        switchOn("Show SSN field in Personal Details");
        profile.enter("SSN Number", "123-45-6789");
        profile.saveUnder("Personal Details");
        verifyEquals(pim().personalDetails(person.empNumber()).list().field("ssnNumber"), "123-45-6789", "SSN");
        verifyFalse(profile.isFieldShown("SIN Number"), "SIN while its option is off");
        switchOn("Show SIN field in Personal Details");
        verifyTrue(profile.isFieldShown("SIN Number"), "SIN once its option is on");
    }

    @Test(description = "PIM-062 The tax exemptions get their own tab once they are switched on")
    public void taxExemptions() {
        openTaxScreen();
        profile.select("Status", "Married");
        profile.enter("Exemptions", "2");
        profile.enterStateExemptions("1");
        verifyEquals(profile.saveUnder("Tax Exemptions"), "Successfully Updated", "toast");
        verifyEquals(pim().taxExemption(person.empNumber()).list().field("federalExemptions"), "2", "exemptions the API reads");
    }

    @Issue("BUG-022")
    @Test(groups = KNOWN_BUG_GROUP, description = "PIM-064 The tax exemptions are saved with the federal or the state exemptions alone")
    public void taxExemptionsWithoutState() {
        openTaxScreen();
        profile.enter("Exemptions", "3");
        profile.clickUnder("Tax Exemptions", "Save");
        verifyTrue(profile.isToastShown(), "Save answers with a toast");
        attachBugEvidence("BUG-022", "Save does nothing while the state exemptions are empty");
        verifyEquals(pim().taxExemption(person.empNumber()).list().field("federalExemptions"), "3", "exemptions the API reads");
        profile.open("viewUsTaxExemptions", person.empNumber());
        profile.enterStateExemptions("2");
        profile.clickUnder("Tax Exemptions", "Save");
        verifyTrue(profile.isToastShown(), "Save answers with a toast for the state exemptions alone");
    }

    @Issue("BUG-023")
    @Test(groups = KNOWN_BUG_GROUP, description = "PIM-065 The tab of the tax exemptions is there right after the option was switched on")
    public void taxTabWithoutNewLogin() {
        logInAsAdminAgain();
        profile.open("viewPersonalDetails", person.empNumber());
        switchOn("Show US Tax Exemptions menu");
        verifyTrue(profile.profileTabs().contains("Tax Exemptions"), "The tab is shown: " + profile.profileTabs());
        attachBugEvidence("BUG-023", "the tab is missing until the next login");
    }

    /** The menu of the profile is kept for a session (BUG-023), so the tab needs a new login. */
    private void openTaxScreen() {
        switchOn("Show US Tax Exemptions menu");
        logInAsAdminAgain();
        profile.open("viewPersonalDetails", person.empNumber());
        profile.openProfileTab("Tax Exemptions");
        verifyEquals(profile.currentScreen(), "pim/viewUsTaxExemptions/empNumber/" + person.empNumber(), "screen of the tab");
    }

    @Test(description = "PIM-063 A custom field appears on its screen, takes a value and keeps it")
    public void customField() {
        String name = TestNames.unique("CF");
        int id = pim().customFields().create(JsonBody.of("fieldName", name, "screen", "personal", "fieldType", 0, "extraData", null)).id();
        cleanup.add(() -> {
            pim().employeeCustomFields(person.empNumber()).replace(JsonBody.of("custom" + id, null));
            pim().customFields().delete(id);
        });
        profile.open("viewPersonalDetails", person.empNumber());
        profile.enter(name, "blue");
        verifyEquals(profile.saveUnder("Custom Fields"), "Successfully Saved", "toast");
        profile.refreshPage();
        profile.waitUntilLoaded();
        verifyEquals(profile.valueOf(name, "blue"), "blue", "value after a reload");
        profile.open("contactDetails", person.empNumber());
        verifyFalse(profile.isFieldShown(name), "The field is on another screen too");
    }
}
