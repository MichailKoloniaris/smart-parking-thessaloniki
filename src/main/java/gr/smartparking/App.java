package gr.smartparking;

import gr.smartparking.nav.Navigator;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Σημείο εκκίνησης της JavaFX. Η JavaFX καλεί τη start() αφού στήσει το παράθυρο (Stage).
 * Το παράθυρο έχει μέγεθος κινητού (390×844), όπως τα frames στο Figma.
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
