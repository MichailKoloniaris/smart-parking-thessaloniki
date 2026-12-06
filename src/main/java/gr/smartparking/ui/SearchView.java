package gr.smartparking.ui;

import gr.smartparking.data.DataStore;
import gr.smartparking.data.ForecastLevel;
import gr.smartparking.data.OccupancyData;
import gr.smartparking.model.Money;
import gr.smartparking.model.Zone;
import gr.smartparking.nav.Navigator;
import gr.smartparking.nav.Screen;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.text.Normalizer;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Screen 1: Search (Figma frame «1 Αναζήτηση»).
 *
 * Top: filters (zone/street, day, arrival time, disabled (ΑμεΑ) space, EV charging).
 * Bottom: zone cards sorted by the best chance of finding a space.
 * The list is rebuilt IMMEDIATELY on every filter change (instant feedback, no «Αναζήτηση» (Search) button).
 *
 * Built in code (not FXML), because the cards are dynamic: as many as the matching zones.
 */
public final class SearchView {

    private static final Locale GREEK = Locale.forLanguageTag("el");
    private static final int FIRST_HOUR = 7;
    private static final int LAST_HOUR = 23;

    // The filters remember the last selection when the user returns to the screen.
    private static String lastText = "";
    private static DayOfWeek lastDay;
    private static Integer lastHour;
    private static boolean lastDisabled;
    private static boolean lastEv;

    private final TextField searchField = new TextField();
    private final ComboBox<DayOfWeek> dayBox = new ComboBox<>();
    private final ComboBox<Integer> hourBox = new ComboBox<>();
    private final CheckBox disabledBox = new CheckBox("Θέση ΑμεΑ");
    private final CheckBox evBox = new CheckBox("Φόρτιση EV");
    private final Label resultsTitle = new Label();
    private final VBox cards = new VBox(12);

    private SearchView() { }

    /** Small card icon (rectangle with a stripe), drawn with SVG so it looks the same on Mac and Windows. */
    private static javafx.scene.shape.SVGPath cardIcon() {
        javafx.scene.shape.SVGPath icon = new javafx.scene.shape.SVGPath();
        icon.setContent("M1 3 h20 v14 h-20 z M1 6 h20 v3 h-20 z");
        icon.setFillRule(javafx.scene.shape.FillRule.EVEN_ODD);   // the stripe stays a "hole"
        icon.getStyleClass().add("balance-icon");
        return icon;
    }

    /** Called by the Navigator. */
    public static Parent create() {
        return new SearchView().build();
    }

    private Parent build() {
        Label title = new Label("Βρες θέση");
        title.getStyleClass().add("title");

        // --- Zone or street ---
        searchField.setPromptText("π.χ. Μητροπόλεως");
        searchField.setText(lastText);
        VBox searchGroup = field("Ζώνη ή οδός", searchField);

        // --- Day and arrival time (default: today, the next hour) ---
        LocalDateTime now = LocalDateTime.now();
        dayBox.getItems().addAll(DayOfWeek.values());
        dayBox.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(DayOfWeek d) { return d == null ? "" : dayName(d); }
            @Override public DayOfWeek fromString(String s) { return null; }
        });
        dayBox.setValue(lastDay != null ? lastDay : now.getDayOfWeek());

        for (int h = FIRST_HOUR; h <= LAST_HOUR; h++) hourBox.getItems().add(h);
        hourBox.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(Integer h) { return h == null ? "" : String.format("%02d:00", h); }
            @Override public Integer fromString(String s) { return null; }
        });
        int nextHour = Math.max(FIRST_HOUR, Math.min(LAST_HOUR, now.getHour() + 1));
        hourBox.setValue(lastHour != null ? lastHour : nextHour);

        dayBox.setMaxWidth(Double.MAX_VALUE);
        hourBox.setMaxWidth(Double.MAX_VALUE);
        VBox dayGroup = field("Ημέρα", dayBox);
        VBox hourGroup = field("Ώρα άφιξης", hourBox);
        HBox.setHgrow(dayGroup, Priority.ALWAYS);
        HBox.setHgrow(hourGroup, Priority.ALWAYS);
        HBox when = new HBox(16, dayGroup, hourGroup);
        dayGroup.setPrefWidth(171);
        hourGroup.setPrefWidth(171);

        // --- Extra filters (persona Eleni: disabled (ΑμεΑ) space / electric car charging) ---
        disabledBox.setSelected(lastDisabled);
        evBox.setSelected(lastEv);
        HBox extras = new HBox(24, disabledBox, evBox);

        // Balance at the top right: always visible (visibility of system status) and opens the Wallet
        Button balance = new Button(Money.format(DataStore.get().getWallet().getBalanceCents()));
        balance.setGraphic(cardIcon());
        balance.setGraphicTextGap(8);
        balance.setMinWidth(Region.USE_PREF_SIZE);
        balance.getStyleClass().add("balance-chip");
        balance.setAccessibleText("Πορτοφόλι, υπόλοιπο");
        balance.setTooltip(new Tooltip("Πορτοφόλι: υπόλοιπο, φόρτιση και κάρτες"));
        balance.setOnAction(e -> WalletView.open(Screen.SEARCH));
        Region titleSpacer = new Region();
        HBox.setHgrow(titleSpacer, Priority.ALWAYS);
        HBox titleRow = new HBox(8, title, titleSpacer, balance);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        VBox header = new VBox(12, titleRow, searchGroup, when, extras);
        header.setPadding(new Insets(24, 16, 12, 16));
        header.getStyleClass().add("search-header");

        // --- Results (scrollable) ---
        resultsTitle.getStyleClass().add("section-title");
        VBox results = new VBox(12, resultsTitle, cards);
        results.setPadding(new Insets(12, 16, 24, 16));
        ScrollPane scroll = new ScrollPane(results);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("results-scroll");

        // Every filter change rebuilds the list.
        searchField.textProperty().addListener((obs, oldV, newV) -> refresh());
        dayBox.valueProperty().addListener((obs, oldV, newV) -> refresh());
        hourBox.valueProperty().addListener((obs, oldV, newV) -> refresh());
        disabledBox.selectedProperty().addListener((obs, oldV, newV) -> refresh());
        evBox.selectedProperty().addListener((obs, oldV, newV) -> refresh());
        refresh();

        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setCenter(scroll);
        root.getStyleClass().add("screen");
        return root;
    }

    /** Filters, sorts and rebuilds the cards. */
    private void refresh() {
        DayOfWeek day = dayBox.getValue();
        int hour = hourBox.getValue();
        rememberFilters();

        // In Greek, capitals are written without accents: "ΠΡΟΒΛΕΨΗ ΓΙΑ ΤΡΙΤΗ 14:00".
        resultsTitle.setText(simplify("Πρόβλεψη για " + dayName(day) + " " + String.format("%02d:00", hour))
                .toUpperCase(GREEK));

        OccupancyData occ = DataStore.get().getOccupancy();
        String query = simplify(searchField.getText());

        List<Zone> matching = DataStore.get().getZones().stream()
                .filter(z -> query.isEmpty() || simplify(z.getName()).contains(query))
                .filter(z -> !disabledBox.isSelected() || z.hasDisabledSpots())
                .filter(z -> !evBox.isSelected() || z.hasEvCharging())
                .sorted(Comparator.comparingInt((Zone z) -> occ.chanceOfSpace(z.getId(), day, hour)).reversed())
                .toList();

        cards.getChildren().clear();
        if (matching.isEmpty()) {
            Label empty = new Label("Καμία ζώνη δεν ταιριάζει στην αναζήτηση. "
                    + "Δοκίμασε άλλο όνομα ή βγάλε κάποιο φίλτρο.");
            empty.setWrapText(true);
            empty.getStyleClass().add("label-secondary");
            cards.getChildren().add(empty);
            return;
        }
        for (Zone zone : matching) {
            cards.getChildren().add(card(zone, occ.chanceOfSpace(zone.getId(), day, hour)));
        }
    }

    /** One zone card (Figma component «ZoneCard»). */
    private Parent card(Zone zone, int percent) {
        ForecastLevel level = ForecastLevel.of(percent);

        Label name = new Label(zone.getName());
        name.getStyleClass().add("heading");
        Label walk = new Label(zone.getWalkMinutes() + "' με τα πόδια");
        walk.getStyleClass().add("label-secondary");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox top = new HBox(name, spacer, walk);
        top.setAlignment(Pos.CENTER_LEFT);

        // Bar + percentage. Colour (green/orange/red) is not the only cue:
        // there is also a number and text, for colour-blind users.
        ProgressBar bar = new ProgressBar(percent / 100.0);
        bar.getStyleClass().add("bar-" + level.name().toLowerCase());
        bar.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(bar, Priority.ALWAYS);
        Label pct = new Label(percent + "%");
        pct.getStyleClass().add("percent");
        HBox barRow = new HBox(16, bar, pct);
        barRow.setAlignment(Pos.CENTER_LEFT);

        Label levelText = new Label(level.text());

        StringBuilder info = new StringBuilder(zone.describe());
        if (zone.hasDisabledSpots()) info.append(" · ΑμεΑ");
        if (zone.hasEvCharging()) info.append(" · EV");
        Label details = new Label(info.toString());
        details.getStyleClass().add("label-secondary");
        details.setWrapText(true);
        HBox.setHgrow(details, Priority.ALWAYS);
        details.setMaxWidth(Double.MAX_VALUE);

        Button book = new Button("Κράτηση");
        book.getStyleClass().add("secondary");
        book.setMinWidth(Region.USE_PREF_SIZE);
        book.setOnAction(e -> {
            DataStore.get().setSelectedZone(zone);
            Navigator.goTo(Screen.BOOKING);
        });
        HBox bottom = new HBox(12, details, book);
        bottom.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(10, top, barRow, levelText, bottom);
        card.getStyleClass().add("zone-card");
        return card;
    }

    private void rememberFilters() {
        lastText = searchField.getText();
        lastDay = dayBox.getValue();
        lastHour = hourBox.getValue();
        lastDisabled = disabledBox.isSelected();
        lastEv = evBox.isSelected();
    }

    private static VBox field(String labelText, Control control) {
        Label label = new Label(labelText);
        label.setLabelFor(control);
        return new VBox(6, label, control);
    }

    /** "Τρίτη" instead of TUESDAY. */
    private static String dayName(DayOfWeek day) {
        String s = day.getDisplayName(TextStyle.FULL_STANDALONE, GREEK);
        return s.substring(0, 1).toUpperCase(GREEK) + s.substring(1);
    }

    /** Lowercase and without accents, so that "μητροπολεως" finds "Μητροπόλεως". */
    private static String simplify(String s) {
        if (s == null) return "";
        String noAccents = Normalizer.normalize(s.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return noAccents.toLowerCase(GREEK);
    }
}
