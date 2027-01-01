package hickhack.controller;

import hickhack.model.Card;
import hickhack.model.CornCube;
import java.net.URL;
import java.util.Optional;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.Shape;
import javafx.scene.shape.StrokeLineCap;

/** Provides the pictures: optional image files, or the team's own drawings when there are none. */
final class Artwork {

    private static final Color INK = Color.web("#2b1d14");
    private static final Color BEAK = Color.web("#f59a23");
    private static final Color COMB = Color.web("#d6322a");
    private static final Color FOX = Color.web("#c4512a");
    private static final Color CREAM = Color.web("#fff3dc");
    private static final Color WOOD = Color.web("#c98b4a");

    private Artwork() {}

    /**
     * Loads an optional picture from the images folder.
     *
     * @param path the path inside the images folder
     * @return the picture, or empty if the file does not exist
     */
    static Optional<Image> picture(String path) {
        URL url = Artwork.class.getResource("/hickhack/resources/images/" + path);
        return Optional.ofNullable(url).map(found -> new Image(found.toExternalForm()));
    }

    /** Shows the box cover like a tilted photo, or the drawn farm if there is no cover picture. */
    static Node cover(double size) {
        Node content =
                picture("cover.png")
                        .<Node>map(
                                image -> {
                                    ImageView view = new ImageView(image);
                                    view.setFitWidth(size);
                                    view.setFitHeight(size);
                                    view.setSmooth(true);
                                    return view;
                                })
                        .orElseGet(Artwork::barnScene);
        StackPane frame = new StackPane(content);
        frame.getStyleClass().add("cover");
        frame.setRotate(-3);
        return new Group(frame);
    }

    /** Returns the color used to draw a farm and its birds. */
    static Color farmColor(String color) {
        return switch (color) {
            case "Red" -> Color.web("#d9453a");
            case "Blue" -> Color.web("#3d86d6");
            case "Green" -> Color.web("#4f9e45");
            case "Yellow" -> Color.web("#f2c230");
            case "Purple" -> Color.web("#8d55b5");
            case "Orange" -> Color.web("#ef8127");
            default -> throw new IllegalArgumentException("Unknown farm color: " + color);
        };
    }

    /** Draws the animal of a card at the given height. */
    static Node animal(Card card, double height) {
        Group animal =
                switch (card.getType()) {
                    case BIRD -> bird(card.getColor());
                    case FOX -> fox();
                    case FLEEING_BIRD -> fleeingBird(card.getColor());
                };
        return scaled(animal, height);
    }

    /** Draws a standing bird. */
    static Group bird(String color) {
        Group bird = new Group();
        bird.getChildren()
                .addAll(
                        leg(42, 80, 40, 95),
                        leg(54, 80, 56, 95),
                        foot(40, 95),
                        foot(56, 95),
                        birdBody(farmColor(color)),
                        accessory(color));
        return bird;
    }

    /** Draws a bird that runs away and loses feathers. */
    static Group fleeingBird(String color) {
        Group body = new Group(birdBody(farmColor(color)), accessory(color));
        body.setRotate(14);
        Group bird = new Group();
        bird.getChildren()
                .addAll(
                        leg(40, 78, 22, 90),
                        leg(56, 78, 74, 88),
                        foot(22, 90),
                        foot(74, 88),
                        body,
                        speedLine(-22, 50, -4),
                        speedLine(-28, 62, -6),
                        speedLine(-20, 74, 0),
                        outlined(new Ellipse(-12, 24, 7, 3), farmColor(color).brighter()),
                        outlined(new Ellipse(4, 8, 6, 2.5), farmColor(color)));
        return bird;
    }

    /** Draws a sitting fox. */
    static Group fox() {
        return new Group(
                outlined(path("M40 92 C8 98 -6 66 12 44 C18 60 30 64 44 70 Z"), FOX),
                outlined(path("M3 66 C2 56 6 50 12 44 C15 51 18 55 23 58 C17 65 9 68 3 66 Z"), CREAM),
                outlined(path("M34 94 C27 72 36 54 51 48 C66 54 75 72 68 94 Z"), FOX),
                outlined(new Ellipse(51, 74, 9, 15), CREAM),
                outlined(new Ellipse(42, 93, 8, 4.5), INK),
                outlined(new Ellipse(60, 93, 8, 4.5), INK),
                outlined(
                        path(
                                "M24 4 L40 17 C47 14 55 14 62 17 L78 4 L75 32 C71 44 60 54 51 58"
                                        + " C42 54 31 44 27 32 Z"),
                        FOX),
                filled(path("M29 12 L37 19 L31 25 Z"), INK),
                filled(path("M73 12 L65 19 L71 25 Z"), INK),
                filled(path("M29 36 C38 36 47 42 51 50 C55 42 64 36 73 36 C68 46 59 53 51 57 C43 53 34 46 29 36 Z"), CREAM),
                eye(42, 29, 6),
                eye(60, 29, 6),
                line(35, 21, 47, 25),
                line(67, 21, 55, 25),
                filled(new Ellipse(51, 54, 5, 4), INK));
    }

    /** Draws a wooden corn cube. */
    static Group cube(CornCube.CornType type) {
        Color color =
                switch (type) {
                    case GREEN -> Color.web("#2f9a41");
                    case BLUE -> Color.web("#2673d9");
                    case YELLOW -> Color.web("#ffcf24");
                };
        return new Group(
                outlined(path("M0 8 L14 0 L28 8 L14 16 Z"), color.deriveColor(0, 0.75, 1.3, 1)),
                outlined(path("M0 8 L14 16 L14 32 L0 24 Z"), color),
                outlined(path("M28 8 L14 16 L14 32 L28 24 Z"), color.deriveColor(0, 1, 0.75, 1)));
    }

    /** Draws a wooden barn whose roof has the given color. */
    static Group barn(Color roofColor) {
        Group barn = new Group(outlined(new Rectangle(14, 46, 92, 50), WOOD));
        for (int x = 29; x < 106; x += 15) {
            barn.getChildren().add(line(x, 48, x, 95));
        }
        barn.getChildren()
                .addAll(
                        outlined(path("M4 50 L24 14 L96 14 L116 50 Z"), roofColor),
                        line(18, 38, 102, 38),
                        line(24, 26, 96, 26),
                        outlined(new Rectangle(44, 60, 32, 36), INK),
                        outlined(path("M44 60 L32 66 L32 98 L44 96 Z"), WOOD.brighter()),
                        outlined(path("M76 60 L88 66 L88 98 L76 96 Z"), WOOD.brighter()));
        return barn;
    }

    /** Draws a barn with a fox in front of it. */
    static Node barnScene() {
        Group barn = scaled(barn(Color.web("#a83b2b")), 230);
        Group fox = scaled(fox(), 105);
        fox.setLayoutX(150);
        fox.setLayoutY(155);
        return new Group(barn, fox);
    }

    /** Draws the winning bird with a crown. */
    static Node winnerBird() {
        Group crown =
                new Group(
                        outlined(path("M54 16 L52 -6 L62 4 L70 -10 L78 4 L88 -6 L86 16 Z"), Color.GOLD));
        return scaled(new Group(bird("Red"), crown), 170);
    }

    /** Scales a drawing to a height and keeps its layout size in step. */
    static Group scaled(Group drawing, double height) {
        double scale = height / drawing.getLayoutBounds().getHeight();
        drawing.setScaleX(scale);
        drawing.setScaleY(scale);
        return new Group(drawing);
    }

    /** Gives the birds of each farm their own look. */
    private static Group accessory(String color) {
        return switch (color) {
            case "Red" -> // bow tie
                    new Group(
                            outlined(path("M68 52 L56 45 L56 60 Z"), Color.WHITE),
                            outlined(path("M68 52 L80 45 L80 60 Z"), Color.WHITE),
                            outlined(new Circle(68, 52, 3.5), COMB));
            case "Blue" -> // sailor cap
                    new Group(
                            outlined(new Ellipse(69, 9, 15, 7), Color.WHITE),
                            outlined(new Rectangle(55, 11, 28, 6), Color.web("#1d3f73")));
            case "Green" -> // scarf
                    new Group(
                            outlined(path("M54 42 C62 50 74 50 81 43 L80 53 C72 59 60 58 53 51 Z"), BEAK),
                            outlined(path("M58 53 L50 72 L60 74 L66 56 Z"), BEAK));
            case "Yellow" -> // straw hat
                    new Group(
                            outlined(new Ellipse(69, 15, 23, 5), WOOD),
                            outlined(path("M57 14 C57 -2 81 -2 81 14 Z"), WOOD),
                            line(58, 11, 80, 11));
            case "Purple" -> // glasses
                    new Group(
                            lens(67, 26, 9), lens(83, 25, 7.5), line(58, 25, 50, 22));
            case "Orange" -> // flower
                    new Group(
                            petal(56, 9), petal(64, 9), petal(56, 17), petal(64, 17),
                            outlined(new Circle(60, 13, 4), Color.GOLD));
            default -> throw new IllegalArgumentException("Unknown farm color: " + color);
        };
    }

    private static Circle petal(double x, double y) {
        return outlined(new Circle(x, y, 4.5), Color.WHITE);
    }

    private static Circle lens(double x, double y, double radius) {
        return outlined(new Circle(x, y, radius), Color.TRANSPARENT);
    }

    private static Group birdBody(Color color) {
        Color dark = color.deriveColor(0, 1, 0.72, 1);
        Color light = color.deriveColor(0, 0.6, 1.25, 1);
        return new Group(
                outlined(path("M26 62 C4 58 -6 40 0 28 C14 32 26 44 34 56 Z"), dark),
                outlined(path("M28 58 C10 46 6 24 14 12 C26 22 32 40 38 54 Z"), light),
                outlined(new Circle(61, 14, 5), COMB),
                outlined(new Circle(69, 10, 6), COMB),
                outlined(new Circle(77, 14, 5), COMB),
                outlined(
                        path(
                                "M20 62 C26 46 44 50 52 42 C56 36 54 30 56 24 C60 12 80 12 84 26 C86"
                                        + " 38 78 44 78 56 C78 76 62 84 48 84 C32 84 20 76 20 62 Z"),
                        color),
                outlined(path("M32 60 C40 52 58 55 60 65 C54 76 38 76 32 60 Z"), dark),
                outlined(new Ellipse(82, 46, 4, 7), COMB),
                outlined(path("M81 27 L102 36 L81 42 Z"), BEAK),
                line(83, 35, 97, 36),
                eye(68, 26, 7),
                eye(80, 25, 6));
    }

    private static Group eye(double x, double y, double radius) {
        return new Group(
                outlined(new Circle(x, y, radius), Color.WHITE),
                filled(new Circle(x + radius * 0.3, y + 1, radius * 0.38), INK));
    }

    private static Line leg(double startX, double startY, double endX, double endY) {
        Line leg = line(startX, startY, endX, endY);
        leg.setStroke(BEAK.darker());
        leg.setStrokeWidth(4);
        return leg;
    }

    private static Shape foot(double x, double y) {
        SVGPath foot = path("M" + (x - 5) + " " + (y + 3) + " L" + x + " " + y + " L" + (x + 9) + " " + (y + 3));
        foot.setFill(Color.TRANSPARENT);
        foot.setStroke(BEAK.darker());
        foot.setStrokeWidth(4);
        foot.setStrokeLineCap(StrokeLineCap.ROUND);
        return foot;
    }

    private static Line speedLine(double startX, double y, double endX) {
        return line(startX, y, endX, y);
    }

    private static Line line(double startX, double startY, double endX, double endY) {
        Line line = new Line(startX, startY, endX, endY);
        line.setStroke(INK);
        line.setStrokeWidth(2);
        line.setStrokeLineCap(StrokeLineCap.ROUND);
        return line;
    }

    private static SVGPath path(String content) {
        SVGPath path = new SVGPath();
        path.setContent(content);
        return path;
    }

    private static <S extends Shape> S outlined(S shape, Color fill) {
        shape.setFill(fill);
        shape.setStroke(INK);
        shape.setStrokeWidth(2);
        return shape;
    }

    private static <S extends Shape> S filled(S shape, Color fill) {
        shape.setFill(fill);
        return shape;
    }
}
