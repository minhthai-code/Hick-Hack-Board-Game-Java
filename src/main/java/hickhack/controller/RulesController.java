package hickhack.controller;

import javafx.fxml.FXML;

/** Controls the rules screen. */
public final class RulesController {

    private ScreenNavigator navigator;

    void setNavigator(ScreenNavigator navigator) {
        this.navigator = navigator;
    }

    @FXML
    private void handleBack() {
        navigator.showBegin();
    }
}
