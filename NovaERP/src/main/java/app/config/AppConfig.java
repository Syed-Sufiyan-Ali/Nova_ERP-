package app.config;

import app.constants.AppConstants;
import app.exceptions.ConfigurationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Properties;

/**
 * AppConfig
 *
 * Typed, immutable configuration object.
 * Loaded once during startup via {@link ConfigLoader},
 * then accessed as a singleton for the application lifetime.
 *
 * Responsibility: provide strongly-typed access to all configuration
 * values, with clear error messages when required keys are missing.
 */
public final class AppConfig {

    private static final Logger log = LoggerFactory.getLogger(AppConfig.class);

    private static volatile AppConfig instance;

    // ── Database ──────────────────────────────────────────────────────
    private final String dbHost;
    private final int    dbPort;
    private final String dbName;
    private final String dbUsername;
    private final String dbPassword;
    private final int    dbPoolMinIdle;
    private final int    dbPoolMaxSize;

    // ── Application ───────────────────────────────────────────────────
    private final String environment;
    private final String locale;

    // ── Constructor (private — use initialize()) ──────────────────────

    private AppConfig(Properties props) {
        this.dbHost        = require(props, AppConstants.CFG_DB_HOST);
        this.dbPort        = parseInt(props, AppConstants.CFG_DB_PORT, AppConstants.DB_DEFAULT_PORT);
        this.dbName        = require(props, AppConstants.CFG_DB_NAME);
        this.dbUsername    = require(props, AppConstants.CFG_DB_USER);
        this.dbPassword    = require(props, AppConstants.CFG_DB_PASSWORD);
        this.dbPoolMinIdle = parseInt(props, AppConstants.CFG_DB_POOL_MIN, AppConstants.DB_POOL_MIN_IDLE);
        this.dbPoolMaxSize = parseInt(props, AppConstants.CFG_DB_POOL_MAX, AppConstants.DB_POOL_MAX_SIZE);
        this.environment   = props.getProperty(AppConstants.CFG_APP_ENV, AppConstants.ENV_DEVELOPMENT);
        this.locale        = props.getProperty(AppConstants.CFG_APP_LOCALE, "en_US");
    }

    // ── Singleton lifecycle ───────────────────────────────────────────

    /**
     * Initializes the singleton from loaded properties.
     * Must be called exactly once during AppBootstrap.
     *
     * @throws IllegalStateException if called more than once
     */
    public static void initialize(Properties props) {
        if (instance != null) {
            throw new IllegalStateException("AppConfig has already been initialized.");
        }
        synchronized (AppConfig.class) {
            if (instance == null) {
                instance = new AppConfig(props);
                log.info("AppConfig initialized. env={}, db={}:{}/{}",
                        instance.environment, instance.dbHost, instance.dbPort, instance.dbName);
            }
        }
    }

    /**
     * Returns the singleton instance.
     *
     * @throws IllegalStateException if {@link #initialize(Properties)} has not been called
     */
    public static AppConfig getInstance() {
        if (instance == null) {
            throw new IllegalStateException(
                    "AppConfig not initialized. Call AppConfig.initialize() during bootstrap.");
        }
        return instance;
    }

    /** Resets the singleton — for testing only. */
    static void reset() {
        instance = null;
    }

    // ── Accessors ─────────────────────────────────────────────────────

    public String getDbHost()        { return dbHost; }
    public int    getDbPort()        { return dbPort; }
    public String getDbName()        { return dbName; }
    public String getDbUsername()    { return dbUsername; }
    public String getDbPassword()    { return dbPassword; }
    public int    getDbPoolMinIdle() { return dbPoolMinIdle; }
    public int    getDbPoolMaxSize() { return dbPoolMaxSize; }
    public String getEnvironment()   { return environment; }
    public String getLocale()        { return locale; }

    public boolean isDevelopment() {
        return AppConstants.ENV_DEVELOPMENT.equalsIgnoreCase(environment);
    }

    public boolean isProduction() {
        return AppConstants.ENV_PRODUCTION.equalsIgnoreCase(environment);
    }

    /**
     * Constructs the JDBC URL from individual components.
     * Keeps the URL out of app.properties so host/port/name
     * can be overridden independently per environment.
     */
    public String buildJdbcUrl() {
        return String.format(
                "jdbc:mysql://%s:%d/%s?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true",
                dbHost, dbPort, dbName);
    }

    // ── Private helpers ───────────────────────────────────────────────

    private static String require(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new ConfigurationException(key,
                    "Required configuration key is missing or blank: " + key, true);
        }
        return value.trim();
    }

    private static int parseInt(Properties props, String key, int defaultValue) {
        String value = props.getProperty(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            log.warn("Config key '{}' has non-integer value '{}'. Using default: {}",
                    key, value, defaultValue);
            return defaultValue;
        }
    }
}
