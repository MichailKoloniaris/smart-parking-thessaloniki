package gr.smartparking.nav;

/**
 * Οι 5 οθόνες της εφαρμογής (ίδια αρίθμηση με το Figma).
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
    HISTORY("Ιστορικό", true, null);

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
