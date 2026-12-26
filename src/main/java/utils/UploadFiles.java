package utils;

import commons.GlobalConstants;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** The files the tests upload. The small ones are in uploadFiles/; the ones made here are not in git. */
public final class UploadFiles {
    public static final String PICTURE = "picture.png";
    public static final String TEXT = "note.txt";
    public static final String PDF = "cv.pdf";
    public static final String PROGRAM = "program.exe";

    private UploadFiles() {
    }

    /** A file above what OrangeHRM takes: 1 MB, 2 MB for a photo of a post: "large.txt", "large.png". */
    public static synchronized String large(String extension) {
        String name = "large." + extension;
        Path file = Path.of(GlobalConstants.UPLOAD_PATH + name);
        if (!Files.exists(file)) {
            write(file, new byte[2 * 1024 * 1024 + 1]);
        }
        return name;
    }

    /** A file of one test, with a name of its own. */
    public static String withText(String name, String text) {
        write(Path.of(GlobalConstants.UPLOAD_PATH + "made-" + name), text.getBytes(StandardCharsets.UTF_8));
        return "made-" + name;
    }

    private static void write(Path file, byte[] content) {
        try {
            Files.write(file, content);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot write " + file, e);
        }
    }
}
