package gr.smartparking.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ParkingSessionTest {

    private final Zone koromila = new Zone("KOR", "Π. Κορομηλά", 4, 3, 1.00, true, false);
    private final Zone egnatia = new Zone("EGN", "Εγνατία", 6, 4, 0.80, false, false);
    private final LocalDateTime tenOClock = LocalDateTime.of(2026, 12, 1, 10, 0);

    @Test
    void keepsItsValues() {
        ParkingSession s = new ParkingSession(koromila, "ΝΖΚ-1234", 1, tenOClock);
        assertSame(koromila, s.getZone());
        assertEquals("ΝΖΚ-1234", s.getPlate());
        assertEquals(1, s.getHours());
        assertEquals(tenOClock, s.getStart());
    }

    @Test
    void endAndCost() {
        ParkingSession s = new ParkingSession(koromila, "ΝΖΚ-1234", 1, tenOClock);
        assertEquals(tenOClock.plusHours(1), s.getEnd());
        assertEquals(1.00, s.getCost(), 0.001);

        ParkingSession two = new ParkingSession(egnatia, "ΝΖΚ-1234", 2, tenOClock);
        assertEquals(1.60, two.getCost(), 0.001);
    }

    @Test
    void extendWithinZoneLimit() {
        ParkingSession s = new ParkingSession(koromila, "ΝΖΚ-1234", 1, tenOClock);
        assertTrue(s.canExtend(2));
        s.extend(2);
        assertEquals(3, s.getHours());
        assertEquals(tenOClock.plusHours(3), s.getEnd());
        assertEquals(3.00, s.getCost(), 0.001);
        assertFalse(s.canExtend(1));
    }

    @Test
    void extendBeyondLimitIsRejected() {
        ParkingSession s = new ParkingSession(koromila, "ΝΖΚ-1234", 2, tenOClock);
        assertFalse(s.canExtend(2));
        assertThrows(IllegalStateException.class, () -> s.extend(2));
        assertEquals(2, s.getHours());   // δεν άλλαξε τίποτα
    }

    @Test
    void endStopsTheSession() {
        ParkingSession s = new ParkingSession(koromila, "ΝΖΚ-1234", 1, tenOClock);
        assertTrue(s.isActive());
        s.end();
        assertFalse(s.isActive());
    }
}
