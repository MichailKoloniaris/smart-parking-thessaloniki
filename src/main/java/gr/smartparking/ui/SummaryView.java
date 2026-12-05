package gr.smartparking.ui;

import gr.smartparking.data.DataStore;
import gr.smartparking.model.Money;
import gr.smartparking.model.ParkingSession;
import gr.smartparking.model.PaymentMethod;
import gr.smartparking.nav.Navigator;
import gr.smartparking.nav.Screen;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Οθόνη 3: Σύνοψη (Figma frame «3 Σύνοψη»).
 *
 * Δείχνει την κράτηση που ετοίμασε η οθόνη Κράτησης (DataStore.getCurrentSession())
 * ώστε ο χρήστης να την ελέγξει ΠΡΙΝ πληρώσει (πρόληψη λαθών, Nielsen).
 * «← Αλλαγή» γυρίζει στη φόρμα, «Επιβεβαίωση και πληρωμή» ξεκινά τη στάθμευση.
 * Χωρίς κάτω μπάρα, όπως η Κράτηση: είναι βήμα μιας εστιασμένης εργασίας.
 */
public final class SummaryView {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final Locale GREEK = Locale.forLanguageTag("el");

    private SummaryView() { }

    public static Parent create() {
        DataStore store = DataStore.get();
        ParkingSession session = store.getCurrentSession();

        Button back = new Button("← Αλλαγή");
        back.getStyleClass().add("link");
        back.setOnAction(e -> Navigator.goTo(Screen.BOOKING));

        Label title = new Label("Έλεγξε την κράτηση");
        title.getStyleClass().add("title");

        VBox root = new VBox(12, back, title);
        root.setPadding(new Insets(28, 16, 24, 16));
        root.getStyleClass().add("screen");

        // Αν κάποιος φτάσει εδώ χωρίς κράτηση (δεν θα έπρεπε), δεν κρασάρουμε.
        if (session == null) {
            Label none = new Label("Δεν υπάρχει κράτηση για έλεγχο. Διάλεξε πρώτα ζώνη από την Αναζήτηση.");
            none.setWrapText(true);
            none.getStyleClass().add("label-secondary");
            Button toSearch = new Button("Πήγαινε στην Αναζήτηση");
            toSearch.getStyleClass().add("primary");
            toSearch.setMaxWidth(Double.MAX_VALUE);
            toSearch.setOnAction(e -> Navigator.goTo(Screen.SEARCH));
            root.getChildren().addAll(none, toSearch);
            return root;
        }

        // --- Κάρτα σύνοψης: γραμμές "ετικέτα ... τιμή" ---
        VBox card = new VBox(12,
                row("Θέση", session.getZone().getName()),
                row("Πινακίδα", session.getPlate()),
                row("Έναρξη", session.getStart().format(TIME)),
                row("Λήξη", session.getEnd().format(TIME)),
                row("Διάρκεια", session.getHours() + (session.getHours() == 1 ? " ώρα" : " ώρες")),
                row("Πληρωμή", store.getPaymentMethod().getLabel()));
        PaymentMethod method = store.getPaymentMethod();
        if (method.getKind() == PaymentMethod.Kind.BALANCE) {
            long after = store.getWallet().getBalanceCents() - Money.toCents(session.getCost());
            card.getChildren().add(row("Υπόλοιπο μετά", Money.format(after)));
        }

        Region divider = new Region();
        divider.getStyleClass().add("divider");

        Label totalLabel = new Label("Σύνολο");
        totalLabel.getStyleClass().add("total-label");
        Label total = new Label(String.format(GREEK, "%.2f€", session.getCost()));
        total.getStyleClass().add("title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox totalRow = new HBox(totalLabel, spacer, total);
        totalRow.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(divider, totalRow);
        card.getStyleClass().add("summary-card");

        // --- Υπόδειξη: τι μπορεί να κάνει μετά (ορατότητα επιλογών) ---
        Label hint = new Label("Μπορείς να παρατείνεις αργότερα από την οθόνη «Ενεργή», έως το όριο των "
                + session.getZone().getMaxHours() + " ωρών της ζώνης.");
        hint.setWrapText(true);
        hint.getStyleClass().add("label-secondary");

        Region push = new Region();
        VBox.setVgrow(push, Priority.ALWAYS);

        Button confirm = new Button("Επιβεβαίωση και πληρωμή");
        confirm.getStyleClass().add("primary");
        confirm.setMaxWidth(Double.MAX_VALUE);
        confirm.setDefaultButton(true);   // Enter = επιβεβαίωση
        Label payError = new Label();
        payError.setWrapText(true);
        payError.getStyleClass().add("error-text");
        payError.setManaged(false);
        confirm.setOnAction(e -> {
            // Apple Pay: προσομοίωση του παραθύρου επιβεβαίωσης του κινητού
            if (method.getKind() == PaymentMethod.Kind.APPLE_PAY && !ConfirmDialog.show(confirm,
                    "Apple Pay",
                    "Πληρωμή " + Money.format(Money.toCents(session.getCost())) + " για στάθμευση στη ζώνη "
                            + session.getZone().getName() + ".\n(Προσομοίωση: δεν γίνεται πραγματική χρέωση.)",
                    "Πληρωμή", "Άκυρο")) {
                return;
            }
            try {
                store.payForCurrentSession();
                Navigator.goTo(Screen.ACTIVE);
            } catch (IllegalStateException ex) {   // υπόλοιπο που δεν φτάνει
                payError.setText(ex.getMessage() + " Πάτησε «Αλλαγή» και διάλεξε άλλο τρόπο πληρωμής.");
                payError.setManaged(true);
            }
        });

        root.getChildren().addAll(card, hint, push, payError, confirm);
        return root;
    }

    /** Μία γραμμή της κάρτας: αριστερά η ετικέτα (γκρι), δεξιά η τιμή (έντονα). */
    private static HBox row(String label, String value) {
        Label l = new Label(label);
        l.getStyleClass().add("label-secondary-body");
        Label v = new Label(value);
        v.getStyleClass().add("value");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox row = new HBox(8, l, spacer, v);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }
}
