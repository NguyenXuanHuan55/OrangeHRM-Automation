package utils;

import commons.BaseTest;
import commons.GlobalConstants;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.locks.LockSupport;
import java.util.stream.Stream;

/** The files the browser of this thread saves. */
public final class Downloads {
    private Downloads() {
    }

    /** Clicks, waits for a file whose name contains the part, and returns its text; the file is deleted. "" when none comes. */
    public static String textAfter(String namePart, Runnable click) {
        matching(namePart).forEach(Downloads::delete);
        click.run();
        long end = System.nanoTime() + Duration.ofSeconds(GlobalConstants.LONG_TIMEOUT).toNanos();
        while (System.nanoTime() < end) {
            List<Path> found = matching(namePart);
            if (!found.isEmpty()) {
                String text = read(found.get(0));
                delete(found.get(0));
                return text;
            }
            LockSupport.parkNanos(Duration.ofMillis(300).toNanos());
        }
        return "";
    }

    /** Finished files only: a browser writes to a name of its own until the download is complete. */
    private static List<Path> matching(String namePart) {
        try (Stream<Path> files = Files.list(Path.of(BaseTest.downloadPath()))) {
            return files.filter(file -> file.getFileName().toString().contains(namePart))
                    .filter(file -> !file.toString().endsWith(".crdownload") && !file.toString().endsWith(".part") && !file.toString().endsWith(".tmp"))
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String read(Path file) {
        try {
            return new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void delete(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
