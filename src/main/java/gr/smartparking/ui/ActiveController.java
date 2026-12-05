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
 * Η λογική της οθόνης Ενεργής στάθμευσης (active.fxml): αντίστροφη μέτρηση,
 * παράταση κατά 1 ώρα και λήξη με παράθυρο επιβεβαίωσης.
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
        // Ποιο κουτί φαίνεται: με ή χωρίς ενεργή στάθμευση
        session = DataStore.get().getCurrentSession();
        boolean hasSession = session != null && session.isActive();
        activeBox.setVisible(hasSession);
        activeBox.setManaged(hasSession);   // managed=false: δεν πιάνει καθόλου χώρο
        emptyBox.setVisible(!hasSession);
        emptyBox.setManaged(!hasSession);
        if (!hasSession) return;

        zonePlateLabel.setText(session.getZone().getName() + " · " + session.getPlate());

        refresh();

        // Αντίστροφη μέτρηση: καλεί refresh() κάθε 1 δευτερόλεπτο, στο UI thread
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> refresh()));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();

        // Σταματά όταν φύγει η οθόνη (π.χ. άλλο tab), αλλιώς θα έτρεχε για πάντα
        activeBox.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) timeline.stop();
        });
    }

    /** Ενημερώνει χρόνο, ώρα λήξης, banner και κουμπί παράτασης. */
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
        extendButton.setDisable(!session.canExtend(1));   // στο όριο ωρών της ζώνης
    }

    @FXML
    private void onExtend() {
        try {
            if (!session.canExtend(1)) {
                session.extend(1);   // πετάει IllegalStateException με το μήνυμα του ορίου
            }
            // Πρώτα η πληρωμή (αν είναι με υπόλοιπο και δεν φτάνει, σταματάμε εδώ χωρίς παράταση)
            DataStore.get().payForExtension(1);
            session.extend(1);
            DataStore.get().saveParkings();   // η νέα ώρα λήξης να μείνει και μετά το κλείσιμο
            showMessage("Η στάθμευση παρατάθηκε κατά 1 ώρα.", "success-text");
            refresh();
        } catch (IllegalStateException ex) {
            // π.χ. «Το όριο της ζώνης είναι 4 ώρες.» ή «Το υπόλοιπο δεν φτάνει: λείπουν 0,40€.»
            showMessage(ex.getMessage(), "error-text");
        }
    }

    @FXML
    private void onEnd() {
        // Παράθυρο στο στυλ της εφαρμογής (ConfirmDialog). Περιμένει την απάντηση: true = "Λήξη τώρα"
        boolean confirmed = ConfirmDialog.show(endButton,
                "Λήξη στάθμευσης;",
                "Η θέση θα αποδεσμευτεί και η στάθμευση θα μπει στο Ιστορικό.",
                "Λήξη τώρα", "Άκυρο");
        if (confirmed) {
            timeline.stop();
            DataStore.get().endCurrentSession();   // λήξη + Ιστορικό + αποθήκευση σε αρχείο
            Navigator.goTo(Screen.HISTORY);
        }
    }

    /** Μήνυμα κάτω από τον κύκλο, πράσινο (success-text) ή κόκκινο (error-text). */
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
