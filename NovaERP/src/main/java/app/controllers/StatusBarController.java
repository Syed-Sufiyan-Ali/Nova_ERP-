package app.controllers;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.util.Duration;

/**
 * StatusBarController
 *
 * Bottom status bar. Database/environment/user values are placeholders
 * in Phase 1.2 (no live session or connection-pool wiring yet); memory
 * usage is genuinely live since it costs nothing to compute.
 */
public class StatusBarController extends BaseController {

    @FXML private Label dbStatusLabel;
    @FXML private Label envStatusLabel;
    @FXML private Label userStatusLabel;
    @FXML private Label memoryStatusLabel;
    @FXML private Label appStatusLabel;

    private Timeline memoryTimeline;

    @FXML
    private void initialize() {
        dbStatusLabel.setText("Database: Connected");
        envStatusLabel.setText("Environment: Development");
        userStatusLabel.setText("User: Guest");
        appStatusLabel.setText("Ready");

        updateMemoryUsage();
        memoryTimeline = new Timeline(new KeyFrame(Duration.seconds(2), e -> updateMemoryUsage()));
        memoryTimeline.setCycleCount(Timeline.INDEFINITE);
        memoryTimeline.play();
    }

    private void updateMemoryUsage() {
        Runtime runtime = Runtime.getRuntime();
        long usedMb = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);
        long maxMb = runtime.maxMemory() / (1024 * 1024);
        memoryStatusLabel.setText("Memory: " + usedMb + " MB / " + maxMb + " MB");
    }
}
