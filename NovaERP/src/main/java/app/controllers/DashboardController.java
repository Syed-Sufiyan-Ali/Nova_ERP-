package app.controllers;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import app.config.AppConfig;
import app.constants.AppConstants;

import app.config.AppConfig;
import app.constants.AppConstants;

/**
 * DashboardController — Phase 1.4
 *
 * Populates the dashboard with greeting, KPI values, recent activity, and
 * system status. All data is dummy/in-process — no database, no services.
 */
public class DashboardController extends BaseController {

    // ── Welcome header ─────────────────────────────────────────────────
    @FXML private Label welcomeGreeting;
    @FXML private Label welcomeSubtitle;
    @FXML private Label welcomeDate;
    // ── KPI cards ──────────────────────────────────────────────────────
    @FXML private Label kpiTotalProducts;
    @FXML private Label kpiTotalProductsTrend;
    @FXML private Label kpiLowStock;
    @FXML private Label kpiLowStockTrend;
    @FXML private Label kpiSalesToday;
    @FXML private Label kpiSalesTodayTrend;
    @FXML private Label kpiMonthlyRevenue;
    @FXML private Label kpiMonthlyRevenueTrend;
    @FXML private Label kpiEmployees;
    @FXML private Label kpiEmployeesTrend;
    @FXML private Label kpiPendingOrders;
    @FXML private Label kpiPendingOrdersTrend;

    // ── Panels ─────────────────────────────────────────────────────────
    @FXML private Label   activityBadge;
    @FXML private VBox    activityList;
    @FXML private VBox    systemStatusList;

    // ── Formatters ─────────────────────────────────────────────────────
    private static final DateTimeFormatter DATE_LONG =
            DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy");

    // ── Lifecycle ──────────────────────────────────────────────────────

    @FXML
    private void initialize() {
        initWelcomeHeader();
        initKpiCards();
        initActivityList();
        initSystemStatus();
    }

    @Override
    public void onLoad() {
        initWelcomeHeader();
    }

    // ── Welcome header ─────────────────────────────────────────────────

    private void initWelcomeHeader() {
        int hour = LocalDateTime.now().getHour();
        String greeting = hour < 12 ? "Good Morning" : hour < 17 ? "Good Afternoon" : "Good Evening";
       welcomeGreeting.setText(greeting + ", Administrator");
        welcomeDate.setText(LocalDate.now().format(DATE_LONG));
    }

    // ── KPI cards ──────────────────────────────────────────────────────

    private void initKpiCards() {
      kpiTotalProducts.setText("—");
kpiLowStock.setText("—");
kpiSalesToday.setText("—");
kpiMonthlyRevenue.setText("—");
kpiEmployees.setText("—");
kpiPendingOrders.setText("—");
kpiTotalProductsTrend.setText("Inventory module pending");
kpiLowStockTrend.setText("Inventory module pending");
kpiSalesTodayTrend.setText("Sales module pending");
kpiMonthlyRevenueTrend.setText("Finance module pending");
kpiEmployeesTrend.setText("HR module pending");
kpiPendingOrdersTrend.setText("Sales module pending");
    }

    // ── Recent activity ────────────────────────────────────────────────

    private record ActivityItem(String dotColor, String title, String module, String time) {}

   private static final List<ActivityItem> ACTIVITY_DATA = List.of(

new ActivityItem("green",
"NovaERP started successfully",
"System",
"Now"),

new ActivityItem("blue",
"Database connection established",
"Database",
"Now"),

new ActivityItem("green",
"Hibernate initialized",
"ORM",
"Now"),

new ActivityItem("orange",
"Dashboard loaded",
"UI",
"Now"),

new ActivityItem("gray",
"Waiting for business modules",
"Core",
"Now")

);

    private void initActivityList() {
        activityBadge.setText(String.valueOf(ACTIVITY_DATA.size()));
        activityList.getChildren().clear();

        for (ActivityItem item : ACTIVITY_DATA) {
            HBox row = new HBox(14);
            row.getStyleClass().add("activity-row");
            row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

            StackPane dot = new StackPane();
            dot.getStyleClass().addAll("activity-dot", "activity-dot--" + item.dotColor());

            VBox info = new VBox(2);
            HBox.setHgrow(info, javafx.scene.layout.Priority.ALWAYS);
            Label title = new Label(item.title());
            title.getStyleClass().add("activity-title");
            Label module = new Label(item.module());
            module.getStyleClass().add("activity-module");
            info.getChildren().addAll(title, module);

            Label time = new Label(item.time());
            time.getStyleClass().add("activity-time");

            row.getChildren().addAll(dot, info, time);
            activityList.getChildren().add(row);
        }
    }

    // ── System status ──────────────────────────────────────────────────

    private record StatusItem(String indicator, String label, String value) {}

    private List<StatusItem> buildStatusItems() {
        Runtime rt = Runtime.getRuntime();
        long usedMb = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
        long maxMb  = rt.maxMemory() / (1024 * 1024);

        return List.of(
            new StatusItem("ok",      "Database",    "Connected"),
            new StatusItem("ok",      "Hibernate",   "SessionFactory Active"),
            new StatusItem("ok",      "Application", "Running"),
            new StatusItem("ok",      "Memory",      usedMb + " MB / " + maxMb + " MB"),
            new StatusItem("ok",      "Java",        System.getProperty("java.version")),
            new StatusItem(
    "warning",
    "Environment",
    "Development"
)
        );
    }

    private void initSystemStatus() {
        systemStatusList.getChildren().clear();

        for (StatusItem item : buildStatusItems()) {
            HBox row = new HBox(12);
            row.getStyleClass().add("status-row");
            row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

            StackPane indicator = new StackPane();
            indicator.getStyleClass().addAll("status-indicator",
                    "status-indicator--" + item.indicator());

            Label labelNode = new Label(item.label());
            labelNode.getStyleClass().add("status-label");
            HBox.setHgrow(labelNode, javafx.scene.layout.Priority.ALWAYS);

            Label valueNode = new Label(item.value());
            valueNode.getStyleClass().add("status-value");

            row.getChildren().addAll(indicator, labelNode, valueNode);
            systemStatusList.getChildren().add(row);
        }
    }
}
