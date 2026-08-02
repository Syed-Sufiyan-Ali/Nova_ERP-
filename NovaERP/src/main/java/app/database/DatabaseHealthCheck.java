package app.database;

import app.exceptions.DatabaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DatabaseHealthCheck
 *
 * Verifies that the database is reachable and the connection pool is healthy.
 * Used during AppBootstrap and can be called at any time for monitoring.
 *
 * Responsibility: connectivity validation only — no schema changes, no queries.
 */
public final class DatabaseHealthCheck {

    private static final Logger log = LoggerFactory.getLogger(DatabaseHealthCheck.class);
    private static final String HEALTH_QUERY = "SELECT 1";
    private static final int    TIMEOUT_SECONDS = 5;

    private DatabaseHealthCheck() {}

    /**
     * Performs the health check.
     *
     * @return {@code true} if the database is reachable; {@code false} otherwise
     */
    public static boolean check() {
        try {
            DataSource ds = DatabaseConfig.getDataSource();
            return executeHealthQuery(ds);
        } catch (Exception e) {
            log.error("Database health check failed: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * Performs the health check and throws if it fails.
     * Use during startup when a failed check is fatal.
     *
     * @throws DatabaseException if the database is not reachable
     */
    public static void checkOrThrow() {
        if (!check()) {
            throw new DatabaseException(
                    "Database health check failed. Verify MySQL is running and credentials are correct.");
        }
        log.info("Database health check passed.");
    }

    // ── Private helpers ───────────────────────────────────────────────

    private static boolean executeHealthQuery(DataSource ds) {
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(HEALTH_QUERY)) {

            ps.setQueryTimeout(TIMEOUT_SECONDS);

            try (ResultSet rs = ps.executeQuery()) {
                boolean alive = rs.next() && rs.getInt(1) == 1;
                if (alive) {
                    log.debug("Database health query '{}' returned OK.", HEALTH_QUERY);
                }
                return alive;
            }

        } catch (SQLException e) {
            log.error("Health check SQL error (state={}, code={}): {}",
                    e.getSQLState(), e.getErrorCode(), e.getMessage());
            return false;
        }
    }
}
