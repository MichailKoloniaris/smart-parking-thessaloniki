package gr.smartparking;

import gr.smartparking.nav.Navigator;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * JavaFX entry point. JavaFX calls start() after it has set up the window (Stage).
 * The window has a phone-sized resolution (390×844), like the frames in Figma.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("Smart Parking Θεσσαλονίκη");
        stage.setScene(Navigator.createScene());
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
