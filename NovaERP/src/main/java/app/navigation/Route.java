package app.navigation;

import app.constants.UIConstants;

/**
 * Route
 *
 * Enumerates every navigable screen in NovaERP.
 * Each route carries its FXML path and display title so
 * SceneManager never needs a switch statement or a path map.
 *
 * Adding a new screen = adding one enum constant here.
 * Nothing else needs to change in the navigation infrastructure.
 */
public enum Route {

    // ── Foundation Screens ────────────────────────────────────────────
    MAIN_WINDOW(UIConstants.FXML_MAIN_WINDOW, UIConstants.TITLE_MAIN),
    DASHBOARD(UIConstants.FXML_DASHBOARD, UIConstants.TITLE_DASHBOARD);

    // ── Future screens registered here as modules are built ───────────
    // INVENTORY_LIST("/fxml/inventory/InventoryList.fxml", "Inventory"),
    // PRODUCT_FORM ("/fxml/products/ProductForm.fxml",    "Product"),

    // ──────────────────────────────────────────────────────────────────

    private final String fxmlPath;
    private final String title;

    Route(String fxmlPath, String title) {
        this.fxmlPath = fxmlPath;
        this.title    = title;
    }

    /**
     * Classpath path to the FXML file for this route.
     * Used by {@link SceneManager} to load the scene.
     */
    public String getFxmlPath() {
        return fxmlPath;
    }

    /**
     * Display title for the window/tab when this route is active.
     */
    public String getTitle() {
        return title;
    }
}
