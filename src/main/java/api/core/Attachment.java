package api.core;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

/** A file inside a JSON request, the way every module of OrangeHRM takes it. */
public final class Attachment {
    /** A picture of one pixel. */
    private static final String PNG = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==";

    private Attachment() {
    }

    public static Map<String, Object> of(String name, String type, byte[] content) {
        return JsonBody.of("name", name, "type", type, "size", content.length, "base64", Base64.getEncoder().encodeToString(content));
    }

    public static Map<String, Object> text(String name) {
        return of(name, "text/plain", ("Content of " + name).getBytes(StandardCharsets.UTF_8));
    }

    public static Map<String, Object> pdf(String name) {
        return of(name, "application/pdf", "%PDF-1.4 test".getBytes(StandardCharsets.UTF_8));
    }

    public static Map<String, Object> png(String name) {
        return of(name, "image/png", Base64.getDecoder().decode(PNG));
    }

    /** One byte more than the largest file OrangeHRM takes (1 MB). */
    public static Map<String, Object> tooLarge(String name) {
        return of(name, "text/plain", new byte[1024 * 1024 + 1]);
    }

    public static Map<String, Object> forbiddenType() {
        return of("script.exe", "application/x-msdownload", new byte[]{77, 90});
    }
}
