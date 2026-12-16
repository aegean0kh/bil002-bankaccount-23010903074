package tr.edu.sakarya.bil002.whitebox;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.dto.AccountSummary;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * TDD testleri: hesap ozeti ozelligi icin red-green-refactor dongusu.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
class AccountServiceTddTest {

    private static final double TOL = 0.001;

    @Autowired
    private AccountService accountService;

    @Test
    void getAccountSummary_yatirmaVeCekmeSonrasi_dogruOzetDoner() {
        Account hesap = accountService.createAccount("TDD Kullanici", "STANDARD", 1_000.0);
        accountService.deposit(hesap.getAccountNumber(), 500.0);
        accountService.withdraw(hesap.getAccountNumber(), 200.0);

        AccountSummary ozet = accountService.getAccountSummary(hesap.getAccountNumber());

        assertEquals(hesap.getAccountNumber(), ozet.accountNumber());
        assertEquals(1_300.0, ozet.currentBalance(), TOL);
        assertEquals(500.0, ozet.totalDeposited(), TOL);
        assertEquals(200.0, ozet.totalWithdrawn(), TOL);
        assertEquals(2, ozet.transactionCount());
    }
}