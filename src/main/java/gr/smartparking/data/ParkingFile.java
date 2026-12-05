package gr.smartparking.data;

import gr.smartparking.model.ParkingSession;
import gr.smartparking.model.Zone;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Αποθηκεύει την ενεργή στάθμευση και το Ιστορικό σε αρχείο κειμένου στον φάκελο του χρήστη:
 *     ~/.smartparking/parkings.tsv
 * Έτσι, αν κλείσεις την εφαρμογή, η αντίστροφη μέτρηση "συνεχίζει": κρατάμε την ώρα έναρξης,
 * και όταν ξανανοίξει υπολογίζεται πάλι πόσος χρόνος απομένει.
 *
 * Μία εγγραφή ανά γραμμή, πεδία χωρισμένα με TAB (ίδια ιδέα με το WalletFile):
 *     active   MIT   ΝΖΚ-1234   2   2026-12-05T16:00   BALANCE   -
 *     past     VEN   ΝΖΚ-1234   1   2026-12-01T11:00
 * Στην ενεργή κρατάμε και τον τρόπο πληρωμής (BALANCE / CARD + 4 τελευταία ψηφία / APPLE_PAY),
 * ώστε μια παράταση μετά το άνοιγμα να χρεωθεί με τον ίδιο τρόπο.
 */
public final class ParkingFile {

    private static final String SEP = "\t";

    /** Τι διαβάστηκε από το αρχείο. */
    public static final class Data {
        public ParkingSession active;
        public String activePaymentKind;
        public String activeCardLast4;
        public final List<ParkingSession> history = new ArrayList<>();
    }

    private final Path path;

    public ParkingFile(Path path) {
        this.path = path;
    }

    public static ParkingFile inUserHome() {
        return new ParkingFile(Path.of(System.getProperty("user.home"), ".smartparking", "parkings.tsv"));
    }

    /**
     * Διαβάζει το αρχείο. findZone: βρίσκει τη ζώνη από το id (DataStore::findZone).
     * Επιστρέφει null αν το αρχείο δεν υπάρχει ή είναι χαλασμένο.
     */
    public Data load(Function<String, Zone> findZone) {
        if (!Files.exists(path)) return null;
        try {
            Data data = new Data();
            for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                String[] f = line.split(SEP, -1);
                if (!f[0].equals("active") && !f[0].equals("past")) continue;
                Zone zone = findZone.apply(f[1]);
                if (zone == null) continue;   // ζώνη που δεν υπάρχει πια: την προσπερνάμε
                ParkingSession s = new ParkingSession(zone, f[2], Integer.parseInt(f[3]), LocalDateTime.parse(f[4]));
                if (f[0].equals("active")) {
                    data.active = s;
                    data.activePaymentKind = f[5];
                    data.activeCardLast4 = f[6];
                } else {
                    s.end();
                    data.history.add(s);
                }
            }
            return data;
        } catch (IOException | RuntimeException e) {
            System.err.println("Δεν διαβάστηκε το " + path + ": " + e);
            return null;
        }
    }

    public void save(ParkingSession active, String paymentKind, String cardLast4, List<ParkingSession> history) {
        List<String> lines = new ArrayList<>();
        if (active != null && active.isActive()) {
            lines.add(String.join(SEP, "active", active.getZone().getId(), active.getPlate(),
                    Integer.toString(active.getHours()), active.getStart().withNano(0).toString(),
                    paymentKind, cardLast4 == null ? "-" : cardLast4));
        }
        for (ParkingSession s : history) {
            lines.add(String.join(SEP, "past", s.getZone().getId(), s.getPlate(),
                    Integer.toString(s.getHours()), s.getStart().withNano(0).toString()));
        }
        try {
            Files.createDirectories(path.getParent());
            Files.write(path, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Δεν αποθηκεύτηκαν οι στάθμευσεις στο " + path + ": " + e);
        }
    }
}
