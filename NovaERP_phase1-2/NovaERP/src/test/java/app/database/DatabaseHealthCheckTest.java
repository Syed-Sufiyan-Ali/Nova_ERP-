package app.database;

import app.config.AppConfig;
import app.config.ConfigLoader;
import org.junit.jupiter.api.*;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DatabaseHealthCheckTest
 *
 * Verifies the database health check logic.
 *
 * NOTE: This is an integration test — it requires a running MySQL instance
 * configured in src/main/resources/config/app.properties.
 *
 * Run with:  mvn test
 * Skip with: mvn test -DskipTests
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DatabaseHealthCheckTest {

    @BeforeAll
    static void setUp() {
        // Reset singleton state between test runs
        AppConfig.reset();

        Properties props = ConfigLoader.load();
        AppConfig.initialize(props);
        DatabaseConfig.initialize();
    }

    @AfterAll
    static void tearDown() {
        DatabaseConfig.shutdown();
        AppConfig.reset();
    }

    @Test
    @Order(1)
    @DisplayName("Health check returns true when DB is reachable")
    void checkReturnsTrue_whenDatabaseIsReachable() {
        boolean result = DatabaseHealthCheck.check();
        assertTrue(result,
                "Expected health check to return true. " +
                "Ensure MySQL is running and app.properties is configured correctly.");
    }

    @Test
    @Order(2)
    @DisplayName("checkOrThrow does not throw when DB is reachable")
    void checkOrThrow_doesNotThrow_whenDatabaseIsReachable() {
        assertDoesNotThrow(DatabaseHealthCheck::checkOrThrow,
                "checkOrThrow should not throw when the database is reachable.");
    }
}
