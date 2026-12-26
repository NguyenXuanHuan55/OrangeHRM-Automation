package utils;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** The routes of OrangeHRM 5.8.1, read from its source code: src/test/resources/routes. */
public final class Routes {
    private static final Path FOLDER = Path.of("src", "test", "resources", "routes");

    private Routes() {
    }

    /** access: public, employee, own (an employee, for their own record) or admin. */
    public record ApiRoute(String module, String method, String path, boolean implemented, String access) {
        /** The path with the employee and any other id filled in. */
        public String filled(Object empNumber, Object id) {
            return path.replace("{empNumber}", String.valueOf(empNumber)).replace("{screen}", "personal")
                    .replaceAll("\\{\\w+}", String.valueOf(id));
        }

        @Override
        public String toString() {
            return method + " " + path;
        }
    }

    public static List<ApiRoute> api() {
        return lines("api.tsv").stream().map(line -> line.split("\t"))
                .map(cells -> new ApiRoute(cells[0], cells[1], cells[2], cells[3].equals("implemented"), cells[4])).toList();
    }

    /** kind: page, landing (sends on to a page), file or action (a form is sent to it). access as above; heading "-": none, or an id is needed. */
    public record Screen(String module, String path, String kind, String access, String heading) {
        public String filled(Object empNumber, Object id) {
            return path.replace("{empNumber}", String.valueOf(empNumber)).replaceAll("\\{\\w+}", String.valueOf(id));
        }

        @Override
        public String toString() {
            return path;
        }
    }

    public static List<Screen> screens() {
        return lines("screens.tsv").stream().map(line -> line.split("\t")).map(cells -> new Screen(cells[0], cells[1], cells[2], cells[3], cells[4]))
                .toList();
    }

    static List<String> lines(String file) {
        try {
            return Files.readAllLines(FOLDER.resolve(file)).stream().filter(line -> !line.isBlank() && !line.startsWith("#")).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
