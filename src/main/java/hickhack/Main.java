package hickhack;

import hickhack.controller.ScreenNavigator;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * JavaFX application entry point for Hick Hack — Digital Edition.
 *
 * <p>HHD-007: opens the application window and delegates navigation to
 * {@link ScreenNavigator} (HHD-008). Screens, styles and the icon load from
 * classpath resources under {@code /hickhack/resources/}.</p>
 */
public class Main extends Application {

    @Override
    public void start(Stage stage) {
        new ScreenNavigator(stage).showBegin();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
