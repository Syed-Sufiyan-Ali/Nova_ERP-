package app.controllers;

import app.components.WindowManager;
import app.navigation.SceneManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * BaseController
 *
 * Abstract base class for all JavaFX controllers in NovaERP.
 *
 * Provides:
 *   - Lifecycle hooks (onLoad / onUnload) called by SceneManager
 *   - Direct access to SceneManager and WindowManager
 *   - Shared logger
 *   - A standard error display helper
 *
 * Responsibility: eliminate boilerplate from every controller and
 * enforce a consistent controller lifecycle across the application.
 *
 * Subclasses override {@code onLoad()} to initialize their UI state
 * and optionally override {@code onUnload()} to clean up resources.
 *
 * FXML @FXML field injection still works — JavaFX calls initialize()
 * automatically after field injection. Controllers that need to run
 * post-injection logic should do so in {@code initialize()}, and use
 * {@code onLoad()} for logic that should run every time the scene is shown.
 */
public abstract class BaseController {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    // ── Lifecycle ─────────────────────────────────────────────────────

    /**
     * Called by {@link SceneManager} every time this controller's scene
     * is navigated to and set on the stage.
     *
     * Override to refresh data, reset form state, or update UI bindings.
     * Default implementation does nothing.
     */
    public void onLoad() {
        // Default: no-op. Override in subclasses.
    }

    /**
     * Called by {@link SceneManager} just before this controller's scene
     * is replaced by another.
     *
     * Override to cancel running tasks, save unsaved state, or release resources.
     * Default implementation does nothing.
     */
    public void onUnload() {
        // Default: no-op. Override in subclasses.
    }

    // ── Navigation helpers ────────────────────────────────────────────

    protected SceneManager sceneManager() {
        return SceneManager.getInstance();
    }

    protected WindowManager windowManager() {
        return WindowManager.getInstance();
    }

    // ── UI helpers ────────────────────────────────────────────────────

    /**
     * Displays a standardized error dialog.
     * Delegates to {@link WindowManager} so the dialog is always
     * owned by the primary stage.
     *
     * @param title   dialog title
     * @param message error description
     */
    protected void showError(String title, String message) {
        log.error("Controller error [{}]: {}", title, message);
        WindowManager.getInstance().showError(title, message);
    }

    /**
     * Displays a standardized informational dialog.
     */
    protected void showInfo(String title, String message) {
        WindowManager.getInstance().showInfo(title, message);
    }
}
