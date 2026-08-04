package app.components;

import app.constants.AppConstants;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.Region;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.prefs.Preferences;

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
 * Phase 1.2 additions (the primary stage is now undecorated, since the
 * shell renders its own header with window controls):
 *   - Custom window chrome: drag-to-move, edge/corner resize, minimize,
 *     maximize/restore, close
 *   - Window size/position persistence across launches ("remember size",
 *     "remember position")
 *   - Loading overlay + busy cursor helpers
 *   - Warning dialog (Information/Confirmation/Error already existed)
 *
 * Singleton — bound to the primary stage during bootstrap.
 */
public final class WindowManager {

    private static final Logger log = LoggerFactory.getLogger(WindowManager.class);
    private static WindowManager instance;

    private static final double RESIZE_MARGIN = 6.0;

    private static final String PREF_WIDTH        = "window.width";
    private static final String PREF_HEIGHT       = "window.height";
    private static final String PREF_X            = "window.x";
    private static final String PREF_Y            = "window.y";
    private static final String PREF_HAS_POSITION = "window.hasPosition";

    private Stage primaryStage;
    private Node loadingOverlay;

    private boolean isMaximized = false;
    private final double[] restoreBounds = new double[4]; // x, y, width, height
    private final SimpleBooleanProperty maximizedProperty = new SimpleBooleanProperty(false);

    // Drag state
    private double dragAnchorX;
    private double dragAnchorY;

    // Resize state
    private boolean resizing = false;
    private String resizeDirection = "";
    private double resizeAnchorScreenX;
    private double resizeAnchorScreenY;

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
        // The shell (Header.fxml) renders its own title bar with minimize/
        // maximize/close controls, so the OS chrome is removed here.
        primaryStage.initStyle(StageStyle.UNDECORATED);

        primaryStage.setTitle(AppConstants.APP_NAME);
        primaryStage.setMinWidth(AppConstants.WINDOW_MIN_WIDTH);
        primaryStage.setMinHeight(AppConstants.WINDOW_MIN_HEIGHT);
        primaryStage.setResizable(true);

        restoreWindowState();

        // Best-effort: fires on OS-level close requests (e.g. Alt+F4 on some
        // window managers). Our own close button calls exitApplication()
        // directly, which also persists window state.
        primaryStage.setOnCloseRequest(e -> saveWindowState());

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
     * Persists window state, then triggers the shutdown hook registered
     * in AppBootstrap.
     */
    public void exitApplication() {
        log.info("Exit requested via WindowManager.");
        saveWindowState();
        Platform.exit();
    }

    // ── Custom window chrome (Phase 1.2) ─────────────────────────────

    /**
     * Makes the window draggable from the given node (typically the
     * header bar). Double-clicking the handle toggles maximize/restore,
     * matching standard desktop title-bar behavior.
     *
     * @param dragHandle the node that acts as the window's title bar
     */
    public void enableWindowDrag(Node dragHandle) {
        dragHandle.setOnMousePressed(e -> {
            dragAnchorX = e.getSceneX();
            dragAnchorY = e.getSceneY();
        });
        dragHandle.setOnMouseDragged(e -> {
            if (isMaximized) return;
            primaryStage.setX(e.getScreenX() - dragAnchorX);
            primaryStage.setY(e.getScreenY() - dragAnchorY);
        });
        dragHandle.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                toggleMaximizeWindow();
            }
        });
    }

    /**
     * Enables edge/corner resize by mouse drag on an undecorated stage.
     * Intended to be attached to the outermost root region of the shell.
     *
     * @param root the shell's outermost region
     */
    public void enableEdgeResize(Region root) {
        root.setOnMouseMoved(e -> {
            if (isMaximized) {
                root.setCursor(Cursor.DEFAULT);
                return;
            }
            root.setCursor(cursorFor(direction(root, e.getX(), e.getY())));
        });

        root.setOnMousePressed(e -> {
            resizeDirection = direction(root, e.getX(), e.getY());
            resizing = !isMaximized && !resizeDirection.isEmpty();
            resizeAnchorScreenX = e.getScreenX();
            resizeAnchorScreenY = e.getScreenY();
        });

        root.setOnMouseDragged(e -> {
            if (!resizing) return;
            double dx = e.getScreenX() - resizeAnchorScreenX;
            double dy = e.getScreenY() - resizeAnchorScreenY;
            applyResize(resizeDirection, dx, dy);
            resizeAnchorScreenX = e.getScreenX();
            resizeAnchorScreenY = e.getScreenY();
        });

        root.setOnMouseReleased(e -> {
            resizing = false;
            resizeDirection = "";
            root.setCursor(Cursor.DEFAULT);
        });
    }

    private String direction(Region root, double x, double y) {
        double w = root.getWidth();
        double h = root.getHeight();

        boolean west  = x < RESIZE_MARGIN;
        boolean east  = x > w - RESIZE_MARGIN;
        boolean north = y < RESIZE_MARGIN;
        boolean south = y > h - RESIZE_MARGIN;

        StringBuilder dir = new StringBuilder();
        if (north) dir.append("n");
        if (south) dir.append("s");
        if (west)  dir.append("w");
        if (east)  dir.append("e");
        return dir.toString();
    }

    private Cursor cursorFor(String dir) {
        return switch (dir) {
            case "n", "s" -> Cursor.V_RESIZE;
            case "e", "w" -> Cursor.H_RESIZE;
            case "ne", "sw" -> Cursor.SE_RESIZE; // diagonal cursors approximate NE/SW too
            case "nw", "se" -> Cursor.SE_RESIZE;
            default -> Cursor.DEFAULT;
        };
    }

    private void applyResize(String dir, double dx, double dy) {
        double minW = AppConstants.WINDOW_MIN_WIDTH;
        double minH = AppConstants.WINDOW_MIN_HEIGHT;

        if (dir.contains("e")) {
            double newWidth = Math.max(minW, primaryStage.getWidth() + dx);
            primaryStage.setWidth(newWidth);
        }
        if (dir.contains("s")) {
            double newHeight = Math.max(minH, primaryStage.getHeight() + dy);
            primaryStage.setHeight(newHeight);
        }
        if (dir.contains("w")) {
            double newWidth = Math.max(minW, primaryStage.getWidth() - dx);
            primaryStage.setX(primaryStage.getX() + (primaryStage.getWidth() - newWidth));
            primaryStage.setWidth(newWidth);
        }
        if (dir.contains("n")) {
            double newHeight = Math.max(minH, primaryStage.getHeight() - dy);
            primaryStage.setY(primaryStage.getY() + (primaryStage.getHeight() - newHeight));
            primaryStage.setHeight(newHeight);
        }
    }

    /**
     * Minimizes the window.
     */
    public void minimizeWindow() {
        primaryStage.setIconified(true);
    }

    /**
     * Toggles between maximized (fills the visual bounds of the primary
     * screen, respecting the OS taskbar/dock) and the previous restored
     * bounds.
     */
    public void toggleMaximizeWindow() {
        if (!isMaximized) {
            restoreBounds[0] = primaryStage.getX();
            restoreBounds[1] = primaryStage.getY();
            restoreBounds[2] = primaryStage.getWidth();
            restoreBounds[3] = primaryStage.getHeight();

            Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
            primaryStage.setX(bounds.getMinX());
            primaryStage.setY(bounds.getMinY());
            primaryStage.setWidth(bounds.getWidth());
            primaryStage.setHeight(bounds.getHeight());
            isMaximized = true;
        } else {
            primaryStage.setX(restoreBounds[0]);
            primaryStage.setY(restoreBounds[1]);
            primaryStage.setWidth(restoreBounds[2]);
            primaryStage.setHeight(restoreBounds[3]);
            isMaximized = false;
        }
        maximizedProperty.set(isMaximized);
        log.debug("Window maximized: {}", isMaximized);
    }

    /**
     * Closes the application. Equivalent to {@link #exitApplication()};
     * provided as a semantically-named alias for the header's close button.
     */
    public void closeWindow() {
        exitApplication();
    }

    /**
     * True while the window is in its maximized state.
     * The header binds its maximize/restore icon to this.
     */
    public ReadOnlyBooleanProperty maximizedProperty() {
        return maximizedProperty;
    }

    // ── Window state persistence ──────────────────────────────────────

    private void restoreWindowState() {
        Preferences prefs = Preferences.userNodeForPackage(WindowManager.class);

        double width  = prefs.getDouble(PREF_WIDTH, AppConstants.WINDOW_DEFAULT_WIDTH);
        double height = prefs.getDouble(PREF_HEIGHT, AppConstants.WINDOW_DEFAULT_HEIGHT);
        primaryStage.setWidth(Math.max(width, AppConstants.WINDOW_MIN_WIDTH));
        primaryStage.setHeight(Math.max(height, AppConstants.WINDOW_MIN_HEIGHT));

        boolean hasPosition = prefs.getBoolean(PREF_HAS_POSITION, false);
        if (hasPosition) {
            primaryStage.setX(prefs.getDouble(PREF_X, 0));
            primaryStage.setY(prefs.getDouble(PREF_Y, 0));
        } else {
            primaryStage.centerOnScreen();
        }
    }

    private void saveWindowState() {
        if (isMaximized) {
            // Persist the pre-maximize bounds, not the maximized ones,
            // so restoring later doesn't force a maximized window.
            Preferences prefs = Preferences.userNodeForPackage(WindowManager.class);
            prefs.putDouble(PREF_WIDTH, restoreBounds[2] > 0 ? restoreBounds[2] : AppConstants.WINDOW_DEFAULT_WIDTH);
            prefs.putDouble(PREF_HEIGHT, restoreBounds[3] > 0 ? restoreBounds[3] : AppConstants.WINDOW_DEFAULT_HEIGHT);
            prefs.putDouble(PREF_X, restoreBounds[0]);
            prefs.putDouble(PREF_Y, restoreBounds[1]);
            prefs.putBoolean(PREF_HAS_POSITION, true);
            return;
        }
        Preferences prefs = Preferences.userNodeForPackage(WindowManager.class);
        prefs.putDouble(PREF_WIDTH, primaryStage.getWidth());
        prefs.putDouble(PREF_HEIGHT, primaryStage.getHeight());
        prefs.putDouble(PREF_X, primaryStage.getX());
        prefs.putDouble(PREF_Y, primaryStage.getY());
        prefs.putBoolean(PREF_HAS_POSITION, true);
    }

    // ── Loading overlay / busy cursor (Phase 1.2) ─────────────────────

    /**
     * Registers the shell's loading-overlay node. Called once by
     * MainWindowController after the shell has loaded.
     */
    public void registerLoadingOverlay(Node overlay) {
        this.loadingOverlay = overlay;
    }

    public void showLoadingOverlay() {
        runOnFxThread(() -> {
            if (loadingOverlay != null) {
                loadingOverlay.setVisible(true);
                loadingOverlay.setManaged(true);
            }
        });
    }

    public void hideLoadingOverlay() {
        runOnFxThread(() -> {
            if (loadingOverlay != null) {
                loadingOverlay.setVisible(false);
                loadingOverlay.setManaged(false);
            }
        });
    }

    public void showBusyCursor() {
        runOnFxThread(() -> {
            if (primaryStage.getScene() != null) {
                primaryStage.getScene().setCursor(Cursor.WAIT);
            }
        });
    }

    public void showDefaultCursor() {
        runOnFxThread(() -> {
            if (primaryStage.getScene() != null) {
                primaryStage.getScene().setCursor(Cursor.DEFAULT);
            }
        });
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
     * Shows a warning alert dialog.
     *
     * @param title   the dialog title
     * @param message the warning message
     */
    public void showWarning(String title, String message) {
        runOnFxThread(() -> {
            Alert alert = new Alert(Alert.AlertType.WARNING);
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
    public void minimize() {
    minimizeWindow();
}

public void toggleMaximize() {
    toggleMaximizeWindow();
}
}
