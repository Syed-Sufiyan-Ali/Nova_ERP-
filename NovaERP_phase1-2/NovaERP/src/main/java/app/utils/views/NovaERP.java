package app.views;

import app.components.WindowManager;
import javafx.application.Application;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * NovaERP
 *
 * JavaFX {@link Application} subclass.
 * Delegates all startup logic to {@link AppBootstrap}.
 *
 * This class is intentionally thin — it only bridges the JavaFX
 * lifecycle (start/stop) to our own bootstrap/shutdown sequence.
 * No initialization logic lives here.
 */
public class NovaERP extends Application {

    private static final Logger log = LoggerFactory.getLogger(NovaERP.class);

    @Override
    public void start(Stage primaryStage) {
        try {
            AppBootstrap.start(primaryStage);
        } catch (Exception e) {
            log.error("Fatal error during startup: {}", e.getMessage(), e);
            // Attempt to show error to user before exiting
            try {
                WindowManager.getInstance()
                        .showError("Startup Failed", e.getMessage());
            } catch (Exception ignored) {
                // WindowManager may not be initialized yet — just log
            }
            javafx.application.Platform.exit();
        }
    }

    @Override
    public void stop() {
        log.info("JavaFX Application.stop() called.");
        AppBootstrap.shutdown();
    }
}
