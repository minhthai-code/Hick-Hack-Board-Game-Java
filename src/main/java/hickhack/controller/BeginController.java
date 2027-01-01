package hickhack.controller;

import javafx.fxml.FXML;

/** Controls the main menu. */
public final class BeginController {

    private ScreenNavigator navigator;

    void setNavigator(ScreenNavigator navigator) {
        this.navigator = navigator;
    }

    @FXML
    private void handleStartGame() {
        navigator.showGame();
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
