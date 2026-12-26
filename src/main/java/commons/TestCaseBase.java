package commons;

import io.qameta.allure.Allure;
import io.qameta.allure.model.Link;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.Reporter;
import org.testng.annotations.BeforeSuite;

import java.io.File;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;

/**
 * What every test class has, with or without a browser: the soft assertions that MethodListener merges into the result after the method, the link to the
 * test case of docs/test-cases, the known-bug group and the evidence prefix, the reading of limit messages. BaseTest (the browser) and
 * orangehrm.api.ApiBaseTest (the API) extend it; nothing here may need Selenium.
 */
public abstract class TestCaseBase {
    // The number a limit message names ("Should not exceed 50 characters" -> 50, "Should be less than 1,000" -> 1000), null when it names none
    public static Long limitNamedIn(String message) {
        if (message == null) {
            return null;
        }
        java.util.regex.Matcher m = LIMIT_MESSAGE.matcher(message);
        return m.find() ? Long.valueOf(m.group(2).replace(",", "")) : null;
    }

    // The limits are written in the test data: a failure here says which number the app names instead
    public static boolean namesTheLimit(String message, long limit) {
        Long named = limitNamedIn(message);
        return named != null && named == limit;
    }

    // A message that tells the user there is a limit: "Should not exceed 50 characters", "Should be less than 1,000"
    private static final Pattern LIMIT_MESSAGE = Pattern.compile("(?i)(maximum|at most|exceed|less than|up to)\\D{0,40}?(\\d[\\d,]*\\d|\\d)");

    // Group of the tests that expect the right behaviour where the app has a known bug, each naming it with @Issue
    public static final String KNOWN_BUG_GROUP = "knownBug";

    // Name prefix of the evidence of a bug (screenshots of the UI tests, request and answer of the API tests), used by the bug list
    public static final String BUG_EVIDENCE_PREFIX = "Evidence ";

    protected final Logger log = LogManager.getLogger(getClass());

    // A suite made of other suites (suite-files, e.g. one per form) runs @BeforeSuite once per child suite: the report folders
    // are cleaned only before the first one, so a later suite does not wipe the results of the earlier ones.
    private static final AtomicBoolean REPORT_FOLDERS_CLEANED = new AtomicBoolean();

    // alwaysRun: a suite filtered on a group would otherwise skip this and a later suite of the same run would wipe its results
    @BeforeSuite(alwaysRun = true)
    public void deleteFileInReport() {
        if (REPORT_FOLDERS_CLEANED.getAndSet(true)) {
            return;
        }
        deleteAllFileInFolder("reportNGImage");
        // The folder Allure writes to: allure-results, or the one given with -Dallure.results.directory
        deleteAllFileInFolder(System.getProperty("allure.results.directory", "allure-results"));
        deleteAllFileInFolder("allure-json");
    }

    public void deleteAllFileInFolder(String folderName) {
        String pathFolder = GlobalConstants.PROJECT_PATH + File.separator + folderName;
        File folder = new File(pathFolder);

        if (!folder.isDirectory()) {
            log.debug("Folder does not exist, nothing to clean: {}", pathFolder);
            return;
        }

        File[] files = folder.listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            if (file.isFile() && !file.getName().equals("environment.properties") && !file.delete()) {
                log.warn("Cannot delete file: {}", file.getAbsolutePath());
            }
        }
    }

    // Data-driven tests all share one method name; call this first so the Allure report shows e.g. "TC01_Success" instead.
    protected void setReportTestName(String name) {
        Allure.getLifecycle().updateTestCase(testCase -> testCase.setName(name));
    }

    // Ties the test to its row in docs/test-cases: the report shows "PIM-007 Add an employee without a first name" and a TMS link
    // with the test case id. Call it first in every function test (data-driven ones too).
    protected void linkTestCase(String testCaseId, String title) {
        setReportTestName(testCaseId + " " + title);
        Allure.getLifecycle().updateTestCase(testCase -> testCase.getLinks().add(new Link().setName(testCaseId).setType("tms")));
        log.info("Test case {} {}", testCaseId, title);
    }

    // An e2e test covers several test cases: a TMS link for each, the report keeps the test's own name
    protected void linkTestCases(String... testCaseIds) {
        for (String testCaseId : testCaseIds) {
            Allure.getLifecycle().updateTestCase(testCase -> testCase.getLinks().add(new Link().setName(testCaseId).setType("tms")));
        }
        log.info("Test cases {}", String.join(", ", testCaseIds));
    }

    protected boolean verifyTrue(boolean condition) {
        return verifyTrue(condition, null);
    }

    protected boolean verifyTrue(boolean condition, String message) {
        try {
            Assert.assertTrue(condition, message);
            return true;
        } catch (Throwable e) {
            recordVerificationFailure(e);
            return false;
        }
    }

    protected boolean verifyFalse(boolean condition) {
        return verifyFalse(condition, null);
    }

    protected boolean verifyFalse(boolean condition, String message) {
        try {
            Assert.assertFalse(condition, message);
            return true;
        } catch (Throwable e) {
            recordVerificationFailure(e);
            return false;
        }
    }

    protected boolean verifyEquals(Object actual, Object expected) {
        return verifyEquals(actual, expected, null);
    }

    // fieldName is added to the failure message, so a report shows which field is wrong.
    protected boolean verifyEquals(Object actual, Object expected, String fieldName) {
        try {
            Assert.assertEquals(actual, expected, fieldName);
            return true;
        } catch (Throwable e) {
            recordVerificationFailure(e);
            return false;
        }
    }

    // What a test class adds right after a failed check (count = how many the test has now); BaseTest takes a screenshot
    protected void afterVerificationFailure(ITestResult result, Throwable failure, int count) {
    }

    // "BUG-008", or "BUG-019, BUG-020" for a test with two: the @Issue ids of the running test when it is in the knownBug group, else ""
    protected static String knownBugsOfCurrentTest() {
        ITestResult result = Reporter.getCurrentTestResult();
        if (result == null || !java.util.Arrays.asList(result.getMethod().getGroups()).contains(KNOWN_BUG_GROUP)) {
            return "";
        }
        java.lang.reflect.Method method = result.getMethod().getConstructorOrMethod().getMethod();
        return method == null ? "" : java.util.Arrays.stream(method.getAnnotationsByType(io.qameta.allure.Issue.class))
                .map(io.qameta.allure.Issue::value).collect(java.util.stream.Collectors.joining(", "));
    }

    // Soft assertion: only collect the failure here, MethodListener marks the test as failed after it finishes.
    private void recordVerificationFailure(Throwable e) {
        log.warn("Verification failed: {}", e.getMessage());
        ITestResult result = Reporter.getCurrentTestResult();
        VerificationFailures.getFailures().addFailureForTest(result, e);
        int count = VerificationFailures.getFailures().getFailuresForTest(result).size();
        afterVerificationFailure(result, e, count);
    }
}
