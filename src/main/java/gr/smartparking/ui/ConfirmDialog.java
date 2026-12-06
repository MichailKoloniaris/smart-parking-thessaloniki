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
 * Confirmation dialog in the app's style (instead of JavaFX's grey Alert).
 * Dims the whole screen and shows a card in the middle with a title, a message and two buttons,
 * like the modals of mobile apps.
 *
 * Usage:  if (ConfirmDialog.show(someNode, "Title", "Message", "Yes", "Cancel")) { ... }
 */
public final class ConfirmDialog {

    private ConfirmDialog() { }

    /**
     * Shows the dialog and waits for the answer (like Alert's showAndWait).
     *
     * @param owner       any node of the current screen (e.g. a button)
     * @return true if the confirm button was pressed, false on Cancel or Esc
     */
    public static boolean show(Node owner, String title, String message,
                               String confirmText, String cancelText) {
        Window ownerWindow = owner.getScene().getWindow();
        boolean[] confirmed = {false};   // an array so it can be changed from inside the lambdas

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
            HBox.setHgrow(b, Priority.ALWAYS);   // the two buttons share the width
        }

        HBox buttons = new HBox(12, cancelButton, confirmButton);

        VBox card = new VBox(12, titleLabel, messageLabel, buttons);
        card.getStyleClass().add("dialog-card");
        card.setMaxWidth(330);
        card.setMaxHeight(VBox.USE_PREF_SIZE);
        VBox.setMargin(buttons, new Insets(12, 0, 0, 0));

        // Background: a "photo" (snapshot) of the current screen, with a dark layer on top
        Scene appScene = owner.getScene();
        ImageView background = new ImageView(appScene.getRoot().snapshot(null, null));
        StackPane dim = new StackPane(card);
        dim.getStyleClass().add("dialog-overlay");
        StackPane.setAlignment(card, Pos.CENTER);
        StackPane overlay = new StackPane(background, dim);

        // Separate undecorated window, exactly on top of the app's content
        Stage stage = new Stage(StageStyle.UNDECORATED);
        stage.initOwner(ownerWindow);
        stage.initModality(Modality.WINDOW_MODAL);   // the app underneath does not accept clicks

        Scene scene = new Scene(overlay, appScene.getWidth(), appScene.getHeight());
        scene.getStylesheets().add(App.class.getResource("ui/app.css").toExternalForm());
        stage.setScene(scene);
        stage.setX(ownerWindow.getX() + appScene.getX());   // same position as the app's content
        stage.setY(ownerWindow.getY() + appScene.getY());

        cancelButton.setOnAction(e -> stage.close());
        confirmButton.setOnAction(e -> {
            confirmed[0] = true;
            stage.close();
        });
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) stage.close();
        });

        // safe default: focus starts on Cancel, so that Enter does not end the session by accident
        stage.setOnShown(e -> cancelButton.requestFocus());
        stage.showAndWait();
        return confirmed[0];
    }
}
