package app.controllers;

import app.constants.AppConstants;
import app.config.AppConfig;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * DashboardController
 *
 * Controls the main dashboard screen.
 *
 * Phase 1.2.5: populates KPI cards with dummy values.
 * No database reads — data is hardcoded for visual verification only.
 * Future milestones wire real service calls here.
 */
public class DashboardController extends BaseController {

    // ── KPI value labels ──────────────────────────────────────────────
    @FXML private Label kpiSalesValue;
    @FXML private Label kpiSalesDelta;
    @FXML private Label kpiRevenueValue;
    @FXML private Label kpiRevenueDelta;
    @FXML private Label kpiInventoryValue;
    @FXML private Label kpiInventoryDelta;
    @FXML private Label kpiLowStockValue;
    @FXML private Label kpiOrdersValue;
    @FXML private Label kpiOrdersDelta;
    @FXML private Label kpiProductionValue;
    @FXML private Label kpiEmployeesValue;

    // ── System status labels ──────────────────────────────────────────
    @FXML private Label statusDbValue;
    @FXML private Label statusEnvValue;
    @FXML private Label statusJavaValue;
    @FXML private Label statusMemValue;
    @FXML private Label statusAppVersion;

    // ── Version footer ────────────────────────────────────────────────
    @FXML private Label appVersionLabel;

    @FXML
    public void initialize() {
        populateKpiCards();
        populateSystemStatus();

        if (appVersionLabel != null) {
            appVersionLabel.setText("v" + AppConstants.APP_VERSION);
        }
    }

    @Override
    public void onLoad() {
        log.debug("Dashboard loaded.");
        // Future: refresh KPI data from services here
    }

    // ── Private helpers ───────────────────────────────────────────────

    /** Populates KPI cards with dummy data. Replace with service calls in future milestones. */
    private void populateKpiCards() {
        set(kpiSalesValue,      "143");
        set(kpiSalesDelta,      "▲ 12% vs yesterday");
        setClass(kpiSalesDelta, "kpi-delta--up");

        set(kpiRevenueValue,    "₨ 2.4M");
        set(kpiRevenueDelta,    "▲ 8.3% this month");
        setClass(kpiRevenueDelta, "kpi-delta--up");

        set(kpiInventoryValue,  "₨ 8.1M");
        set(kpiInventoryDelta,  "▼ 2.1% vs last week");
        setClass(kpiInventoryDelta, "kpi-delta--down");

        set(kpiLowStockValue,   "7");
        set(kpiOrdersValue,     "38");
        set(kpiOrdersDelta,     "▲ 5 new today");
        setClass(kpiOrdersDelta, "kpi-delta--up");

        set(kpiProductionValue, "12");
        set(kpiEmployeesValue,  "64");
    }

    /** Populates system status section with live JVM and config values. */
    private void populateSystemStatus() {
        set(statusDbValue,   "Connected  ●");
        set(statusJavaValue, "Java " + System.getProperty("java.version"));

        try {
            set(statusEnvValue, AppConfig.getInstance().getEnvironment().toUpperCase());
        } catch (Exception e) {
            set(statusEnvValue, "UNKNOWN");
        }

        Runtime rt = Runtime.getRuntime();
        long usedMb  = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
        long totalMb = rt.totalMemory() / (1024 * 1024);
        set(statusMemValue, usedMb + " / " + totalMb + " MB");

        set(statusAppVersion, AppConstants.APP_NAME + " v" + AppConstants.APP_VERSION);
    }

    private void set(Label label, String text) {
        if (label != null) label.setText(text);
    }

    private void setClass(Label label, String styleClass) {
        if (label == null) return;
        label.getStyleClass().removeIf(c -> c.startsWith("kpi-delta--"));
        label.getStyleClass().add(styleClass);
    }
}
