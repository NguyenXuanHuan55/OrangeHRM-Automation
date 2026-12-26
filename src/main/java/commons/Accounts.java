package commons;

import java.util.Locale;

/**
 * The browser of the current thread (each browser has its own download folder) and the administrator's account. The other roles
 * (supervisor, employee) are created by the tests that need them (api.data.People), so tests in parallel never share one.
 */
public final class Accounts {
    private static final String CHROME = "chrome";
    private static final ThreadLocal<String> BROWSER = ThreadLocal.withInitial(() -> CHROME);

    private Accounts() {
    }

    public static void useBrowser(String browser) {
        BROWSER.set(browser.trim().toLowerCase(Locale.ROOT));
    }

    // chrome, edge or firefox: the browser of this thread
    public static String browser() {
        return BROWSER.get();
    }

    public static String adminUsername() {
        return GlobalConstants.ADMIN_USERNAME;
    }

    public static String adminPassword() {
        return GlobalConstants.ADMIN_PASSWORD;
    }
}
