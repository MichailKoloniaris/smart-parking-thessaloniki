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
 * YOUR PART: the logic of the Booking screen (booking.fxml).
 *
 * The fields below are already bound to the fx:ids in booking.fxml
 * (same names = FXMLLoader fills them in automatically). Write the body where it says TODO.
 * Step-by-step instructions: Thursday 3/12 message, «Part B», steps 9-13.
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

    // Whatever the user had typed before going to the Wallet to top up, so it is not lost
    private static Zone savedZone;
    private static String savedPlate;
    private static int savedHours;
    @FXML private Label costLabel;

    /** Called automatically as soon as booking.fxml is loaded. */
    @FXML
    private void initialize() {

        Zone zone = DataStore.get().getSelectedZone();

        zoneNameLabel.setText(zone.getName());
        zoneInfoLabel.setText(String.format(Locale.forLanguageTag("el-GR"),
                "Έως %d ώρες · %.2f€/ώρα", zone.getMaxHours(), zone.getPricePerHour()));

        // Payment methods from the Wallet: balance, the user's cards, Apple Pay.
        // Default: whatever was chosen last time (e.g. when coming back from Summary via «Αλλαγή»).
        paymentBox.getItems().addAll(DataStore.get().getPaymentMethods());
        selectLastUsedPayment();
        paymentBox.valueProperty().addListener((obs, oldV, newV) -> updatePaymentInfo());

        oneHourButton.setSelected(true);
        if (zone == savedZone) {   // came back from the Wallet: restore the form
            plateField.setText(savedPlate);
            (savedHours == 3 ? threeHoursButton : savedHours == 2 ? twoHoursButton : oneHourButton).setSelected(true);
        }
        savedZone = null;
        twoHoursButton.setDisable(zone.getMaxHours() < 2);
        threeHoursButton.setDisable(zone.getMaxHours() < 3);

        durationGroup.selectedToggleProperty().addListener((obs, oldT, newT) -> {
            if (newT == null) {
                oldT.setSelected(true);   // so that clicking the same one again does not leave nothing selected
            }
            updateCost();
            updatePaymentInfo();
        });
        updateCost(); // initial value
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

    /** If paying by balance: shows how much is available, or in red how much is missing (before tapping Continue). */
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
            topUpLink.setVisible(true);   // the fix right next to the problem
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

    /** «Συνέχεια» (Continue). */
    @FXML
    private void onContinue() {
        String error = PlateValidator.validate(plateField.getText());

        if (error != null) {
            // Invalid plate: red border and message
            if (!plateField.getStyleClass().contains("error")) {
                plateField.getStyleClass().add("error");
            }
            plateErrorLabel.setText(error);
            plateErrorLabel.getStyleClass().setAll("label", "error-text");
            plateField.requestFocus();
            return;
        }

        // With an insufficient balance we don't proceed (the message is already shown below the payment)
        PaymentMethod method = paymentBox.getValue();
        if (method.getKind() == PaymentMethod.Kind.BALANCE
                && !DataStore.get().getWallet().canPay(costCents())) {
            paymentBox.requestFocus();
            return;
        }

        // Valid plate: create the parking session and go to Summary
        Zone zone = DataStore.get().getSelectedZone();
        String plate = PlateValidator.normalize(plateField.getText());
        ParkingSession session = new ParkingSession(zone, plate, selectedHours(), LocalDateTime.now());

        DataStore.get().setCurrentSession(session);
        DataStore.get().setPaymentMethod(method);
        Navigator.goTo(Screen.SUMMARY);
    }

    /** «Φόρτιση υπολοίπου →» (Top up balance): keeps the form and opens the Wallet. */
    @FXML
    private void onTopUp() {
        savedZone = DataStore.get().getSelectedZone();
        savedPlate = plateField.getText();
        savedHours = selectedHours();
        DataStore.get().setPaymentMethod(PaymentMethod.balance());
        WalletView.open(Screen.BOOKING);
    }

    /** «← Πίσω» (Back). */
    @FXML
    private void onBack() {
        Navigator.goTo(Screen.SEARCH);
    }
}
