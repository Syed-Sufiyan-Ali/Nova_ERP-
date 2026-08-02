package app.controllers;

import app.constants.AppConstants;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * HeaderController
 *
 * Controls the top header bar: brand/version, live date and time,
 * placeholder user, and the custom window control buttons (minimize,
 * maximize/restore, close) that replace the OS title bar.
 */
public class HeaderController extends BaseController {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("EEE, MMM d yyyy");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("hh:mm:ss a");

    @FXML private Label versionLabel;
    @FXML private Label dateLabel;
    @FXML private Label timeLabel;
    @FXML private Label userLabel;
    @FXML private Button maximizeBtn;

    private static final String GLYPH_MAXIMIZE = "\u25A1"; // □
    private static final String GLYPH_RESTORE  = "\u25A3"; // ▣

    private Timeline clockTimeline;

    @FXML
    private void initialize() {
        versionLabel.setText("v" + AppConstants.APP_VERSION);
        userLabel.setText("Guest User");

        updateClock();
        clockTimeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> updateClock()));
        clockTimeline.setCycleCount(Timeline.INDEFINITE);
        clockTimeline.play();

        windowManager().maximizedProperty().addListener((obs, wasMaximized, isMaximized) ->
                updateMaximizeGlyph(isMaximized));
    }

    private void updateClock() {
        LocalDateTime now = LocalDateTime.now();
        dateLabel.setText(now.format(DATE_FORMAT));
        timeLabel.setText(now.format(TIME_FORMAT));
    }

    private void updateMaximizeGlyph(boolean isMaximized) {
        maximizeBtn.setText(isMaximized ? GLYPH_RESTORE : GLYPH_MAXIMIZE);
    }

    // ── Window control handlers ───────────────────────────────────────

    @FXML
    private void onMinimize() {
        windowManager().minimizeWindow();
    }

    @FXML
    private void onToggleMaximize() {
        windowManager().toggleMaximizeWindow();
    }

    @FXML
    private void onClose() {
        windowManager().closeWindow();
    }
}
