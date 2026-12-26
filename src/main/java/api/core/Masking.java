package api.core;

import java.util.regex.Pattern;

/** Keeps secrets out of the log and of the report. */
final class Masking {
    private static final Pattern SECRET_FIELD = Pattern.compile(
            "(\"\\w*(?:password|secret|token)\\w*\"\\s*:\\s*)\"[^\"]*\"", Pattern.CASE_INSENSITIVE);
    private static final Pattern BASE64_FILE = Pattern.compile("(\"base64\"\\s*:\\s*\")[^\"]{60,}\"");

    private Masking() {
    }

    static String mask(String json) {
        return BASE64_FILE.matcher(SECRET_FIELD.matcher(json).replaceAll("$1\"****\"")).replaceAll("$1...\"");
    }
}
