package pageObjects;

import org.openqa.selenium.WebDriver;
import pageObjects.admin.SettingsPO;
import pageObjects.buzz.BuzzPO;
import pageObjects.dashboard.GeneralPO;
import pageObjects.performance.EvaluationPO;
import pageObjects.pim.ProfilePO;
import pageObjects.pim.ReportPO;
import pageObjects.time.TimesheetPO;

/** Creates the page objects, so a test never calls their constructors. */
public final class PageGenerator {
    private PageGenerator() {
    }

    public static OrangeBasePage getAnyPage(WebDriver driver) {
        return new OrangeBasePage(driver);
    }

    public static LoginPO getLoginPage(WebDriver driver) {
        return new LoginPO(driver);
    }

    public static ResetPasswordPO getResetPasswordPage(WebDriver driver) {
        return new ResetPasswordPO(driver);
    }

    public static ProfilePO getProfilePage(WebDriver driver) {
        return new ProfilePO(driver);
    }

    public static ReportPO getReportPage(WebDriver driver) {
        return new ReportPO(driver);
    }

    public static SettingsPO getSettingsPage(WebDriver driver) {
        return new SettingsPO(driver);
    }

    public static BuzzPO getBuzzPage(WebDriver driver) {
        return new BuzzPO(driver);
    }

    public static GeneralPO getGeneralPage(WebDriver driver) {
        return new GeneralPO(driver);
    }

    public static EvaluationPO getEvaluationPage(WebDriver driver) {
        return new EvaluationPO(driver);
    }

    public static TimesheetPO getTimesheetPage(WebDriver driver) {
        return new TimesheetPO(driver);
    }
}
