package gr.smartparking.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.*;

class WalletTest {

    private static final LocalDateTime T = LocalDateTime.of(2026, 12, 5, 16, 0);

    @Test
    void topUpAndPay() {
        Wallet w = new Wallet();
        w.topUp(1000, "Apple Pay", T);
        w.pay(340, "Στάθμευση Ερμού", T.plusHours(1));
        assertEquals(660, w.getBalanceCents());
        assertEquals(2, w.getTransactions().size());
        assertEquals(-340, w.getTransactions().get(0).getCents());   // πιο πρόσφατη πρώτη
        assertEquals("Φόρτιση με Apple Pay", w.getTransactions().get(1).getDescription());
    }

    @Test
    void cannotPayMoreThanBalance() {
        Wallet w = new Wallet();
        w.topUp(500, "Apple Pay", T);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> w.pay(510, "x", T));
        assertEquals("Το υπόλοιπο δεν φτάνει: λείπουν 0,10€.", ex.getMessage());
        assertEquals(500, w.getBalanceCents());   // δεν άλλαξε τίποτα
        assertTrue(w.canPay(500));
    }

    @Test
    void rejectsDuplicateCardAndNotifiesChanges() {
        Wallet w = new Wallet();
        int[] changes = {0};
        w.setOnChange(() -> changes[0]++);
        PaymentCard card = new PaymentCard(CardBrand.VISA, "4242", YearMonth.of(2028, 8), "N. P");
        w.addCard(card);
        assertThrows(IllegalStateException.class,
                () -> w.addCard(new PaymentCard(CardBrand.VISA, "4242", YearMonth.of(2028, 8), "OTHER")));
        w.removeCard(card);
        assertTrue(w.getCards().isEmpty());
        assertEquals(2, changes[0]);
    }

    @Test
    void moneyFormat() {
        assertEquals("12,50€", Money.format(1250));
        assertEquals("+5,00€", Money.formatSigned(500));
        assertEquals("−3,40€", Money.formatSigned(-340));
        assertEquals(340, Money.toCents(2 * 1.70));
    }
}
