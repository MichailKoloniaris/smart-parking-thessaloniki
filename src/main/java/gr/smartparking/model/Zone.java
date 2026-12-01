package gr.smartparking.model;

/**
 * ΔΙΚΟ ΣΟΥ ΚΟΜΜΑΤΙ (Τετάρτη 2/12).
 *
 * Μια δημοτική ζώνη στάθμευσης, π.χ. «Π. Κορομηλά, 4' με τα πόδια, έως 3 ώρες, 1,00€/ώρα, θέσεις ΑμεΑ».
 * Οι υπογραφές των μεθόδων μένουν ίδιες, γιατί τις καλεί η υπόλοιπη εφαρμογή (DataStore, οθόνες).
 * Γράψε το σώμα όπου λέει TODO και τρέξε το ZoneTest (src/test/java/...) μέχρι να βγει πράσινο.
 */
public class Zone {

    // TODO 1: τα πεδία. Μια ζώνη δεν αλλάζει αφού φτιαχτεί, άρα private final.
    //         id, name, walkMinutes, maxHours, pricePerHour, disabledSpots, evCharging

    public Zone(String id, String name, int walkMinutes, int maxHours,
                double pricePerHour, boolean disabledSpots, boolean evCharging) {
        // TODO 2: αποθήκευσε τις τιμές στα πεδία
    }

    // TODO 3: οι getters επιστρέφουν τα πεδία (τώρα επιστρέφουν "κενές" τιμές για να κάνει compile)
    public String getId() { return null; }
    public String getName() { return null; }
    public int getWalkMinutes() { return 0; }
    public int getMaxHours() { return 0; }
    public double getPricePerHour() { return 0; }
    public boolean hasDisabledSpots() { return false; }
    public boolean hasEvCharging() { return false; }

    /**
     * TODO 4: η γραμμή που φαίνεται κάτω από το όνομα στις κάρτες, ακριβώς όπως στο Figma:
     *     "Έως 3 ώρες · 1,00€/ώρα"
     * Hint: στα ελληνικά η υποδιαστολή είναι κόμμα. Δες String.format με Locale.forLanguageTag("el").
     */
    public String describe() {
        return "";
    }
}
