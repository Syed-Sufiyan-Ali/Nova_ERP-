package app.navigation;

/**
 * Route
 *
 * Enumerates every navigable screen in NovaERP.
 *
 * Each constant carries four pieces of metadata:
 * <ul>
 *   <li>{@code fxmlPath}   — classpath location of the FXML file</li>
 *   <li>{@code title}      — window/breadcrumb title shown when active</li>
 *   <li>{@code icon}       — Unicode symbol used in the sidebar nav item</li>
 *   <li>{@code permission} — logical permission name for future auth checks</li>
 * </ul>
 *
 * <p>Adding a new screen requires only one new enum constant here.
 * No other navigation infrastructure needs to change.</p>
 *
 * <p>{@link #MAIN_WINDOW} is the top-level shell and is never pushed into
 * navigation history — it is loaded once at startup and never navigated
 * away from.</p>
 */
public enum Route {

    // ── Shell (never in navigation history) ──────────────────────────
    MAIN_WINDOW("/fxml/MainWindow.fxml",   "NovaERP",     "⬡", "shell"),

    // ── Primary navigation ────────────────────────────────────────────
    DASHBOARD(  "/fxml/Dashboard.fxml",    "Dashboard",   "⬡", "dashboard.view"),
    INVENTORY(  "/fxml/Inventory.fxml",    "Inventory",   "◫", "inventory.view"),
    SALES(      "/fxml/Sales.fxml",        "Sales",       "◈", "sales.view"),
    PURCHASES(  "/fxml/Purchases.fxml",    "Purchases",   "◉", "purchases.view"),
    PRODUCTION( "/fxml/Production.fxml",   "Production",  "◎", "production.view"),
    HR(         "/fxml/Hr.fxml",           "HR",          "◑", "hr.view"),
    FINANCE(    "/fxml/Finance.fxml",      "Finance",     "◐", "finance.view"),
    REPORTS(    "/fxml/Reports.fxml",      "Reports",     "◧", "reports.view"),
    SETTINGS(   "/fxml/Settings.fxml",     "Settings",    "◌", "settings.view");

    // ─────────────────────────────────────────────────────────────────

    private final String fxmlPath;
    private final String title;
    private final String icon;
    private final String permission;

    Route(String fxmlPath, String title, String icon, String permission) {
        this.fxmlPath   = fxmlPath;
        this.title      = title;
        this.icon       = icon;
        this.permission = permission;
    }

    /**
     * Returns the classpath-relative path to this route's FXML file.
     * Example: {@code "/fxml/Dashboard.fxml"}
     *
     * @return FXML path; never null
     */
    public String getFxmlPath() {
        return fxmlPath;
    }

    /**
     * Returns the human-readable title displayed in the window title bar
     * and breadcrumb when this route is active.
     *
     * @return screen title; never null
     */
    public String getTitle() {
        return title;
    }

    /**
     * Returns the Unicode icon character used in sidebar navigation items.
     *
     * @return single-character icon string; never null
     */
    public String getIcon() {
        return icon;
    }

    /**
     * Returns the logical permission name checked by the future auth system
     * before allowing navigation to this route.
     *
     * <p>Convention: {@code "module.action"}, e.g. {@code "inventory.view"}.
     * The value {@code "shell"} is reserved for internal routes that are
     * never gated by permissions.</p>
     *
     * @return permission name; never null
     */
    public String getPermission() {
        return permission;
    }

    /**
     * Returns {@code true} if this route represents the top-level application
     * shell that is loaded once at startup and never pushed into history.
     *
     * @return {@code true} for {@link #MAIN_WINDOW}; {@code false} for all others
     */
    public boolean isShell() {
        return this == MAIN_WINDOW;
    }
}
