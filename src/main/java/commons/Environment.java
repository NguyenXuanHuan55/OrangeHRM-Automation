package commons;

import java.util.Locale;

/**
 * The environment of the run, the same for the UI tests and the API tests:
 * the -Dkey / KEY overrides of the suite's values, the app URL of the suite's "server" parameter and the guard of the live site.
 */
public final class Environment {
    private Environment() {
    }

    // -Dkey=value wins, then the KEY environment variable, then the value from the TestNG suite
    public static String runtimeOverride(String key, String suiteValue) {
        String value = System.getProperty(key);
        if (value == null || value.isBlank()) {
            value = System.getenv(key.toUpperCase(Locale.ROOT));
        }
        return value == null || value.isBlank() ? suiteValue : value.trim();
    }

    // Accepts the suite's "server" value; -Dserver / SERVER override it, so the tests' own URLs follow the same environment
    public static String appUrl(String suiteEnvironment) {
        String environment = runtimeOverride("server", suiteEnvironment);
        if (environment == null || environment.isBlank()) {
            throw new IllegalArgumentException("Parameter 'server' is required (dev | test | staging | live | full URL)");
        }
        String url;
        switch (environment.toLowerCase(Locale.ROOT)) {
            case "dev":
                url = GlobalConstants.DEV_APP_URL;
                break;
            case "test":
                url = GlobalConstants.TEST_APP_URL;
                break;
            case "staging":
                url = GlobalConstants.STAGING_APP_URL;
                break;
            case "live":
                url = GlobalConstants.LIVE_APP_URL;
                requireLiveAllowed();
                break;
            default:
                if (environment.startsWith("http")) {
                    String full = withTrailingSlash(environment);
                    if (isLiveUrl(full)) {
                        requireLiveAllowed();
                    }
                    return full;
                }
                throw new IllegalArgumentException("Unknown server: " + environment);
        }
        if (url.isBlank()) {
            throw new IllegalStateException("No URL configured for server '" + environment
                    + "'. Set " + environment.toUpperCase(Locale.ROOT) + "_APP_URL in .env or as an environment variable.");
        }
        return withTrailingSlash(url);
    }

    // True when the run goes to the live site: server=live, or the live URL itself
    public static boolean isLive(String suiteEnvironment) {
        String environment = runtimeOverride("server", suiteEnvironment);
        if (environment == null || environment.isBlank()) {
            return false;
        }
        return "live".equalsIgnoreCase(environment.trim()) || (environment.startsWith("http") && isLiveUrl(withTrailingSlash(environment)));
    }

    // True for the URL of the live site (LIVE_APP_URL), with or without the closing "/"
    public static boolean isLiveUrl(String url) {
        return url != null && !GlobalConstants.LIVE_APP_URL.isBlank()
                && withTrailingSlash(url.trim()).equalsIgnoreCase(withTrailingSlash(GlobalConstants.LIVE_APP_URL));
    }

    // The tests save and delete data (their AUTO-... rows): never on the live site by mistake. A run meant for it
    // says so with -DallowLive=true (or ALLOWLIVE=true)
    private static void requireLiveAllowed() {
        if (!Boolean.parseBoolean(runtimeOverride("allowLive", "false"))) {
            throw new IllegalStateException("server=live: the tests save and delete data. Add -DallowLive=true to run them on the live site"
                    + " on purpose");
        }
    }

    // Tests append paths like "pim/viewEmployeeList", so the base URL always ends with "/" whatever is written in .env
    private static String withTrailingSlash(String url) {
        return url.endsWith("/") ? url : url + "/";
    }
}
