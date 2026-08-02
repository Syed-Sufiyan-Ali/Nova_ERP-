package app.exceptions;

/**
 * DatabaseException
 *
 * Thrown when a database operation fails: connection loss,
 * query failure, transaction rollback, or Hibernate error.
 *
 * Responsibility: wrap low-level SQL/Hibernate exceptions
 * into a typed application exception that upper layers can handle
 * without coupling to persistence technology.
 */
public class DatabaseException extends AppException {

    public DatabaseException(String message) {
        super("DB_ERROR", message);
    }

    public DatabaseException(String message, Throwable cause) {
        super("DB_ERROR", message, cause);
    }

    public DatabaseException(String errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }
}
