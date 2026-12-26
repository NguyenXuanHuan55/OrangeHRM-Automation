package api.core;

import org.apache.logging.log4j.ThreadContext;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * What the tests really reached: one line per API call and per screen, with the test that made it. docs/generator/coverage.py compares
 * these lines with the routes of OrangeHRM, so the coverage is measured and not declared.
 */
public final class CallRecord {
    private static final Path FOLDER = Path.of("target", "coverage");

    private CallRecord() {
    }

    static void api(String method, String path, int status) {
        write("api.tsv", method + "\t" + path + "\t" + status);
    }

    public static void screen(String path) {
        write("screens.tsv", path);
    }

    private static synchronized void write(String file, String line) {
        String test = ThreadContext.get("testName");
        try {
            Files.createDirectories(FOLDER);
            Files.writeString(FOLDER.resolve(file), (test == null ? "" : test.replaceAll("\\[.*", "")) + "\t" + line + "\n",
                    StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
