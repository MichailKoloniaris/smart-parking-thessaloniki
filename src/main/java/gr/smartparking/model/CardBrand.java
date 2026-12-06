package gr.smartparking.model;

/**
 * The card brand, detected from the first digits of the number (as real apps do).
 *   Visa:             starts with 4,            13/16/19 digits, CVV 3 digits
 *   Mastercard:       51-55 or 2221-2720,       16 digits,       CVV 3 digits
 *   American Express: 34 or 37,                 15 digits,       CVV 4 digits
 *   Other:            anything else,            12-19 digits,    CVV 3 digits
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

    /** The usual length (for the error message), e.g. 16 for Visa. */
    public int typicalLength() {
        return this == VISA ? 16 : lengths[lengths.length - 1];
    }

    public boolean acceptsLength(int length) {
        for (int l : lengths) {
            if (l == length) return true;
        }
        return false;
    }

    /** Detects the brand from the digits (without spaces). With too few digits it returns OTHER. */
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
