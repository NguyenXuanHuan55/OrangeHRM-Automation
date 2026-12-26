package commons;

/**
 * Masks personal data before it is written to logs or reports.
 */
public final class DataMasker {

    private DataMasker() {
    }

    // someone@example.com -> so***@example.com ; values without '@' are fully masked
    public static String maskEmail(String email) {
        if (email == null || email.isBlank()) {
            return email;
        }
        String trimmed = email.trim();
        int at = trimmed.indexOf('@');
        if (at <= 0) {
            return "***";
        }
        String local = trimmed.substring(0, at);
        String visible = local.length() > 2 ? local.substring(0, 2) : local.substring(0, 1);
        return visible + "***" + trimmed.substring(at);
    }
}
