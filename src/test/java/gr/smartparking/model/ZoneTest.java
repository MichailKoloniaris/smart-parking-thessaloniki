package gr.smartparking.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ZoneTest {

    private final Zone koromila = new Zone("KOR", "Π. Κορομηλά", 4, 3, 1.00, true, false);

    @Test
    void keepsItsValues() {
        assertEquals("KOR", koromila.getId());
        assertEquals("Π. Κορομηλά", koromila.getName());
        assertEquals(4, koromila.getWalkMinutes());
        assertEquals(3, koromila.getMaxHours());
        assertEquals(1.00, koromila.getPricePerHour(), 0.001);
        assertTrue(koromila.hasDisabledSpots());
        assertFalse(koromila.hasEvCharging());
    }

    @Test
    void describeMatchesFigma() {
        assertEquals("Έως 3 ώρες · 1,00€/ώρα", koromila.describe());
        Zone egnatia = new Zone("EGN", "Εγνατία", 6, 4, 0.80, false, false);
        assertEquals("Έως 4 ώρες · 0,80€/ώρα", egnatia.describe());
    }
}
