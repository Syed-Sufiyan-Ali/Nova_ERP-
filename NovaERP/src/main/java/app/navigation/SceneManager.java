package app.navigation;

import app.constants.UIConstants;
import app.controllers.BaseController;
import app.utils.ResourceLoader;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * SceneManager
 *
 * Manages JavaFX scene loading and navigation.
 *
 * Responsibilities:
 *   - Load FXML via {@link ResourceLoader} (no direct getResource calls elsewhere)
 *   - Apply CSS stylesheets to every scene
 *   - Track navigation history via {@link NavigationHistory}
 *   - Notify controllers of lifecycle events (onLoad / onUnload)
 *
 * Phase 1.2 addition:
 *   - Supports navigation WITHIN the desktop shell's content workspace,
 *     via {@link #registerContentContainer(StackPane)} and
 *     {@link #navigateToContent(Route)}. This swaps only the workspace
 *     content — the shell's header and sidebar (built once, in
 *     MainWindow.fxml) are never reloaded or recreated. {@link #navigateTo(Route)}
 *     remains unchanged and is still used for full-scene/root navigation
 *     (e.g. loading the shell itself).
 *
 * Singleton — one instance per application, bound to the primary Stage.
 */
public final class SceneManager {

    private static final Logger log = LoggerFactory.getLogger(SceneManager.class);
    private static SceneManager instance;

    private Stage primaryStage;
    private final NavigationHistory history = new NavigationHistory();

    // Phase 1.2 — the shell's content workspace, registered by MainWindowController
    // once the shell has finished loading. Future module pages are loaded into
    // this container instead of replacing the whole Scene.
    private StackPane contentContainer;

    private SceneManager() {}

    // ── Singleton ─────────────────────────────────────────────────────

    /**
     * Initializes the singleton with the primary stage.
     * Must be called once from {@code NovaERP.start()}.
     */
    public static void initialize(Stage stage) {
        if (instance != null) {
            throw new IllegalStateException("SceneManager already initialized.");
        }
        instance = new SceneManager();
        instance.primaryStage = stage;
        log.info("SceneManager initialized.");
    }

    public static SceneManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException(
                    "SceneManager not initialized. Call SceneManager.initialize(stage) first.");
        }
        return instance;
    }

    // ── Full-scene navigation ────────────────────────────────────────

    /**
     * Navigates to a route by loading its FXML, applying stylesheets,
     * and setting it as the current scene on the primary stage.
     *
     * @param route the target route
     */
    public void navigateTo(Route route) {
        log.info("Navigating to route: {}", route);

        // Notify current controller it is being unloaded
        notifyUnload();

        // Load new scene
        FXMLLoader loader = ResourceLoader.createLoader(route.getFxmlPath());
        Parent root;
        try {
            root = loader.load();
        } catch (IOException e) {
            throw new app.exceptions.AppException(
                    "SCENE_LOAD_ERROR",
                    "Failed to load scene for route: " + route, e);
        }

        Scene scene = buildScene(root);

        // Update stage
        primaryStage.setTitle(route.getTitle());
        primaryStage.setScene(scene);

        // Record in history
        history.push(route);

        // Notify new controller it has been loaded
        notifyLoad(loader);

        log.info("Scene set: {}", route.getTitle());
    }

    /**
     * Navigates back to the previous route.
     * Does nothing if there is no history.
     */
    public void goBack() {
        history.back().ifPresentOrElse(
                this::navigateTo,
                () -> log.debug("Cannot go back — no history.")
        );
    }

    /**
     * Navigates forward (if back was previously called).
     */
    public void goForward() {
        history.forward().ifPresentOrElse(
                this::navigateTo,
                () -> log.debug("Cannot go forward — no forward history.")
        );
    }

    // ── Content-workspace navigation (Phase 1.2) ─────────────────────

    /**
     * Registers the shell's content workspace container.
     * Called once by {@code MainWindowController} after the shell (header,
     * sidebar, workspace, status bar) has finished loading.
     *
     * @param container the StackPane that future module pages load into
     */
    public void registerContentContainer(StackPane container) {
        this.contentContainer = container;
        log.debug("Content workspace container registered.");
    }

    /**
     * Loads a route's FXML into the shell's content workspace only.
     * The header and sidebar are left untouched — this is the mechanism
     * future modules (Dashboard, Inventory, Sales, ...) will use to
     * present themselves inside the permanent shell.
     *
     * Not yet wired to sidebar navigation in Phase 1.2 — this method
     * exists as ready-to-use infrastructure for the modules that follow.
     *
     * @param route the target route
     * @throws IllegalStateException if the content container has not been registered
     */
    public void navigateToContent(Route route) {
        if (contentContainer == null) {
            throw new IllegalStateException(
                    "Content container not registered. The shell must finish loading before " +
                    "navigateToContent() can be used.");
        }

        log.info("Navigating content workspace to route: {}", route);

        FXMLLoader loader = ResourceLoader.createLoader(route.getFxmlPath());
        Parent root;
        try {
            root = loader.load();
        } catch (IOException e) {
            throw new app.exceptions.AppException(
                    "SCENE_LOAD_ERROR",
                    "Failed to load content for route: " + route, e);
        }

        contentContainer.getChildren().setAll(root);
        history.push(route);
        notifyLoad(loader);

        log.info("Content workspace updated: {}", route.getTitle());
    }

    // ── Accessors ─────────────────────────────────────────────────────

    public Stage getPrimaryStage() { return primaryStage; }
    public Route getCurrentRoute() { return history.getCurrent(); }
    public boolean canGoBack()     { return history.canGoBack(); }
    public boolean canGoForward()  { return history.canGoForward(); }

    // ── Private helpers ───────────────────────────────────────────────

    private Scene buildScene(Parent root) {
        Scene scene = new Scene(root,
                primaryStage.getWidth() > 0 ? primaryStage.getWidth() : 1280,
                primaryStage.getHeight() > 0 ? primaryStage.getHeight() : 800);

        // Apply stylesheets in order:
        //   theme variables -> base resets -> structural layout -> component styling
        applyStylesheet(scene, UIConstants.CSS_THEME);
        applyStylesheet(scene, UIConstants.CSS_BASE);
        applyStylesheet(scene, UIConstants.CSS_LAYOUT);
        applyStylesheet(scene, UIConstants.CSS_COMPONENTS);

        return scene;
    }

    private void applyStylesheet(Scene scene, String cssPath) {
        try {
            String url = ResourceLoader.loadCss(cssPath);
            scene.getStylesheets().add(url);
        } catch (Exception e) {
            log.warn("Could not apply stylesheet '{}': {}", cssPath, e.getMessage());
        }
    }

    private void notifyUnload() {
        if (primaryStage != null && primaryStage.getScene() != null) {
            // Future: retrieve controller from scene userData and call onUnload()
        }
    }

    private void notifyLoad(FXMLLoader loader) {
        Object controller = loader.getController();
        if (controller instanceof BaseController bc) {
            bc.onLoad();
        }
    }
}
