package gr.smartparking.model;

import java.time.YearMonth;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Validation of a new card's details (simulation: no real charge is made).
 * Same approach as PlateValidator: each validateX returns null if the input is valid,
 * otherwise a message saying what is wrong and how to fix it (Nielsen: help users recover from errors).
 *
 * The number is also checked with the Luhn algorithm, which all cards use:
 * it catches almost every single-digit typo or swap of two adjacent digits.
 * Test card: 4242 4242 4242 4242.
 */
public final class CardValidator {

    public static final String MSG_NUMBER_EMPTY = "Γράψε τον αριθμό της κάρτας.";
    public static final String MSG_NUMBER_DIGITS = "Ο αριθμός της κάρτας έχει μόνο ψηφία.";
    /** Usage: String.format(MSG_NUMBER_LENGTH, "Visa", 16) */
    public static final String MSG_NUMBER_LENGTH = "Η κάρτα %s έχει %d ψηφία.";
    public static final String MSG_NUMBER_LENGTH_OTHER = "Ο αριθμός της κάρτας έχει 12 έως 19 ψηφία.";
    public static final String MSG_NUMBER_INVALID =
            "Ο αριθμός δεν είναι έγκυρος. Έλεγξε μήπως γράφτηκε λάθος κάποιο ψηφίο.";

    public static final String MSG_HOLDER_EMPTY = "Γράψε το όνομα όπως είναι τυπωμένο στην κάρτα.";
    public static final String MSG_HOLDER_FORMAT = "Το όνομα έχει μόνο γράμματα, π.χ. N. PAPADOPOULOS.";

    public static final String MSG_EXPIRY_EMPTY = "Γράψε τη λήξη, π.χ. 08/28.";
    public static final String MSG_EXPIRY_FORMAT = "Η λήξη γράφεται ΜΜ/ΕΕ, π.χ. 08/28.";
    public static final String MSG_EXPIRY_MONTH = "Ο μήνας είναι από 01 έως 12.";
    public static final String MSG_EXPIRY_PAST = "Η κάρτα έχει λήξει. Χρησιμοποίησε άλλη κάρτα.";
    public static final String MSG_EXPIRY_FAR = "Η λήξη είναι πολύ μακριά. Έλεγξε το έτος.";

    public static final String MSG_CVV_EMPTY = "Γράψε το CVV (τα ψηφία στο πίσω μέρος της κάρτας).";
    /** Usage: String.format(MSG_CVV_LENGTH, 3) */
    public static final String MSG_CVV_LENGTH = "Το CVV έχει %d ψηφία.";

    private static final Pattern EXPIRY = Pattern.compile("(\\d{2})\\s*/?\\s*(\\d{2})");
    private static final Pattern HOLDER = Pattern.compile("[\\p{L} .'-]{2,}");
    private static final int MAX_YEARS_AHEAD = 20;

    private CardValidator() { }

    /** Removes spaces and dashes: "4242 4242-4242" -> "424242424242". */
    public static String digitsOf(String number) {
        return number == null ? "" : number.replaceAll("[\\s-]", "");
    }

    public static String validateNumber(String number) {
        String digits = digitsOf(number);
        if (digits.isEmpty()) return MSG_NUMBER_EMPTY;
        if (!digits.matches("\\d+")) return MSG_NUMBER_DIGITS;
        CardBrand brand = CardBrand.detect(digits);
        if (!brand.acceptsLength(digits.length())) {
            return brand == CardBrand.OTHER
                    ? MSG_NUMBER_LENGTH_OTHER
                    : String.format(MSG_NUMBER_LENGTH, brand.displayName(), brand.typicalLength());
        }
        if (!luhn(digits)) return MSG_NUMBER_INVALID;
        return null;
    }

    public static String validateHolder(String holder) {
        String h = holder == null ? "" : holder.trim();
        if (h.isEmpty()) return MSG_HOLDER_EMPTY;
        if (!HOLDER.matcher(h).matches()) return MSG_HOLDER_FORMAT;
        return null;
    }

    /** A card is valid until the end of its expiry month: expiry 12/26 is fine for all of December 2026. */
    public static String validateExpiry(String expiry, YearMonth now) {
        String e = expiry == null ? "" : expiry.trim();
        if (e.isEmpty()) return MSG_EXPIRY_EMPTY;
        Matcher m = EXPIRY.matcher(e);
        if (!m.matches()) return MSG_EXPIRY_FORMAT;
        int month = Integer.parseInt(m.group(1));
        if (month < 1 || month > 12) return MSG_EXPIRY_MONTH;
        YearMonth ym = YearMonth.of(2000 + Integer.parseInt(m.group(2)), month);
        if (ym.isBefore(now)) return MSG_EXPIRY_PAST;
        if (ym.isAfter(now.plusYears(MAX_YEARS_AHEAD))) return MSG_EXPIRY_FAR;
        return null;
    }

    /** The CVV has 4 digits on American Express and 3 on all other cards. */
    public static String validateCvv(String cvv, String number) {
        String c = cvv == null ? "" : cvv.trim();
        if (c.isEmpty()) return MSG_CVV_EMPTY;
        int needed = CardBrand.detect(digitsOf(number)).cvvLength();
        if (!c.matches("\\d{" + needed + "}")) return String.format(MSG_CVV_LENGTH, needed);
        return null;
    }

    /** Converts "08/28" to a YearMonth. Only called after validateExpiry has said it is valid. */
    public static YearMonth parseExpiry(String expiry) {
        Matcher m = EXPIRY.matcher(expiry.trim());
        if (!m.matches()) throw new IllegalArgumentException(expiry);
        return YearMonth.of(2000 + Integer.parseInt(m.group(2)), Integer.parseInt(m.group(1)));
    }

    /** Builds the card to be saved (without the full number and without the CVV). */
    public static PaymentCard toCard(String number, String expiry, String holder) {
        String digits = digitsOf(number);
        return new PaymentCard(CardBrand.detect(digits), digits.substring(digits.length() - 4),
                parseExpiry(expiry), holder.trim().toUpperCase(Locale.ROOT));
    }

    /**
     * Luhn algorithm: from right to left, every second digit is doubled
     * (if the result is > 9 we subtract 9). The number is valid if the sum is divisible by 10.
     */
    public static boolean luhn(String digits) {
        int sum = 0;
        boolean twice = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int d = digits.charAt(i) - '0';
            if (twice) {
                d *= 2;
                if (d > 9) d -= 9;
            }
            sum += d;
            twice = !twice;
        }
        return sum % 10 == 0;
    }
}
