package app.database;

import app.config.AppConfig;
import app.constants.AppConstants;
import app.exceptions.DatabaseException;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;

/**
 * DatabaseConfig
 *
 * Builds and manages the HikariCP connection pool.
 * Exposes a {@link DataSource} consumed by {@link HibernateConfig}.
 *
 * Responsibility: connection pool configuration only.
 * No SQL, no Hibernate, no business logic.
 */
public final class DatabaseConfig {

    private static final Logger log = LoggerFactory.getLogger(DatabaseConfig.class);

    private static volatile HikariDataSource dataSource;

    private DatabaseConfig() {}

    /**
     * Initializes the HikariCP pool from current {@link AppConfig}.
     * Must be called once during AppBootstrap, before Hibernate init.
     *
     * @throws DatabaseException if the pool cannot be created
     */
    public static void initialize() {
        if (dataSource != null && !dataSource.isClosed()) {
            log.warn("DatabaseConfig already initialized — skipping.");
            return;
        }

        AppConfig cfg = AppConfig.getInstance();

        try {
            HikariConfig hikariConfig = new HikariConfig();

            hikariConfig.setJdbcUrl(cfg.buildJdbcUrl());
            hikariConfig.setUsername(cfg.getDbUsername());
            hikariConfig.setPassword(cfg.getDbPassword());
            hikariConfig.setDriverClassName("com.mysql.cj.jdbc.Driver");

            // Pool sizing
            hikariConfig.setMinimumIdle(cfg.getDbPoolMinIdle());
            hikariConfig.setMaximumPoolSize(cfg.getDbPoolMaxSize());

            // Timeouts
            hikariConfig.setConnectionTimeout(AppConstants.DB_CONNECTION_TIMEOUT_MS);
            hikariConfig.setIdleTimeout(AppConstants.DB_IDLE_TIMEOUT_MS);
            hikariConfig.setMaxLifetime(AppConstants.DB_MAX_LIFETIME_MS);

            // Pool identity (visible in DB process list)
            hikariConfig.setPoolName("NovaERP-HikariPool");

            // Validation
            hikariConfig.setConnectionTestQuery("SELECT 1");

            dataSource = new HikariDataSource(hikariConfig);

            log.info("HikariCP pool initialized. url={}, pool-size={}",
                    cfg.buildJdbcUrl(), cfg.getDbPoolMaxSize());

        } catch (Exception e) {
            throw new DatabaseException(
                    "Failed to initialize HikariCP connection pool: " + e.getMessage(), e);
        }
    }

    /**
     * Returns the active DataSource.
     *
     * @throws IllegalStateException if not yet initialized
     */
    public static DataSource getDataSource() {
        if (dataSource == null || dataSource.isClosed()) {
            throw new IllegalStateException(
                    "DatabaseConfig not initialized. Call DatabaseConfig.initialize() first.");
        }
        return dataSource;
    }

    /**
     * Closes the connection pool.
     * Called by the shutdown hook in AppBootstrap.
     */
    public static void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            log.info("HikariCP connection pool closed.");
        }
    }
}
