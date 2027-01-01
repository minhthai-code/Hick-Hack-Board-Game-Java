package hickhack.controller;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.scene.control.Label;
import javafx.util.Duration;

/** Shows short announcements in the middle of the screen, one after another. */
final class Banner {

    /** How long one announcement stays on the screen. */
    static final Duration LENGTH = Duration.millis(1300);

    private final Label label;
    private final SequentialTransition sequence = new SequentialTransition();

    Banner(Label label) {
        this.label = label;
        label.setOpacity(0);
        // Announcements never block the buttons below them.
        label.setMouseTransparent(true);
    }

    void show(String... texts) {
        stop();
        for (String text : texts) {
            sequence.getChildren().add(announcement(text));
        }
        sequence.play();
    }

    void stop() {
        sequence.stop();
        sequence.getChildren().clear();
        label.setOpacity(0);
    }

    private Timeline announcement(String text) {
        return new Timeline(
                new KeyFrame(Duration.ZERO, event -> label.setText(text), values(0, 0.5)),
                new KeyFrame(Duration.millis(250), values(1, 1.1)),
                new KeyFrame(Duration.millis(380), values(1, 1)),
                new KeyFrame(Duration.millis(1050), values(1, 1)),
                new KeyFrame(LENGTH, values(0, 1.3)));
    }

    private KeyValue[] values(double opacity, double scale) {
        return new KeyValue[] {
            new KeyValue(label.opacityProperty(), opacity, Interpolator.EASE_BOTH),
            new KeyValue(label.scaleXProperty(), scale, Interpolator.EASE_BOTH),
            new KeyValue(label.scaleYProperty(), scale, Interpolator.EASE_BOTH)
        };
    }
}
