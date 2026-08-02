package app.navigation;

import app.constants.UIConstants;
import app.controllers.BaseController;
import app.utils.ResourceLoader;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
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
 *   - Apply CSS stylesheets to every scene (theme → base → layout → components)
 *   - Track navigation history via {@link NavigationHistory}
 *   - Notify controllers of lifecycle events (onLoad / onUnload)
 *
 * Singleton — one instance per application, bound to the primary Stage.
 */
public final class SceneManager {

    private static final Logger log = LoggerFactory.getLogger(SceneManager.class);
    private static SceneManager instance;

    private Stage primaryStage;
    private final NavigationHistory history = new NavigationHistory();

    private SceneManager() {}

    // ── Singleton ─────────────────────────────────────────────────────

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

    // ── Navigation ────────────────────────────────────────────────────

    public void navigateTo(Route route) {
        log.info("Navigating to route: {}", route);

        notifyUnload();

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

        primaryStage.setTitle(route.getTitle());
        primaryStage.setScene(scene);

        history.push(route);

        notifyLoad(loader);

        log.info("Scene set: {}", route.getTitle());
    }

    public void goBack() {
        history.back().ifPresentOrElse(
                this::navigateTo,
                () -> log.debug("Cannot go back — no history.")
        );
    }

    public void goForward() {
        history.forward().ifPresentOrElse(
                this::navigateTo,
                () -> log.debug("Cannot go forward — no forward history.")
        );
    }

    // ── Accessors ─────────────────────────────────────────────────────

    public Stage getPrimaryStage() { return primaryStage; }
    public Route getCurrentRoute() { return history.getCurrent(); }
    public boolean canGoBack()     { return history.canGoBack(); }
    public boolean canGoForward()  { return history.canGoForward(); }

    // ── Private helpers ───────────────────────────────────────────────

    private Scene buildScene(Parent root) {
        Scene scene = new Scene(root,
                primaryStage.getWidth()  > 0 ? primaryStage.getWidth()  : 1280,
                primaryStage.getHeight() > 0 ? primaryStage.getHeight() : 800);

        // Stylesheet load order: tokens → resets → layout → components
        applyStylesheet(scene, UIConstants.CSS_THEME);
        applyStylesheet(scene, UIConstants.CSS_BASE);
        applyStylesheet(scene, UIConstants.CSS_LAYOUT);
        applyStylesheet(scene, UIConstants.CSS_COMPONENTS);

        return scene;
    }

    private void applyStylesheet(Scene scene, String cssPath) {
        try {
            scene.getStylesheets().add(ResourceLoader.loadCss(cssPath));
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
