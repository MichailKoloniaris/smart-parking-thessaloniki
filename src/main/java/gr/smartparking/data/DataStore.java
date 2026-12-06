package gr.smartparking.data;

import gr.smartparking.data.OccupancyData.Profile;
import gr.smartparking.model.CardBrand;
import gr.smartparking.model.Money;
import gr.smartparking.model.ParkingSession;
import gr.smartparking.model.PaymentCard;
import gr.smartparking.model.PaymentMethod;
import gr.smartparking.model.Wallet;
import gr.smartparking.model.Zone;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * All of the application's data, kept in memory (there is no database).
 * There is a single instance (singleton), available from anywhere via DataStore.get().
 *
 * It also holds the "state" of the flow between screens:
 *   selectedZone   - the zone the user tapped «Κράτηση» (Book) on in Search
 *   currentSession - the parking session running right now (null if there is none)
 *   history        - the parking sessions that have ended
 *   wallet         - balance and cards (saved to a file, see WalletFile)
 * The active session and the history are also saved to a file (see ParkingFile).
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
    private PaymentMethod paymentMethod = PaymentMethod.balance();

    private final Wallet wallet = new Wallet();
    private final WalletFile walletFile = WalletFile.inUserHome();
    private final ParkingFile parkingFile = ParkingFile.inUserHome();

    private DataStore() {
        // Real streets with visitor spaces (white lines) of the City of Thessaloniki's
        // THESi controlled parking system.
        // Sources: thesi.gr/perioxes-efarmogis and the official list of streets (2017).
        // Real rules: €1.70/hour, up to 4 hours in the same sector.
        // Walking minutes, disabled (ΑμεΑ) and EV spaces are indicative (simulation).
        //    id     profile              name                             walk  max.h  €/h  disab. EV

        // Zone A: historic centre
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

        // Zone C: Upper Town (Ano Poli)
        addZone("ADO", Profile.COMMERCIAL, "Αγίου Δημητρίου (Ολυμπιάδος)",  10, 4, 1.70, false, false);
        addZone("KAS", Profile.COMMERCIAL, "Κασσάνδρου",                    10, 4, 1.70, true,  false);

        // Zone E: east
        addZone("OLG", Profile.WATERFRONT, "Βασιλίσσης Όλγας",              12, 4, 1.70, true,  true);
        addZone("BGE", Profile.WATERFRONT, "Βασιλέως Γεωργίου",             11, 4, 1.70, true,  false);
        addZone("ZER", Profile.COMMERCIAL, "Στρατηγού Ναπολέοντος Ζέρβα",   12, 4, 1.70, false, false);

        // New spaces proposed by the municipality in 2026 (next to the Metro and the port)
        addZone("MET", Profile.COMMERCIAL, "Παλαιός Σταθμός (Μετρό)",            9, 4, 1.70, true, true);
        addZone("OKT", Profile.COMMERCIAL, "26ης Οκτωβρίου – Μοναστηρίου",   9, 4, 1.70, false, false);
        addZone("LIM", Profile.WATERFRONT, "Λιμάνι (χώρος P3)",              8, 4, 1.70, true,  true);

        loadWallet();
        loadParkings();
    }

    /**
     * Reads the active session and the history from the file. The first time (no file yet)
     * it puts the demo sessions in the History.
     * If the active session expired while the app was closed, it goes straight to the History.
     */
    private void loadParkings() {
        ParkingFile.Data data = parkingFile.load(this::findZone);
        if (data == null) {
            seedHistory();
        } else {
            history.addAll(data.history);
            if (data.active != null) {
                if (data.active.getEnd().isAfter(LocalDateTime.now())) {
                    currentSession = data.active;
                    paymentMethod = paymentFromFile(data.activePaymentKind, data.activeCardLast4);
                } else {
                    data.active.end();
                    history.add(data.active);
                }
            }
        }
        saveParkings();
    }

    private PaymentMethod paymentFromFile(String kind, String last4) {
        if ("CARD".equals(kind)) {
            for (PaymentCard card : wallet.getCards()) {
                if (card.getLast4().equals(last4)) return PaymentMethod.card(card);
            }
        }
        return "APPLE_PAY".equals(kind) ? PaymentMethod.applePay() : PaymentMethod.balance();
    }

    /** Writes the active session + history to the file. Called after every change to them. */
    public void saveParkings() {
        PaymentCard card = paymentMethod.getCard();
        parkingFile.save(currentSession, paymentMethod.getKind().name(),
                card == null ? null : card.getLast4(), history);
    }

    /** «Λήξη στάθμευσης» (End parking): the current session ends and goes into the History (and the file). */
    public void endCurrentSession() {
        if (currentSession == null) return;
        currentSession.end();
        history.add(currentSession);
        currentSession = null;
        saveParkings();
    }

    /**
     * Reads the wallet from the user's file. The first time (no file yet)
     * it starts with one card and a €5.00 balance, so that it is not empty in the demo.
     * From then on every change is saved immediately.
     */
    private void loadWallet() {
        if (!walletFile.loadInto(wallet)) {
            wallet.addCard(new PaymentCard(CardBrand.VISA, "4821", YearMonth.of(2028, 8), "N. PAPADOPOULOS"));
            wallet.topUp(500, "Apple Pay", LocalDateTime.now().minusDays(3));
        }
        wallet.setOnChange(() -> walletFile.save(wallet));
        walletFile.save(wallet);
    }

    /**
     * A few past parking sessions, so that the History is not empty in the demo
     * (roughly the same as the «5 Ιστορικό» frame in Figma). Dates are relative to today.
     */
    private void seedHistory() {
        LocalDate today = LocalDate.now();
        addPast("MIT", today.minusDays(4), 9, 2);
        addPast("KOM", today.minusDays(7), 19, 2);
        addPast("ASO", today.minusDays(8), 9, 2);
        addPast("VEN", today.minusDays(9), 11, 1);
        addPast("OLG", today.minusDays(45), 17, 3);   // old: only shown with the «Όλες» (All) filter
    }

    private void addPast(String zoneId, LocalDate day, int startHour, int hours) {
        Zone zone = findZone(zoneId);
        if (zone == null) return;
        ParkingSession s = new ParkingSession(zone, "ΝΖΚ-1234", hours, LocalDateTime.of(day, LocalTime.of(startHour, 0)));
        s.end();
        history.add(s);
    }

    /** The zone with this id, or null. */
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

    /** The payment method the user chose in Booking (shown in the Summary). */
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }

    public Wallet getWallet() { return wallet; }

    /**
     * All payment methods for a parking session: balance first, then the cards, then Apple Pay.
     */
    public List<PaymentMethod> getPaymentMethods() {
        List<PaymentMethod> list = new ArrayList<>();
        list.add(PaymentMethod.balance());
        for (PaymentCard card : wallet.getCards()) list.add(PaymentMethod.card(card));
        list.add(PaymentMethod.applePay());
        return list;
    }

    /**
     * Pays for the parking session with the method the user chose.
     * With balance: deducted from the wallet (IllegalStateException if it is not enough).
     * With a card or Apple Pay: simulated, the balance does not change.
     */
    public void payForCurrentSession() {
        if (paymentMethod.getKind() == PaymentMethod.Kind.BALANCE) {
            wallet.pay(Money.toCents(currentSession.getCost()),
                    "Στάθμευση " + currentSession.getZone().getName(), LocalDateTime.now());
        }
        saveParkings();   // from here on the session is active and must "survive" the app being closed
    }

    /** Pays for extending the current session, with the same payment method chosen in Booking. */
    public void payForExtension(int extraHours) {
        if (paymentMethod.getKind() == PaymentMethod.Kind.BALANCE) {
            wallet.pay(Money.toCents(extraHours * currentSession.getZone().getPricePerHour()),
                    "Παράταση " + currentSession.getZone().getName(), LocalDateTime.now());
        }
    }
}
