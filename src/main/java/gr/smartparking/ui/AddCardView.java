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
 * «Νέα κάρτα» (New card) screen (opened from the Wallet). No bottom bar, like Booking: a focused task.
 *
 * Error prevention (Nielsen):
 *   - only digits are typed in the number and expiry fields; spaces / the slash are inserted automatically
 *     (4242 4242 4242 4242, 08/28), as printed on the card
 *   - the card brand (Visa, Mastercard...) appears as soon as you type the first digits
 * Error recovery: each field has its own message below it, and the first invalid field gets the focus.
 */
public final class AddCardView {

    private final TextField numberField = new TextField();
    private final TextField holderField = new TextField();
    private final TextField expiryField = new TextField();
    private final PasswordField cvvField = new PasswordField();   // the CVV is hidden, as in banking apps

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

        // --- Number: groups of 4 digits (American Express: 4-6-5) ---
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

        // --- Name ---
        holderField.setPromptText("N. PAPADOPOULOS");

        // --- Expiry MM/YY and CVV, side by side ---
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

        // A field's error message disappears as soon as the user starts correcting it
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
            // focus on the first invalid field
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
        } catch (IllegalStateException ex) {   // the same card already exists
            formError.setText(ex.getMessage());
            formError.setManaged(true);
            formError.setVisible(true);
            return;
        }
        WalletView.showMessageNextTime("Η κάρτα " + card.getLabel() + " αποθηκεύτηκε.");
        Navigator.goTo(Screen.WALLET);
    }

    /** Shows or hides a field's error. Returns true if there is no error. */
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
     * TextFormatter that keeps only digits (up to maxDigits) and rewrites them in the given format
     * (spaces or a slash). The caret stays after the same digit, even when editing in the middle.
     */
    private static TextFormatter<String> digitsFormatter(int maxDigits, Function<String, String> format) {
        return new TextFormatter<>(change -> {
            if (!change.isContentChange()) return change;
            String newText = change.getControlNewText();
            String digits = newText.replaceAll("\\D", "");
            if (digits.length() > maxDigits) return null;   // ignore the extra digits

            // How many digits there are before the caret in the new text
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
        l.setManaged(false);   // takes no space when there is no error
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
