package commons;

import io.github.cdimascio.dotenv.Dotenv;

public class GlobalConstants {
    private static final Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();

    // Lookup order: JVM property (-Dkey=value) > OS environment variable > .env file > default.
    public static String getEnv(String key, String defaultValue) {
        String value = System.getProperty(key);
        if (value != null && !value.trim().isEmpty()) {
            return value;
        }
        value = System.getenv(key);
        if (value != null && !value.trim().isEmpty()) {
            return value;
        }
        value = dotenv.get(key);
        if (value != null && !value.trim().isEmpty()) {
            return value;
        }
        return defaultValue;
    }

    public static final String PROJECT_PATH = System.getProperty("user.dir");
    public static final String OS_NAME = System.getProperty("os.name");
    public static final String JAVA_VERSION = System.getProperty("java.version");
    public static final String SEPARATOR = System.getProperty("file.separator");

    // App URLs per environment (staging/live have no default on purpose: they must be configured explicitly)
    public static final String DEV_APP_URL = getEnv("DEV_APP_URL", "http://127.0.0.1:8080/web/index.php/");
    public static final String TEST_APP_URL = getEnv("TEST_APP_URL", "http://127.0.0.1:9090/web/index.php/");
    public static final String STAGING_APP_URL = getEnv("STAGING_APP_URL", "");
    public static final String LIVE_APP_URL = getEnv("LIVE_APP_URL", "");

    // The administrator docker/install.yaml creates: a throwaway account of the local copy
    public static final String ADMIN_USERNAME = getEnv("ORANGEHRM_ADMIN_USERNAME", "Admin");
    public static final String ADMIN_PASSWORD = getEnv("ORANGEHRM_ADMIN_PASSWORD", "Admin@Test123");

    // Database of the local copy (docker-compose.yml)
    public static final String DB_URL = getEnv("ORANGEHRM_DB_URL",
            "jdbc:mysql://127.0.0.1:3307/orangehrm?useSSL=false&allowPublicKeyRetrieval=true");
    public static final String DB_USERNAME = getEnv("ORANGEHRM_DB_USERNAME", "orangehrm");
    public static final String DB_PASSWORD = getEnv("ORANGEHRM_DB_PASSWORD", "orangehrm-for-tests");

    // Services beside the app (docker-compose.yml): the mails it sends, an LDAP directory and an OpenID provider to log in with
    public static final String MAIL_API_URL = getEnv("ORANGEHRM_MAIL_API_URL", "http://127.0.0.1:8025/api/v1/");

    // Wait info (seconds)
    public static final long SHORT_TIMEOUT = 10;
    public static final long LONG_TIMEOUT = 30;

    // Upload / download
    public static final String UPLOAD_PATH = PROJECT_PATH + SEPARATOR + "uploadFiles" + SEPARATOR;
    public static final String DOWNLOAD_PATH = PROJECT_PATH + SEPARATOR + "downloadFiles" + SEPARATOR;

    // Test data
    public static final String DATA_TEST_PATH = PROJECT_PATH + SEPARATOR + "testData" + SEPARATOR + "jsonData" + SEPARATOR;
}
