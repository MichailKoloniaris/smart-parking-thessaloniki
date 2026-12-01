package gr.smartparking.ui;

import gr.smartparking.data.DataStore;
import gr.smartparking.data.ForecastLevel;
import gr.smartparking.data.OccupancyData;
import gr.smartparking.nav.Navigator;
import gr.smartparking.nav.Screen;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.DayOfWeek;

/**
 * ΠΡΟΣΩΡΙΝΕΣ οθόνες, μόνο για να δοκιμάσουμε την πλοήγηση από την πρώτη μέρα.
 * Κάθε μία θα αντικατασταθεί από την πραγματική οθόνη (και στο τέλος η κλάση σβήνεται).
 */
public final class Placeholders {

    private Placeholders() { }

    public static Parent search() {
        VBox box = screen("Βρες θέση", "Προσωρινή οθόνη. Την Τετάρτη εδώ μπαίνουν οι κάρτες ζωνών με την πρόβλεψη.");
        // Μικρή απόδειξη ότι τα δεδομένα πρόβλεψης δουλεύουν (ζώνες με βάση το id, γιατί το Zone είναι ακόμα σκελετός).
        OccupancyData occ = DataStore.get().getOccupancy();
        for (String id : new String[]{"TSI", "KOR", "LAD", "PAR"}) {
            int p = occ.chanceOfSpace(id, DayOfWeek.TUESDAY, 14);
            Label line = new Label(id + "  Τρίτη 14:00  " + p + "%  " + ForecastLevel.of(p).text());
            line.getStyleClass().addAll("label-secondary", ForecastLevel.of(p).styleClass());
            box.getChildren().add(line);
        }
        box.getChildren().add(flowButton("Κράτηση (δοκιμή ροής)", Screen.BOOKING));
        return box;
    }

    public static Parent summary() {
        VBox box = screen("Σύνοψη", "Προσωρινή οθόνη. Την Πέμπτη, μετά τη φόρμα κράτησης.");
        box.getChildren().addAll(
                flowButton("Πληρωμή και έναρξη (δοκιμή ροής)", Screen.ACTIVE),
                backButton(Screen.BOOKING));
        return box;
    }

    public static Parent history() {
        return screen("Ιστορικό", "Προσωρινή οθόνη. Την Παρασκευή, λίστα με τις προηγούμενες σταθμεύσεις.");
    }

    /** Για οθόνες FXML που δεν έχουν φτιαχτεί ακόμα (booking.fxml, active.fxml). */
    public static Parent missing(Screen screen, String fxml) {
        VBox box = screen(title(screen),
                "Εδώ θα φορτωθεί το δικό σου " + fxml + " μόλις το φτιάξεις στον φάκελο "
                        + "src/main/resources/gr/smartparking/ui/.");
        if (screen == Screen.BOOKING) {
            box.getChildren().addAll(flowButton("Συνέχεια (δοκιμή ροής)", Screen.SUMMARY), backButton(Screen.SEARCH));
        }
        return box;
    }

    /** Αν το FXML σου έχει λάθος, το βλέπεις εδώ αντί να κρασάρει η εφαρμογή. */
    public static Parent error(Screen screen, Exception e) {
        Throwable root = e;
        while (root.getCause() != null) root = root.getCause();
        VBox box = screen(title(screen), "Σφάλμα κατά τη φόρτωση του " + screen.fxml()
                + ". Δες ολόκληρο το μήνυμα στην κονσόλα του IntelliJ.");
        Label msg = new Label(root.getClass().getSimpleName() + ": " + root.getMessage());
        msg.getStyleClass().add("error-text");
        msg.setWrapText(true);
        box.getChildren().addAll(msg, backButton(Screen.SEARCH));
        return box;
    }

    private static String title(Screen screen) {
        return switch (screen) {
            case BOOKING -> "Κράτηση θέσης";
            case ACTIVE -> "Ενεργή στάθμευση";
            default -> screen.name();
        };
    }

    private static VBox screen(String title, String note) {
        Label t = new Label(title);
        t.getStyleClass().add("title");
        Label n = new Label(note);
        n.getStyleClass().add("label-secondary");
        n.setWrapText(true);
        VBox box = new VBox(16, t, n);
        box.setPadding(new Insets(28, 16, 16, 16));
        box.getStyleClass().add("screen");
        return box;
    }

    private static Button flowButton(String text, Screen target) {
        Button b = new Button(text);
        b.getStyleClass().add("primary");
        b.setMaxWidth(Double.MAX_VALUE);
        b.setOnAction(e -> Navigator.goTo(target));
        return b;
    }

    private static Button backButton(Screen target) {
        Button b = new Button("← Πίσω");
        b.getStyleClass().add("link");
        b.setMinHeight(Region.USE_PREF_SIZE);
        b.setOnAction(e -> Navigator.goTo(target));
        return b;
    }
}
