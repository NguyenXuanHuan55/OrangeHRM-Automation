package reportConfigs;

import commons.BaseTest;
import commons.Screenshots;
import io.qameta.allure.Allure;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.Reporter;

import java.util.List;

/**
 * On failure, attaches a screenshot and the log lines of the test (collected by commons.TestNGAppender) to the Allure report.
 */
public class AllureListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        Object testClass = result.getInstance();
        WebDriver driver = testClass instanceof BaseTest ? ((BaseTest) testClass).getDriver() : null;
        Screenshots.attach(driver, "Screenshot");

        List<String> logLines = Reporter.getOutput(result);
        if (!logLines.isEmpty()) {
            Allure.addAttachment("Test log", "text/plain", String.join(System.lineSeparator(), logLines), "txt");
        }
    }
}
