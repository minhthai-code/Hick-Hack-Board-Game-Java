package hickhack.controller;

import hickhack.model.Card;
import hickhack.model.Farm;
import hickhack.model.Player;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Controls the game screen.
 *
 * <p>Players share one computer. Each round, a cover hides the hand until the next player is ready.
 * When everyone has selected, the engine plays the round and this screen shows the outcome. No game
 * rule is calculated here.
 */
public final class GameController {

    private static final List<String> FARM_COLORS =
            List.of("Red", "Blue", "Green", "Yellow", "Purple", "Orange");
    private static final int FARMS_PER_ROW = 3;
    private static final Duration CORN_INTERVAL = Duration.millis(120);
    private static final Duration ROLL_PAUSE = Duration.millis(600);

    @FXML private GridPane farmGrid;
    @FXML private Label bannerLabel;
    @FXML private Pane flightLayer;
    @FXML private Label statusLabel;
    @FXML private Label deckLabel;
    @FXML private Label discardLabel;
    @FXML private Label supplyLabel;
    @FXML private VBox playersBox;
    @FXML private VBox previewPane;
    @FXML private VBox coverPane;
    @FXML private Label coverLabel;
    @FXML private VBox handPane;
    @FXML private FlowPane handBox;
    @FXML private Label messageLabel;
    @FXML private Button confirmButton;
    @FXML private HBox resultPane;
    @FXML private VBox resultBox;
    @FXML private ScrollPane resultScroll;
    @FXML private VBox diceBox;
    @FXML private Label diceLabel;
    @FXML private Button skipButton;
    @FXML private Button continueButton;

    private final Map<String, FarmView> farmViews = new LinkedHashMap<>();
    private final Map<Player, List<Card>> selections = new LinkedHashMap<>();
    private final DiceAnimation dice = new DiceAnimation();
    private final PauseTransition rollPause = new PauseTransition(ROLL_PAUSE);

    private Banner banner;
    private CardFlight flight;
    private ScreenNavigator navigator;
    private GameSession session;
    private CardSelection selection;
    private int currentPlayer;
    private List<FarmOutcome> outcomes = List.of();
    private List<Step> steps = List.of();
    private int nextStep;

    /** One line of the result list, with the roll to animate before it, if any. */
    private record Step(String text, String styleClass, FarmOutcome.Roll roll) {}

    void setNavigator(ScreenNavigator navigator) {
        this.navigator = navigator;
    }

    /** Starts showing a new game. */
    void setSession(GameSession session) {
        this.session = Objects.requireNonNull(session, "Session cannot be null");
        startRound();
    }

    @FXML
    private void initialize() {
        for (int i = 0; i < FARM_COLORS.size(); i++) {
            String color = FARM_COLORS.get(i);
            FarmView farm = new FarmView(color);
            farmViews.put(color, farm);
            farmGrid.add(farm, i % FARMS_PER_ROW, i / FARMS_PER_ROW);
        }
        banner = new Banner(bannerLabel);
        flight = new CardFlight(flightLayer);
        farmGrid.widthProperty().addListener((observable, oldSize, newSize) -> resizeFarms());
        farmGrid.heightProperty().addListener((observable, oldSize, newSize) -> resizeFarms());
        diceBox.getChildren().add(0, dice.getView());
        resultBox
                .heightProperty()
                .addListener((observable, oldHeight, newHeight) -> resultScroll.setVvalue(1));
        showOnly(previewPane);
    }

    /** Keeps the farms square and as large as the board area allows. */
    private void resizeFarms() {
        int rows = FARM_COLORS.size() / FARMS_PER_ROW;
        double width = farmGrid.getWidth() - (FARMS_PER_ROW - 1) * farmGrid.getHgap();
        double height = farmGrid.getHeight()
                        - farmGrid.getInsets().getTop()
                        - farmGrid.getInsets().getBottom()
                        - (rows - 1) * farmGrid.getVgap();
        double size = Math.floor(Math.min(width / FARMS_PER_ROW, height / rows));
        if (size > 0) {
            farmViews.values().forEach(farm -> farm.setSize(size));
        }
    }

    private void startRound() {
        selections.clear();
        currentPlayer = 0;
        farmViews.values().forEach(farm -> farm.showCards(List.of()));
        boolean firstRound = session.round() == 1;
        // The corn falls while the round number is shown.
        refreshBoard(firstRound ? Banner.LENGTH : Duration.ZERO);
        showCover();
        String round = "ROUND " + session.round();
        if (firstRound) {
            banner.show("GAME START", round);
        } else {
            banner.show(round);
        }
    }

    private void refreshBoard(Duration cornDelay) {
        Duration delay = cornDelay.add(CORN_INTERVAL);
        for (Farm farm : session.farms()) {
            farmViews.get(farm.getColor()).showCorn(farm.getCornCubes(), delay);
            delay = delay.add(CORN_INTERVAL);
        }
        deckLabel.setText("Card Deck\n" + session.cardsInDeck());
        discardLabel.setText("Discard Pile\n" + session.cardsInDiscardPile());
        supplyLabel.setText("Corn Supply\n" + session.cornInSupply());
        refreshPlayers();
    }

    private void refreshPlayers() {
        playersBox.getChildren().clear();
        List<Player> players = session.players();
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            boolean current = i == currentPlayer;
            boolean ready = i < currentPlayer && currentPlayer < players.size();
            String state = current ? "picking" : ready ? "ready" : "";
            Label row =
                    new Label(
                            player.getName()
                                    + ": "
                                    + player.calculateScore()
                                    + (state.isEmpty() ? "" : " (" + state + ")"));
            row.getStyleClass().add(current ? "player-current" : "player");
            playersBox.getChildren().add(row);
        }
    }

    private void showCover() {
        // Remove the previous hand before the next player takes over.
        handBox.getChildren().clear();
        String name = session.players().get(currentPlayer).getName();
        statusLabel.setText("Round " + session.round());
        coverLabel.setText(name + "'s Turn");
        refreshPlayers();
        showOnly(coverPane);
    }

    @FXML
    private void handleReady() {
        Player player = session.players().get(currentPlayer);
        selection = new CardSelection(player.getHand(), session.cardsPerRound());
        for (Card card : player.getHand()) {
            CardView view = new CardView(card);
            view.setOnAction(event -> handleCard(view, card));
            handBox.getChildren().add(view);
        }
        statusLabel.setText("Round " + session.round() + ": " + player.getName() + "'s turn");
        showSelectionProgress();
        showOnly(handPane);
    }

    private void handleCard(CardView view, Card card) {
        Optional<String> problem = selection.toggle(card);
        view.setSelected(selection.contains(card));
        showSelectionProgress();
        problem.ifPresent(messageLabel::setText);
    }

    private void showSelectionProgress() {
        int missing = selection.required() - selection.cards().size();
        messageLabel.setText(
                missing == 0
                        ? "Your animals are ready!"
                        : "Pick " + missing + (missing == 1 ? " card" : " cards") + " for the farms");
        confirmButton.setDisable(!selection.isComplete());
    }

    @FXML
    private void handleConfirm() {
        selections.put(session.players().get(currentPlayer), selection.cards());
        currentPlayer++;
        if (currentPlayer < session.players().size()) {
            showCover();
        } else {
            handBox.getChildren().clear();
            refreshPlayers();
            showOutcomes(session.playRound(Map.copyOf(selections)));
        }
    }

    private void showOutcomes(List<FarmOutcome> newOutcomes) {
        outcomes = newOutcomes;
        statusLabel.setText("Here they come!");
        List<Step> newSteps = new ArrayList<>();
        for (FarmOutcome outcome : outcomes) {
            newSteps.add(new Step(outcome.farmColor() + " Farm", "result-title", null));
            for (FarmOutcome.Roll roll : outcome.rolls()) {
                newSteps.add(
                        new Step(
                                roll.playerName()
                                        + " rolls a "
                                        + roll.dice()
                                        + "!  "
                                        + roll.cardValue()
                                        + " + "
                                        + roll.dice()
                                        + " = "
                                        + roll.total(),
                                "result",
                                roll));
            }
            if (outcome.gains().isEmpty()) {
                newSteps.add(new Step("All quiet here. Nobody scores.", "result", null));
            }
            for (FarmOutcome.Gain gain : outcome.gains()) {
                newSteps.add(new Step(describe(gain), "result-gain", null));
            }
        }
        steps = newSteps;
        nextStep = 0;
        resultBox.getChildren().clear();
        setShown(diceBox, steps.stream().anyMatch(step -> step.roll() != null));
        setShown(skipButton, true);
        setShown(continueButton, false);
        continueButton.setText(session.isOver() ? "Crown the Winner" : "Next Round");
        showOnly(resultPane);
        flight.play(
                outcomes.stream()
                        .flatMap(
                                outcome ->
                                        Collections.nCopies(
                                                outcome.played().size(),
                                                centerOf(farmViews.get(outcome.farmColor())))
                                                .stream())
                        .toList(),
                () -> {
                    revealCards();
                    showNextSteps();
                });
    }

    private Point2D centerOf(FarmView farm) {
        Bounds bounds = farm.localToScene(farm.getLayoutBounds());
        return flightLayer.sceneToLocal(bounds.getCenterX(), bounds.getCenterY());
    }

    private void revealCards() {
        statusLabel.setText("Who got the corn?");
        for (FarmOutcome outcome : outcomes) {
            farmViews.get(outcome.farmColor()).showCards(outcome.played());
        }
    }

    private static String describe(FarmOutcome.Gain gain) {
        List<String> parts = new ArrayList<>();
        if (!gain.corn().isEmpty()) {
            parts.add("grabs " + gain.corn().size() + " corn");
        }
        if (!gain.captured().isEmpty()) {
            parts.add(
                    "catches "
                            + String.join(
                                    ", ", gain.captured().stream().map(CardView::describe).toList()));
        }
        return gain.playerName()
                + " "
                + String.join(" and ", parts)
                + String.format("!  (%+d)", gain.points());
    }

    /** Adds result lines until the next dice roll, which continues after its animation. */
    private void showNextSteps() {
        while (nextStep < steps.size()) {
            Step step = steps.get(nextStep++);
            if (step.roll() != null) {
                diceLabel.setText(step.roll().playerName());
                dice.play(
                        step.roll().dice(),
                        () -> {
                            addResult(step);
                            rollPause.setOnFinished(event -> showNextSteps());
                            rollPause.playFromStart();
                        });
                return;
            }
            addResult(step);
        }
        finishOutcomes();
    }

    private void addResult(Step step) {
        Label line = new Label(step.text());
        line.setWrapText(true);
        line.getStyleClass().add(step.styleClass());
        resultBox.getChildren().add(line);
    }

    @FXML
    private void handleSkip() {
        if (flight.isRunning()) {
            revealCards();
        }
        stopAnimation();
        resultBox.getChildren().clear();
        for (Step step : steps) {
            addResult(step);
            if (step.roll() != null) {
                diceLabel.setText(step.roll().playerName());
                dice.showFace(step.roll().dice());
            }
        }
        nextStep = steps.size();
        finishOutcomes();
    }

    private void finishOutcomes() {
        refreshPlayers();
        setShown(skipButton, false);
        setShown(continueButton, true);
        continueButton.requestFocus();
    }

    @FXML
    private void handleContinue() {
        if (session.isOver()) {
            navigator.showWinner(
                    session.players().stream()
                            .map(player -> new PlayerResult(player.getName(), player.calculateScore()))
                            .toList());
        } else {
            startRound();
        }
    }

    @FXML
    private void handleBack() {
        stopAnimation();
        navigator.showBegin();
    }

    /** Opens the winner screen with sample data. Only shown while no engine is connected. */
    @FXML
    private void handlePreviewWinner() {
        navigator.showWinner(
                List.of(
                        new PlayerResult("Player 1", 12),
                        new PlayerResult("Player 2", 18),
                        new PlayerResult("Player 3", 12)));
    }

    private void stopAnimation() {
        banner.stop();
        flight.stop();
        dice.stop();
        rollPause.stop();
    }

    private void showOnly(Node pane) {
        for (Node candidate : List.of(previewPane, coverPane, handPane, resultPane)) {
            setShown(candidate, candidate == pane);
        }
    }

    private static void setShown(Node node, boolean shown) {
        node.setVisible(shown);
        node.setManaged(shown);
    }
}
