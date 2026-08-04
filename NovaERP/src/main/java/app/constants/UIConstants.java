package app.constants;

/**
 * UIConstants
 *
 * All UI-layer constants: resource paths, CSS class names,
 * icon names, and layout measurements.
 *
 * Responsibility: prevent magic strings in FXML/CSS/controller code.
 */
public final class UIConstants {

    // ── FXML Paths (classpath-relative) ───────────────────────────────
    public static final String FXML_MAIN_WINDOW    = "/fxml/MainWindow.fxml";
    public static final String FXML_DASHBOARD      = "/fxml/Dashboard.fxml";

    // ── CSS Paths (classpath-relative) ────────────────────────────────
public static final String CSS_THEME           = "/css/theme.css";
public static final String CSS_BASE            = "/css/base.css";
public static final String CSS_LAYOUT          = "/css/layout.css";
public static final String CSS_COMPONENTS      = "/css/components.css";
public static final String CSS_DASHBOARD       = "/css/dashboard.css";
public static final String CSS_WINDOW_CONTROLS = "/css/window-controls.css";

    // ── CSS Style Classes ─────────────────────────────────────────────
    public static final String STYLE_CARD              = "card";
    public static final String STYLE_SIDEBAR           = "sidebar";
    public static final String STYLE_SIDEBAR_COLLAPSED = "sidebar--collapsed";
    public static final String STYLE_TOPBAR            = "topbar";
    public static final String STYLE_STATUSBAR         = "statusbar";
    public static final String STYLE_NAV_ITEM          = "nav-item";
    public static final String STYLE_NAV_ITEM_ACTIVE   = "nav-item--active";
    public static final String STYLE_BTN_PRIMARY       = "btn-primary";
    public static final String STYLE_BTN_SECONDARY     = "btn-secondary";
    public static final String STYLE_BTN_DANGER        = "btn-danger";
    public static final String STYLE_BTN_ICON          = "btn-icon";
    public static final String STYLE_BADGE             = "badge";
    public static final String STYLE_BADGE_SUCCESS     = "badge--success";
    public static final String STYLE_BADGE_WARNING     = "badge--warning";
    public static final String STYLE_BADGE_ERROR       = "badge--error";
    public static final String STYLE_TEXT_MUTED        = "text-muted";
    public static final String STYLE_TEXT_ACCENT       = "text-accent";

    // ── Window Titles ─────────────────────────────────────────────────
    public static final String TITLE_MAIN          = AppConstants.APP_NAME;
    public static final String TITLE_DASHBOARD     = "Dashboard";

    // ── Layout Measurements ───────────────────────────────────────────
    public static final double SIDEBAR_WIDTH           = 220.0;
    public static final double SIDEBAR_COLLAPSED_WIDTH = 56.0;
    public static final double HEADER_HEIGHT           = 52.0;
    public static final double STATUSBAR_HEIGHT        = 26.0;
    public static final double CARD_SPACING            = 16.0;
    public static final double CONTENT_PADDING         = 24.0;

    // ── Java Preferences keys ─────────────────────────────────────────
    public static final String PREF_WINDOW_WIDTH   = "window.width";
    public static final String PREF_WINDOW_HEIGHT  = "window.height";
    public static final String PREF_WINDOW_X       = "window.x";
    public static final String PREF_WINDOW_Y       = "window.y";
    public static final String PREF_SIDEBAR_COLLAPSED = "sidebar.collapsed";

    // Prevent instantiation
    private UIConstants() {
        throw new UnsupportedOperationException("Constants class — do not instantiate.");
    }
}
