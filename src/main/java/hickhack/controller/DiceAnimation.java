package hickhack.controller;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Point3D;
import javafx.scene.AmbientLight;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.PerspectiveCamera;
import javafx.scene.PointLight;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SnapshotParameters;
import javafx.scene.SubScene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.MeshView;
import javafx.scene.shape.TriangleMesh;
import javafx.scene.shape.VertexFormat;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;
import javafx.util.Duration;

/**
 * Shows a rolling 3D die that always stops on the value given by the engine.
 *
 * <p>The die turns by a fixed number of full rotations, so the animation uses no randomness. It runs
 * on a JavaFX timeline and never blocks the application thread.
 */
public final class DiceAnimation {

    private static final int FACE_COUNT = 6;
    private static final double VIEW_SIZE = 150;
    private static final double HALF_SIZE = 34;
    private static final double CORNER_RADIUS = 5;
    private static final double BALL_RADIUS = HALF_SIZE * 1.36;
    /** The number of mesh cells along one edge. */
    private static final int GRID = 64;
    private static final double TEXTURE_SIZE = 256;
    private static final double CAMERA_DISTANCE = 270;
    private static final double HOP_HEIGHT = 18;
    private static final Duration ROLL = Duration.millis(1150);

    /** The pips of each face on a 3 by 3 grid, read row by row. */
    private static final String[] PIPS = {
        "000010000", "100000001", "100010001", "101000101", "101010101", "101101101"
    };

    /** The turn around the x and y axes that brings each face to the front. */
    private static final double[][] TURNS = {{0, 0}, {90, 0}, {0, 90}, {0, -90}, {-90, 0}, {0, 180}};

    private final Group cube = new Group();
    private final Rotate turnX = new Rotate(0, Rotate.X_AXIS);
    private final Rotate turnY = new Rotate(0, Rotate.Y_AXIS);
    private final SubScene view;
    private Timeline timeline;
    private int face;

    /** Creates a die that shows one pip. */
    public DiceAnimation() {
        for (int value = 1; value <= FACE_COUNT; value++) {
            cube.getChildren().add(createFace(value));
        }
        // A small fixed tilt keeps the top and one side visible when the die rests.
        cube.getTransforms()
                .addAll(
                        new Rotate(24, Rotate.X_AXIS),
                        new Rotate(26, Rotate.Y_AXIS),
                        turnX,
                        turnY);

        PointLight lamp = new PointLight(Color.gray(0.75));
        lamp.getTransforms().add(new Translate(-130, -220, -260));
        Group world = new Group(cube, lamp, new AmbientLight(Color.gray(0.5)));

        PerspectiveCamera camera = new PerspectiveCamera(true);
        camera.setTranslateZ(-CAMERA_DISTANCE);
        camera.setFarClip(CAMERA_DISTANCE * 3);
        view = new SubScene(world, VIEW_SIZE, VIEW_SIZE, true, SceneAntialiasing.BALANCED);
        view.setFill(Color.TRANSPARENT);
        view.setCamera(camera);
        view.getStyleClass().add("die");
        showFace(1);
    }

    /** Returns the node to place on the screen. */
    public Node getView() {
        return view;
    }

    /** Returns the face currently shown, or the result while the die is still rolling. */
    public int getFace() {
        return face;
    }

    /**
     * Plays the animation.
     *
     * @param result the die value decided by the engine, from 1 to 6
     * @param onFinished runs after the die has stopped on the result
     */
    public void play(int result, Runnable onFinished) {
        requireValid(result);
        stop();
        double startX = turnX.getAngle() % 360;
        double startY = turnY.getAngle() % 360;
        setFace(result);
        double[] target = TURNS[result - 1];
        timeline =
                new Timeline(
                        new KeyFrame(
                                Duration.ZERO,
                                new KeyValue(turnX.angleProperty(), startX),
                                new KeyValue(turnY.angleProperty(), startY)),
                        hop(0.25, -HOP_HEIGHT, Interpolator.EASE_OUT),
                        hop(0.5, 0, Interpolator.EASE_IN),
                        hop(0.65, -HOP_HEIGHT / 3, Interpolator.EASE_OUT),
                        hop(0.8, 0, Interpolator.EASE_IN),
                        new KeyFrame(
                                ROLL,
                                new KeyValue(
                                        turnX.angleProperty(), target[0] + 720, Interpolator.EASE_OUT),
                                new KeyValue(
                                        turnY.angleProperty(), target[1] + 1080, Interpolator.EASE_OUT)));
        timeline.setOnFinished(event -> onFinished.run());
        timeline.play();
    }

    /** Stops the animation without running its finish action. */
    public void stop() {
        if (timeline != null) {
            timeline.stop();
        }
        cube.setTranslateY(0);
    }

    /** Shows a face without animation. */
    void showFace(int value) {
        requireValid(value);
        setFace(value);
        turnX.setAngle(TURNS[value - 1][0]);
        turnY.setAngle(TURNS[value - 1][1]);
    }

    private void setFace(int value) {
        face = value;
        view.setAccessibleText("Die: " + value);
    }

    private static void requireValid(int value) {
        if (value < 1 || value > FACE_COUNT) {
            throw new IllegalArgumentException("Invalid die value: " + value);
        }
    }

    private KeyFrame hop(double progress, double y, Interpolator curve) {
        return new KeyFrame(
                ROLL.multiply(progress), new KeyValue(cube.translateYProperty(), y, curve));
    }

    private static MeshView createFace(int value) {
        PhongMaterial material = new PhongMaterial();
        material.setDiffuseMap(texture(value));
        material.setSpecularColor(Color.gray(0.18));
        material.setSpecularPower(20);

        MeshView side = new MeshView(roundedSide());
        side.setMaterial(material);
        // Undo the turn that brings this face to the front.
        double[] turn = TURNS[value - 1];
        side.getTransforms()
                .addAll(
                        new Rotate(-turn[1], Rotate.Y_AXIS),
                        new Rotate(-turn[0], Rotate.X_AXIS));
        return side;
    }

    /**
     * Creates the front side of a cube with round edges and corners.
     *
     * <p>Every grid point is pulled onto a ball that rolls along the inside of the cube's edges. The
     * ball also gives the exact normal, so neighbouring sides join without a visible seam.
     */
    private static TriangleMesh roundedSide() {
        TriangleMesh mesh = new TriangleMesh(VertexFormat.POINT_NORMAL_TEXCOORD);
        double inner = HALF_SIZE - CORNER_RADIUS;
        for (int row = 0; row <= GRID; row++) {
            for (int column = 0; column <= GRID; column++) {
                double x = HALF_SIZE * (2.0 * column / GRID - 1);
                double y = HALF_SIZE * (2.0 * row / GRID - 1);
                Point3D center =
                        new Point3D(
                                Math.clamp(x, -inner, inner), Math.clamp(y, -inner, inner), -inner);
                Point3D normal = new Point3D(x, y, -HALF_SIZE).subtract(center).normalize();
                Point3D point = center.add(normal.multiply(CORNER_RADIUS));
                if (point.magnitude() > BALL_RADIUS) {
                    // Like a real wooden die, the corners are also ground down to a ball.
                    normal = point.normalize();
                    point = normal.multiply(BALL_RADIUS);
                }
                mesh.getPoints()
                        .addAll((float) point.getX(), (float) point.getY(), (float) point.getZ());
                mesh.getNormals()
                        .addAll((float) normal.getX(), (float) normal.getY(), (float) normal.getZ());
                mesh.getTexCoords().addAll((float) column / GRID, (float) row / GRID);
            }
        }
        for (int row = 0; row < GRID; row++) {
            for (int column = 0; column < GRID; column++) {
                int a = row * (GRID + 1) + column;
                int b = a + 1;
                int c = a + GRID + 1;
                int d = c + 1;
                mesh.getFaces().addAll(a, a, a, c, c, c, d, d, d, a, a, a, d, d, d, b, b, b);
            }
        }
        return mesh;
    }

    /** Paints pale wood with fine fibres. The pattern is the same in every game. */
    private static Image wood(int side) {
        int size = (int) TEXTURE_SIZE;
        WritableImage image = new WritableImage(size, size);
        Color light = Color.web("#ecd2a6");
        Color dark = Color.web("#b98a55");
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                // The fibres run slightly slanted across each side.
                double across = x + y * 0.22 + side * 91;
                double along = y - x * 0.22 + side * 57;
                double tone =
                        0.30 * noise(across / 46, along / 210)
                                + 0.30 * noise(across / 7, along / 90)
                                + 0.28 * noise(across / 2.2, along / 20);
                double fleck = noise(across / 2.6 + 400, along / 13);
                if (fleck > 0.78) {
                    tone += (fleck - 0.78) * 1.5;
                }
                image.getPixelWriter().setColor(x, y, light.interpolate(dark, Math.min(1, tone)));
            }
        }
        return image;
    }

    /** Returns smooth noise from 0 to 1 that depends only on the position. */
    private static double noise(double x, double y) {
        double left = Math.floor(x);
        double top = Math.floor(y);
        double blendX = smooth(x - left);
        double blendY = smooth(y - top);
        double upper = mix(hash(left, top), hash(left + 1, top), blendX);
        double lower = mix(hash(left, top + 1), hash(left + 1, top + 1), blendX);
        return mix(upper, lower, blendY);
    }

    private static double hash(double x, double y) {
        double value = Math.sin(x * 127.1 + y * 311.7) * 43758.5453;
        return value - Math.floor(value);
    }

    private static double smooth(double value) {
        return value * value * (3 - 2 * value);
    }

    private static double mix(double first, double second, double amount) {
        return first + (second - first) * amount;
    }

    private static Image texture(int value) {
        Canvas canvas = new Canvas(TEXTURE_SIZE, TEXTURE_SIZE);
        GraphicsContext pen = canvas.getGraphicsContext2D();
        pen.drawImage(wood(value), 0, 0);
        double radius = value == 1 ? 27 : 21;
        for (int i = 0; i < PIPS[value - 1].length(); i++) {
            if (PIPS[value - 1].charAt(i) == '1') {
                double x = TEXTURE_SIZE * (0.3 + 0.2 * (i % 3));
                double y = TEXTURE_SIZE * (0.3 + 0.2 * (i / 3));
                // Painted black pips with a worn pale rim and a soft shine.
                pen.setFill(Color.web("#f8e8c8", 0.8));
                pen.fillOval(x - radius - 1.5, y - radius - 1, radius * 2 + 3, radius * 2 + 4);
                pen.setFill(Color.web("#14110f"));
                pen.fillOval(x - radius, y - radius, radius * 2, radius * 2);
                pen.setFill(Color.web("#6b625a", 0.45));
                pen.fillOval(x - radius * 0.55, y - radius * 0.65, radius * 0.7, radius * 0.45);
            }
        }
        return canvas.snapshot(new SnapshotParameters(), null);
    }
}
