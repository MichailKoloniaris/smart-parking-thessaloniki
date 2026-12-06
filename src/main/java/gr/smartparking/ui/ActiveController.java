package gr.smartparking.ui;

import gr.smartparking.data.DataStore;
import gr.smartparking.model.ParkingSession;
import gr.smartparking.nav.Navigator;
import gr.smartparking.nav.Screen;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Logic of the Active parking screen (active.fxml): countdown,
 * extension by 1 hour and ending with a confirmation dialog.
 */
public class ActiveController {

    @FXML private VBox activeBox;
    @FXML private VBox emptyBox;
    @FXML private Label bannerLabel;
    @FXML private Label zonePlateLabel;
    @FXML private Label timerLabel;
    @FXML private Label endTimeLabel;
    @FXML private Label messageLabel;
    @FXML private Button extendButton;
    @FXML private Button endButton;

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private ParkingSession session;
    private Timeline timeline;

    @FXML
    private void initialize() {
        // Which box is shown: with or without an active session
        session = DataStore.get().getCurrentSession();
        boolean hasSession = session != null && session.isActive();
        activeBox.setVisible(hasSession);
        activeBox.setManaged(hasSession);   // managed=false: takes up no space at all
        emptyBox.setVisible(!hasSession);
        emptyBox.setManaged(!hasSession);
        if (!hasSession) return;

        zonePlateLabel.setText(session.getZone().getName() + " · " + session.getPlate());

        refresh();

        // Countdown: calls refresh() every 1 second, on the UI thread
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> refresh()));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();

        // Stops when the screen goes away (e.g. another tab), otherwise it would run forever
        activeBox.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) timeline.stop();
        });
    }

    /** Updates the remaining time, end time, banner and extend button. */
    private void refresh() {
        java.time.Duration left = java.time.Duration.between(LocalDateTime.now(), session.getEnd());
        String endTime = session.getEnd().format(TIME);
        if (left.isNegative() || left.isZero()) {
            timerLabel.setText("0:00:00");
            bannerLabel.setText("Ο χρόνος στάθμευσης έληξε στις " + endTime + ".");
            showMessage("Η στάθμευση έληξε. Κάνε παράταση ή λήξη.", "error-text");
        } else {
            timerLabel.setText(String.format("%d:%02d:%02d",
                    left.toHours(), left.toMinutesPart(), left.toSecondsPart()));
            bannerLabel.setText("✓ Η στάθμευσή σου είναι ενεργή έως " + endTime + ".");
        }
        endTimeLabel.setText("Λήξη " + endTime);

        extendButton.setText(String.format(Locale.forLanguageTag("el"),
                "Παράταση +1 ώρα · %.2f€", session.getZone().getPricePerHour()));
        extendButton.setDisable(!session.canExtend(1));   // at the zone's hour limit
    }

    @FXML
    private void onExtend() {
        try {
            if (!session.canExtend(1)) {
                session.extend(1);   // throws IllegalStateException with the limit message
            }
            // Payment first (if paying by balance and it is not enough, we stop here without extending)
            DataStore.get().payForExtension(1);
            session.extend(1);
            DataStore.get().saveParkings();   // so the new end time persists after the app is closed
            showMessage("Η στάθμευση παρατάθηκε κατά 1 ώρα.", "success-text");
            refresh();
        } catch (IllegalStateException ex) {
            // e.g. «Το όριο της ζώνης είναι 4 ώρες.» or «Το υπόλοιπο δεν φτάνει: λείπουν 0,40€.»
            showMessage(ex.getMessage(), "error-text");
        }
    }

    @FXML
    private void onEnd() {
        // Dialog in the app's style (ConfirmDialog). Waits for the answer: true = "Λήξη τώρα" (End now)
        boolean confirmed = ConfirmDialog.show(endButton,
                "Λήξη στάθμευσης;",
                "Η θέση θα αποδεσμευτεί και η στάθμευση θα μπει στο Ιστορικό.",
                "Λήξη τώρα", "Άκυρο");
        if (confirmed) {
            timeline.stop();
            DataStore.get().endCurrentSession();   // end + History + save to file
            Navigator.goTo(Screen.HISTORY);
        }
    }

    /** Message below the circle, green (success-text) or red (error-text). */
    private void showMessage(String text, String styleClass) {
        messageLabel.setText(text);
        messageLabel.getStyleClass().removeAll("success-text", "error-text");
        messageLabel.getStyleClass().add(styleClass);
    }

    @FXML
    private void onGoToSearch() {
        Navigator.goTo(Screen.SEARCH);
    }
}
