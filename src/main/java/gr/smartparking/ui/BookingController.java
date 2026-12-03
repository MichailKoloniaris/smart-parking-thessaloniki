package gr.smartparking.ui;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;

/**
 * ΔΙΚΟ ΣΟΥ ΚΟΜΜΑΤΙ: η λογική της οθόνης Κράτησης (booking.fxml).
 *
 * Τα πεδία παρακάτω είναι ήδη συνδεδεμένα με τα fx:id του booking.fxml
 * (ίδια ονόματα = το FXMLLoader τα γεμίζει μόνο του). Γράψε το σώμα όπου λέει TODO.
 * Οδηγίες βήμα-βήμα: μήνυμα της Πέμπτης 3/12, «Μέρος Β», βήματα 9-13.
 */
public class BookingController {

    @FXML private Label zoneNameLabel;
    @FXML private Label zoneInfoLabel;
    @FXML private TextField plateField;
    @FXML private Label plateErrorLabel;
    @FXML private ToggleGroup durationGroup;
    @FXML private ToggleButton oneHourButton;
    @FXML private ToggleButton twoHoursButton;
    @FXML private ToggleButton threeHoursButton;
    @FXML private ComboBox<String> paymentBox;
    @FXML private Label costLabel;

    /** Καλείται αυτόματα μόλις φορτωθεί το booking.fxml. */
    @FXML
    private void initialize() {
        // TODO 9: ζώνη από DataStore.get().getSelectedZone() -> zoneNameLabel / zoneInfoLabel
        // TODO 9: επιλογές πληρωμής στο paymentBox, προεπιλογή η πρώτη
        // TODO 9: 1 ώρα επιλεγμένη, απενεργοποίηση διαρκειών πάνω από zone.getMaxHours()
        // TODO 9: listener στο durationGroup.selectedToggleProperty() -> updateCost()
    }

    // TODO 10: private int selectedHours()  και  private void updateCost()

    /** «Συνέχεια». */
    @FXML
    private void onContinue() {
        // TODO 11: PlateValidator.validate(...)
        //   λάθος -> plateField κόκκινο ("error"), plateErrorLabel με το μήνυμα ("error-text"), focus
        //   σωστό -> new ParkingSession(...), DataStore.get().setCurrentSession(...),
        //            DataStore.get().setPaymentMethod(paymentBox.getValue()),
        //            Navigator.goTo(Screen.SUMMARY)
    }

    /** «← Πίσω». */
    @FXML
    private void onBack() {
        // TODO 12: Navigator.goTo(Screen.SEARCH)
    }
}
