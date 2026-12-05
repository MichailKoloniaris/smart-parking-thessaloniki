package gr.smartparking.ui;

import gr.smartparking.data.DataStore;
import gr.smartparking.model.CardBrand;
import gr.smartparking.model.CardValidator;
import gr.smartparking.model.PaymentCard;
import gr.smartparking.nav.Navigator;
import gr.smartparking.nav.Screen;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.YearMonth;
import java.util.function.Function;

/**
 * Οθόνη «Νέα κάρτα» (από το Πορτοφόλι). Χωρίς κάτω μπάρα, όπως η Κράτηση: εστιασμένη εργασία.
 *
 * Πρόληψη λαθών (Nielsen):
 *   - στον αριθμό και στη λήξη γράφονται μόνο ψηφία, και τα κενά/η κάθετος μπαίνουν μόνα τους
 *     (4242 4242 4242 4242, 08/28), όπως είναι τυπωμένα στην κάρτα
 *   - το είδος της κάρτας (Visa, Mastercard...) φαίνεται αμέσως μόλις γράψεις τα πρώτα ψηφία
 * Ανάκαμψη από λάθη: κάθε πεδίο έχει το δικό του μήνυμα από κάτω, και το πρώτο λάθος πεδίο παίρνει το focus.
 */
public final class AddCardView {

    private final TextField numberField = new TextField();
    private final TextField holderField = new TextField();
    private final TextField expiryField = new TextField();
    private final PasswordField cvvField = new PasswordField();   // το CVV δεν φαίνεται, όπως στις τράπεζες

    private final Label numberError = errorLabel();
    private final Label holderError = errorLabel();
    private final Label expiryError = errorLabel();
    private final Label cvvError = errorLabel();
    private final Label brandLabel = new Label();
    private final Label formError = errorLabel();

    private AddCardView() { }

    public static Parent create() {
        return new AddCardView().build();
    }

    private Parent build() {
        Button back = new Button("← Πίσω");
        back.getStyleClass().add("link");
        back.setOnAction(e -> Navigator.goTo(Screen.WALLET));

        Label title = new Label("Νέα κάρτα");
        title.getStyleClass().add("title");

        // --- Αριθμός: ομάδες των 4 ψηφίων (American Express: 4-6-5) ---
        numberField.setPromptText("1234 5678 9012 3456");
        numberField.setTextFormatter(digitsFormatter(19, AddCardView::groupCardNumber));
        brandLabel.getStyleClass().add("label-secondary");
        numberField.textProperty().addListener((obs, o, n) -> {
            String digits = CardValidator.digitsOf(n);
            CardBrand brand = CardBrand.detect(digits);
            brandLabel.setText(digits.length() < 2 || brand == CardBrand.OTHER ? "" : brand.displayName());
            cvvField.setPromptText(brand.cvvLength() == 4 ? "4 ψηφία" : "3 ψηφία");
        });
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label numberLabel = new Label("Αριθμός κάρτας");
        numberLabel.setLabelFor(numberField);
        HBox numberHeader = new HBox(numberLabel, spacer, brandLabel);
        numberHeader.setAlignment(Pos.BASELINE_LEFT);

        // --- Όνομα ---
        holderField.setPromptText("N. PAPADOPOULOS");

        // --- Λήξη ΜΜ/ΕΕ και CVV, δίπλα-δίπλα ---
        expiryField.setPromptText("ΜΜ/ΕΕ");
        expiryField.setTextFormatter(digitsFormatter(4,
                d -> d.length() <= 2 ? d : d.substring(0, 2) + "/" + d.substring(2)));
        cvvField.setPromptText("3 ψηφία");
        cvvField.setTextFormatter(new TextFormatter<String>(c ->
                c.getControlNewText().matches("\\d{0,4}") ? c : null));

        VBox expiryBox = new VBox(6, label("Λήξη", expiryField), expiryField, expiryError);
        VBox cvvBox = new VBox(6, label("CVV", cvvField), cvvField, cvvError);
        HBox.setHgrow(expiryBox, Priority.ALWAYS);
        HBox.setHgrow(cvvBox, Priority.ALWAYS);
        expiryBox.setPrefWidth(0);
        cvvBox.setPrefWidth(0);
        HBox expiryCvv = new HBox(12, expiryBox, cvvBox);

        // Το μήνυμα λάθους ενός πεδίου σβήνει μόλις ο χρήστης αρχίσει να το διορθώνει
        clearOnEdit(numberField, numberError);
        clearOnEdit(holderField, holderError);
        clearOnEdit(expiryField, expiryError);
        clearOnEdit(cvvField, cvvError);

        Label note = new Label("Προσομοίωση: δεν γίνεται χρέωση. Κάρτα για δοκιμή: 4242 4242 4242 4242.");
        note.setWrapText(true);
        note.getStyleClass().add("label-secondary");

        Region push = new Region();
        VBox.setVgrow(push, Priority.ALWAYS);

        Button save = new Button("Αποθήκευση κάρτας");
        save.getStyleClass().add("primary");
        save.setMaxWidth(Double.MAX_VALUE);
        save.setDefaultButton(true);
        save.setOnAction(e -> onSave());

        VBox root = new VBox(6,
                back, title,
                gap(numberHeader), numberField, numberError,
                gap(label("Όνομα κατόχου", holderField)), holderField, holderError,
                gap(expiryCvv),
                note, push, formError, save);
        root.setPadding(new Insets(28, 16, 24, 16));
        root.getStyleClass().add("screen");
        return root;
    }

    private void onSave() {
        String number = numberField.getText();
        boolean ok = check(numberField, numberError, CardValidator.validateNumber(number));
        ok &= check(holderField, holderError, CardValidator.validateHolder(holderField.getText()));
        ok &= check(expiryField, expiryError, CardValidator.validateExpiry(expiryField.getText(), YearMonth.now()));
        ok &= check(cvvField, cvvError, CardValidator.validateCvv(cvvField.getText(), number));
        if (!ok) {
            // focus στο πρώτο πεδίο με λάθος
            for (TextField f : new TextField[]{numberField, holderField, expiryField, cvvField}) {
                if (f.getStyleClass().contains("error")) {
                    f.requestFocus();
                    break;
                }
            }
            return;
        }

        PaymentCard card = CardValidator.toCard(number, expiryField.getText(), holderField.getText());
        try {
            DataStore.get().getWallet().addCard(card);
        } catch (IllegalStateException ex) {   // ίδια κάρτα υπάρχει ήδη
            formError.setText(ex.getMessage());
            formError.setManaged(true);
            formError.setVisible(true);
            return;
        }
        WalletView.showMessageNextTime("Η κάρτα " + card.getLabel() + " αποθηκεύτηκε.");
        Navigator.goTo(Screen.WALLET);
    }

    /** Δείχνει ή κρύβει το λάθος ενός πεδίου. Επιστρέφει true αν δεν υπάρχει λάθος. */
    private static boolean check(TextField field, Label errorLabel, String error) {
        field.getStyleClass().remove("error");
        if (error == null) {
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
            return true;
        }
        field.getStyleClass().add("error");
        errorLabel.setText(error);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
        return false;
    }

    private static void clearOnEdit(TextField field, Label errorLabel) {
        field.textProperty().addListener((obs, o, n) -> {
            field.getStyleClass().remove("error");
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
        });
    }

    /** "4242424242424242" -> "4242 4242 4242 4242", Amex "378282246310005" -> "3782 822463 10005" */
    static String groupCardNumber(String digits) {
        int[] groups = CardBrand.detect(digits) == CardBrand.AMEX ? new int[]{4, 6, 5} : new int[]{4, 4, 4, 4, 3};
        StringBuilder sb = new StringBuilder();
        int i = 0;
        for (int g : groups) {
            if (i >= digits.length()) break;
            if (sb.length() > 0) sb.append(' ');
            int end = Math.min(i + g, digits.length());
            sb.append(digits, i, end);
            i = end;
        }
        return sb.toString();
    }

    /**
     * TextFormatter που κρατά μόνο ψηφία (έως maxDigits) και τα ξαναγράφει με τη μορφή του format
     * (κενά ή κάθετο). Ο κέρσορας μένει μετά από το ίδιο ψηφίο, ακόμα κι αν διορθώνεις στη μέση.
     */
    private static TextFormatter<String> digitsFormatter(int maxDigits, Function<String, String> format) {
        return new TextFormatter<>(change -> {
            if (!change.isContentChange()) return change;
            String newText = change.getControlNewText();
            String digits = newText.replaceAll("\\D", "");
            if (digits.length() > maxDigits) return null;   // αγνοούμε τα επιπλέον ψηφία

            // Πόσα ψηφία υπάρχουν πριν από τον κέρσορα στο νέο κείμενο
            int caret = Math.min(change.getControlNewText().length(), change.getCaretPosition());
            int digitsBeforeCaret = newText.substring(0, caret).replaceAll("\\D", "").length();

            String formatted = format.apply(digits);
            int pos = 0, seen = 0;
            while (pos < formatted.length() && seen < digitsBeforeCaret) {
                if (Character.isDigit(formatted.charAt(pos))) seen++;
                pos++;
            }
            change.setRange(0, change.getControlText().length());
            change.setText(formatted);
            change.setCaretPosition(pos);
            change.setAnchor(pos);
            return change;
        });
    }

    private static Label errorLabel() {
        Label l = new Label();
        l.setWrapText(true);
        l.getStyleClass().add("error-text");
        l.setVisible(false);
        l.setManaged(false);   // δεν πιάνει χώρο όταν δεν υπάρχει λάθος
        return l;
    }

    private static Label label(String text, Control field) {
        Label l = new Label(text);
        l.setLabelFor(field);
        return l;
    }

    private static <T extends Region> T gap(T node) {
        VBox.setMargin(node, new Insets(10, 0, 0, 0));
        return node;
    }
}
