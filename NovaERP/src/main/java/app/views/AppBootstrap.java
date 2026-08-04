package app.views;

import app.components.WindowManager;
import app.config.AppConfig;
import app.config.ConfigLoader;
import app.constants.AppConstants;
import app.database.DatabaseConfig;
import app.database.DatabaseHealthCheck;
import app.database.HibernateConfig;
import app.exceptions.GlobalExceptionHandler;
import app.navigation.SceneManager;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import app.navigation.NavigationService;

import java.util.Properties;

/**
 * AppBootstrap
 *
 * Orchestrates the application startup sequence in strict dependency order.
 * Every step either succeeds or throws — there is no partial initialization.
 *
 * Startup order:
 *   1. Global exception handler
 *   2. Configuration loading
 *   3. Database connection pool (HikariCP)
 *   4. Database health check
 *   5. Hibernate SessionFactory
 *   6. JavaFX window infrastructure (WindowManager, SceneManager)
 *   7. Initial scene
 *
 * Also registers a JVM shutdown hook to close resources cleanly
 * on normal exit, SIGTERM, or uncaught exception.
 */
public final class AppBootstrap {

    private static final Logger log = LoggerFactory.getLogger(AppBootstrap.class);

    private AppBootstrap() {}

    /**
     * Runs the full startup sequence.
     * Called from {@link NovaERP#start(Stage)}.
     *
     * @param primaryStage the JavaFX primary stage
     * @throws Exception if any critical step fails (application will not start)
     */
    public static void start(Stage primaryStage) throws Exception {
        log.info("═══════════════════════════════════════════════");
        log.info("  {} v{}  — Starting up", AppConstants.APP_NAME, AppConstants.APP_VERSION);
        log.info("═══════════════════════════════════════════════");

        // Step 1: Global exception handler
        GlobalExceptionHandler.getInstance().install();

        // Step 2: Configuration
        log.info("[1/6] Loading configuration...");
        Properties props = ConfigLoader.load();
        AppConfig.initialize(props);

        // Step 3: Connection pool
        log.info("[2/6] Initializing database connection pool...");
        DatabaseConfig.initialize();

        // Step 4: Health check
        log.info("[3/6] Running database health check...");
        DatabaseHealthCheck.checkOrThrow();

        // Step 5: Hibernate
        log.info("[4/6] Initializing Hibernate...");
        HibernateConfig.initialize();
         

        
            // Step 6: JavaFX window infrastructure
log.info("[5/6] Initializing window infrastructure...");
WindowManager.initialize(primaryStage);
SceneManager.initialize(primaryStage);

// Phase 1.3A
NavigationService.initialize();

        // Step 7: Register shutdown hook
        registerShutdownHook();

// Step 8: Load initial scene and show window
log.info("[6/6] Loading initial scene...");
NavigationService.getInstance().navigateTo(app.navigation.Route.MAIN_WINDOW);
WindowManager.getInstance().show();

        log.info("═══════════════════════════════════════════════");
        log.info("  {} started successfully.", AppConstants.APP_NAME);
        log.info("═══════════════════════════════════════════════");
    }

    // ── Shutdown ──────────────────────────────────────────────────────

    private static void registerShutdownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("Shutdown hook triggered — releasing resources...");
            shutdown();
        }, "NovaERP-ShutdownHook"));
        log.debug("JVM shutdown hook registered.");
    }

    /**
     * Tears down all resources in reverse startup order.
     * Safe to call multiple times (each component checks its own state).
     */
    public static void shutdown() {
        log.info(AppConstants.LOG_SHUTDOWN);

        try {
            HibernateConfig.shutdown();
        } catch (Exception e) {
            log.error("Error closing Hibernate SessionFactory: {}", e.getMessage(), e);
        }

        try {
            DatabaseConfig.shutdown();
        } catch (Exception e) {
            log.error("Error closing HikariCP pool: {}", e.getMessage(), e);
        }

        log.info("Shutdown complete.");
    }
}
