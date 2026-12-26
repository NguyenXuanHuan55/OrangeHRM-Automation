package commons;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The services beside the app that some tests need (docker-compose.yml): the mail catcher, the LDAP directory, the OpenID provider.
 * A test names the one it needs with a TestNG group; when that service does not answer, MethodListener skips the test with the reason
 * instead of letting it fail one by one. "-Dpreflight.broken=MAIL,LDAP" marks services by hand.
 */
public final class Preflight {
    public static final String MAIL = "mail";
    public static final String LDAP = "ldap";
    public static final String OPENID = "openid";

    private static final Map<String, Integer> PORTS = Map.of(MAIL, 8025, LDAP, 3389, OPENID, 8090);
    private static final Map<String, Optional<String>> CHECKED = new ConcurrentHashMap<>();

    static {
        Arrays.stream(System.getProperty("preflight.broken", "").split(",")).map(String::trim).filter(s -> !s.isEmpty())
                .forEach(s -> CHECKED.put(s.toLowerCase(), Optional.of("marked by -Dpreflight.broken")));
    }

    private Preflight() {
    }

    // Why this test (its TestNG groups) is skipped, or null when it runs
    public static String skipReason(String[] groups) {
        for (String group : groups) {
            if (!PORTS.containsKey(group)) {
                continue;
            }
            Optional<String> broken = CHECKED.computeIfAbsent(group, Preflight::check);
            if (broken.isPresent()) {
                return "Skipped: the service '" + group + "' is not available (" + broken.get() + ")";
            }
        }
        return null;
    }

    private static Optional<String> check(String service) {
        int port = PORTS.get(service);
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress("127.0.0.1", port), 3000);
            return Optional.empty();
        } catch (IOException e) {
            return Optional.of("nothing answers on port " + port);
        }
    }
}
