package app.constants;

/**
 * AppConstants
 *
 * Central registry of application-wide constants.
 * No magic strings or numbers anywhere else in the codebase.
 *
 * Responsibility: single source of truth for all fixed values.
 */
public final class AppConstants {

    // ── Application Identity ──────────────────────────────────────────
    public static final String APP_NAME            = "NovaERP";
    public static final String APP_VERSION         = "1.0.0-SNAPSHOT";
    public static final String APP_VENDOR          = "Nova Systems";
    public static final String APP_DESCRIPTION     = "Manufacturing ERP Desktop Application";

    // ── Window Defaults ───────────────────────────────────────────────
    public static final double WINDOW_MIN_WIDTH    = 1024.0;
    public static final double WINDOW_MIN_HEIGHT   = 680.0;
    public static final double WINDOW_DEFAULT_WIDTH  = 1280.0;
    public static final double WINDOW_DEFAULT_HEIGHT = 800.0;

    // ── Config Keys (must match app.properties) ───────────────────────
    public static final String CFG_DB_HOST         = "db.host";
    public static final String CFG_DB_PORT         = "db.port";
    public static final String CFG_DB_NAME         = "db.name";
    public static final String CFG_DB_USER         = "db.username";
    public static final String CFG_DB_PASSWORD     = "db.password";
    public static final String CFG_DB_POOL_MIN     = "db.pool.minimum-idle";
    public static final String CFG_DB_POOL_MAX     = "db.pool.maximum-pool-size";
    public static final String CFG_APP_ENV         = "app.environment";
    public static final String CFG_APP_LOCALE      = "app.locale";

    // ── Environment Values ────────────────────────────────────────────
    public static final String ENV_DEVELOPMENT     = "development";
    public static final String ENV_PRODUCTION      = "production";

    // ── Database Defaults ─────────────────────────────────────────────
    public static final String DB_DEFAULT_HOST     = "localhost";
    public static final int    DB_DEFAULT_PORT     = 3306;
    public static final int    DB_POOL_MIN_IDLE    = 2;
    public static final int    DB_POOL_MAX_SIZE    = 10;
    public static final long   DB_CONNECTION_TIMEOUT_MS = 30_000L;
    public static final long   DB_IDLE_TIMEOUT_MS       = 600_000L;
    public static final long   DB_MAX_LIFETIME_MS       = 1_800_000L;

    // ── Logging ───────────────────────────────────────────────────────
    public static final String LOG_STARTUP         = "NovaERP startup";
    public static final String LOG_SHUTDOWN        = "NovaERP shutdown";

    // Prevent instantiation
    private AppConstants() {
        throw new UnsupportedOperationException("Constants class — do not instantiate.");
    }
}
