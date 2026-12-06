package gr.smartparking.model;

import org.junit.jupiter.api.Test;

import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.*;

class CardValidatorTest {

    private static final YearMonth NOW = YearMonth.of(2026, 12);

    @Test
    void acceptsValidTestCards() {
        assertNull(CardValidator.validateNumber("4242 4242 4242 4242"));   // Visa
        assertNull(CardValidator.validateNumber("5555555555554444"));      // Mastercard
        assertNull(CardValidator.validateNumber("2223003122003222"));      // Mastercard (2-series)
        assertNull(CardValidator.validateNumber("3782 822463 10005"));     // American Express
    }

    @Test
    void detectsBrand() {
        assertEquals(CardBrand.VISA, CardBrand.detect("4242"));
        assertEquals(CardBrand.MASTERCARD, CardBrand.detect("5555"));
        assertEquals(CardBrand.MASTERCARD, CardBrand.detect("2223"));
        assertEquals(CardBrand.AMEX, CardBrand.detect("37"));
        assertEquals(CardBrand.OTHER, CardBrand.detect("6011"));
    }

    @Test
    void rejectsBadNumbers() {
        assertEquals(CardValidator.MSG_NUMBER_EMPTY, CardValidator.validateNumber("  "));
        assertEquals(CardValidator.MSG_NUMBER_DIGITS, CardValidator.validateNumber("4242 abcd"));
        assertEquals("Η κάρτα Visa έχει 16 ψηφία.", CardValidator.validateNumber("4242 4242 4242 424"));
        assertEquals(CardValidator.MSG_NUMBER_INVALID, CardValidator.validateNumber("4242 4242 4242 4243"));
        // two adjacent digits swapped: Luhn catches it
        assertEquals(CardValidator.MSG_NUMBER_INVALID, CardValidator.validateNumber("4242 4242 4242 2442"));
    }

    @Test
    void checksExpiry() {
        assertNull(CardValidator.validateExpiry("12/26", NOW));   // valid until the end of the month
        assertNull(CardValidator.validateExpiry("0828", NOW));
        assertEquals(CardValidator.MSG_EXPIRY_PAST, CardValidator.validateExpiry("11/26", NOW));
        assertEquals(CardValidator.MSG_EXPIRY_MONTH, CardValidator.validateExpiry("13/27", NOW));
        assertEquals(CardValidator.MSG_EXPIRY_FORMAT, CardValidator.validateExpiry("8/2028", NOW));
        assertEquals(CardValidator.MSG_EXPIRY_EMPTY, CardValidator.validateExpiry("", NOW));
        assertEquals(CardValidator.MSG_EXPIRY_FAR, CardValidator.validateExpiry("01/99", NOW));
    }

    @Test
    void cvvLengthDependsOnBrand() {
        assertNull(CardValidator.validateCvv("123", "4242424242424242"));
        assertEquals("Το CVV έχει 3 ψηφία.", CardValidator.validateCvv("1234", "4242424242424242"));
        assertNull(CardValidator.validateCvv("1234", "378282246310005"));
        assertEquals("Το CVV έχει 4 ψηφία.", CardValidator.validateCvv("123", "378282246310005"));
        assertEquals(CardValidator.MSG_CVV_EMPTY, CardValidator.validateCvv("", "4242"));
    }

    @Test
    void checksHolder() {
        assertNull(CardValidator.validateHolder("N. Papadopoulos"));
        assertNull(CardValidator.validateHolder("Νίκος Παπαδόπουλος"));
        assertEquals(CardValidator.MSG_HOLDER_EMPTY, CardValidator.validateHolder(" "));
        assertEquals(CardValidator.MSG_HOLDER_FORMAT, CardValidator.validateHolder("Nikos 123"));
    }

    @Test
    void savedCardKeepsOnlyLastFourDigits() {
        PaymentCard card = CardValidator.toCard("4242 4242 4242 4242", "08/28", "n. papadopoulos");
        assertEquals("4242", card.getLast4());
        assertEquals(CardBrand.VISA, card.getBrand());
        assertEquals(YearMonth.of(2028, 8), card.getExpiry());
        assertEquals("N. PAPADOPOULOS", card.getHolder());
        assertEquals("Visa •••• 4242", card.getLabel());
        assertEquals("08/28", card.getExpiryText());
    }
}
