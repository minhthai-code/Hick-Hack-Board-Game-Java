package hickhack.controller;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Loads the FXML screens and switches between them.
 *
 * <p>One scene is reused for every screen, so the window keeps its size when the player navigates.
 */
public final class ScreenNavigator {

    private static final Logger LOGGER = Logger.getLogger(ScreenNavigator.class.getName());
    private static final String RESOURCE_ROOT = "/hickhack/resources/";
    private static final double DEFAULT_WIDTH = 1100;
    private static final double DEFAULT_HEIGHT = 750;
    private static final double MIN_WIDTH = 950;
    private static final double MIN_HEIGHT = 720;

    private final Stage stage;
    private final Function<List<String>, GameSession> newGame;
    private List<String> playerNames = List.of("Player 1", "Player 2", "Player 3");
    private Scene scene;

    /**
     * Creates a navigator without a game engine. The game screen then shows an empty board.
     *
     * @param stage the application window
     */
    public ScreenNavigator(Stage stage) {
        this(stage, null);
    }

    /**
     * Creates a navigator for the given window.
     *
     * @param stage the application window
     * @param newGame creates a fresh game for the given player names, or null if there is none
     */
    public ScreenNavigator(Stage stage, Function<List<String>, GameSession> newGame) {
        this.stage = Objects.requireNonNull(stage, "Stage cannot be null");
        this.newGame = newGame;
    }

    /** Shows the main menu. */
    public void showBegin() {
        show("begin.fxml", "Hick Hack", (BeginController c) -> c.setNavigator(this));
    }

    /** Shows the screen where players enter their names. */
    public void showSetup() {
        show(
                "setup.fxml",
                "Hick Hack - New Game",
                (SetupController c) -> {
                    c.setNavigator(this);
                    c.setNames(playerNames);
                });
    }

    /**
     * Starts a new game. Play Again reuses the same names.
     *
     * @param names the names of the 2 to 6 players in turn order
     */
    public void startGame(List<String> names) {
        playerNames = List.copyOf(names);
        showGame();
    }

    /** Shows a new game with the current player names. */
    public void showGame() {
        show(
                "game.fxml",
                "Hick Hack - Game",
                (GameController c) -> {
                    c.setNavigator(this);
                    if (newGame != null) {
                        c.setSession(newGame.apply(playerNames));
                    }
                });
    }

    /** Shows the rules screen. */
    public void showRules() {
        show("rules.fxml", "Hick Hack - Rules", (RulesController c) -> c.setNavigator(this));
    }

    /**
     * Shows the final ranking.
     *
     * @param results the result of every player, in any order
     */
    public void showWinner(List<PlayerResult> results) {
        show(
                "winner.fxml",
                "Hick Hack - Winner",
                (WinnerController c) -> {
                    c.setNavigator(this);
                    c.setResults(results);
                });
    }

    /** Closes the application window. */
    public void exit() {
        stage.close();
    }

    /** Loads a screen, prepares its controller, then displays it. */
    private <C> void show(String fileName, String title, Consumer<C> setup) {
        FXMLLoader loader = new FXMLLoader(resource(fileName));
        Parent root;
        try {
            root = loader.load();
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Cannot load screen " + fileName, e);
            throw new IllegalStateException("Cannot load screen " + fileName, e);
        }
        setup.accept(loader.getController());
        display(root, title);
    }

    private void display(Parent root, String title) {
        if (scene == null) {
            scene = new Scene(root, DEFAULT_WIDTH, DEFAULT_HEIGHT);
            scene.getStylesheets().add(resource("styles.css").toExternalForm());
            stage.setScene(scene);
            stage.setMinWidth(MIN_WIDTH);
            stage.setMinHeight(MIN_HEIGHT);
        } else {
            scene.setRoot(root);
        }
        stage.setTitle(title);
        stage.show();
    }

    private static URL resource(String fileName) {
        URL url = ScreenNavigator.class.getResource(RESOURCE_ROOT + fileName);
        if (url == null) {
            throw new IllegalStateException("Missing resource: " + RESOURCE_ROOT + fileName);
        }
        return url;
    }
}
