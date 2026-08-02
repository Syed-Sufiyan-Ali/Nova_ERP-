package app.controllers;

import app.constants.UIConstants;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * SidebarController
 *
 * Dark, collapsible navigation rail (visual shell only — Phase 1.2 does
 * not wire menu items to actual navigation). Toggling smoothly animates
 * the sidebar between its collapsed (icon-only, 70px) and expanded
 * (icon + label, 240px) widths, fading the text labels in/out.
 */
public class SidebarController extends BaseController {

    @FXML private VBox sidebarRoot;
    @FXML private VBox navItemsBox;

    private boolean expanded = false;

    @FXML
    private void initialize() {
        sidebarRoot.setPrefWidth(UIConstants.SIDEBAR_WIDTH_COLLAPSED);
        sidebarRoot.setMinWidth(UIConstants.SIDEBAR_WIDTH_COLLAPSED);
        setLabelsVisible(false);
    }

    @FXML
    private void onToggleSidebar() {
        expanded = !expanded;
        double target = expanded ? UIConstants.SIDEBAR_WIDTH_EXPANDED : UIConstants.SIDEBAR_WIDTH_COLLAPSED;

        Timeline timeline = new Timeline(new KeyFrame(
                Duration.millis(UIConstants.SIDEBAR_ANIMATION_MS),
                new KeyValue(sidebarRoot.prefWidthProperty(), target),
                new KeyValue(sidebarRoot.minWidthProperty(), target)
        ));

        if (expanded) {
            // Show labels immediately so they fade/slide in with the width animation.
            setLabelsVisible(true);
            timeline.play();
        } else {
            // Hide labels only once the collapse animation finishes, so text
            // doesn't wrap awkwardly while the sidebar is still shrinking.
            timeline.setOnFinished(e -> setLabelsVisible(false));
            timeline.play();
        }

        log.debug("Sidebar {}", expanded ? "expanded" : "collapsed");
    }

    private void setLabelsVisible(boolean visible) {
        // Each nav item is an HBox[badge, label] (see Sidebar.fxml) — the
        // label is always the second child.
        for (Node item : navItemsBox.getChildren()) {
            if (item instanceof HBox row && row.getChildren().size() > 1) {
                Node labelNode = row.getChildren().get(1);
                labelNode.setVisible(visible);
                labelNode.setManaged(visible);
            }
        }
    }
}
