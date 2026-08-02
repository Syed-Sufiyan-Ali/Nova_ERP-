package app.validation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ValidationResult
 *
 * Accumulates validation error messages from a single validation pass.
 * Returned by {@link Validator#validate(Object)}.
 *
 * Design: collect-all-errors approach — callers see every problem
 * in one pass rather than discovering errors one at a time.
 */
public final class ValidationResult {

    private final List<String> errors = new ArrayList<>();

    // ── Building the result ───────────────────────────────────────────

    /**
     * Adds an error message unconditionally.
     */
    public ValidationResult addError(String message) {
        errors.add(message);
        return this;
    }

    /**
     * Adds an error message only when the condition is true.
     *
     * @param condition if true, the error is recorded
     * @param message   the error message to add
     */
    public ValidationResult rejectIf(boolean condition, String message) {
        if (condition) {
            errors.add(message);
        }
        return this;
    }

    /**
     * Rejects if the string is null or blank.
     */
    public ValidationResult rejectIfBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            errors.add(fieldName + " is required and must not be blank.");
        }
        return this;
    }

    /**
     * Rejects if the value is null.
     */
    public ValidationResult rejectIfNull(Object value, String fieldName) {
        if (value == null) {
            errors.add(fieldName + " is required.");
        }
        return this;
    }

    /**
     * Rejects if the numeric value is not positive (> 0).
     */
    public ValidationResult rejectIfNotPositive(Number value, String fieldName) {
        if (value == null || value.doubleValue() <= 0) {
            errors.add(fieldName + " must be a positive number.");
        }
        return this;
    }

    // ── Reading the result ────────────────────────────────────────────

    public boolean isValid()    { return errors.isEmpty(); }
    public boolean hasErrors()  { return !errors.isEmpty(); }

    public List<String> getErrors() {
        return Collections.unmodifiableList(errors);
    }

    public String getFirstError() {
        return errors.isEmpty() ? null : errors.get(0);
    }

    public static ValidationResult valid() {
        return new ValidationResult();
    }

    @Override
    public String toString() {
        return isValid()
                ? "ValidationResult{valid}"
                : "ValidationResult{errors=" + errors + "}";
    }
}
