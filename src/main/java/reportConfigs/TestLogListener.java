package reportConfigs;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;
import org.testng.IClass;
import org.testng.IClassListener;
import org.testng.ITestClass;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * Logs the start and the result of every test and puts the test name in ThreadContext,
 * so each log line shows which test (and thread) wrote it, also when tests run in parallel.
 * Lines written by @BeforeClass/@AfterClass show the class name.
 */
public class TestLogListener implements ITestListener, IClassListener {
    private static final Logger log = LogManager.getLogger("TEST");
    public static final String TEST_NAME_KEY = "testName";

    @Override
    public void onBeforeClass(ITestClass testClass) {
        ThreadContext.put(TEST_NAME_KEY, className(testClass));
    }

    @Override
    public void onAfterClass(ITestClass testClass) {
        ThreadContext.remove(TEST_NAME_KEY);
    }

    @Override
    public void onTestStart(ITestResult result) {
        ThreadContext.put(TEST_NAME_KEY, testName(result));
        log.info("===== START {} =====", testName(result));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        finish(result, "PASSED");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        Throwable error = result.getThrowable();
        log.error("Failure reason: {}", error == null ? "unknown" : error.getMessage());
        finish(result, "FAILED");
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        Throwable reason = result.getThrowable();
        log.warn("Skip reason: {}", reason == null ? "unknown" : reason.getMessage());
        finish(result, "SKIPPED");
    }

    private void finish(ITestResult result, String status) {
        long seconds = (result.getEndMillis() - result.getStartMillis()) / 1000;
        log.info("===== {} {} ({}s) =====", status, testName(result), seconds);
        // back to the class name for the remaining configuration methods of the class
        ThreadContext.put(TEST_NAME_KEY, className(result.getTestClass()));
    }

    private static String className(IClass testClass) {
        return testClass.getRealClass().getSimpleName();
    }

    // Data-driven tests get their parameter in the name, e.g. testLogin[TC01_Success]
    private static String testName(ITestResult result) {
        String name = result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName();
        Object[] parameters = result.getParameters();
        return parameters.length == 0 ? name : name + "[" + parameters[0] + "]";
    }
}
