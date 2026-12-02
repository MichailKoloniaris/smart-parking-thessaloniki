package gr.smartparking.model;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Έλεγχος ελληνικής πινακίδας αυτοκινήτου: 3 γράμματα, παύλα, 4 ψηφία (1000-9999), π.χ. ΝΖΚ-1234.
 * Στις πινακίδες χρησιμοποιούνται μόνο τα 14 γράμματα που μοιάζουν με λατινικά:
 *     Α Β Ε Ζ Η Ι Κ Μ Ν Ο Ρ Τ Υ Χ
 *
 * Φιλικό προς τον χρήστη (αρχή «συγχωρεί τα λάθη» / πρόληψη σφαλμάτων):
 *   - δέχεται πεζά, κενά, χωρίς παύλα:   "νζκ 1234" -> σωστό
 *   - δέχεται λατινικό πληκτρολόγιο:     "NZK-1234" -> σωστό (N->Ν, Z->Ζ, K->Κ)
 * Τα μηνύματα λάθους λένε τι φταίει ΚΑΙ δίνουν παράδειγμα (Nielsen: βοήθεια στην ανάκαμψη από λάθη).
 */
public final class PlateValidator {

    public static final String EXAMPLE = "ΝΖΚ-1234";

    public static final String MSG_EMPTY =
            "Γράψε την πινακίδα του αυτοκινήτου, π.χ. ΝΖΚ-1234.";
    public static final String MSG_FORMAT =
            "Η πινακίδα έχει 3 γράμματα και 4 αριθμούς, π.χ. ΝΖΚ-1234.";
    /** Χρήση: String.format(MSG_BAD_LETTER, "Θ") */
    public static final String MSG_BAD_LETTER =
            "Το γράμμα «%s» δεν υπάρχει σε πινακίδες. Επιτρέπονται: Α Β Ε Ζ Η Ι Κ Μ Ν Ο Ρ Τ Υ Χ.";

    /** Τα λατινικά γράμματα και τα αντίστοιχα ελληνικά, στην ίδια σειρά. */
    private static final String LATIN = "ABEZHIKMNOPTYX";
    private static final String GREEK = "ΑΒΕΖΗΙΚΜΝΟΡΤΥΧ";

    /** 3 γράμματα, προαιρετικά κενό ή παύλα, 4 ψηφία. Οι παρενθέσεις είναι "ομάδες" που κρατάμε. */
    private static final Pattern LOOSE = Pattern.compile("(\\p{L}{3})[ -]?(\\d{4})");
    /** Η τελική σωστή μορφή: 3 γράμματα, παύλα, 4 ψηφία με πρώτο από 1 έως 9. */
    private static final Pattern STRICT = Pattern.compile("\\p{L}{3}-[1-9]\\d{3}");

    private PlateValidator() { }

    /**
     * Καθαρίζει ό,τι έγραψε ο χρήστης: κενά έξω, κεφαλαία, λατινικά -> ελληνικά,
     * και αν έχει σχήμα πινακίδας, το γράφει ως "ΝΖΚ-1234".
     * Παράδειγμα: "  nzk 1234 " -> "ΝΖΚ-1234"
     */
    public static String normalize(String input) {
        if (input == null) {
            return "";
        }
        String upper = input.trim().toUpperCase();

        StringBuilder sb = new StringBuilder();
        for (char c : upper.toCharArray()) {
            int i = LATIN.indexOf(c);
            sb.append(i >= 0 ? GREEK.charAt(i) : c);
        }
        String text = sb.toString();

        Matcher m = LOOSE.matcher(text);
        if (m.matches()) {
            return m.group(1) + "-" + m.group(2);
        }
        return text;
    }

    /** Επιστρέφει null αν η πινακίδα είναι σωστή, αλλιώς το μήνυμα λάθους για τον χρήστη. */
    public static String validate(String input) {
        String plate = normalize(input);

        // 1. κενό
        if (plate.isEmpty()) {
            return MSG_EMPTY;
        }
        // 2. λάθος σχήμα (λίγα/πολλά γράμματα ή ψηφία, ή πρώτο ψηφίο 0)
        if (!STRICT.matcher(plate).matches()) {
            return MSG_FORMAT;
        }
        // 3. γράμμα που δεν υπάρχει σε πινακίδες (π.χ. Θ, Λ, Σ)
        for (int i = 0; i < 3; i++) {
            char c = plate.charAt(i);
            if (GREEK.indexOf(c) < 0) {
                return String.format(MSG_BAD_LETTER, String.valueOf(c));
            }
        }
        return null;
    }

    /** Βολική μέθοδος: true αν validate() δεν βρήκε λάθος. */
    public static boolean isValid(String input) {
        return validate(input) == null;
    }
}
