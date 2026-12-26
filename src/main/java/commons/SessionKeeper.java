package commons;

/**
 * The login each test thread is in, for BaseTest.logInAgainIfTheSessionWasLost: a session that ends sends the page to /login. A login is "tried" when its button is clicked and "confirmed" once a page outside /login
 * shows after it, so a refused login (a wrong password) is never typed again. A logout of the tests forgets it.
 */
public final class SessionKeeper {
    // At most this many logins again for one browser, so a server that refuses every session does not make the run endless
    public static final int MAX_LOGINS_AGAIN = 2;

    public record Login(String email, String password, String who) {
    }

    private static final ThreadLocal<Login> TRIED = new ThreadLocal<>();
    private static final ThreadLocal<Login> CONFIRMED = new ThreadLocal<>();
    private static final ThreadLocal<String> LAST_PAGE_INSIDE = new ThreadLocal<>();
    private static final ThreadLocal<Integer> LOGINS_AGAIN = ThreadLocal.withInitial(() -> 0);

    private SessionKeeper() {
    }

    public static void tried(String email, String password) {
        TRIED.set(new Login(email, password, DataMasker.maskEmail(email)));
    }

    // A page outside /login: the login tried before it worked
    public static void sawPageInside(String url) {
        if (TRIED.get() != null) {
            CONFIRMED.set(TRIED.get());
            TRIED.remove();
        }
        LAST_PAGE_INSIDE.set(url);
    }

    public static Login confirmed() {
        return CONFIRMED.get();
    }

    public static String lastPageInside() {
        return LAST_PAGE_INSIDE.get();
    }

    public static boolean isLoginPage(String url) {
        return url != null && url.contains("/login");
    }

    // Counts a login again; false when the browser had its share already
    public static boolean mayLogInAgain() {
        int done = LOGINS_AGAIN.get();
        if (done >= MAX_LOGINS_AGAIN) {
            return false;
        }
        LOGINS_AGAIN.set(done + 1);
        return true;
    }

    public static int loginsAgain() {
        return LOGINS_AGAIN.get();
    }

    // A logout of the tests: the page on /login is wanted, nothing to log in again
    public static void loggedOut() {
        TRIED.remove();
        CONFIRMED.remove();
        LAST_PAGE_INSIDE.remove();
    }

    // The browser is closed: the next one starts from nothing
    public static void browserClosed() {
        loggedOut();
        LOGINS_AGAIN.remove();
    }
}
