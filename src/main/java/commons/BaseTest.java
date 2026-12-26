package commons;

import io.qameta.allure.Allure;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.SessionNotCreatedException;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chromium.ChromiumDriver;
import org.openqa.selenium.chromium.ChromiumOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.openqa.selenium.support.ui.WebDriverWait;
import pageObjects.PageGenerator;

import java.io.File;
import java.time.Duration;
import java.util.Locale;

// The browser side of the UI tests. The soft assertions, the test case links, the known-bug group and the limit messages are in
// TestCaseBase, which the API tests (orangehrm.api.ApiBaseTest) extend too.
public class BaseTest extends TestCaseBase {
    protected static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();

    // Selenium logs these through java.util.logging (not Log4j). The tests do not use DevTools, so the CDP version warning is noise.
    // Loggers are kept in static fields because java.util.logging only holds them weakly.
    private static final java.util.logging.Logger CDP_VERSION_FINDER_LOGGER = silence("org.openqa.selenium.devtools.CdpVersionFinder");
    private static final java.util.logging.Logger CHROMIUM_DRIVER_LOGGER = silence("org.openqa.selenium.chromium.ChromiumDriver");

    private static java.util.logging.Logger silence(String loggerName) {
        java.util.logging.Logger julLogger = java.util.logging.Logger.getLogger(loggerName);
        julLogger.setLevel(java.util.logging.Level.OFF);
        return julLogger;
    }

    public WebDriver getDriver() {
        return driver.get();
    }

    // Window size used in headless mode (maximize has no effect without a screen)
    private static final String HEADLESS_WINDOW_SIZE = "1920,1080";
    // Headless Chrome and Edge without the GPU: its process may crash at start on a machine without a screen (CI)
    private static final String[] HEADLESS_CHROMIUM_ARGS = {"--headless=new", "--window-size=" + HEADLESS_WINDOW_SIZE, "--disable-gpu"};

    /**
     * Opens the browser on the given environment. Values from the TestNG suite can be overridden at run time:
     * -Dbrowser=edge -Dserver=dev -Dheadless=true (or env variables BROWSER / SERVER / HEADLESS, e.g. on CI).
     * -DbrowserLanguage=vi opens Chrome in that language (number boxes and numbers on the page follow it); without it Chrome takes
     * the language of the machine.
     */
    protected WebDriver getBrowserDriver(String serverName, String browserName) {
        String browser = runtimeOverride("browser", browserName);
        boolean headless = Boolean.parseBoolean(runtimeOverride("headless", "false"));
        String url = getEnvironmentUrl(serverName);
        log.info("Open {} (headless={}) on {}", browser, headless, url);
        // Downloads of this thread follow the browser: each browser has its own download folder
        Accounts.useBrowser(browser);
        String browserLanguage = runtimeOverride("browserLanguage", "");
        if (!browserLanguage.isEmpty()) {
            log.info("{} in the language {}", browser, browserLanguage);
        }

        WebDriver tempDriver;
        try {
            tempDriver = startBrowser(browser, headless, browserLanguage);
        } catch (SessionNotCreatedException e) {
            // Several browsers started in the same second: one of them may close at once and open fine on the next try
            log.warn("{} did not start, trying once more: {}", browser, String.valueOf(e.getMessage()).strip().lines().findFirst().orElse(""));
            try {
                Thread.sleep(3000);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            }
            tempDriver = startBrowser(browser, headless, browserLanguage);
        }
        driver.set(tempDriver);
        if (!headless) {
            maximizeWindow();
        }
        getDriver().get(url);
        return getDriver();
    }

    /**
     * A second browser of the same kind and settings (headless, language) as the test's own, not logged in and not kept by the thread:
     * a visitor of the public pages (the vacancies of Recruitment) or a second person. The caller quits it.
     */
    protected WebDriver openVisitorBrowser(String browserName) {
        String browser = runtimeOverride("browser", browserName);
        boolean headless = Boolean.parseBoolean(runtimeOverride("headless", "false"));
        WebDriver visitor = startBrowser(browser, headless, runtimeOverride("browserLanguage", ""));
        if (!headless) {
            visitor.manage().window().maximize();
        }
        return visitor;
    }

    private static WebDriver startBrowser(String browser, boolean headless, String browserLanguage) {
        switch (BrowserList.valueOf(browser.toUpperCase(Locale.ROOT))) {
            case FIREFOX:
                return new FirefoxDriver(firefoxOptions(headless, browserLanguage));
            case CHROME:
                ChromeDriver chromeDriver = new ChromeDriver(chromiumOptions(new ChromeOptions(), headless, browserLanguage));
                allowDownloads(chromeDriver);
                return chromeDriver;
            case EDGE:
                EdgeDriver edgeDriver = new EdgeDriver(chromiumOptions(new EdgeOptions(), headless, browserLanguage));
                allowDownloads(edgeDriver);
                return edgeDriver;
            default:
                throw new IllegalArgumentException("Browser is not supported: " + browser);
        }
    }

    // Downloads of the browser this thread opened: downloadFiles/chrome/, downloadFiles/edge/, downloadFiles/firefox/, so browsers
    // running at the same time never read each other's files
    public static String downloadPath() {
        return GlobalConstants.DOWNLOAD_PATH + Accounts.browser() + GlobalConstants.SEPARATOR;
    }

    // Chrome and Edge alike
    private static <T extends ChromiumOptions<T>> T chromiumOptions(T options, boolean headless, String browserLanguage) {
        // Keep rendering when the window is covered by another app: otherwise animations (menus, dialogs)
        // freeze half-way and their elements stay "not visible" until the window is shown again
        options.addArguments("--disable-backgrounding-occluded-windows", "--disable-renderer-backgrounding",
                "--disable-background-timer-throttling");
        // Downloads (e.g. the CSV sample of the employee import) go to the browser's download folder without asking, PDFs included. The folder must exist
        // before the browser starts, or it cannot save there.
        new File(downloadPath()).mkdirs();
        java.util.Map<String, Object> prefs = new java.util.HashMap<>(java.util.Map.of(
                "download.default_directory", downloadPath(),
                "download.prompt_for_download", false,
                "plugins.always_open_pdf_externally", true,
                // Without these Chrome asks, in a window of its own that blocks the page, to save or change a password typed in a form
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false,
                "profile.password_manager_leak_detection", false));
        if (!browserLanguage.isEmpty()) {
            options.addArguments("--lang=" + browserLanguage);
            prefs.put("intl.accept_languages", browserLanguage);
        }
        options.setExperimentalOption("prefs", prefs);
        if (headless) {
            options.addArguments(HEADLESS_CHROMIUM_ARGS);
        }
        return options;
    }

    // Headless Chrome and Edge cancel downloads unless they are allowed through DevTools (the prefs are not enough)
    private static void allowDownloads(ChromiumDriver driver) {
        driver.executeCdpCommand("Browser.setDownloadBehavior", java.util.Map.of("behavior", "allow", "downloadPath", downloadPath()));
    }

    // Firefox has no DevTools commands: its preferences send downloads (PDF and Word included) to the download folder without asking
    private static FirefoxOptions firefoxOptions(boolean headless, String browserLanguage) {
        FirefoxOptions options = new FirefoxOptions();
        new File(downloadPath()).mkdirs();
        String folder = downloadPath().substring(0, downloadPath().length() - GlobalConstants.SEPARATOR.length());
        options.addPreference("browser.download.folderList", 2);
        options.addPreference("browser.download.dir", folder);
        options.addPreference("browser.download.useDownloadDir", true);
        options.addPreference("browser.download.manager.showWhenStarting", false);
        options.addPreference("browser.download.alwaysOpenPanel", false);
        options.addPreference("browser.helperApps.neverAsk.saveToDisk", "application/pdf,application/octet-stream,application/msword,"
                + "application/vnd.openxmlformats-officedocument.wordprocessingml.document,application/zip");
        options.addPreference("pdfjs.disabled", true);
        // Keep drawing a window covered by another app, as the Chrome flags above
        options.addPreference("widget.windows.window_occlusion_tracking.enabled", false);
        if (!browserLanguage.isEmpty()) {
            options.addPreference("intl.accept_languages", browserLanguage);
            options.addPreference("intl.locale.requested", browserLanguage);
        }
        if (headless) {
            options.addArguments("-headless", "--width=1920", "--height=1080");
        }
        return options;
    }

    // Right after Chrome starts, maximize may fail once and the whole class with it: try once more
    private void maximizeWindow() {
        try {
            getDriver().manage().window().maximize();
        } catch (WebDriverException e) {
            log.warn("Could not maximize the window, trying again: {}", e.getMessage().strip().lines().findFirst().orElse(""));
            getDriver().manage().window().maximize();
        }
    }

    // -Dkey=value wins, then the KEY environment variable, then the value from the TestNG suite (commons.Environment)
    private static String runtimeOverride(String key, String suiteValue) {
        return Environment.runtimeOverride(key, suiteValue);
    }

    // Accepts the suite's "server" value; -Dserver / SERVER override it, so the tests' own URLs follow the same environment; the live
    // site needs -DallowLive=true (commons.Environment, shared with the API tests)
    public String getEnvironmentUrl(String suiteEnvironment) {
        return Environment.appUrl(suiteEnvironment);
    }

    // Screenshot attached to the Allure report right now, e.g. while an error toast is on screen: the failure screenshot is
    // taken when the test ends, after the toast is gone. In a knownBug test it is named as the evidence of the test's bugs
    // ("Evidence BUG-008: ...", the ids of its @Issue) for the bug list: a test takes its own screenshots while the toast or the
    // message is shown, the screenshot of a failed check may come after
    protected void attachScreenshot(String name) {
        String bugs = name.startsWith(BUG_EVIDENCE_PREFIX) ? "" : knownBugsOfCurrentTest();
        String shown = bugs.isEmpty() ? name : BUG_EVIDENCE_PREFIX + bugs + ": " + name;
        if (Screenshots.attach(getDriver(), shown)) {
            log.info("Screenshot attached: {}", shown);
        }
    }

    // Screenshot of a bug at the moment it is on screen (bug = "BUG-008", what = what it shows). Bring the part that shows the bug
    // into view first: the screenshots taken when a check fails may show another part of the page (e.g. the save button)
    protected void attachBugEvidence(String bug, String what) {
        attachScreenshot(BUG_EVIDENCE_PREFIX + bug + ": " + what);
    }

    // A failed soft assertion (TestCaseBase collects it): the screenshot at the end of the test comes after the toast, the dialog or the
    // error line is gone, so take one now, for the first few failures of the test
    @Override
    protected void afterVerificationFailure(ITestResult result, Throwable failure, int count) {
        if (result != null && count <= MAX_FAILURE_SCREENSHOTS) {
            String message = String.valueOf(failure.getMessage()).replaceAll("\\s+", " ");
            Screenshots.attach(getDriver(), "Failed check " + count + ": " + (message.length() > 90 ? message.substring(0, 90) + "..." : message));
        }
    }

    private static final int MAX_FAILURE_SCREENSHOTS = 3;

    protected void closeBrowserDriver() {
        try {
            if (getDriver() != null) {
                getDriver().quit();
            }
        } catch (Exception e) {
            log.warn("Error when closing browser driver: {}", e.getMessage());
        } finally {
            driver.remove();
            SessionKeeper.browserClosed();
        }
    }

    // ==================== A LOST SESSION ====================

    // A session that ends (it times out, the server restarts) sends the page to /login, and every test left in the class would fail.
    // Before each test: the page on /login although the tests
    // did not log out -> log in again with the same account (at most SessionKeeper.MAX_LOGINS_AGAIN times a browser), then back to the
    // page it was on. Each one is written to the log (WARN, starts with "RELOGIN") and to the test's report (set-up attachment), so a
    // session the app itself ends stays visible
    @BeforeMethod(alwaysRun = true)
    public void logInAgainIfTheSessionWasLost(ITestResult result) {
        WebDriver browser = driver.get();
        if (browser == null || !logInAgainWhenTheSessionIsLost()) {
            return;
        }
        String url;
        try {
            url = browser.getCurrentUrl();
        } catch (WebDriverException e) {
            return;
        }
        if (!SessionKeeper.isLoginPage(url)) {
            SessionKeeper.sawPageInside(url);
            return;
        }
        SessionKeeper.Login login = SessionKeeper.confirmed();
        if (login == null) {
            return;
        }
        String test = result.getMethod().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName();
        String back = SessionKeeper.lastPageInside();
        if (!SessionKeeper.mayLogInAgain()) {
            String note = String.format("RELOGIN %s: the session of %s was lost again (page %s); no more logins again for this browser"
                    + " (%d done)", test, login.who(), url, SessionKeeper.MAX_LOGINS_AGAIN);
            log.warn(note);
            Allure.addAttachment("Session lost, not logging in again", "text/plain", note);
            return;
        }
        String note = String.format("RELOGIN %s: the session of %s was lost (page %s), logging in again (%d of at most %d for this browser),"
                + " then back to %s", test, login.who(), url, SessionKeeper.loginsAgain(), SessionKeeper.MAX_LOGINS_AGAIN, back);
        log.warn(note);
        Allure.addAttachment("Session lost, logging in again", "text/plain", note);
        try {
            new pageObjects.LoginPO(browser).logInAgain(login.email(), login.password(), login.who());
            new WebDriverWait(browser, Duration.ofSeconds(40)).until(d -> !SessionKeeper.isLoginPage(d.getCurrentUrl()));
            SessionKeeper.sawPageInside(browser.getCurrentUrl());
            if (back != null) {
                browser.get(back);
            }
            afterLoggingInAgain();
            log.warn("RELOGIN {}: logged in again as {}, on {}", test, login.who(), browser.getCurrentUrl());
        } catch (RuntimeException e) {
            log.error("RELOGIN {}: logging in again as {} failed: {}", test, login.who(), e.getMessage());
            Allure.addAttachment("Logging in again failed", "text/plain", test + ": " + e.getMessage());
        }
    }

    // The page the test ended on, when it is inside the app: where a login again goes back to
    @AfterMethod(alwaysRun = true)
    public void rememberThePageInside() {
        WebDriver browser = driver.get();
        if (browser == null || !logInAgainWhenTheSessionIsLost()) {
            return;
        }
        try {
            String url = browser.getCurrentUrl();
            if (!SessionKeeper.isLoginPage(url)) {
                SessionKeeper.sawPageInside(url);
            }
        } catch (WebDriverException e) {
            // the browser is gone: nothing to remember
        }
    }

    // A class whose tests are about the login page itself (they go there on purpose) says false
    protected boolean logInAgainWhenTheSessionIsLost() {
        return true;
    }

    // After a login again, back on the page the class was on: a class whose pages need more than the URL (a tab) does it here
    protected void afterLoggingInAgain() {
    }

    // ==================== ADMIN LOGIN ====================

    // The admin's login, waited until the app has left /login
    protected void logInAsAdmin() {
        PageGenerator.getLoginPage(getDriver()).logInAsAdmin();
        new WebDriverWait(getDriver(), Duration.ofSeconds(ADMIN_LOGIN_SECONDS)).until(d -> !SessionKeeper.isLoginPage(d.getCurrentUrl()));
    }

    private static final int ADMIN_LOGIN_SECONDS = 40;
}
