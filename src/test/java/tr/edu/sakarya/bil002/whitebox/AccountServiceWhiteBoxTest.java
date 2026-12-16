package tr.edu.sakarya.bil002.whitebox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.service.AccountService;
import tr.edu.sakarya.bil002.service.TransactionService;

/**
 * Beyaz kutu testleri: AccountService ve TransactionService icindeki dallari hedefler.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
class AccountServiceWhiteBoxTest {

    private static final double TOL = 0.001;

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransactionService transactionService;

    @Test
    void calculateInterest_standartHesap_dogruFaiz() {
        Account hesap = accountService.createAccount("WhiteBox Standart", "STANDARD", 1000.0);
        Account guncel = accountService.calculateInterest(hesap.getAccountNumber());
        assertEquals(1002.0, guncel.getBalance(), TOL);
    }

    @Test
    void calculateInterest_premiumHesap_dogruFaiz() {
        Account hesap = accountService.createAccount("WhiteBox Premium", "PREMIUM", 1000.0);
        Account guncel = accountService.calculateInterest(hesap.getAccountNumber());
        assertEquals(1004.0, guncel.getBalance(), TOL);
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
    void findAccountVeGetAllAccounts_dalKontrolu() {
        Account hesap = accountService.createAccount("WhiteBox Sorgu", "STANDARD", 250.0);
        Optional<Account> bulunan = accountService.findAccount(hesap.getAccountNumber());
        assertTrue(bulunan.isPresent());
        assertFalse(accountService.getAllAccounts().isEmpty());
    }

    @Test
    void transactionService_gecmisVeGunlukToplam_dalKontrolu() {
        Account hesap = accountService.createAccount("WhiteBox Tx", "STANDARD", 5_000.0);
        accountService.deposit(hesap.getAccountNumber(), 500.0);
        accountService.withdraw(hesap.getAccountNumber(), 200.0);

        List<Transaction> gecmis = accountService.getTransactionHistory(hesap.getAccountNumber());
        double cekilenToplam = transactionService.getDailyWithdrawalTotal(hesap.getAccountNumber());

        assertEquals(2, gecmis.size());
        assertEquals(200.0, cekilenToplam, TOL);
    }
}