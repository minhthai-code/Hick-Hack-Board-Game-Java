package hickhack.controller;

import java.util.List;
import java.util.Optional;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Point2D;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/** Flies face-down cards from the bottom of the screen to the farms. */
final class CardFlight {

    private static final Duration FLIGHT = Duration.millis(650);
    private static final Duration INTERVAL = Duration.millis(110);
    private static final double WIDTH = 96;
    private static final double HEIGHT = 160;

    private final Pane layer;
    private ParallelTransition flight = new ParallelTransition();

    /**
     * Creates the animation.
     *
     * @param layer an empty pane above the board
     */
    CardFlight(Pane layer) {
        this.layer = layer;
        layer.setMouseTransparent(true);
    }

    /**
     * Plays the animation.
     *
     * @param targets where each card lands, in layer coordinates
     * @param onLanded runs after the last card has landed
     */
    void play(List<Point2D> targets, Runnable onLanded) {
        stop();
        flight = new ParallelTransition();
        for (int i = 0; i < targets.size(); i++) {
            Point2D target = targets.get(i);
            StackPane card = cardBack();
            double startX = layer.getWidth() / 2 + (i - (targets.size() - 1) / 2.0) * 60;
            card.relocate(startX - WIDTH / 2, layer.getHeight() - HEIGHT);
            layer.getChildren().add(card);

            TranslateTransition move = new TranslateTransition(FLIGHT, card);
            move.setToX(target.getX() - startX);
            move.setToY(target.getY() - (layer.getHeight() - HEIGHT / 2));
            move.setInterpolator(Interpolator.EASE_BOTH);
            RotateTransition spin = new RotateTransition(FLIGHT, card);
            spin.setToAngle(360);
            ScaleTransition shrink = new ScaleTransition(FLIGHT, card);
            shrink.setToX(FarmView.CARD_SCALE);
            shrink.setToY(FarmView.CARD_SCALE);

            ParallelTransition single = new ParallelTransition(move, spin, shrink);
            single.setDelay(INTERVAL.multiply(i));
            flight.getChildren().add(single);
        }
        flight.setOnFinished(
                event -> {
                    layer.getChildren().clear();
                    onLanded.run();
                });
        flight.play();
    }

    boolean isRunning() {
        return flight.getStatus() == Animation.Status.RUNNING;
    }

    /** Stops the animation and removes its cards without running the landing action. */
    void stop() {
        flight.stop();
        layer.getChildren().clear();
    }

    private static StackPane cardBack() {
        StackPane back = new StackPane();
        back.setPrefSize(WIDTH, HEIGHT);
        Optional<Image> picture = Artwork.picture("card-back.png");
        if (picture.isPresent()) {
            ImageView view = new ImageView(picture.get());
            view.setFitWidth(WIDTH);
            view.setFitHeight(HEIGHT);
            back.getChildren().add(view);
            back.getStyleClass().add("card-back-photo");
        } else {
            Label title = new Label("HICK\nHACK");
            title.getStyleClass().add("card-back-title");
            back.getChildren().add(title);
            back.getStyleClass().add("card-back");
        }
        return back;
    }
}
