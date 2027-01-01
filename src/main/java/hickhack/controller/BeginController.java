package hickhack.controller;

import javafx.fxml.FXML;
import javafx.scene.layout.StackPane;

/** Controls the main menu. */
public final class BeginController {

    private static final double COVER_SIZE = 400;

    @FXML private StackPane coverBox;

    private ScreenNavigator navigator;

    void setNavigator(ScreenNavigator navigator) {
        this.navigator = navigator;
    }

    @FXML
    private void initialize() {
        coverBox.getChildren().add(Artwork.cover(COVER_SIZE));
    }

    @FXML
    private void handleStartGame() {
        navigator.showSetup();
    }

    @FXML
    private void handleShowRules() {
        navigator.showRules();
    }

    @FXML
    private void handleExit() {
        navigator.exit();
    }
}
