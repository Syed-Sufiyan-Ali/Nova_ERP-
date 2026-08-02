package app.components;

import app.constants.AppConstants;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * WindowManager
 *
 * Manages the primary stage lifecycle and provides
 * application-wide dialog utilities.
 *
 * Responsibilities:
 *   - Configure primary stage (title, size, min size, icons)
 *   - Show/hide the main window
 *   - Provide standardized alert/confirm dialogs
 *   - Handle application exit cleanly
 *
 * Singleton — bound to the primary stage during bootstrap.
 */
public final class WindowManager {

    private static final Logger log = LoggerFactory.getLogger(WindowManager.class);
    private static WindowManager instance;

    private Stage primaryStage;

    private WindowManager() {}

    // ── Singleton ─────────────────────────────────────────────────────

    public static void initialize(Stage stage) {
        if (instance != null) {
            throw new IllegalStateException("WindowManager already initialized.");
        }
        instance = new WindowManager();
        instance.primaryStage = stage;
        instance.configurePrimaryStage();
        log.info("WindowManager initialized.");
    }

    public static WindowManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException(
                    "WindowManager not initialized. Call WindowManager.initialize(stage) first.");
        }
        return instance;
    }

    // ── Stage configuration ───────────────────────────────────────────

    private void configurePrimaryStage() {
        primaryStage.setTitle(AppConstants.APP_NAME);
        primaryStage.setMinWidth(AppConstants.WINDOW_MIN_WIDTH);
        primaryStage.setMinHeight(AppConstants.WINDOW_MIN_HEIGHT);
        primaryStage.setWidth(AppConstants.WINDOW_DEFAULT_WIDTH);
        primaryStage.setHeight(AppConstants.WINDOW_DEFAULT_HEIGHT);
        primaryStage.centerOnScreen();

        // Future: primaryStage.getIcons().add(ResourceLoader.loadImage("/icons/logo.png"));
    }

    /**
     * Shows the primary window and brings it to the front.
     */
    public void show() {
        primaryStage.show();
        primaryStage.toFront();
        log.info("Primary window shown.");
    }

    /**
     * Requests a clean application exit.
     * Triggers the shutdown hook registered in AppBootstrap.
     */
    public void exitApplication() {
        log.info("Exit requested via WindowManager.");
        Platform.exit();
    }

    // ── Dialogs ───────────────────────────────────────────────────────

    /**
     * Shows an informational alert dialog.
     *
     * @param title   the dialog title
     * @param message the message to display
     */
    public void showInfo(String title, String message) {
        runOnFxThread(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.initOwner(primaryStage);
            alert.showAndWait();
        });
    }

    /**
     * Shows an error alert dialog.
     *
     * @param title   the dialog title
     * @param message the error message
     */
    public void showError(String title, String message) {
        runOnFxThread(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.initOwner(primaryStage);
            alert.showAndWait();
        });
    }

    /**
     * Shows a confirmation dialog and returns true if the user confirmed.
     *
     * @param title   the dialog title
     * @param message the confirmation question
     * @return true if OK was clicked; false otherwise
     */
    public boolean showConfirmation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.initOwner(primaryStage);

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    // ── Accessors ─────────────────────────────────────────────────────

    public Stage getPrimaryStage() { return primaryStage; }

    // ── Private helpers ───────────────────────────────────────────────

    private void runOnFxThread(Runnable action) {
        if (Platform.isFxApplicationThread()) {
            action.run();
        } else {
            Platform.runLater(action);
        }
    }
}
