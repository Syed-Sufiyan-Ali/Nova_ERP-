package app.controllers;

import javafx.fxml.FXML;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

/**
 * MainWindowController
 *
 * Controller for the permanent NovaERP desktop shell (MainWindow.fxml).
 *
 * Responsibilities:
 *   - Register the content workspace with SceneManager so future module
 *     pages can be swapped in without touching the header/sidebar.
 *   - Wire up custom window chrome (drag-to-move via the header, edge
 *     resize on the shell root) since the primary stage runs undecorated.
 *   - Register the loading-overlay node with WindowManager.
 *
 * This controller is created once, when Route.MAIN_WINDOW is loaded at
 * startup, and lives for the lifetime of the application.
 */
public class MainWindowController extends BaseController {

    @FXML private StackPane rootStack;
    @FXML private BorderPane shellRoot;
    @FXML private StackPane contentWorkspace;
    @FXML private Pane loadingOverlay;

    // Injected via fx:include fx:id="header" -> root node "header" + controller "headerController"
    @FXML private Region header;
    @FXML private HeaderController headerController;

    @FXML private Region sidebar;
    @FXML private SidebarController sidebarController;

    @FXML private Region statusBar;
    @FXML private StatusBarController statusBarController;

    @FXML
    private void initialize() {
        // Register the content workspace so future module pages can load
        // into it via SceneManager.navigateToContent(Route) — the header
        // and sidebar (this controller, this FXML) are never reloaded.
        sceneManager().registerContentContainer(contentWorkspace);

        // Register the overlay so WindowManager can show/hide it globally.
        windowManager().registerLoadingOverlay(loadingOverlay);

        // Custom window chrome must be attached once this shell has a
        // Scene (it doesn't yet during initialize()).
        rootStack.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                windowManager().enableWindowDrag(header);
                windowManager().enableEdgeResize(rootStack);
            }
        });

        log.info("NovaERP shell initialized.");
    }
}
