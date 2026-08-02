package app.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * DateUtils
 *
 * Shared date/time formatting and parsing utilities.
 * All formatters are pre-built and reused (DateTimeFormatter is thread-safe).
 *
 * Responsibility: eliminate repeated formatter construction across the codebase.
 */
public final class DateUtils {

    // ── Formatters ────────────────────────────────────────────────────
    public static final DateTimeFormatter DATE_DISPLAY      = DateTimeFormatter.ofPattern("MMM dd, yyyy");
    public static final DateTimeFormatter DATETIME_DISPLAY  = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");
    public static final DateTimeFormatter DATE_ISO          = DateTimeFormatter.ISO_LOCAL_DATE;
    public static final DateTimeFormatter DATETIME_ISO      = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    public static final DateTimeFormatter TIME_DISPLAY      = DateTimeFormatter.ofPattern("HH:mm");

    private DateUtils() {
        throw new UnsupportedOperationException("Utility class — do not instantiate.");
    }

    // ── Formatting ────────────────────────────────────────────────────

    public static String formatDate(LocalDate date) {
        return date != null ? date.format(DATE_DISPLAY) : "";
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(DATETIME_DISPLAY) : "";
    }

    public static String formatDateIso(LocalDate date) {
        return date != null ? date.format(DATE_ISO) : "";
    }

    // ── Parsing ───────────────────────────────────────────────────────

    public static LocalDate parseDate(String text) {
        if (text == null || text.isBlank()) return null;
        return LocalDate.parse(text.trim(), DATE_ISO);
    }

    // ── Helpers ───────────────────────────────────────────────────────

    public static LocalDate today() {
        return LocalDate.now();
    }

    public static LocalDateTime now() {
        return LocalDateTime.now();
    }

    public static boolean isToday(LocalDate date) {
        return date != null && date.isEqual(LocalDate.now());
    }
}
