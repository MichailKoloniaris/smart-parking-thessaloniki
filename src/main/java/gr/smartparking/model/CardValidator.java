package gr.smartparking.model;

import java.time.YearMonth;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Έλεγχος των στοιχείων μιας νέας κάρτας (προσομοίωση: δεν γίνεται πραγματική χρέωση).
 * Ίδια λογική με τον PlateValidator: κάθε validateX επιστρέφει null αν είναι σωστό,
 * αλλιώς ένα μήνυμα που λέει τι φταίει και πώς διορθώνεται (Nielsen: βοήθεια στην ανάκαμψη από λάθη).
 *
 * Ο αριθμός ελέγχεται και με τον αλγόριθμο Luhn, που χρησιμοποιούν όλες οι κάρτες:
 * πιάνει σχεδόν κάθε λάθος ενός ψηφίου ή αντιμετάθεση δύο γειτονικών ψηφίων.
 * Κάρτα για δοκιμή: 4242 4242 4242 4242.
 */
public final class CardValidator {

    public static final String MSG_NUMBER_EMPTY = "Γράψε τον αριθμό της κάρτας.";
    public static final String MSG_NUMBER_DIGITS = "Ο αριθμός της κάρτας έχει μόνο ψηφία.";
    /** Χρήση: String.format(MSG_NUMBER_LENGTH, "Visa", 16) */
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
    /** Χρήση: String.format(MSG_CVV_LENGTH, 3) */
    public static final String MSG_CVV_LENGTH = "Το CVV έχει %d ψηφία.";

    private static final Pattern EXPIRY = Pattern.compile("(\\d{2})\\s*/?\\s*(\\d{2})");
    private static final Pattern HOLDER = Pattern.compile("[\\p{L} .'-]{2,}");
    private static final int MAX_YEARS_AHEAD = 20;

    private CardValidator() { }

    /** Αφαιρεί κενά και παύλες: "4242 4242-4242" -> "424242424242". */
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

    /** Η κάρτα ισχύει ως το τέλος του μήνα λήξης: λήξη 12/26 είναι εντάξει όλο τον Δεκέμβριο του 2026. */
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

    /** Το CVV έχει 4 ψηφία στην American Express και 3 σε όλες τις άλλες. */
    public static String validateCvv(String cvv, String number) {
        String c = cvv == null ? "" : cvv.trim();
        if (c.isEmpty()) return MSG_CVV_EMPTY;
        int needed = CardBrand.detect(digitsOf(number)).cvvLength();
        if (!c.matches("\\d{" + needed + "}")) return String.format(MSG_CVV_LENGTH, needed);
        return null;
    }

    /** Μετατρέπει "08/28" σε YearMonth. Καλείται μόνο αφού το validateExpiry είπε ότι είναι σωστό. */
    public static YearMonth parseExpiry(String expiry) {
        Matcher m = EXPIRY.matcher(expiry.trim());
        if (!m.matches()) throw new IllegalArgumentException(expiry);
        return YearMonth.of(2000 + Integer.parseInt(m.group(2)), Integer.parseInt(m.group(1)));
    }

    /** Φτιάχνει την κάρτα που θα αποθηκευτεί (χωρίς ολόκληρο τον αριθμό και χωρίς CVV). */
    public static PaymentCard toCard(String number, String expiry, String holder) {
        String digits = digitsOf(number);
        return new PaymentCard(CardBrand.detect(digits), digits.substring(digits.length() - 4),
                parseExpiry(expiry), holder.trim().toUpperCase(Locale.ROOT));
    }

    /**
     * Αλγόριθμος Luhn: από δεξιά προς τα αριστερά, κάθε δεύτερο ψηφίο διπλασιάζεται
     * (αν βγει > 9 αφαιρούμε 9). Ο αριθμός είναι έγκυρος αν το άθροισμα διαιρείται με το 10.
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
