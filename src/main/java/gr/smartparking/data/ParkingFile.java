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
 * Saves the active parking session and the History to a text file in the user's home folder:
 *     ~/.smartparking/parkings.tsv
 * So if you close the app, the countdown "keeps going": we store the start time,
 * and when it is reopened the remaining time is calculated again.
 *
 * One record per line, fields separated by TAB (same idea as WalletFile):
 *     active   MIT   ΝΖΚ-1234   2   2026-12-05T16:00   BALANCE   -
 *     past     VEN   ΝΖΚ-1234   1   2026-12-01T11:00
 * For the active session we also store the payment method (BALANCE / CARD + last 4 digits / APPLE_PAY),
 * so that an extension after reopening is charged the same way.
 */
public final class ParkingFile {

    private static final String SEP = "\t";

    /** What was read from the file. */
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
     * Reads the file. findZone: looks up the zone by id (DataStore::findZone).
     * Returns null if the file does not exist or is corrupted.
     */
    public Data load(Function<String, Zone> findZone) {
        if (!Files.exists(path)) return null;
        try {
            Data data = new Data();
            for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                String[] f = line.split(SEP, -1);
                if (!f[0].equals("active") && !f[0].equals("past")) continue;
                Zone zone = findZone.apply(f[1]);
                if (zone == null) continue;   // zone that no longer exists: skip it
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
