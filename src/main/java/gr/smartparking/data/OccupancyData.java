package gr.smartparking.data;

import java.time.DayOfWeek;
import java.util.HashMap;
import java.util.Map;

/**
 * Προσομοιωμένα "ιστορικά" δεδομένα πληρότητας: για κάθε ζώνη, ημέρα και ώρα δίνει
 * την πιθανότητα (0-100%) να βρεις ελεύθερη θέση.
 *
 * Δεν υπάρχει πραγματικός server. Κάθε ζώνη ακολουθεί ένα από 3 μοτίβα της πόλης
 * (εμπορικό κέντρο, νυχτερινή ζωή, παραλία) και προστίθεται μικρή σταθερή "τυχαιότητα",
 * ώστε οι ζώνες να διαφέρουν μεταξύ τους αλλά το ίδιο ερώτημα να δίνει πάντα το ίδιο αποτέλεσμα.
 */
public final class OccupancyData {

    /** Μοτίβο κίνησης μιας ζώνης. */
    public enum Profile { COMMERCIAL, NIGHTLIFE, WATERFRONT }

    private final Map<String, Profile> profiles = new HashMap<>();

    public void register(String zoneId, Profile profile) {
        profiles.put(zoneId, profile);
    }

    /** Πιθανότητα (3-97%) να βρεις θέση στη ζώνη zoneId, την ημέρα day, στις hour:00. */
    public int chanceOfSpace(String zoneId, DayOfWeek day, int hour) {
        Profile profile = profiles.getOrDefault(zoneId, Profile.COMMERCIAL);
        double occupied = baseOccupancy(profile, day, hour)
                + noise(zoneId, 0, 0) * 0.05          // κάθε ζώνη λίγο διαφορετική
                + noise(zoneId, day.getValue(), hour) * 0.06;
        int percent = (int) Math.round((1.0 - occupied) * 100);
        return Math.max(3, Math.min(97, percent));
    }

    public ForecastLevel levelFor(String zoneId, DayOfWeek day, int hour) {
        return ForecastLevel.of(chanceOfSpace(zoneId, day, hour));
    }

    /** Πόσο γεμάτη (0.0-1.0) είναι συνήθως μια ζώνη με αυτό το μοτίβο. */
    private static double baseOccupancy(Profile profile, DayOfWeek day, int hour) {
        boolean saturday = day == DayOfWeek.SATURDAY;
        boolean sunday = day == DayOfWeek.SUNDAY;
        boolean weekend = saturday || sunday;
        // Τρίτη, Πέμπτη, Παρασκευή τα μαγαζιά είναι ανοιχτά και απόγευμα
        boolean longShopDay = day == DayOfWeek.TUESDAY || day == DayOfWeek.THURSDAY || day == DayOfWeek.FRIDAY;

        return switch (profile) {
            case COMMERCIAL -> {
                if (sunday) yield (hour >= 12 && hour <= 20) ? 0.40 : 0.25;
                if (saturday) yield (hour >= 10 && hour <= 15) ? 0.90 : (hour >= 8 && hour <= 20 ? 0.55 : 0.30);
                if (hour < 8) yield 0.25;
                if (hour < 10) yield 0.60;
                if (hour < 14) yield 0.86;
                if (hour < 17) yield 0.70;
                if (hour < 21) yield longShopDay ? 0.84 : 0.58;
                yield 0.45;
            }
            case NIGHTLIFE -> {
                boolean night = hour >= 20 || hour <= 2;
                boolean busyNight = day == DayOfWeek.FRIDAY || saturday;
                if (night) yield busyNight ? 0.95 : 0.82;
                if (hour >= 13 && hour <= 16) yield 0.62;
                yield weekend ? 0.55 : 0.42;
            }
            case WATERFRONT -> {
                if (weekend && hour >= 11 && hour <= 21) yield 0.88;
                if (hour >= 18 && hour <= 22) yield 0.70;
                yield 0.45;
            }
        };
    }

    /** Σταθερός "θόρυβος" στο [-1, 1]: ίδια είσοδος δίνει πάντα ίδιο αποτέλεσμα. */
    private static double noise(String zoneId, int a, int b) {
        int h = (zoneId + ":" + a + ":" + b).hashCode();
        h ^= (h >>> 16);
        h *= 0x45d9f3b;
        h ^= (h >>> 16);
        return ((h & 0xffff) / 65535.0) * 2 - 1;
    }
}
