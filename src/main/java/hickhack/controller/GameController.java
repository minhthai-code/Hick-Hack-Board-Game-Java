package hickhack.controller;

import java.util.List;
import java.util.Locale;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Controls the game screen.
 *
 * <p>This is the HHD-008 skeleton: it lays out the six farms only. Game state comes from the engine
 * in later tasks; this class must not implement game rules.
 */
public final class GameController {

    private static final List<String> FARM_COLORS =
            List.of("Red", "Blue", "Green", "Yellow", "Purple", "Orange");
    private static final int FARMS_PER_ROW = 3;

    @FXML private GridPane farmGrid;

    private ScreenNavigator navigator;

    void setNavigator(ScreenNavigator navigator) {
        this.navigator = navigator;
    }

    @FXML
    private void initialize() {
        for (int i = 0; i < FARM_COLORS.size(); i++) {
            farmGrid.add(createFarm(FARM_COLORS.get(i)), i % FARMS_PER_ROW, i / FARMS_PER_ROW);
        }
    }

    private static VBox createFarm(String color) {
        Label name = new Label(color + " Farm");
        name.getStyleClass().add("farm-name");
        VBox farm = new VBox(name);
        farm.setAlignment(Pos.TOP_CENTER);
        GridPane.setHgrow(farm, Priority.ALWAYS);
        GridPane.setVgrow(farm, Priority.ALWAYS);
        farm.getStyleClass().addAll("farm", "farm-" + color.toLowerCase(Locale.ROOT));
        return farm;
    }

    @FXML
    private void handleBack() {
        navigator.showBegin();
    }

    /** Opens the winner screen with sample data until HHD-025 supplies the real results. */
    @FXML
    private void handlePreviewWinner() {
        navigator.showWinner(
                List.of(
                        new PlayerResult("Player 1", 12),
                        new PlayerResult("Player 2", 18),
                        new PlayerResult("Player 3", 12)));
    }
}
