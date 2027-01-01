package hickhack.controller;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Controls the screen where players choose how many they are and enter their names. */
public final class SetupController {

    private static final int MIN_PLAYERS = 2;
    private static final int MAX_PLAYERS = 6;
    private static final int MAX_NAME_LENGTH = 12;

    @FXML private HBox countBox;
    @FXML private VBox namesBox;
    @FXML private Label errorLabel;

    private final ToggleGroup counts = new ToggleGroup();
    private ScreenNavigator navigator;
    private int playerCount;

    void setNavigator(ScreenNavigator navigator) {
        this.navigator = navigator;
    }

    /** Fills in the names of the previous game, or the default names for the first game. */
    void setNames(List<String> names) {
        for (int i = 0; i < names.size(); i++) {
            nameField(i).setText(names.get(i));
        }
        counts.getToggles().get(names.size() - MIN_PLAYERS).setSelected(true);
    }

    @FXML
    private void initialize() {
        for (int i = 1; i <= MAX_PLAYERS; i++) {
            TextField field = new TextField("Player " + i);
            field.setId("name" + i);
            field.setPromptText("Name of player " + i);
            field.textProperty().addListener((observable, oldText, newText) -> errorLabel.setText(""));
            namesBox.getChildren().add(field);
        }
        for (int count = MIN_PLAYERS; count <= MAX_PLAYERS; count++) {
            ToggleButton button = new ToggleButton(String.valueOf(count));
            button.setId("count" + count);
            button.setUserData(count);
            button.setToggleGroup(counts);
            button.getStyleClass().add("count-button");
            countBox.getChildren().add(button);
        }
        counts.selectedToggleProperty()
                .addListener(
                        (observable, oldToggle, newToggle) -> {
                            if (newToggle == null) {
                                // One number must always stay selected.
                                oldToggle.setSelected(true);
                            } else {
                                showFields((int) newToggle.getUserData());
                            }
                        });
    }

    private void showFields(int count) {
        playerCount = count;
        errorLabel.setText("");
        for (int i = 0; i < MAX_PLAYERS; i++) {
            nameField(i).setVisible(i < count);
        }
    }

    private TextField nameField(int index) {
        return (TextField) namesBox.getChildren().get(index);
    }

    @FXML
    private void handleStart() {
        List<String> names =
                namesBox.getChildren().stream()
                        .limit(playerCount)
                        .map(field -> ((TextField) field).getText().strip())
                        .toList();
        String problem = findProblem(names);
        if (problem.isEmpty()) {
            navigator.startGame(names);
        } else {
            errorLabel.setText(problem);
        }
    }

    /** Returns why the names cannot be used, or an empty text if they are fine. */
    static String findProblem(List<String> names) {
        Set<String> used = new HashSet<>();
        for (String name : names) {
            if (name.isBlank()) {
                return "Every player needs a name.";
            }
            if (name.length() > MAX_NAME_LENGTH) {
                return "Names can have up to " + MAX_NAME_LENGTH + " characters.";
            }
            if (!used.add(name.toLowerCase(Locale.ROOT))) {
                return "Two players cannot share the name " + name + ".";
            }
        }
        return "";
    }

    @FXML
    private void handleBack() {
        navigator.showBegin();
    }
}
