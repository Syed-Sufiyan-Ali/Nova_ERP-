package app.controllers;

import app.config.AppConfig;
import app.constants.AppConstants;
import app.constants.UIConstants;
import app.navigation.Route;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.prefs.Preferences;

/**
 * MainWindowController
 *
 * Controls the application shell: header, sidebar, content area, status bar.
 *
 * Responsibilities:
 *   - Live clock and date in header
 *   - Sidebar expand/collapse with animation
 *   - Active nav item tracking
 *   - Memory usage display in status bar
 *   - Window size persistence via Java Preferences
 *   - Environment and DB status in status bar
 */
public class MainWindowController extends BaseController {

    // ── Header ────────────────────────────────────────────────────────
    @FXML private Label headerTimeLabel;
    @FXML private Label headerDateLabel;
    @FXML private Label headerUserLabel;
    @FXML private Label headerPageTitle;

    // ── Sidebar ───────────────────────────────────────────────────────
    @FXML private VBox  sidebar;
    @FXML private VBox  sidebarNavSection;
    @FXML private Label sidebarSectionLabel;

    // Nav buttons
    @FXML private Button navDashboard;
    @FXML private Button navInventory;
    @FXML private Button navSales;
    @FXML private Button navPurchases;
    @FXML private Button navProduction;
    @FXML private Button navHr;
    @FXML private Button navFinance;
    @FXML private Button navReports;
    @FXML private Button navSettings;

    // ── Content ───────────────────────────────────────────────────────
    @FXML private StackPane contentArea;

    // ── Status bar ────────────────────────────────────────────────────
    @FXML private Label statusDbLabel;
    @FXML private Label statusDbIndicator;
    @FXML private Label statusEnvLabel;
    @FXML private Label statusUserLabel;
    @FXML private Label statusJavaLabel;
    @FXML private Label statusMemoryLabel;
    @FXML private Label statusTimeLabel;

    // ── State ─────────────────────────────────────────────────────────
    private Timeline clockTimeline;
    private Timeline memoryTimeline;
    private boolean  sidebarCollapsed = false;
    private Button   activeNavButton  = null;

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("EEE, MMM dd yyyy");
    private static final DateTimeFormatter STATUS_TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final Preferences prefs =
            Preferences.userNodeForPackage(MainWindowController.class);

    // ── Initialization ────────────────────────────────────────────────

    @FXML
    public void initialize() {
        log.debug("MainWindow initialize()");
        setupStatusBar();
        startClocks();
        restoreWindowPrefs();
        setActiveNav(navDashboard);
    }

    @Override
    public void onLoad() {
        log.debug("MainWindow onLoad()");
        // Load Dashboard into content area on first load
        loadContentScreen(Route.DASHBOARD);
    }

    // ── Content loading ───────────────────────────────────────────────

    /**
     * Loads a screen's FXML into the contentArea StackPane
     * without replacing the entire scene (shell stays intact).
     */
    private void loadContentScreen(Route route) {
        try {
            javafx.fxml.FXMLLoader loader =
                    app.utils.ResourceLoader.createLoader(route.getFxmlPath());
            javafx.scene.Parent view = loader.load();

            // Apply page-specific CSS
            if (route == Route.DASHBOARD) {
                applyPageCss(view, UIConstants.CSS_DASHBOARD);
            }

            contentArea.getChildren().setAll(view);

            if (headerPageTitle != null) {
                headerPageTitle.setText(route.getTitle());
            }

            // Notify controller
            Object ctrl = loader.getController();
            if (ctrl instanceof BaseController bc) {
                bc.onLoad();
            }

            log.debug("Content screen loaded: {}", route);
        } catch (Exception e) {
    System.err.println("========== DASHBOARD LOAD ERROR ==========");
    e.printStackTrace();
    System.err.println("==========================================");
}
    }

    private void applyPageCss(javafx.scene.Parent node, String cssPath) {
        try {
            String url = app.utils.ResourceLoader.loadCss(cssPath);
            node.getStylesheets().add(url);
        } catch (Exception e) {
            log.warn("Could not apply page CSS '{}': {}", cssPath, e.getMessage());
        }
    }

    // ── Sidebar navigation handlers ───────────────────────────────────

    @FXML private void onDashboardClick() {
        setActiveNav(navDashboard);
        loadContentScreen(Route.DASHBOARD);
    }

    @FXML private void onInventoryClick()  { setActiveNav(navInventory); }
    @FXML private void onSalesClick()      { setActiveNav(navSales); }
    @FXML private void onPurchasesClick()  { setActiveNav(navPurchases); }
    @FXML private void onProductionClick() { setActiveNav(navProduction); }
    @FXML private void onHrClick()         { setActiveNav(navHr); }
    @FXML private void onFinanceClick()    { setActiveNav(navFinance); }
    @FXML private void onReportsClick()    { setActiveNav(navReports); }
    @FXML private void onSettingsClick()   { setActiveNav(navSettings); }

    /** Marks one nav button as active and clears the previous. */
    private void setActiveNav(Button btn) {
        if (activeNavButton != null) {
            activeNavButton.getStyleClass().remove(UIConstants.STYLE_NAV_ITEM_ACTIVE);
            activeNavButton.getStyleClass().add(UIConstants.STYLE_NAV_ITEM);
        }
        activeNavButton = btn;
        if (btn != null) {
            btn.getStyleClass().remove(UIConstants.STYLE_NAV_ITEM);
            if (!btn.getStyleClass().contains(UIConstants.STYLE_NAV_ITEM_ACTIVE)) {
                btn.getStyleClass().add(UIConstants.STYLE_NAV_ITEM_ACTIVE);
            }
        }
    }

    // ── Sidebar collapse ──────────────────────────────────────────────

    @FXML
    private void onToggleSidebar() {
        sidebarCollapsed = !sidebarCollapsed;

        if (sidebarCollapsed) {
            sidebar.getStyleClass().add(UIConstants.STYLE_SIDEBAR_COLLAPSED);
            sidebar.setPrefWidth(UIConstants.SIDEBAR_COLLAPSED_WIDTH);
            // Hide text labels; only icons remain visible
            sidebarSectionLabel.setVisible(false);
            sidebarSectionLabel.setManaged(false);
            hideNavLabels(true);
        } else {
            sidebar.getStyleClass().remove(UIConstants.STYLE_SIDEBAR_COLLAPSED);
            sidebar.setPrefWidth(UIConstants.SIDEBAR_WIDTH);
            sidebarSectionLabel.setVisible(true);
            sidebarSectionLabel.setManaged(true);
            hideNavLabels(false);
        }

        prefs.putBoolean(UIConstants.PREF_SIDEBAR_COLLAPSED, sidebarCollapsed);
    }

    private void hideNavLabels(boolean hide) {
        Button[] navButtons = {
            navDashboard, navInventory, navSales, navPurchases,
            navProduction, navHr, navFinance, navReports, navSettings
        };
        for (Button btn : navButtons) {
            if (btn == null) continue;
            if (hide) {
                // Keep only the icon character — truncate text after icon
                Object tag = btn.getUserData();
                if (tag == null) {
                    btn.setUserData(btn.getText());
                }
                String full = (String) btn.getUserData();
                // Icon is always the first character
                btn.setText(full.isEmpty() ? "" : String.valueOf(full.charAt(0)));
                btn.setStyle("-fx-padding: 0; -fx-alignment: center;");
            } else {
                Object tag = btn.getUserData();
                if (tag instanceof String original) {
                    btn.setText(original);
                }
                btn.setStyle("");
            }
        }
    }

    // ── Status bar setup ──────────────────────────────────────────────

    private void setupStatusBar() {
        // DB status
        setStatusDb(true);

        // Environment
        try {
            String env = AppConfig.getInstance().getEnvironment();
            if (statusEnvLabel != null) {
                statusEnvLabel.setText(env.toUpperCase());
                statusEnvLabel.getStyleClass().add(
                        "development".equalsIgnoreCase(env) ? "text-warning" : "text-success");
            }
        } catch (Exception e) {
            if (statusEnvLabel != null) statusEnvLabel.setText("UNKNOWN");
        }

        // User
        if (statusUserLabel != null) statusUserLabel.setText("Administrator");

        // Java version
        if (statusJavaLabel != null) {
            statusJavaLabel.setText("Java " + System.getProperty("java.version"));
        }
    }

    private void setStatusDb(boolean online) {
        if (statusDbIndicator != null) {
            statusDbIndicator.getStyleClass().removeAll(
                    "statusbar-indicator--online", "statusbar-indicator--offline");
            statusDbIndicator.getStyleClass().add(
                    online ? "statusbar-indicator--online" : "statusbar-indicator--offline");
            statusDbIndicator.setText("●");
        }
        if (statusDbLabel != null) {
            statusDbLabel.setText(online ? "Connected" : "Disconnected");
        }
    }

    // ── Clocks ────────────────────────────────────────────────────────

    private void startClocks() {
        // Live clock — updates every second
        clockTimeline = new Timeline(
                new KeyFrame(Duration.ZERO, e -> updateClock()),
                new KeyFrame(Duration.seconds(1))
        );
        clockTimeline.setCycleCount(Animation.INDEFINITE);
        clockTimeline.play();

        // Memory — updates every 5 seconds
        memoryTimeline = new Timeline(
                new KeyFrame(Duration.ZERO, e -> updateMemory()),
                new KeyFrame(Duration.seconds(5))
        );
        memoryTimeline.setCycleCount(Animation.INDEFINITE);
        memoryTimeline.play();
    }

    private void updateClock() {
        LocalTime now = LocalTime.now();
        if (headerTimeLabel != null) headerTimeLabel.setText(now.format(TIME_FMT));
        if (statusTimeLabel  != null) statusTimeLabel.setText(now.format(STATUS_TIME_FMT));
        if (headerDateLabel  != null) headerDateLabel.setText(LocalDate.now().format(DATE_FMT));
    }

    private void updateMemory() {
        Runtime rt = Runtime.getRuntime();
        long usedMb  = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
        long totalMb = rt.totalMemory() / (1024 * 1024);
        if (statusMemoryLabel != null) {
            statusMemoryLabel.setText(usedMb + " / " + totalMb + " MB");
        }
    }

    // ── Window preferences ────────────────────────────────────────────

    private void restoreWindowPrefs() {
        try {
            Stage stage = sceneManager().getPrimaryStage();
            if (stage == null) return;

            double w = prefs.getDouble(UIConstants.PREF_WINDOW_WIDTH,  AppConstants.WINDOW_DEFAULT_WIDTH);
            double h = prefs.getDouble(UIConstants.PREF_WINDOW_HEIGHT, AppConstants.WINDOW_DEFAULT_HEIGHT);
            double x = prefs.getDouble(UIConstants.PREF_WINDOW_X, -1);
            double y = prefs.getDouble(UIConstants.PREF_WINDOW_Y, -1);

            stage.setWidth(Math.max(w, AppConstants.WINDOW_MIN_WIDTH));
            stage.setHeight(Math.max(h, AppConstants.WINDOW_MIN_HEIGHT));

            if (x >= 0 && y >= 0) {
                stage.setX(x);
                stage.setY(y);
            }

            // Save on close
            stage.widthProperty().addListener((obs, o, n) ->
                    prefs.putDouble(UIConstants.PREF_WINDOW_WIDTH, n.doubleValue()));
            stage.heightProperty().addListener((obs, o, n) ->
                    prefs.putDouble(UIConstants.PREF_WINDOW_HEIGHT, n.doubleValue()));
            stage.xProperty().addListener((obs, o, n) ->
                    prefs.putDouble(UIConstants.PREF_WINDOW_X, n.doubleValue()));
            stage.yProperty().addListener((obs, o, n) ->
                    prefs.putDouble(UIConstants.PREF_WINDOW_Y, n.doubleValue()));

            // Restore sidebar state
            sidebarCollapsed = prefs.getBoolean(UIConstants.PREF_SIDEBAR_COLLAPSED, false);
            if (sidebarCollapsed && sidebar != null) {
                // Apply collapsed state without animation on startup
                sidebar.getStyleClass().add(UIConstants.STYLE_SIDEBAR_COLLAPSED);
                sidebar.setPrefWidth(UIConstants.SIDEBAR_COLLAPSED_WIDTH);
                if (sidebarSectionLabel != null) {
                    sidebarSectionLabel.setVisible(false);
                    sidebarSectionLabel.setManaged(false);
                }
                hideNavLabels(true);
            }

        } catch (Exception e) {
            log.warn("Could not restore window preferences: {}", e.getMessage());
        }
    }

    // ── Lifecycle cleanup ─────────────────────────────────────────────

    @Override
    public void onUnload() {
        if (clockTimeline  != null) clockTimeline.stop();
        if (memoryTimeline != null) memoryTimeline.stop();
    }
}
