package api.core;

import commons.Accounts;
import commons.Environment;
import io.restassured.http.Cookies;
import io.restassured.response.Response;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A login of one user, or a visitor without one. OrangeHRM has no token: the login page gives a CSRF token and a session cookie, and
 * the answer of the login form brings the cookie of the logged-in session. Each thread logs in once as the administrator, because
 * PHP answers the requests of one session one after the other.
 */
public final class ApiSession {
    private static final Pattern CSRF_TOKEN = Pattern.compile(":token=\"&quot;([^&]+)&quot;\"");
    private static final ThreadLocal<ApiSession> ADMIN = new ThreadLocal<>();

    private final String who;
    private Cookies cookies;

    private ApiSession(String who, Cookies cookies) {
        this.who = who;
        this.cookies = cookies;
    }

    /** The administrator, logged in once per thread. */
    public static ApiSession admin() {
        if (ADMIN.get() == null) {
            ADMIN.set(logIn(Accounts.adminUsername(), Accounts.adminPassword()));
        }
        return ADMIN.get();
    }

    /** A visitor: no login, no cookie. */
    public static ApiSession visitor() {
        return new ApiSession("visitor", new Cookies());
    }

    public static ApiSession logIn(String username, String password) {
        Response answer = tryLogIn(username, password);
        String target = String.valueOf(answer.getHeader("Location"));
        if (answer.statusCode() != 302 || target.contains("/auth/")) {
            throw new IllegalStateException("The login of " + username + " was refused: " + answer.statusCode() + " to " + target);
        }
        return new ApiSession(username, answer.getDetailedCookies());
    }

    /** True when the server takes this username and password; the session is not kept. */
    public static boolean canLogIn(String username, String password) {
        return !String.valueOf(tryLogIn(username, password).getHeader("Location")).contains("/auth/");
    }

    private static Response tryLogIn(String username, String password) {
        Response page = HttpCalls.request(new Cookies()).get(baseUrl() + "auth/login");
        Matcher token = CSRF_TOKEN.matcher(page.asString());
        if (!token.find()) {
            throw new IllegalStateException("No CSRF token on the login page (" + page.statusCode() + ")");
        }
        return HttpCalls.request(page.getDetailedCookies())
                .formParam("_token", token.group(1)).formParam("username", username).formParam("password", password)
                .post(baseUrl() + "auth/validate");
    }

    public static String baseUrl() {
        return Environment.appUrl("test");
    }

    public String who() {
        return who;
    }

    Cookies cookies() {
        return cookies;
    }

    // A page may renew the cookie of the session
    void keep(Cookies renewed) {
        if (renewed.exist()) {
            cookies = renewed;
        }
    }
}
