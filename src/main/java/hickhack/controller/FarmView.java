package hickhack.controller;

import hickhack.model.CornCube;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * One farm on the board: its picture, its corn cubes and the cards revealed there.
 *
 * <p>The corn is drawn without text. A tooltip describes it in words.
 */
final class FarmView extends VBox {

    private static final double CUBE_SIZE = 32;
    private static final double DROP_HEIGHT = 170;
    static final double CARD_SCALE = 0.55;

    private final String color;
    private final FlowPane corn = new FlowPane(5, 5);
    private final FlowPane cards = new FlowPane(5, 5);
    private final Tooltip tooltip = new Tooltip();
    /** CornCube has no equals method, so this compares the actual cubes. */
    private List<CornCube> shownCubes = List.of();

    FarmView(String color) {
        super(4);
        this.color = color;
        Optional<Image> picture =
                Artwork.picture("farms/" + color.toLowerCase(Locale.ROOT) + ".png");
        if (picture.isPresent()) {
            setStyle("-fx-background-image: url('" + picture.get().getUrl() + "');");
            getStyleClass().add("farm-picture");
        } else {
            Label name = new Label(color + " Farm");
            name.getStyleClass().add("farm-name");
            getChildren().add(name);
        }
        corn.setAlignment(Pos.CENTER);
        cards.setAlignment(Pos.CENTER);
        setAlignment(Pos.TOP_CENTER);
        // Many cards can reach one farm, so they scroll instead of stretching the board.
        ScrollPane cardArea = new ScrollPane(cards);
        cardArea.setFitToWidth(true);
        cardArea.setFitToHeight(true);
        cardArea.setMinHeight(0);
        cardArea.setPrefHeight(0);
        cardArea.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        cardArea.getStyleClass().add("farm-cards");
        setVgrow(cardArea, Priority.ALWAYS);
        getChildren().addAll(corn, cardArea);
        getStyleClass().addAll("farm", CardView.colorClass(color));
        Tooltip.install(this, tooltip);
    }

    /**
     * Shows the corn. Cubes that were not here before fall onto the farm and bounce.
     *
     * @param cubes the corn on this farm
     * @param delay how long new cubes wait before they fall
     */
    void showCorn(List<CornCube> cubes, Duration delay) {
        corn.getChildren().clear();
        List<String> parts = new ArrayList<>();
        for (CornCube.CornType type : CornCube.CornType.values()) {
            int count = 0;
            for (CornCube cube : cubes) {
                if (cube.getType() == type) {
                    Group view = Artwork.scaled(Artwork.cube(type), CUBE_SIZE);
                    corn.getChildren().add(view);
                    if (!shownCubes.contains(cube)) {
                        drop(view, delay);
                    }
                    count++;
                }
            }
            if (count > 0) {
                parts.add(count + " " + type.name().toLowerCase(Locale.ROOT));
            }
        }
        shownCubes = List.copyOf(cubes);
        int points = cubes.stream().mapToInt(CornCube::getPoints).sum();
        String description =
                color
                        + " Farm: "
                        + (parts.isEmpty()
                                ? "no corn"
                                : String.join(", ", parts) + ", worth " + points);
        tooltip.setText(description);
        setAccessibleText(description);
    }

    private static void drop(Group cube, Duration delay) {
        cube.setTranslateY(-DROP_HEIGHT);
        cube.setOpacity(0);
        Timeline fall =
                new Timeline(
                        new KeyFrame(Duration.millis(1), new KeyValue(cube.opacityProperty(), 1)),
                        height(cube, 380, 0, Interpolator.EASE_IN),
                        height(cube, 510, -30, Interpolator.EASE_OUT),
                        height(cube, 640, 0, Interpolator.EASE_IN),
                        height(cube, 710, -9, Interpolator.EASE_OUT),
                        height(cube, 780, 0, Interpolator.EASE_IN));
        fall.setDelay(delay);
        fall.play();
    }

    private static KeyFrame height(Group cube, double time, double y, Interpolator curve) {
        return new KeyFrame(Duration.millis(time), new KeyValue(cube.translateYProperty(), y, curve));
    }

    void showCards(List<FarmOutcome.PlayedCard> played) {
        cards.getChildren().clear();
        for (FarmOutcome.PlayedCard entry : played) {
            CardView card = new CardView(entry.card());
            card.setFocusTraversable(false);
            card.setMouseTransparent(true);
            card.setScaleY(CARD_SCALE);
            flip(card);
            Label player = new Label(entry.playerName());
            player.getStyleClass().add("played-card");
            VBox item = new VBox(2, new Group(card), player);
            item.setAlignment(Pos.CENTER);
            cards.getChildren().add(item);
        }
    }

    private static void flip(CardView card) {
        // The group around the card follows its width, so neighbours slide into place.
        card.setScaleX(0.01);
        ScaleTransition flip = new ScaleTransition(Duration.millis(280), card);
        flip.setToX(CARD_SCALE);
        flip.play();
    }

    /** Makes the farm a square of the given size. */
    void setSize(double size) {
        setMinSize(size, size);
        setPrefSize(size, size);
        setMaxSize(size, size);
    }
}
