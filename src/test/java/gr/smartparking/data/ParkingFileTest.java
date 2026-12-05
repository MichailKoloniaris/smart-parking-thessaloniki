package gr.smartparking.data;

import gr.smartparking.model.ParkingSession;
import gr.smartparking.model.Zone;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ParkingFileTest {

    private final Zone ermou = new Zone("ERM", "Ερμού", 3, 4, 1.70, true, false);

    private Zone find(String id) {
        return id.equals("ERM") ? ermou : null;
    }

    @Test
    void savesActiveAndHistoryAndLoadsBack(@TempDir Path dir) {
        ParkingFile file = new ParkingFile(dir.resolve("parkings.tsv"));
        LocalDateTime start = LocalDateTime.of(2026, 12, 5, 16, 0);
        ParkingSession active = new ParkingSession(ermou, "ΝΖΚ-1234", 2, start);
        ParkingSession past = new ParkingSession(ermou, "ΙΚΑ-4321", 1, start.minusDays(1));
        past.end();
        file.save(active, "CARD", "4242", List.of(past));

        ParkingFile.Data data = file.load(this::find);
        assertNotNull(data);
        assertTrue(data.active.isActive());
        assertEquals(start, data.active.getStart());
        assertEquals(2, data.active.getHours());
        assertEquals("CARD", data.activePaymentKind);
        assertEquals("4242", data.activeCardLast4);
        assertEquals(1, data.history.size());
        assertFalse(data.history.get(0).isActive());
        assertEquals("ΙΚΑ-4321", data.history.get(0).getPlate());
    }

    @Test
    void endedSessionIsNotSavedAsActive(@TempDir Path dir) {
        ParkingFile file = new ParkingFile(dir.resolve("parkings.tsv"));
        ParkingSession s = new ParkingSession(ermou, "ΝΖΚ-1234", 1, LocalDateTime.of(2026, 12, 5, 16, 0));
        s.end();
        file.save(s, "BALANCE", null, List.of());
        assertNull(file.load(this::find).active);
    }

    @Test
    void missingFileReturnsNull(@TempDir Path dir) {
        assertNull(new ParkingFile(dir.resolve("none.tsv")).load(this::find));
    }
}
