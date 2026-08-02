package app.exceptions;

/**
 * ConfigurationException
 *
 * Thrown when application configuration cannot be loaded,
 * is missing required keys, or contains invalid values.
 *
 * Responsibility: signal a fatal startup condition so
 * AppBootstrap can terminate cleanly with a clear error message
 * rather than a NullPointerException somewhere deep in the stack.
 */
public class ConfigurationException extends AppException {

    private final String missingKey;

    public ConfigurationException(String message) {
        super("CONFIG_ERROR", message);
        this.missingKey = null;
    }

    public ConfigurationException(String message, Throwable cause) {
        super("CONFIG_ERROR", message, cause);
        this.missingKey = null;
    }

    /**
     * Use this constructor when a specific required key is absent.
     */
    public ConfigurationException(String missingKey, String message, boolean isKeyMissing) {
        super("CONFIG_MISSING_KEY", message);
        this.missingKey = missingKey;
    }

    /**
     * Returns the missing configuration key, if applicable.
     */
    public String getMissingKey() {
        return missingKey;
    }
}
