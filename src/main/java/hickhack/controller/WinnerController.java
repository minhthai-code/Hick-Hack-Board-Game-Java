package hickhack.controller;

import java.util.Comparator;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Controls the winner screen and shows the ranking of 2 to 6 players. */
public final class WinnerController {

    @FXML private Label titleLabel;
    @FXML private VBox rankingBox;
    @FXML private StackPane artBox;

    private ScreenNavigator navigator;

    void setNavigator(ScreenNavigator navigator) {
        this.navigator = navigator;
    }

    @FXML
    private void initialize() {
        artBox.getChildren().add(Artwork.winnerBird());
    }

    /**
     * Shows the ranking. Players with equal scores share the same rank.
     *
     * @param results the result of every player, in any order
     */
    void setResults(List<PlayerResult> results) {
        if (results.isEmpty()) {
            throw new IllegalArgumentException("At least one result is required");
        }
        List<PlayerResult> ranked =
                results.stream()
                        .sorted(Comparator.comparingInt(PlayerResult::score).reversed())
                        .toList();
        int topScore = ranked.get(0).score();
        List<String> winners =
                ranked.stream()
                        .filter(result -> result.score() == topScore)
                        .map(PlayerResult::name)
                        .toList();
        titleLabel.setText(
                winners.size() == 1
                        ? winners.get(0) + " rules the barnyard!"
                        : "It's a tie! " + String.join(" & ", winners));

        rankingBox.getChildren().clear();
        int rank = 1;
        for (int i = 0; i < ranked.size(); i++) {
            PlayerResult result = ranked.get(i);
            if (i > 0 && result.score() < ranked.get(i - 1).score()) {
                rank = i + 1;
            }
            Label row = new Label(rank + ". " + result.name() + ": " + result.score() + " points");
            row.getStyleClass().add(rank == 1 ? "rank-winner" : "rank");
            rankingBox.getChildren().add(row);
        }
    }

    @FXML
    private void handlePlayAgain() {
        navigator.showGame();
    }

    @FXML
    private void handleBackToMenu() {
        navigator.showBegin();
    }

    @FXML
    private void handleExit() {
        navigator.exit();
    }
}
