package gr.smartparking.data;

import gr.smartparking.data.OccupancyData.Profile;
import gr.smartparking.model.ParkingSession;
import gr.smartparking.model.Zone;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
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
    private String paymentMethod = "Κάρτα •••• 4821";

    private DataStore() {
        // Πραγματικοί δρόμοι με θέσεις επισκεπτών (λευκές γραμμές) του συστήματος
        // ελεγχόμενης στάθμευσης THESi του Δήμου Θεσσαλονίκης.
        // Πηγές: thesi.gr/perioxes-efarmogis και η επίσημη λίστα οδών (2017).
        // Πραγματικοί κανόνες: 1,70 €/ώρα, έως 4 ώρες στον ίδιο τομέα.
        // Τα λεπτά με τα πόδια, ΑμεΑ και EV είναι ενδεικτικά (προσομοίωση).
        //    id     μοτίβο               όνομα                            λεπτά μέγ.ώρες €/ώρα ΑμεΑ   EV

        // Α΄ Ζώνη: ιστορικό κέντρο
        addZone("MIT", Profile.COMMERCIAL, "Μητροπόλεως",                    3, 4, 1.70, true,  false);
        addZone("ERM", Profile.COMMERCIAL, "Ερμού",                          3, 4, 1.70, true,  false);
        addZone("PME", Profile.WATERFRONT, "Παύλου Μελά",                    5, 4, 1.70, false, false);
        addZone("EAM", Profile.WATERFRONT, "Εθνικής Αμύνης",                 8, 4, 1.70, true,  true);
        addZone("ASO", Profile.COMMERCIAL, "Αγίας Σοφίας",                   4, 4, 1.70, true,  false);
        addZone("IDR", Profile.NIGHTLIFE,  "Ίωνος Δραγούμη",                 6, 4, 1.70, false, false);
        addZone("VEN", Profile.COMMERCIAL, "Βενιζέλου",                      3, 4, 1.70, true,  false);
        addZone("KOM", Profile.NIGHTLIFE,  "Κομνηνών",                       5, 4, 1.70, false, false);
        addZone("XAL", Profile.COMMERCIAL, "Χαλκέων",                        4, 4, 1.70, false, false);
        addZone("PXA", Profile.COMMERCIAL, "Πάρκινγκ Χαλκέων – Φιλίππου",    4, 4, 1.70, true,  true);
        addZone("KNT", Profile.COMMERCIAL, "Καρόλου Ντηλ",                   5, 4, 1.70, false, false);
        addZone("GEN", Profile.COMMERCIAL, "Μητροπολίτου Γενναδίου",         6, 4, 1.70, false, false);
        addZone("PGE", Profile.COMMERCIAL, "Πάρκινγκ Γενναδίου – Φιλίππου",  6, 4, 1.70, true,  true);
        addZone("PPG", Profile.COMMERCIAL, "Παλαιών Πατρών Γερμανού",        6, 4, 1.70, false, false);
        addZone("IAS", Profile.COMMERCIAL, "Ιασωνίδου",                      6, 4, 1.70, false, false);
        addZone("ANG", Profile.WATERFRONT, "Αγγελάκη",                       9, 4, 1.70, true,  false);
        addZone("BHR", Profile.COMMERCIAL, "Βασιλέως Ηρακλείου",             3, 4, 1.70, false, false);
        addZone("FIL", Profile.COMMERCIAL, "Φιλίππου",                       5, 4, 1.70, false, false);
        addZone("ADK", Profile.COMMERCIAL, "Αγίου Δημητρίου (κέντρο)",       6, 4, 1.70, true,  false);
        addZone("KOU", Profile.COMMERCIAL, "Κούσκουρα",                      7, 4, 1.70, false, false);

        // Γ΄ Ζώνη: Άνω Πόλη
        addZone("ADO", Profile.COMMERCIAL, "Αγίου Δημητρίου (Ολυμπιάδος)",  10, 4, 1.70, false, false);
        addZone("KAS", Profile.COMMERCIAL, "Κασσάνδρου",                    10, 4, 1.70, true,  false);

        // Ε΄ Ζώνη: ανατολικά
        addZone("OLG", Profile.WATERFRONT, "Βασιλίσσης Όλγας",              12, 4, 1.70, true,  true);
        addZone("BGE", Profile.WATERFRONT, "Βασιλέως Γεωργίου",             11, 4, 1.70, true,  false);
        addZone("ZER", Profile.COMMERCIAL, "Στρατηγού Ναπολέοντος Ζέρβα",   12, 4, 1.70, false, false);

        // Νέοι χώροι που πρότεινε ο Δήμος το 2026 (δίπλα στο Μετρό και στο λιμάνι)
        addZone("MET", Profile.COMMERCIAL, "Παλαιός Σταθμός (Μετρό)",            9, 4, 1.70, true, true);
        addZone("OKT", Profile.COMMERCIAL, "26ης Οκτωβρίου – Μοναστηρίου",   9, 4, 1.70, false, false);
        addZone("LIM", Profile.WATERFRONT, "Λιμάνι (χώρος P3)",              8, 4, 1.70, true,  true);

        seedHistory();
    }

    /**
     * Μερικές προηγούμενες στάθμευσεις, ώστε το Ιστορικό να μην είναι άδειο στο demo
     * (ίδιες περίπου με το frame «5 Ιστορικό» του Figma). Οι ημερομηνίες είναι σχετικές με σήμερα.
     */
    private void seedHistory() {
        LocalDate today = LocalDate.now();
        addPast("MIT", today.minusDays(4), 9, 2);
        addPast("KOM", today.minusDays(7), 19, 2);
        addPast("ASO", today.minusDays(8), 9, 2);
        addPast("VEN", today.minusDays(9), 11, 1);
        addPast("OLG", today.minusDays(45), 17, 3);   // παλιά: φαίνεται μόνο με «Όλες»
    }

    private void addPast(String zoneId, LocalDate day, int startHour, int hours) {
        Zone zone = findZone(zoneId);
        if (zone == null) return;
        ParkingSession s = new ParkingSession(zone, "ΝΖΚ-1234", hours, LocalDateTime.of(day, LocalTime.of(startHour, 0)));
        s.end();
        history.add(s);
    }

    /** Η ζώνη με αυτό το id, ή null. */
    public Zone findZone(String id) {
        for (Zone z : zones) {
            if (z.getId().equals(id)) return z;
        }
        return null;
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

    /** Ο τρόπος πληρωμής που διάλεξε ο χρήστης στην Κράτηση (φαίνεται στη Σύνοψη). */
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
}
