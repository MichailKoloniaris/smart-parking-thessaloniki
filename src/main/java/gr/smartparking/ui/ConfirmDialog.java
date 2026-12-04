package gr.smartparking.ui;

import gr.smartparking.App;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

/**
 * Παράθυρο επιβεβαίωσης στο στυλ της εφαρμογής (αντί για το γκρι Alert της JavaFX).
 * Σκουραίνει όλη την οθόνη και δείχνει στη μέση μια κάρτα με τίτλο, μήνυμα και δύο κουμπιά,
 * όπως τα modal των εφαρμογών κινητού.
 *
 * Χρήση:  if (ConfirmDialog.show(κάποιοNode, "Τίτλος", "Μήνυμα", "Ναι", "Άκυρο")) { ... }
 */
public final class ConfirmDialog {

    private ConfirmDialog() { }

    /**
     * Δείχνει το παράθυρο και περιμένει την απάντηση (όπως το showAndWait του Alert).
     *
     * @param owner       οποιοδήποτε στοιχείο της τρέχουσας οθόνης (π.χ. ένα κουμπί)
     * @return true αν πατήθηκε το κουμπί επιβεβαίωσης, false αν Άκυρο ή Esc
     */
    public static boolean show(Node owner, String title, String message,
                               String confirmText, String cancelText) {
        Window ownerWindow = owner.getScene().getWindow();
        boolean[] confirmed = {false};   // πίνακας ώστε να αλλάζει μέσα από τα lambdas

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("heading");
        titleLabel.setWrapText(true);

        Label messageLabel = new Label(message);
        messageLabel.getStyleClass().add("dialog-message");
        messageLabel.setWrapText(true);

        Button cancelButton = new Button(cancelText);
        cancelButton.getStyleClass().add("secondary");
        Button confirmButton = new Button(confirmText);
        confirmButton.getStyleClass().add("primary");
        for (Button b : new Button[]{cancelButton, confirmButton}) {
            b.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(b, Priority.ALWAYS);   // τα δύο κουμπιά μοιράζονται το πλάτος
        }

        HBox buttons = new HBox(12, cancelButton, confirmButton);

        VBox card = new VBox(12, titleLabel, messageLabel, buttons);
        card.getStyleClass().add("dialog-card");
        card.setMaxWidth(330);
        card.setMaxHeight(VBox.USE_PREF_SIZE);
        VBox.setMargin(buttons, new Insets(12, 0, 0, 0));

        // Φόντο: "φωτογραφία" (snapshot) της τρέχουσας οθόνης, με σκούρο στρώμα από πάνω
        Scene appScene = owner.getScene();
        ImageView background = new ImageView(appScene.getRoot().snapshot(null, null));
        StackPane dim = new StackPane(card);
        dim.getStyleClass().add("dialog-overlay");
        StackPane.setAlignment(card, Pos.CENTER);
        StackPane overlay = new StackPane(background, dim);

        // Ξεχωριστό παράθυρο χωρίς πλαίσιο, ακριβώς πάνω από το περιεχόμενο της εφαρμογής
        Stage stage = new Stage(StageStyle.UNDECORATED);
        stage.initOwner(ownerWindow);
        stage.initModality(Modality.WINDOW_MODAL);   // η εφαρμογή από κάτω δεν δέχεται κλικ

        Scene scene = new Scene(overlay, appScene.getWidth(), appScene.getHeight());
        scene.getStylesheets().add(App.class.getResource("ui/app.css").toExternalForm());
        stage.setScene(scene);
        stage.setX(ownerWindow.getX() + appScene.getX());   // ίδια θέση με το περιεχόμενο της εφαρμογής
        stage.setY(ownerWindow.getY() + appScene.getY());

        cancelButton.setOnAction(e -> stage.close());
        confirmButton.setOnAction(e -> {
            confirmed[0] = true;
            stage.close();
        });
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) stage.close();
        });

        // ασφαλής επιλογή: το focus ξεκινά στο Άκυρο, ώστε το Enter να μη λήγει κατά λάθος
        stage.setOnShown(e -> cancelButton.requestFocus());
        stage.showAndWait();
        return confirmed[0];
    }
}
