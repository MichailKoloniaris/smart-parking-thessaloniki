package gr.smartparking.model;

/**
 * Το είδος της κάρτας, από τα πρώτα ψηφία του αριθμού (όπως κάνουν οι πραγματικές εφαρμογές).
 *   Visa:             ξεκινά από 4,             13/16/19 ψηφία, CVV 3 ψηφία
 *   Mastercard:       51-55 ή 2221-2720,        16 ψηφία,       CVV 3 ψηφία
 *   American Express: 34 ή 37,                  15 ψηφία,       CVV 4 ψηφία
 *   Άλλη:             οτιδήποτε άλλο,           12-19 ψηφία,    CVV 3 ψηφία
 */
public enum CardBrand {
    VISA("Visa", 3, 13, 16, 19),
    MASTERCARD("Mastercard", 3, 16),
    AMEX("American Express", 4, 15),
    OTHER("Κάρτα", 3, 12, 13, 14, 15, 16, 17, 18, 19);

    private final String displayName;
    private final int cvvLength;
    private final int[] lengths;

    CardBrand(String displayName, int cvvLength, int... lengths) {
        this.displayName = displayName;
        this.cvvLength = cvvLength;
        this.lengths = lengths;
    }

    public String displayName() { return displayName; }
    public int cvvLength() { return cvvLength; }

    /** Το συνηθισμένο μήκος (για το μήνυμα λάθους), π.χ. 16 για Visa. */
    public int typicalLength() {
        return this == VISA ? 16 : lengths[lengths.length - 1];
    }

    public boolean acceptsLength(int length) {
        for (int l : lengths) {
            if (l == length) return true;
        }
        return false;
    }

    /** Βρίσκει το είδος από τα ψηφία (χωρίς κενά). Με λίγα ψηφία επιστρέφει OTHER. */
    public static CardBrand detect(String digits) {
        if (digits == null || digits.isEmpty()) return OTHER;
        if (digits.startsWith("4")) return VISA;
        if (digits.startsWith("34") || digits.startsWith("37")) return AMEX;
        if (digits.length() >= 2) {
            int two = Integer.parseInt(digits.substring(0, 2));
            if (two >= 51 && two <= 55) return MASTERCARD;
        }
        if (digits.length() >= 4) {
            int four = Integer.parseInt(digits.substring(0, 4));
            if (four >= 2221 && four <= 2720) return MASTERCARD;
        }
        return OTHER;
    }
}
