package app.exceptions;

import java.util.Collections;
import java.util.List;

/**
 * ValidationException
 *
 * Thrown when one or more validation rules fail.
 * Carries a list of human-readable error messages
 * so the UI layer can display them directly.
 *
 * Responsibility: bridge between the validation layer
 * and the presentation layer without coupling either to the other.
 */
public class ValidationException extends AppException {

    private final List<String> errors;

    public ValidationException(String message) {
        super("VALIDATION_ERROR", message);
        this.errors = List.of(message);
    }

    public ValidationException(List<String> errors) {
        super("VALIDATION_ERROR", String.join("; ", errors));
        this.errors = Collections.unmodifiableList(errors);
    }

    public ValidationException(String message, Throwable cause) {
        super("VALIDATION_ERROR", message, cause);
        this.errors = List.of(message);
    }

    /**
     * Returns all validation error messages.
     * Never null; may contain one or more entries.
     */
    public List<String> getErrors() {
        return errors;
    }

    public boolean hasMultipleErrors() {
        return errors.size() > 1;
    }
}
