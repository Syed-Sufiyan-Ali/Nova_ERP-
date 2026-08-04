package app.controllers;

import app.components.WindowManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * WindowControlsController
 *
 * Handles the three custom window-control buttons: minimize, maximize/restore,
 * and close. Delegates all Stage interaction to {@link WindowManager}.
 *
 * <p>This controller has exactly one responsibility: translate button clicks
 * into {@link WindowManager} calls. It contains no navigation logic,
 * no business logic, and no state beyond the maximize-toggle flag.</p>
 *
 * <p>Loaded via {@code <fx:include source="components/WindowControls.fxml"/>}
 * inside {@code MainWindow.fxml}.</p>
 */
public class WindowControlsController {

    private static final Logger log = LoggerFactory.getLogger(WindowControlsController.class);

    @FXML private Button maximizeBtn;

    // ── FXML handlers ─────────────────────────────────────────────────

    /**
     * Minimizes (iconifies) the primary stage.
     */
    @FXML
    private void onMinimize() {
        WindowManager.getInstance().minimize();
    }

    /**
     * Toggles between maximized and restored window state.
     * Updates the maximize button glyph to reflect current state.
     */
    @FXML
    private void onMaximize() {
        WindowManager.getInstance().toggleMaximize();
        updateMaximizeGlyph();
    }

    /**
     * Requests a clean application exit via {@link WindowManager}.
     */
    @FXML
    private void onClose() {
        WindowManager.getInstance().exitApplication();
    }

    // ── Private helpers ───────────────────────────────────────────────

    /**
     * Switches the maximize button glyph between ❐ (restore) and □ (maximize)
     * to reflect the current stage state.
     */
    private void updateMaximizeGlyph() {
        if (maximizeBtn == null) return;
        Stage stage = WindowManager.getInstance().getPrimaryStage();
        maximizeBtn.setText(stage.isMaximized() ? "❐" : "□");
    }
}
