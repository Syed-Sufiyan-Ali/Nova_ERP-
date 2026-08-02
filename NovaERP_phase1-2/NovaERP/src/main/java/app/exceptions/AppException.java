package app.exceptions;

/**
 * AppException
 *
 * Root of the NovaERP application exception hierarchy.
 * All application-specific exceptions extend this class.
 *
 * Responsibility: provide a common base type so callers can catch
 * all application errors with a single catch block when needed,
 * while still allowing specific handling via subclasses.
 */
public class AppException extends RuntimeException {

    private final String errorCode;

    public AppException(String message) {
        super(message);
        this.errorCode = "APP_ERROR";
    }

    public AppException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public AppException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "APP_ERROR";
    }

    public AppException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s", errorCode, getMessage());
    }
}
