package gr.smartparking.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Ready-made tests for PlateValidator. Don't change them: change the code until they pass. */
class PlateValidatorTest {

    @Test
    void acceptsTheFigmaExample() {
        assertNull(PlateValidator.validate("ΝΖΚ-1234"));
        assertTrue(PlateValidator.isValid("ΝΖΚ-1234"));
    }

    @Test
    void acceptsLowercaseSpacesAndNoDash() {
        assertNull(PlateValidator.validate("νζκ 1234"));
        assertNull(PlateValidator.validate("ΝΖΚ1234"));
        assertNull(PlateValidator.validate("  ΝΖΚ-1234  "));
    }

    @Test
    void acceptsLatinKeyboard() {
        assertNull(PlateValidator.validate("NZK-1234"));
        assertNull(PlateValidator.validate("nzk1234"));
    }

    @Test
    void normalizesToStandardForm() {
        assertEquals("ΝΖΚ-1234", PlateValidator.normalize("  nzk 1234 "));
        assertEquals("ΝΖΚ-1234", PlateValidator.normalize("ΝΖΚ1234"));
        assertEquals("ΙΚΥ-5678", PlateValidator.normalize("iky-5678"));
        assertEquals("", PlateValidator.normalize(null));
    }

    @Test
    void emptyInput() {
        assertEquals(PlateValidator.MSG_EMPTY, PlateValidator.validate(""));
        assertEquals(PlateValidator.MSG_EMPTY, PlateValidator.validate("   "));
        assertEquals(PlateValidator.MSG_EMPTY, PlateValidator.validate(null));
    }

    @Test
    void wrongShapeIsFormatError() {
        assertEquals(PlateValidator.MSG_FORMAT, PlateValidator.validate("ΝΖΚ-12"));    // Figma frame 2b
        assertEquals(PlateValidator.MSG_FORMAT, PlateValidator.validate("ΝΖ-1234"));
        assertEquals(PlateValidator.MSG_FORMAT, PlateValidator.validate("ΝΖΚΑ-1234"));
        assertEquals(PlateValidator.MSG_FORMAT, PlateValidator.validate("ΝΖΚ-12345"));
        assertEquals(PlateValidator.MSG_FORMAT, PlateValidator.validate("1234-ΝΖΚ"));
        assertEquals(PlateValidator.MSG_FORMAT, PlateValidator.validate("ΝΖΚ-0123"));  // does not start with 0
    }

    @Test
    void lettersNotUsedOnPlates() {
        assertEquals(String.format(PlateValidator.MSG_BAD_LETTER, "Θ"),
                PlateValidator.validate("ΘΕΣ-1234"));
        assertEquals(String.format(PlateValidator.MSG_BAD_LETTER, "Λ"),
                PlateValidator.validate("ΝΛΚ-1234"));
        assertEquals(String.format(PlateValidator.MSG_BAD_LETTER, "Q"),
                PlateValidator.validate("QZK-1234"));
    }
}
