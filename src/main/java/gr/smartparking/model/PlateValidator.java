package gr.smartparking.model;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Validation of a Greek car licence plate: 3 letters, dash, 4 digits (1000-9999), e.g. ΝΖΚ-1234.
 * Plates use only the 14 Greek letters that look like Latin ones:
 *     Α Β Ε Ζ Η Ι Κ Μ Ν Ο Ρ Τ Υ Χ
 *
 * User-friendly (principle of "forgiving errors" / error prevention):
 *   - accepts lowercase, spaces, no dash:   "νζκ 1234" -> valid
 *   - accepts a Latin keyboard:            "NZK-1234" -> valid (N->Ν, Z->Ζ, K->Κ)
 * Error messages say what is wrong AND give an example (Nielsen: help users recover from errors).
 */
public final class PlateValidator {

    public static final String EXAMPLE = "ΝΖΚ-1234";

    public static final String MSG_EMPTY =
            "Γράψε την πινακίδα του αυτοκινήτου, π.χ. ΝΖΚ-1234.";
    public static final String MSG_FORMAT =
            "Η πινακίδα έχει 3 γράμματα και 4 αριθμούς, π.χ. ΝΖΚ-1234.";
    /** Usage: String.format(MSG_BAD_LETTER, "Θ") */
    public static final String MSG_BAD_LETTER =
            "Το γράμμα «%s» δεν υπάρχει σε πινακίδες. Επιτρέπονται: Α Β Ε Ζ Η Ι Κ Μ Ν Ο Ρ Τ Υ Χ.";

    /** The Latin letters and their Greek equivalents, in the same order. */
    private static final String LATIN = "ABEZHIKMNOPTYX";
    private static final String GREEK = "ΑΒΕΖΗΙΚΜΝΟΡΤΥΧ";

    /** 3 letters, optional space or dash, 4 digits. The parentheses are "groups" we capture. */
    private static final Pattern LOOSE = Pattern.compile("(\\p{L}{3})[ -]?(\\d{4})");
    /** The final valid format: 3 letters, dash, 4 digits with the first one from 1 to 9. */
    private static final Pattern STRICT = Pattern.compile("\\p{L}{3}-[1-9]\\d{3}");

    private PlateValidator() { }

    /**
     * Cleans up what the user typed: trims spaces, uppercases, Latin -> Greek,
     * and if it has the shape of a plate, writes it as "ΝΖΚ-1234".
     * Example: "  nzk 1234 " -> "ΝΖΚ-1234"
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

    /** Returns null if the plate is valid, otherwise the error message for the user. */
    public static String validate(String input) {
        String plate = normalize(input);

        // 1. empty
        if (plate.isEmpty()) {
            return MSG_EMPTY;
        }
        // 2. wrong shape (too few/many letters or digits, or first digit 0)
        if (!STRICT.matcher(plate).matches()) {
            return MSG_FORMAT;
        }
        // 3. a letter that is not used on plates (e.g. Θ, Λ, Σ)
        for (int i = 0; i < 3; i++) {
            char c = plate.charAt(i);
            if (GREEK.indexOf(c) < 0) {
                return String.format(MSG_BAD_LETTER, String.valueOf(c));
            }
        }
        return null;
    }

    /** Convenience method: true if validate() found no error. */
    public static boolean isValid(String input) {
        return validate(input) == null;
    }
}
