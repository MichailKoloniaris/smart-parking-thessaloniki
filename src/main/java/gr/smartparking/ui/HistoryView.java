package gr.smartparking.ui;

import gr.smartparking.data.DataStore;
import gr.smartparking.model.ParkingSession;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Οθόνη 5: Ιστορικό (Figma frame «5 Ιστορικό»).
 *
 * Πάνω: σύνολο (πόσες στάθμευσεις, πόσα χρήματα) για την περίοδο που διάλεξε ο χρήστης.
 * Κάτω: λίστα, η πιο πρόσφατη πρώτη. Η λίστα ξαναχτίζεται όταν αλλάζει η περίοδος.
 */
public final class HistoryView {

    private static final Locale GREEK = Locale.forLanguageTag("el");
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEE d/M", GREEK);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private static final String LAST_7 = "Τελευταίες 7 ημέρες";
    private static final String LAST_30 = "Τελευταίες 30 ημέρες";
    private static final String ALL = "Όλες";
    private static String lastPeriod = LAST_30;   // θυμάται την επιλογή

    private final Label countLabel = new Label();
    private final Label totalLabel = new Label();
    private final VBox list = new VBox();
    private final ComboBox<String> periodBox = new ComboBox<>();

    private HistoryView() { }

    public static Parent create() {
        return new HistoryView().build();
    }

    private Parent build() {
        Label title = new Label("Ιστορικό");
        title.getStyleClass().add("title");

        // --- Σύνολο ---
        countLabel.getStyleClass().add("total-label");
        totalLabel.getStyleClass().add("title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox totalCard = new HBox(countLabel, spacer, totalLabel);
        totalCard.setAlignment(Pos.CENTER_LEFT);
        totalCard.getStyleClass().add("summary-card");

        // --- Περίοδος ---
        periodBox.getItems().addAll(LAST_7, LAST_30, ALL);
        periodBox.setValue(lastPeriod);
        periodBox.setMaxWidth(Double.MAX_VALUE);
        Label periodLabel = new Label("Περίοδος");
        periodLabel.setLabelFor(periodBox);
        periodBox.valueProperty().addListener((obs, oldV, newV) -> refresh());

        VBox header = new VBox(12, title, totalCard, new VBox(6, periodLabel, periodBox));
        header.setPadding(new Insets(24, 16, 8, 16));

        ScrollPane scroll = new ScrollPane(list);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("results-scroll");
        list.setPadding(new Insets(0, 16, 16, 16));

        refresh();

        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setCenter(scroll);
        root.getStyleClass().add("screen");
        return root;
    }

    private void refresh() {
        lastPeriod = periodBox.getValue();
        LocalDateTime from = switch (lastPeriod) {
            case LAST_7 -> LocalDateTime.now().minusDays(7);
            case LAST_30 -> LocalDateTime.now().minusDays(30);
            default -> LocalDateTime.MIN;
        };

        List<ParkingSession> sessions = DataStore.get().getHistory().stream()
                .filter(s -> s.getStart().isAfter(from))
                .sorted(Comparator.comparing(ParkingSession::getStart).reversed())
                .toList();

        double total = sessions.stream().mapToDouble(ParkingSession::getCost).sum();
        countLabel.setText(sessions.size() + (sessions.size() == 1 ? " στάθμευση" : " σταθμεύσεις"));
        totalLabel.setText(String.format(GREEK, "%.2f€", total));

        list.getChildren().clear();
        if (sessions.isEmpty()) {
            Label empty = new Label("Δεν υπάρχουν σταθμεύσεις σε αυτή την περίοδο.");
            empty.setWrapText(true);
            empty.getStyleClass().add("label-secondary");
            empty.setPadding(new Insets(12, 0, 0, 0));
            list.getChildren().add(empty);
            return;
        }
        for (ParkingSession s : sessions) {
            list.getChildren().add(row(s));
        }
    }

    /** Μία γραμμή: ζώνη + κόστος, από κάτω ημέρα · ώρες · πινακίδα. */
    private Parent row(ParkingSession s) {
        Label zone = new Label(s.getZone().getName());
        zone.getStyleClass().add("heading");
        zone.setWrapText(true);
        Label cost = new Label(String.format(GREEK, "%.2f€", s.getCost()));
        cost.getStyleClass().add("heading");
        cost.setMinWidth(Region.USE_PREF_SIZE);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox top = new HBox(8, zone, spacer, cost);
        top.setAlignment(Pos.TOP_LEFT);

        String day = capitalize(s.getStart().format(DAY));
        Label details = new Label(day + " · " + s.getStart().format(TIME) + "–" + s.getEnd().format(TIME)
                + " · " + s.getPlate());
        details.getStyleClass().add("label-secondary");

        VBox row = new VBox(4, top, details);
        row.getStyleClass().add("history-row");
        return row;
    }

    private static String capitalize(String s) {
        return s.isEmpty() ? s : s.substring(0, 1).toUpperCase(GREEK) + s.substring(1);
    }
}
