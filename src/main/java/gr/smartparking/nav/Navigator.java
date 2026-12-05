package gr.smartparking.nav;

import gr.smartparking.App;
import gr.smartparking.ui.AddCardView;
import gr.smartparking.ui.Placeholders;
import gr.smartparking.ui.HistoryView;
import gr.smartparking.ui.SearchView;
import gr.smartparking.ui.SummaryView;
import gr.smartparking.ui.WalletView;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

import java.io.IOException;
import java.net.URL;
import java.util.EnumMap;
import java.util.Map;

/**
 * Αλλάζει οθόνες μέσα στο ΙΔΙΟ παράθυρο.
 *
 * Ιδέα: υπάρχει μία Scene με ρίζα ένα BorderPane.
 *   - center = η τρέχουσα οθόνη (την αντικαθιστούμε σε κάθε goTo)
 *   - bottom = η κάτω μπάρα με τα 3 κουμπιά (Αναζήτηση / Ενεργή / Ιστορικό)
 *
 * Από οποιοδήποτε σημείο (π.χ. από τον controller σου) γράφεις:
 *     Navigator.goTo(Screen.SUMMARY);
 */
public final class Navigator {

    public static final double WIDTH = 390;
    public static final double HEIGHT = 844;

    private static Navigator instance;

    private final BorderPane root = new BorderPane();
    private final HBox bottomBar = new HBox();
    private final Map<Screen, Button> tabButtons = new EnumMap<>(Screen.class);
    private Screen current;

    private Navigator() {
        bottomBar.getStyleClass().add("bottom-bar");
        bottomBar.setAlignment(Pos.CENTER);
        for (Screen screen : Screen.values()) {
            if (screen.tabLabel() == null) continue;
            Button tab = new Button(screen.tabLabel());
            tab.getStyleClass().add("tab-button");
            // Ίδιο πλάτος και για όλα τα κουμπιά, ανεξάρτητα από το μήκος του κειμένου
            // (αλλιώς το έντονο κείμενο του επιλεγμένου tab τα μετακινεί λίγο).
            tab.setMinWidth(0);
            tab.setPrefWidth(0);
            tab.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(tab, Priority.ALWAYS);
            tab.setOnAction(e -> goTo(screen));
            tabButtons.put(screen, tab);
            bottomBar.getChildren().add(tab);
        }
    }

    /** Καλείται μία φορά από την App. Φτιάχνει τη Scene και δείχνει την Αναζήτηση. */
    public static Scene createScene() {
        instance = new Navigator();
        Scene scene = new Scene(instance.root, WIDTH, HEIGHT);
        scene.getStylesheets().add(App.class.getResource("ui/app.css").toExternalForm());
        goTo(Screen.SEARCH);
        return scene;
    }

    /** Πήγαινε στην οθόνη screen. Η οθόνη φτιάχνεται από την αρχή κάθε φορά (φρέσκα δεδομένα). */
    public static void goTo(Screen screen) {
        instance.show(screen);
    }

    /** Ποια οθόνη φαίνεται τώρα. */
    public static Screen current() {
        return instance.current;
    }

    private void show(Screen screen) {
        current = screen;
        root.setCenter(build(screen));
        root.setBottom(screen.showsBottomBar() ? bottomBar : null);
        tabButtons.forEach((s, button) -> {
            button.getStyleClass().remove("selected");
            if (s == screen) button.getStyleClass().add("selected");
        });
    }

    /** Φτιάχνει το περιεχόμενο κάθε οθόνης. Οι προσωρινές οθόνες αντικαθίστανται σταδιακά. */
    private Parent build(Screen screen) {
        if (screen.fxml() != null) {
            return loadFxml(screen);
        }
        return switch (screen) {
            case SEARCH -> SearchView.create();
            case SUMMARY -> SummaryView.create();
            case HISTORY -> HistoryView.create();
            case WALLET -> WalletView.create();
            case ADD_CARD -> AddCardView.create();
            default -> Placeholders.missing(screen, "");
        };
    }

    /**
     * Φορτώνει ένα .fxml από src/main/resources/gr/smartparking/ui/.
     * Αν δεν υπάρχει ακόμα, δείχνει προσωρινή οθόνη, ώστε η εφαρμογή να τρέχει πάντα.
     * Αν το FXML έχει λάθος, δείχνει το λάθος μέσα στο παράθυρο (και ολόκληρο στην κονσόλα).
     */
    private Parent loadFxml(Screen screen) {
        URL url = App.class.getResource("ui/" + screen.fxml());
        if (url == null) {
            return Placeholders.missing(screen, screen.fxml());
        }
        try {
            return FXMLLoader.load(url);
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            return Placeholders.error(screen, e);
        }
    }
}
