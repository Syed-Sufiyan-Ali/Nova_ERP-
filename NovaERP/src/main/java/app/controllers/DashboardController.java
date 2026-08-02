package app.controllers;

import app.constants.AppConstants;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * DashboardController
 *
 * Controller for the main dashboard screen.
 *
 * Milestone 1.1: blank shell — no business data.
 * Future milestones will add KPI cards, charts, and quick-action buttons.
 */
public class DashboardController extends BaseController {

    @FXML private Label appVersionLabel;

    @FXML
    public void initialize() {
        if (appVersionLabel != null) {
            appVersionLabel.setText("v" + AppConstants.APP_VERSION);
        }
    }

    @Override
    public void onLoad() {
        log.debug("Dashboard loaded.");
    }
}
