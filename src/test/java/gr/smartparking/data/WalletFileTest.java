package gr.smartparking.data;

import gr.smartparking.model.CardBrand;
import gr.smartparking.model.PaymentCard;
import gr.smartparking.model.Wallet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.*;

class WalletFileTest {

    @Test
    void savesAndLoadsBack(@TempDir Path dir) {
        WalletFile file = new WalletFile(dir.resolve("wallet.tsv"));
        Wallet w = new Wallet();
        w.addCard(new PaymentCard(CardBrand.AMEX, "0005", YearMonth.of(2029, 3), "N. PAPADOPOULOS"));
        w.topUp(2000, "Apple Pay", LocalDateTime.of(2026, 12, 5, 16, 0));
        w.pay(170, "Στάθμευση Βενιζέλου", LocalDateTime.of(2026, 12, 5, 17, 0));
        file.save(w);

        Wallet loaded = new Wallet();
        assertTrue(file.loadInto(loaded));
        assertEquals(1830, loaded.getBalanceCents());
        assertEquals("American Express •••• 0005", loaded.getCards().get(0).getLabel());
        assertEquals(YearMonth.of(2029, 3), loaded.getCards().get(0).getExpiry());
        assertEquals("Στάθμευση Βενιζέλου", loaded.getTransactions().get(0).getDescription());
    }

    @Test
    void missingFileLoadsNothing(@TempDir Path dir) {
        assertFalse(new WalletFile(dir.resolve("none.tsv")).loadInto(new Wallet()));
    }
}
