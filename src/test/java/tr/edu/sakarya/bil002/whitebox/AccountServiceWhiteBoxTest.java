package tr.edu.sakarya.bil002.whitebox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.dto.AccountSummary;
import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.repository.TransactionRepository;
import tr.edu.sakarya.bil002.service.AccountService;
import tr.edu.sakarya.bil002.service.TransactionService;

/**
 * Beyaz kutu testleri: AccountService ve TransactionService icindeki dallari ve zamana/koda bagli kusurlari hedefler.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
class AccountServiceWhiteBoxTest {

    private static final double TOL = 0.001;

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private TransactionRepository transactionRepository;

    @Test
    void calculateInterest_standartHesap_tamBolunenBakiye_dogruFaiz() {
        Account hesap = accountService.createAccount("WhiteBox Standart", "STANDARD", 12_000.0);
        Account guncel = accountService.calculateInterest(hesap.getAccountNumber());
        assertEquals(12_030.0, guncel.getBalance(), TOL);
    }

    @Test
    void calculateInterest_premiumHesap_tamBolunenBakiye_dogruFaiz() {
        Account hesap = accountService.createAccount("WhiteBox Premium", "PREMIUM", 12_000.0);
        Account guncel = accountService.calculateInterest(hesap.getAccountNumber());
        assertEquals(12_050.0, guncel.getBalance(), TOL);
    }

    @Test
    void withdraw_gunlukLimitKontrol_standart() {
        Account hesap = accountService.createAccount("WhiteBox Limit Std", "STANDARD", 10_000.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), 6_000.0));
    }

    @Test
    void withdraw_gunlukLimitKontrol_premium() {
        Account hesap = accountService.createAccount("WhiteBox Limit Pre", "PREMIUM", 30_000.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), 25_000.0));
    }

    @Test
    void withdraw_premiumGunlukLimitAltinda_basarili() {
        Account hesap = accountService.createAccount("WhiteBox Limit Pre Ok", "PREMIUM", 30_000.0);
        Account guncel = accountService.withdraw(hesap.getAccountNumber(), 15_000.0);
        assertEquals(15_000.0, guncel.getBalance(), TOL);
    }

    @Tag("hata")
    @Test
    void withdraw_premiumGunlukLimit_tam20000TL_cekilebilmeli() {
        // R-3.5 / Bolum 3: PREMIUM gunluk cekim limiti 20.000 TL kapsayicidir (dahil).
        Account hesap = accountService.createAccount("WhiteBox Pre Sinir", "PREMIUM", 30_000.0);
        Account guncel = accountService.withdraw(hesap.getAccountNumber(), 20_000.0);
        assertEquals(10_000.0, guncel.getBalance(), TOL);
    }

    @Tag("hata")
    @Test
    void withdraw_oncekiGunCekimi_bugunkuLimiteDahilEdilmemeli() {
        // G-6 / Bolum 3 / R-3.5: Onceki gunun cekimleri bugunun gunluk limitine dahil edilmez.
        Account hesap = accountService.createAccount("WhiteBox Tarih", "STANDARD", 10_000.0);
        Transaction dunkuCekim = new Transaction(
                hesap.getAccountNumber(),
                TransactionType.WITHDRAWAL,
                5_000.0,
                10_000.0,
                "Onceki gun cekimi",
                TransactionStatus.SUCCESS);
        dunkuCekim.setTimestamp(LocalDateTime.now().minusDays(1));
        transactionRepository.save(dunkuCekim);

        Account guncel = accountService.withdraw(hesap.getAccountNumber(), 1_000.0);
        assertEquals(9_000.0, guncel.getBalance(), TOL);
    }

    @Tag("hata")
    @Test
    void withdraw_basarisizDeneme_failedKayitOlusmali() {
        // R-3.8 / Bolum 6: Reddedilen para cekme denemesinde FAILED kaydi olusmalidir.
        Account hesap = accountService.createAccount("WhiteBox Failed Withdraw", "STANDARD", 100.0);
        assertThrows(InsufficientBalanceException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), 500.0));
        List<Transaction> gecmis = accountService.getTransactionHistory(hesap.getAccountNumber());
        assertEquals(1, gecmis.size());
        assertEquals(TransactionStatus.FAILED, gecmis.get(0).getStatus());
    }

    @Tag("hata")
    @Test
    void withdraw_kapaliHesap_reddedilmeli() {
        // R-3.3: CLOSED hesaptan para cekimi reddedilmelidir.
        Account hesap = accountService.createAccount("WhiteBox Closed Withdraw", "STANDARD", 100.0);
        accountService.closeAccount(hesap.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), 10.0));
    }

    @Test
    void findAccountVeGetAllAccounts_dalKontrolu() {
        Account hesap = accountService.createAccount("WhiteBox Sorgu", "STANDARD", 250.0);
        Optional<Account> bulunan = accountService.findAccount(hesap.getAccountNumber());
        assertTrue(bulunan.isPresent());
        assertFalse(accountService.getAllAccounts().isEmpty());
    }

    @Test
    void nullParametreDallari_gecersizGirdiReddedilmeli() {
        Account hesap = accountService.createAccount("WhiteBox Null", "STANDARD", 500.0);
        Account alici = accountService.createAccount("WhiteBox Alici", "STANDARD", 100.0);

        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount(null, "STANDARD", 0.0));
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("Ali", null, 0.0));
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), null));
        assertThrows(IllegalArgumentException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), null));
        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(hesap.getAccountNumber(), alici.getAccountNumber(), null));
        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(hesap.getAccountNumber(), alici.getAccountNumber(), -5.0));
    }

    @Test
    void transactionService_gecmisGunlukToplamVeOzetFiltreleme_dalKontrolu() {
        Account hesap = accountService.createAccount("WhiteBox Tx", "STANDARD", 5_000.0);
        Account alici = accountService.createAccount("WhiteBox Tx Alici", "STANDARD", 100.0);
        accountService.deposit(hesap.getAccountNumber(), 500.0);
        accountService.withdraw(hesap.getAccountNumber(), 200.0);
        accountService.transfer(hesap.getAccountNumber(), alici.getAccountNumber(), 100.0);

        Transaction basarisiz = new Transaction(
                hesap.getAccountNumber(),
                TransactionType.DEPOSIT,
                999.0,
                5_200.0,
                "Basarisiz yatirma",
                TransactionStatus.FAILED);
        transactionRepository.save(basarisiz);

        List<Transaction> gecmis = accountService.getTransactionHistory(hesap.getAccountNumber());
        double cekilenToplam = transactionService.getDailyWithdrawalTotal(hesap.getAccountNumber());
        AccountSummary ozet = accountService.getAccountSummary(hesap.getAccountNumber());

        assertEquals(4, gecmis.size());
        assertEquals(200.0, cekilenToplam, TOL);
        assertEquals(500.0, ozet.totalDeposited(), TOL);
        assertEquals(200.0, ozet.totalWithdrawn(), TOL);
        assertEquals(4, ozet.transactionCount());
    }
}
