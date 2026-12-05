package gr.smartparking.ui;

import gr.smartparking.data.DataStore;
import gr.smartparking.model.Money;
import gr.smartparking.model.PaymentCard;
import gr.smartparking.model.PaymentMethod;
import gr.smartparking.model.Wallet;
import gr.smartparking.model.WalletTransaction;
import gr.smartparking.nav.Navigator;
import gr.smartparking.nav.Screen;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Οθόνη Πορτοφόλι: υπόλοιπο, φόρτιση υπολοίπου, αποθηκευμένες κάρτες, τελευταίες κινήσεις.
 *
 * Φόρτιση: ο χρήστης διαλέγει ποσό (μεγάλα κουμπιά, όχι πληκτρολόγηση: λιγότερα λάθη)
 * και πηγή (Apple Pay ή μία κάρτα του). Πριν τη χρέωση ζητείται επιβεβαίωση.
 * Όλα είναι προσομοίωση: δεν γίνεται καμία πραγματική χρέωση.
 * Φτιάχνεται από κώδικα (όπως η Αναζήτηση), γιατί οι κάρτες και οι κινήσεις είναι δυναμικές.
 */
public final class WalletView {

    private static final Locale GREEK = Locale.forLanguageTag("el");
    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("EEE d/M, HH:mm", GREEK);
    private static final long[] AMOUNTS = {500, 1000, 2000, 5000};   // σε λεπτά
    private static final int SHOWN_TRANSACTIONS = 5;

    /** Μήνυμα επιτυχίας για την επόμενη φορά που θα φανεί η οθόνη (π.χ. «Η κάρτα προστέθηκε»). */
    private static String flash;
    private static long lastAmount = 1000;
    /** Πού γυρίζει το «← Πίσω» (Αναζήτηση ή Κράτηση, ανάλογα από πού ήρθε ο χρήστης). */
    private static Screen returnTo = Screen.SEARCH;

    private final Wallet wallet = DataStore.get().getWallet();
    private final ToggleGroup amountGroup = new ToggleGroup();
    private final ComboBox<PaymentMethod> sourceBox = new ComboBox<>();
    private final Button topUpButton = new Button();

    private WalletView() { }

    public static Parent create() {
        return new WalletView().build();
    }

    /** Ανοίγει το Πορτοφόλι· το «← Πίσω» θα γυρίσει στην οθόνη from. */
    public static void open(Screen from) {
        returnTo = from;
        Navigator.goTo(Screen.WALLET);
    }

    /** Το καλούν άλλες οθόνες πριν έρθουν εδώ, ώστε ο χρήστης να δει επιβεβαίωση. */
    public static void showMessageNextTime(String message) {
        flash = message;
    }

    private Parent build() {
        Button back = new Button(returnTo == Screen.BOOKING ? "← Πίσω στην κράτηση" : "← Πίσω");
        back.getStyleClass().add("link");
        back.setOnAction(e -> Navigator.goTo(returnTo));

        Label title = new Label("Πορτοφόλι");
        title.getStyleClass().add("title");

        VBox content = new VBox(12, back, title, balanceCard());

        if (flash != null) {
            Label done = new Label("✓ " + flash);
            done.setWrapText(true);
            done.setMaxWidth(Double.MAX_VALUE);
            done.getStyleClass().add("banner-success");
            content.getChildren().add(done);
            flash = null;   // φαίνεται μία φορά
        }

        content.getChildren().addAll(
                sectionTitle("Φόρτιση υπολοίπου"), topUpSection(),
                sectionTitle("Κάρτες"), cardsSection(),
                sectionTitle("Τελευταίες κινήσεις"), transactionsSection(),
                note());
        content.setPadding(new Insets(28, 16, 24, 16));
        content.getStyleClass().add("screen");

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("results-scroll");
        return scroll;
    }

    // ---------- Υπόλοιπο ----------

    private VBox balanceCard() {
        Label caption = new Label("Διαθέσιμο υπόλοιπο");
        caption.getStyleClass().add("balance-caption");
        Label amount = new Label(Money.format(wallet.getBalanceCents()));
        amount.getStyleClass().add("balance-amount");
        VBox card = new VBox(4, caption, amount);
        card.getStyleClass().add("balance-card");
        return card;
    }

    // ---------- Φόρτιση ----------

    private VBox topUpSection() {
        HBox amounts = new HBox(8);
        for (long cents : AMOUNTS) {
            ToggleButton b = new ToggleButton(String.format("%d€", cents / 100));
            b.setUserData(cents);
            b.setToggleGroup(amountGroup);
            b.setMaxWidth(Double.MAX_VALUE);
            b.setMinWidth(0);
            HBox.setHgrow(b, Priority.ALWAYS);
            if (cents == lastAmount) b.setSelected(true);
            amounts.getChildren().add(b);
        }
        amountGroup.selectedToggleProperty().addListener((obs, oldT, newT) -> {
            if (newT == null) {
                oldT.setSelected(true);   // πάντα ένα ποσό επιλεγμένο
                return;
            }
            lastAmount = (long) newT.getUserData();
            updateTopUpButton();
        });

        // Πηγή φόρτισης: Apple Pay ή κάρτα (όχι το ίδιο το υπόλοιπο)
        sourceBox.getItems().add(PaymentMethod.applePay());
        for (PaymentCard card : wallet.getCards()) sourceBox.getItems().add(PaymentMethod.card(card));
        sourceBox.getSelectionModel().selectFirst();
        sourceBox.setMaxWidth(Double.MAX_VALUE);
        sourceBox.valueProperty().addListener((obs, o, n) -> updateTopUpButton());

        Label with = new Label("Με");
        topUpButton.getStyleClass().add("primary");
        topUpButton.setMaxWidth(Double.MAX_VALUE);
        topUpButton.setOnAction(e -> onTopUp());
        updateTopUpButton();

        return new VBox(8, amounts, with, sourceBox, topUpButton);
    }

    private void updateTopUpButton() {
        topUpButton.setText("Φόρτιση " + Money.format(lastAmount));
    }

    private void onTopUp() {
        PaymentMethod source = sourceBox.getValue();
        String amount = Money.format(lastAmount);
        boolean applePay = source.getKind() == PaymentMethod.Kind.APPLE_PAY;
        boolean confirmed = ConfirmDialog.show(topUpButton,
                applePay ? "Apple Pay" : "Φόρτιση " + amount + ";",
                "Θα χρεωθούν " + amount + " " + (applePay ? "μέσω Apple Pay" : "στην " + source.getLabel())
                        + " και θα προστεθούν στο υπόλοιπό σου.\n(Προσομοίωση: δεν γίνεται πραγματική χρέωση.)",
                applePay ? "Πληρωμή" : "Φόρτιση", "Άκυρο");
        if (!confirmed) return;

        wallet.topUp(lastAmount, source.getLabel(), LocalDateTime.now());
        flash = "Φορτίστηκαν " + amount + " με " + source.getLabel() + ". Νέο υπόλοιπο: "
                + Money.format(wallet.getBalanceCents()) + ".";
        Navigator.goTo(Screen.WALLET);   // ξαναχτίζει την οθόνη με το νέο υπόλοιπο
    }

    // ---------- Κάρτες ----------

    private VBox cardsSection() {
        VBox box = new VBox();
        List<PaymentCard> cards = wallet.getCards();
        if (cards.isEmpty()) {
            Label none = new Label("Δεν έχεις αποθηκευμένη κάρτα.");
            none.getStyleClass().add("label-secondary");
            box.getChildren().add(none);
        }
        for (PaymentCard card : cards) {
            Label name = new Label(card.getLabel());
            name.getStyleClass().add("value");
            Label info = new Label("Λήγει " + card.getExpiryText() + " · " + card.getHolder());
            info.getStyleClass().add("label-secondary");
            VBox text = new VBox(2, name, info);
            text.setMinWidth(0);   // αν δεν χωράει, κόβεται το όνομα και όχι το κουμπί

            Button remove = new Button("Αφαίρεση");
            remove.getStyleClass().addAll("link", "small");
            remove.setMinWidth(Region.USE_PREF_SIZE);
            remove.setOnAction(e -> {
                if (ConfirmDialog.show(remove, "Αφαίρεση κάρτας;",
                        "Η " + card.getLabel() + " δεν θα εμφανίζεται πια στους τρόπους πληρωμής.",
                        "Αφαίρεση", "Άκυρο")) {
                    wallet.removeCard(card);
                    flash = "Η " + card.getLabel() + " αφαιρέθηκε.";
                    Navigator.goTo(Screen.WALLET);
                }
            });

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            HBox row = new HBox(8, text, spacer, remove);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("history-row");
            box.getChildren().add(row);
        }

        Button add = new Button("+ Προσθήκη κάρτας");
        add.getStyleClass().add("secondary");
        add.setMaxWidth(Double.MAX_VALUE);
        add.setOnAction(e -> Navigator.goTo(Screen.ADD_CARD));
        VBox.setMargin(add, new Insets(8, 0, 0, 0));
        box.getChildren().add(add);
        return box;
    }

    // ---------- Κινήσεις ----------

    private VBox transactionsSection() {
        VBox box = new VBox();
        List<WalletTransaction> all = wallet.getTransactions();
        if (all.isEmpty()) {
            Label none = new Label("Καμία κίνηση ακόμα.");
            none.getStyleClass().add("label-secondary");
            box.getChildren().add(none);
        }
        for (WalletTransaction t : all.subList(0, Math.min(SHOWN_TRANSACTIONS, all.size()))) {
            Label what = new Label(t.getDescription());
            what.setWrapText(true);
            Label when = new Label(t.getTime().format(WHEN));
            when.getStyleClass().add("label-secondary");
            VBox text = new VBox(2, what, when);
            HBox.setHgrow(text, Priority.ALWAYS);

            Label amount = new Label(Money.formatSigned(t.getCents()));
            amount.getStyleClass().addAll("value", t.getCents() >= 0 ? "amount-in" : "amount-out");
            amount.setMinWidth(Region.USE_PREF_SIZE);

            HBox row = new HBox(8, text, amount);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("history-row");
            box.getChildren().add(row);
        }
        return box;
    }

    // ---------- Βοηθητικά ----------

    private static Label sectionTitle(String text) {
        // Στα ελληνικά τα κεφαλαία γράφονται χωρίς τόνους: «ΦΟΡΤΙΣΗ», όχι «ΦΌΡΤΙΣΗ»
        String upper = Normalizer.normalize(text.toUpperCase(GREEK), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        Label l = new Label(upper);
        l.getStyleClass().add("section-title");
        VBox.setMargin(l, new Insets(12, 0, 0, 0));
        return l;
    }

    private static Label note() {
        Label l = new Label("Προσομοίωση: δεν γίνονται πραγματικές χρεώσεις. Από τις κάρτες κρατάμε μόνο "
                + "τα 4 τελευταία ψηφία και τη λήξη.");
        l.setWrapText(true);
        l.getStyleClass().add("label-secondary");
        VBox.setMargin(l, new Insets(12, 0, 0, 0));
        return l;
    }
}
