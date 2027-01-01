package hickhack.controller;

import hickhack.model.Card;
import java.util.Locale;
import java.util.Optional;
import javafx.geometry.Pos;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** A card face that shows type, value and color as text, so color is never the only clue. */
final class CardView extends ToggleButton {

    private static final double PICTURE_WIDTH = 96;
    private static final double PICTURE_HEIGHT = 160;

    CardView(Card card) {
        Optional<Image> picture = Artwork.picture("cards/" + pictureName(card));
        if (picture.isPresent()) {
            setGraphic(pictureFace(picture.get()));
            getStyleClass().add("card-photo");
        } else {
            setGraphic(drawnFace(card));
        }
        setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        setAccessibleText(describe(card));
        setTooltip(new Tooltip(describe(card)));
        getStyleClass().addAll("card", colorClass(card.getColor()));
    }

    private static VBox drawnFace(Card card) {
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox corners = new HBox(corner(card), gap, corner(card));

        // Stronger animals are drawn larger.
        double height = card.getType() == Card.Type.FLEEING_BIRD ? 58 : 44 + card.getValue() * 4;
        StackPane art = new StackPane(Artwork.animal(card, height));
        art.setAlignment(Pos.BOTTOM_CENTER);
        art.getStyleClass().add("card-art");
        VBox.setVgrow(art, Priority.ALWAYS);

        Label name = new Label(typeName(card.getType()));
        name.getStyleClass().add("card-type");
        Label color = new Label(card.getColor());
        color.getStyleClass().add("card-color");
        VBox face = new VBox(corners, art, name, color);
        face.getStyleClass().add("card-face");
        face.setAlignment(Pos.CENTER);
        return face;
    }

    private static Label corner(Card card) {
        Label value = new Label(String.valueOf(card.getValue()));
        value.getStyleClass().add("card-value");
        value.setTextFill(Artwork.farmColor(card.getColor()).deriveColor(0, 1, 0.72, 1));
        return value;
    }

    /** Returns the optional picture's file name, for example BIRD_3_Red.png. */
    static String pictureName(Card card) {
        return card.getType() + "_" + card.getValue() + "_" + card.getColor() + ".png";
    }

    private static ImageView pictureFace(Image image) {
        ImageView view = new ImageView(image);
        view.setFitWidth(PICTURE_WIDTH);
        view.setFitHeight(PICTURE_HEIGHT);
        return view;
    }

    static String describe(Card card) {
        return card.getColor() + " " + typeName(card.getType()) + " " + card.getValue();
    }

    static String typeName(Card.Type type) {
        return switch (type) {
            case BIRD -> "Bird";
            case FOX -> "Fox";
            case FLEEING_BIRD -> "Fleeing Bird";
        };
    }

    static String colorClass(String color) {
        return "farm-" + color.toLowerCase(Locale.ROOT);
    }
}
