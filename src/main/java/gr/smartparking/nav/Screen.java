package gr.smartparking.nav;

/**
 * Οι οθόνες της εφαρμογής (οι 5 πρώτες με την ίδια αρίθμηση όπως στο Figma, μετά Πορτοφόλι και Νέα κάρτα).
 *
 * tabLabel: το κείμενο στην κάτω μπάρα. null = η οθόνη δεν έχει δικό της κουμπί.
 * showsBottomBar: η Κράτηση και η Σύνοψη είναι "εστιασμένη εργασία" χωρίς κάτω μπάρα
 *                 (έξοδος μόνο με «← Πίσω»), όπως στο Figma.
 * fxml: αν η οθόνη φτιάχνεται από αρχείο FXML (src/main/resources/gr/smartparking/ui/...).
 */
public enum Screen {
    SEARCH("Αναζήτηση", true, null),
    BOOKING(null, false, "booking.fxml"),
    SUMMARY(null, false, null),
    ACTIVE("Ενεργή", true, "active.fxml"),
    HISTORY("Ιστορικό", true, null),
    WALLET(null, false, null),   // ανοίγει από το κουμπί υπολοίπου πάνω δεξιά (όχι από την κάτω μπάρα)
    ADD_CARD(null, false, null);

    private final String tabLabel;
    private final boolean showsBottomBar;
    private final String fxml;

    Screen(String tabLabel, boolean showsBottomBar, String fxml) {
        this.tabLabel = tabLabel;
        this.showsBottomBar = showsBottomBar;
        this.fxml = fxml;
    }

    public String tabLabel() { return tabLabel; }
    public boolean showsBottomBar() { return showsBottomBar; }
    public String fxml() { return fxml; }
}
