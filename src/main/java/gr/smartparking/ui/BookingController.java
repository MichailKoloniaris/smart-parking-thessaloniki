package gr.smartparking.ui;

import gr.smartparking.data.DataStore;
import gr.smartparking.model.ParkingSession;
import gr.smartparking.model.PlateValidator;
import gr.smartparking.model.Zone;
import gr.smartparking.nav.Navigator;
import gr.smartparking.nav.Screen;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDateTime;
import java.util.Locale;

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

        Zone zone = DataStore.get().getSelectedZone();

        zoneNameLabel.setText(zone.getName());
        zoneInfoLabel.setText(String.format(Locale.forLanguageTag("el-GR"),
                "Έως %d ώρες · %.2f€/ώρα", zone.getMaxHours(), zone.getPricePerHour()));

        paymentBox.getItems().addAll("Κάρτα •••• 4821", "Apple Pay", "Υπόλοιπο λογαριασμού");
        paymentBox.getSelectionModel().selectFirst();

        oneHourButton.setSelected(true);
        twoHoursButton.setDisable(zone.getMaxHours() < 2);
        threeHoursButton.setDisable(zone.getMaxHours() < 3);

        durationGroup.selectedToggleProperty().addListener((obs, oldT, newT) -> {
            if (newT == null) {
                oldT.setSelected(true);   // να μην μένει καμία επιλογή αν ξαναπατηθεί το ίδιο
            }
            updateCost();
        });
        updateCost(); // αρχική τιμή
    }

    private int selectedHours(){
        Toggle selected = durationGroup.getSelectedToggle();
        if (selected == twoHoursButton)   return 2;
        if (selected == threeHoursButton) return 3;
        return 1;
    }

    private void updateCost(){
        Zone zone = DataStore.get().getSelectedZone();
        double cost = selectedHours() * zone.getPricePerHour();
        costLabel.setText(String.format(Locale.forLanguageTag("el-GR"), "%.2f€", cost));
    }

    /** «Συνέχεια». */
    @FXML
    private void onContinue() {
        String error = PlateValidator.validate(plateField.getText());

        if (error != null) {
            // Λάθος πινακίδα: κόκκινο πλαίσιο και μήνυμα
            if (!plateField.getStyleClass().contains("error")) {
                plateField.getStyleClass().add("error");
            }
            plateErrorLabel.setText(error);
            plateErrorLabel.getStyleClass().setAll("label", "error-text");
            plateField.requestFocus();
            return;
        }

        // Σωστή πινακίδα: φτιάχνουμε τη στάθμευση και πάμε στη Σύνοψη
        Zone zone = DataStore.get().getSelectedZone();
        String plate = PlateValidator.normalize(plateField.getText());
        ParkingSession session = new ParkingSession(zone, plate, selectedHours(), LocalDateTime.now());

        DataStore.get().setCurrentSession(session);
        DataStore.get().setPaymentMethod(paymentBox.getValue());
        Navigator.goTo(Screen.SUMMARY);
    }

    /** «← Πίσω». */
    @FXML
    private void onBack() {
        Navigator.goTo(Screen.SEARCH);
    }
}
