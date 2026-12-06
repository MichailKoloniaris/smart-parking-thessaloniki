package gr.smartparking.nav;

/**
 * The app's screens (the first 5 numbered the same as in Figma, then Wallet and New card).
 *
 * tabLabel: the text in the bottom bar. null = the screen has no button of its own.
 * showsBottomBar: Booking and Summary are a "focused task" without a bottom bar
 *                 (exit only via «← Πίσω» / Back), as in Figma.
 * fxml: whether the screen is built from an FXML file (src/main/resources/gr/smartparking/ui/...).
 */
public enum Screen {
    SEARCH("Αναζήτηση", true, null),
    BOOKING(null, false, "booking.fxml"),
    SUMMARY(null, false, null),
    ACTIVE("Ενεργή", true, "active.fxml"),
    HISTORY("Ιστορικό", true, null),
    WALLET(null, false, null),   // opened from the balance button at the top right (not from the bottom bar)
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
