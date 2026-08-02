package app.utils;

/**
 * StringUtils
 *
 * Common string manipulation utilities.
 * Supplements java.lang.String with application-specific helpers.
 *
 * Responsibility: eliminate repeated null/blank checks and string
 * formatting logic scattered across the codebase.
 */
public final class StringUtils {

    private StringUtils() {
        throw new UnsupportedOperationException("Utility class — do not instantiate.");
    }

    // ── Null / Blank ──────────────────────────────────────────────────

    public static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    public static boolean isNotBlank(String s) {
        return s != null && !s.isBlank();
    }

    public static String requireNotBlank(String s, String fieldName) {
        if (isBlank(s)) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return s;
    }

    // ── Transformation ────────────────────────────────────────────────

    public static String capitalize(String s) {
        if (isBlank(s)) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1).toLowerCase();
    }

    public static String titleCase(String s) {
        if (isBlank(s)) return s;
        String[] words = s.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(capitalize(word));
        }
        return sb.toString();
    }

    public static String truncate(String s, int maxLength) {
        if (s == null) return null;
        return s.length() <= maxLength ? s : s.substring(0, maxLength - 1) + "…";
    }

    public static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    public static String emptyToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }

    // ── Masking (for logging sensitive data) ──────────────────────────

    /**
     * Masks all but the first and last character of a string.
     * Used for logging passwords, tokens, etc.
     */
    public static String mask(String s) {
        if (isBlank(s) || s.length() <= 2) return "***";
        return s.charAt(0) + "*".repeat(s.length() - 2) + s.charAt(s.length() - 1);
    }
}
