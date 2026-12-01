package gr.smartparking.data;

/**
 * Τρία επίπεδα πρόβλεψης, όπως στις κάρτες του Figma.
 * Το χρώμα δεν είναι η μόνη ένδειξη: κάθε επίπεδο έχει και κείμενο (προσβασιμότητα).
 */
public enum ForecastLevel {
    HIGH("Υψηλή πιθανότητα να βρεις θέση", "forecast-high"),
    MEDIUM("Μέτρια πιθανότητα να βρεις θέση", "forecast-medium"),
    LOW("Χαμηλή πιθανότητα να βρεις θέση", "forecast-low");

    private final String text;
    private final String styleClass;

    ForecastLevel(String text, String styleClass) {
        this.text = text;
        this.styleClass = styleClass;
    }

    public String text() { return text; }
    public String styleClass() { return styleClass; }

    /** 60% και πάνω = Υψηλή, 35-59% = Μέτρια, κάτω από 35% = Χαμηλή. */
    public static ForecastLevel of(int percent) {
        if (percent >= 60) return HIGH;
        if (percent >= 35) return MEDIUM;
        return LOW;
    }
}
