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

/**
 * ΔΙΚΟ ΣΟΥ ΚΟΜΜΑΤΙ: η λογική της οθόνης Ενεργής στάθμευσης (active.fxml).
 * Τα πεδία είναι συνδεδεμένα με τα fx:id. Τα κομμάτια JavaFX που είναι νέα (Timeline, παράθυρο επιβεβαίωσης)
 * είναι έτοιμα. Γράψε ό,τι λέει TODO (οδηγίες: μήνυμα Παρασκευής 4/12, Μέρος Β).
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

        // TODO 2: zonePlateLabel = "όνομα ζώνης · πινακίδα"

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
        // TODO 4: αν left <= 0 -> "0:00:00" + μήνυμα λήξης στο messageLabel
        //         αλλιώς timerLabel σε μορφή Η:ΛΛ:ΔΔ (toHours, toMinutesPart, toSecondsPart)
        // TODO 4: endTimeLabel, bannerLabel (με session.getEnd().format(TIME))
        // TODO 4: extendButton: κείμενο με την τιμή της ζώνης, disable αν !session.canExtend(1)
    }


    @FXML
    private void onExtend() {
        // TODO 5: session.extend(1) σε try/catch(IllegalStateException)
        //   επιτυχία -> messageLabel "Η στάθμευση παρατάθηκε κατά 1 ώρα." (success-text), refresh()
        //   αποτυχία -> messageLabel ex.getMessage() (error-text)
    }

    @FXML
    private void onEnd() {
        // Παράθυρο στο στυλ της εφαρμογής (ConfirmDialog). Περιμένει την απάντηση: true = "Λήξη τώρα"
        boolean confirmed = ConfirmDialog.show(endButton,
                "Λήξη στάθμευσης;",
                "Η θέση θα αποδεσμευτεί και η στάθμευση θα μπει στο Ιστορικό.",
                "Λήξη τώρα", "Άκυρο");
        if (confirmed) {
            // TODO 6: timeline.stop(), session.end(),
            //         DataStore.get().getHistory().add(session),
            //         DataStore.get().setCurrentSession(null),
            //         Navigator.goTo(Screen.HISTORY)
        }
    }

    @FXML
    private void onGoToSearch() {
        Navigator.goTo(Screen.SEARCH);
    }
}
