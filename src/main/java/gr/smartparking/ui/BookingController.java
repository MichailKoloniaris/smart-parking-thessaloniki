package gr.smartparking.ui;

import gr.smartparking.data.DataStore;
import gr.smartparking.model.Money;
import gr.smartparking.model.ParkingSession;
import gr.smartparking.model.PaymentMethod;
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
    @FXML private ComboBox<PaymentMethod> paymentBox;
    @FXML private Label paymentInfoLabel;
    @FXML private Button topUpLink;

    // Ό,τι είχε γράψει ο χρήστης πριν πάει στο Πορτοφόλι για φόρτιση, ώστε να μη χαθεί
    private static Zone savedZone;
    private static String savedPlate;
    private static int savedHours;
    @FXML private Label costLabel;

    /** Καλείται αυτόματα μόλις φορτωθεί το booking.fxml. */
    @FXML
    private void initialize() {

        Zone zone = DataStore.get().getSelectedZone();

        zoneNameLabel.setText(zone.getName());
        zoneInfoLabel.setText(String.format(Locale.forLanguageTag("el-GR"),
                "Έως %d ώρες · %.2f€/ώρα", zone.getMaxHours(), zone.getPricePerHour()));

        // Τρόποι πληρωμής από το Πορτοφόλι: υπόλοιπο, οι κάρτες του χρήστη, Apple Pay.
        // Προεπιλογή: ό,τι διάλεξε την τελευταία φορά (π.χ. όταν γυρίζει από τη Σύνοψη με «Αλλαγή»).
        paymentBox.getItems().addAll(DataStore.get().getPaymentMethods());
        selectLastUsedPayment();
        paymentBox.valueProperty().addListener((obs, oldV, newV) -> updatePaymentInfo());

        oneHourButton.setSelected(true);
        if (zone == savedZone) {   // γύρισε από το Πορτοφόλι: επαναφορά της φόρμας
            plateField.setText(savedPlate);
            (savedHours == 3 ? threeHoursButton : savedHours == 2 ? twoHoursButton : oneHourButton).setSelected(true);
        }
        savedZone = null;
        twoHoursButton.setDisable(zone.getMaxHours() < 2);
        threeHoursButton.setDisable(zone.getMaxHours() < 3);

        durationGroup.selectedToggleProperty().addListener((obs, oldT, newT) -> {
            if (newT == null) {
                oldT.setSelected(true);   // να μην μένει καμία επιλογή αν ξαναπατηθεί το ίδιο
            }
            updateCost();
            updatePaymentInfo();
        });
        updateCost(); // αρχική τιμή
        updatePaymentInfo();
    }

    private void selectLastUsedPayment() {
        PaymentMethod last = DataStore.get().getPaymentMethod();
        for (PaymentMethod m : paymentBox.getItems()) {
            boolean same = m.getKind() == last.getKind()
                    && (m.getCard() == null || m.getCard() == last.getCard());
            if (same) {
                paymentBox.setValue(m);
                return;
            }
        }
        paymentBox.getSelectionModel().selectFirst();
    }

    private long costCents() {
        return Money.toCents(selectedHours() * DataStore.get().getSelectedZone().getPricePerHour());
    }

    /** Αν πληρώνει με υπόλοιπο: δείχνει πόσο έχει, ή με κόκκινο πόσα λείπουν (πριν πατήσει Συνέχεια). */
    private void updatePaymentInfo() {
        PaymentMethod method = paymentBox.getValue();
        boolean balance = method != null && method.getKind() == PaymentMethod.Kind.BALANCE;
        paymentInfoLabel.setVisible(balance);
        paymentInfoLabel.setManaged(balance);
        topUpLink.setVisible(false);
        topUpLink.setManaged(false);
        if (!balance) return;

        long have = DataStore.get().getWallet().getBalanceCents();
        long missing = costCents() - have;
        if (missing > 0) {
            paymentInfoLabel.setText("Το υπόλοιπό σου είναι " + Money.format(have) + " και λείπουν "
                    + Money.format(missing) + ". Φόρτισε το υπόλοιπο ή διάλεξε κάρτα.");
            paymentInfoLabel.getStyleClass().setAll("label", "error-text");
            topUpLink.setVisible(true);   // λύση ακριβώς δίπλα στο πρόβλημα
            topUpLink.setManaged(true);
        } else {
            paymentInfoLabel.setText("Διαθέσιμο υπόλοιπο: " + Money.format(have));
            paymentInfoLabel.getStyleClass().setAll("label", "label-secondary");
        }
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

        // Με υπόλοιπο που δεν φτάνει δεν προχωράμε (το μήνυμα φαίνεται ήδη κάτω από την πληρωμή)
        PaymentMethod method = paymentBox.getValue();
        if (method.getKind() == PaymentMethod.Kind.BALANCE
                && !DataStore.get().getWallet().canPay(costCents())) {
            paymentBox.requestFocus();
            return;
        }

        // Σωστή πινακίδα: φτιάχνουμε τη στάθμευση και πάμε στη Σύνοψη
        Zone zone = DataStore.get().getSelectedZone();
        String plate = PlateValidator.normalize(plateField.getText());
        ParkingSession session = new ParkingSession(zone, plate, selectedHours(), LocalDateTime.now());

        DataStore.get().setCurrentSession(session);
        DataStore.get().setPaymentMethod(method);
        Navigator.goTo(Screen.SUMMARY);
    }

    /** «Φόρτιση υπολοίπου →»: κρατά τη φόρμα και ανοίγει το Πορτοφόλι. */
    @FXML
    private void onTopUp() {
        savedZone = DataStore.get().getSelectedZone();
        savedPlate = plateField.getText();
        savedHours = selectedHours();
        DataStore.get().setPaymentMethod(PaymentMethod.balance());
        WalletView.open(Screen.BOOKING);
    }

    /** «← Πίσω». */
    @FXML
    private void onBack() {
        Navigator.goTo(Screen.SEARCH);
    }
}
