package gr.smartparking.data;

import gr.smartparking.data.OccupancyData.Profile;
import gr.smartparking.model.ParkingSession;
import gr.smartparking.model.Zone;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Όλα τα δεδομένα της εφαρμογής, στη μνήμη (δεν υπάρχει βάση δεδομένων).
 * Υπάρχει ένα μόνο αντικείμενο (singleton), που το παίρνεις από παντού με DataStore.get().
 *
 * Κρατάει και την "κατάσταση" της ροής ανάμεσα στις οθόνες:
 *   selectedZone   - η ζώνη που πάτησε ο χρήστης «Κράτηση» στην Αναζήτηση
 *   currentSession - η στάθμευση που τρέχει τώρα (null αν δεν υπάρχει)
 *   history        - οι στάθμευσεις που τελείωσαν
 */
public final class DataStore {

    private static final DataStore INSTANCE = new DataStore();

    public static DataStore get() {
        return INSTANCE;
    }

    private final OccupancyData occupancy = new OccupancyData();
    private final List<Zone> zones = new ArrayList<>();
    private final List<ParkingSession> history = new ArrayList<>();

    private Zone selectedZone;
    private ParkingSession currentSession;

    private DataStore() {
        // Δημοτικές ζώνες στο κέντρο της Θεσσαλονίκης (ενδεικτικές τιμές).
        //    id     μοτίβο               όνομα           λεπτά  μέγ.ώρες  €/ώρα  ΑμεΑ   EV
        addZone("TSI", Profile.COMMERCIAL, "Τσιμισκή",        5,  2, 1.20, true,  false);
        addZone("ARI", Profile.COMMERCIAL, "Αριστοτέλους",    3,  2, 1.20, true,  false);
        addZone("KOR", Profile.COMMERCIAL, "Π. Κορομηλά",     4,  3, 1.00, true,  false);
        addZone("EGN", Profile.COMMERCIAL, "Εγνατία",         6,  4, 0.80, false, false);
        addZone("LAD", Profile.NIGHTLIFE,  "Λαδάδικα",        9,  3, 1.00, false, true);
        addZone("VAL", Profile.NIGHTLIFE,  "Βαλαωρίτου",      7,  3, 1.00, false, false);
        addZone("PAR", Profile.WATERFRONT, "Νέα Παραλία",    10,  4, 0.80, true,  true);
    }

    private void addZone(String id, Profile profile, String name, int walkMinutes,
                         int maxHours, double pricePerHour, boolean disabledSpots, boolean evCharging) {
        occupancy.register(id, profile);
        zones.add(new Zone(id, name, walkMinutes, maxHours, pricePerHour, disabledSpots, evCharging));
    }

    public List<Zone> getZones() { return Collections.unmodifiableList(zones); }

    public OccupancyData getOccupancy() { return occupancy; }

    public List<ParkingSession> getHistory() { return history; }

    public Zone getSelectedZone() { return selectedZone; }
    public void setSelectedZone(Zone zone) { this.selectedZone = zone; }

    public ParkingSession getCurrentSession() { return currentSession; }
    public void setCurrentSession(ParkingSession session) { this.currentSession = session; }
}
