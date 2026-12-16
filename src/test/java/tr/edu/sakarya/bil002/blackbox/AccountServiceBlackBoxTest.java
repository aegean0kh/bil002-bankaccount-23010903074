package tr.edu.sakarya.bil002.blackbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.exception.AccountNotFoundException;
import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Kara kutu testleri: yalnizca Gereksinimler belgesine bakarak yazilmistir.
 * Kasitli hatalari yakalayan testler @Tag("hata") ile isaretlenmistir.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
class AccountServiceBlackBoxTest {

    private static final double TOL = 0.001;

    @Autowired
    private AccountService accountService;

    private Account yeni(String tur, double bakiye) {
        return accountService.createAccount("Test Kullanici", tur, bakiye);
    }

    private double bakiye(Account a) {
        return accountService.getAccount(a.getAccountNumber()).getBalance();
    }

    @Test
    void createAccount_gecerli_aktifOlusur() {
        Account a = yeni("STANDARD", 100.0);
        assertEquals(AccountStatus.ACTIVE, a.getStatus());
        assertEquals(100.0, a.getBalance(), TOL);
    }

    @Test
    void createAccount_bosAd_reddedilmeli() {
        assertThrows(IllegalArgumentException.class,
            () -> accountService.createAccount("   ", "STANDARD", 10.0));
    }

    @Test
    void createAccount_gecersizTur_reddedilmeli() {
        assertThrows(IllegalArgumentException.class,
            () -> accountService.createAccount("Ali", "standard", 10.0));
    }

    @Tag("hata")
    @Test
    void createAccount_negatifBakiye_reddedilmeli() {
        assertThrows(IllegalArgumentException.class,
            () -> accountService.createAccount("Ali", "STANDARD", -0.01));
    }

    @Test
    void createAccount_nullBakiye_sifirKabulEdilir() {
        Account a = accountService.createAccount("Ali", "STANDARD", null);
        assertEquals(0.0, a.getBalance(), TOL);
    }

    @Test
    void createAccount_hesapNumarasi_10HaneIlkHaneSifirDegil() {
        Account a = yeni("STANDARD", 0.0);
        assertTrue(a.getAccountNumber().matches("[1-9][0-9]{9}"));
    }

    @Test
    void createAccount_islemKaydiOlusmaz() {
        Account a = yeni("STANDARD", 50.0);
        assertTrue(accountService.getTransactionHistory(a.getAccountNumber()).isEmpty());
    }

    @Test
    void deposit_gecerliMiktar_basarili() {
        Account a = yeni("STANDARD", 100.0);
        accountService.deposit(a.getAccountNumber(), 50.0);
        assertEquals(150.0, bakiye(a), TOL);
    }

    @Tag("hata")
    @Test
    void deposit_sifirMiktar_reddedilmeli() {
        Account a = yeni("STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class,
            () -> accountService.deposit(a.getAccountNumber(), 0.0));
        assertEquals(100.0, bakiye(a), TOL);
    }

    @Test
    void deposit_negatifMiktar_reddedilmeli() {
        Account a = yeni("STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class,
            () -> accountService.deposit(a.getAccountNumber(), -5.0));
        assertEquals(100.0, bakiye(a), TOL);
    }

    @Test
    void deposit_dondurulmusHesap_reddedilmeli() {
        Account a = yeni("STANDARD", 100.0);
        accountService.freezeAccount(a.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
            () -> accountService.deposit(a.getAccountNumber(), 10.0));
        assertEquals(100.0, bakiye(a), TOL);
    }

    @Test
    void deposit_kapaliHesap_reddedilmeli() {
        Account a = yeni("STANDARD", 0.0);
        accountService.closeAccount(a.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
            () -> accountService.deposit(a.getAccountNumber(), 10.0));
    }

    @Test
    void deposit_olmayanHesap_bulunamadi() {
        assertThrows(AccountNotFoundException.class,
            () -> accountService.deposit("9999999999", 10.0));
    }

    @Tag("hata")
    @Test
    void deposit_basarisizDeneme_failedKayitOlusur() {
        Account a = yeni("STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class,
            () -> accountService.deposit(a.getAccountNumber(), -1.0));
        List<Transaction> gecmis = accountService.getTransactionHistory(a.getAccountNumber());
        assertEquals(1, gecmis.size());
        assertEquals(TransactionStatus.FAILED, gecmis.get(0).getStatus());
    }

    @Tag("hata")
    @Test
    void deposit_sifirTL_sinirDegeri() {
        Account a = yeni("STANDARD", 0.0);
        assertThrows(IllegalArgumentException.class,
            () -> accountService.deposit(a.getAccountNumber(), 0.0));
    }

    @Test
    void deposit_birKurus_minimumGecerli() {
        Account a = yeni("STANDARD", 0.0);
        accountService.deposit(a.getAccountNumber(), 0.01);
        assertEquals(0.01, bakiye(a), TOL);
    }

    @Test
    void deposit_standartMaksimum_10000TL() {
        Account a = yeni("STANDARD", 0.0);
        accountService.deposit(a.getAccountNumber(), 10000.0);
        assertEquals(10000.0, bakiye(a), TOL);
    }

    @Test
    void deposit_standartMaksimumuAsan_10001TL() {
        Account a = yeni("STANDARD", 0.0);
        assertThrows(LimitExceededException.class,
            () -> accountService.deposit(a.getAccountNumber(), 10000.01));
        assertEquals(0.0, bakiye(a), TOL);
    }

    @Test
    void deposit_premiumMaksimum_50000TL() {
        Account a = yeni("PREMIUM", 0.0);
        accountService.deposit(a.getAccountNumber(), 50000.0);
        assertEquals(50000.0, bakiye(a), TOL);
    }

    @Test
    void deposit_premiumMaksimumuAsan_50000_01TL() {
        Account a = yeni("PREMIUM", 0.0);
        assertThrows(LimitExceededException.class,
            () -> accountService.deposit(a.getAccountNumber(), 50000.01));
    }

    @Tag("hata")
    @Test
    void withdraw_tamBakiye_cekilebilmeli() {
        Account a = yeni("STANDARD", 100.0);
        accountService.withdraw(a.getAccountNumber(), 100.0);
        assertEquals(0.0, bakiye(a), TOL);
    }

    @Test
    void withdraw_bakiyedenFazla_reddedilmeli() {
        Account a = yeni("STANDARD", 100.0);
        assertThrows(InsufficientBalanceException.class,
            () -> accountService.withdraw(a.getAccountNumber(), 100.01));
        assertEquals(100.0, bakiye(a), TOL);
    }

    @Test
    void withdraw_standartGunlukLimit_tam5000TL() {
        Account a = yeni("STANDARD", 5000.0);
        accountService.deposit(a.getAccountNumber(), 5000.0);
        accountService.withdraw(a.getAccountNumber(), 5000.0);
        assertEquals(5000.0, bakiye(a), TOL);
    }

    @Test
    void withdraw_standartGunlukLimitAsimi_reddedilmeli() {
        Account a = yeni("STANDARD", 5000.0);
        accountService.deposit(a.getAccountNumber(), 5000.0);
        accountService.withdraw(a.getAccountNumber(), 5000.0);
        assertThrows(LimitExceededException.class,
            () -> accountService.withdraw(a.getAccountNumber(), 0.01));
    }

    @Test
    void withdraw_sifirMiktar_reddedilmeli() {
        Account a = yeni("STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class,
            () -> accountService.withdraw(a.getAccountNumber(), 0.0));
    }

    @Tag("hata")
    @Test
    void withdraw_dondurulmusHesap_reddedilmeli() {
        Account a = yeni("STANDARD", 100.0);
        accountService.freezeAccount(a.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
            () -> accountService.withdraw(a.getAccountNumber(), 10.0));
    }

    @Test
    void hesap_aktiftenDonduruldu() {
        Account a = yeni("STANDARD", 100.0);
        assertEquals(AccountStatus.FROZEN,
            accountService.freezeAccount(a.getAccountNumber()).getStatus());
        assertEquals(100.0, bakiye(a), TOL);
    }

    @Test
    void hesap_aktifHesapDondurmaKaldirma_reddedilmeli() {
        Account a = yeni("STANDARD", 0.0);
        assertThrows(InvalidAccountStateException.class,
            () -> accountService.unfreezeAccount(a.getAccountNumber()));
    }

    @Test
    void hesap_donduruldutanAktife() {
        Account a = yeni("STANDARD", 100.0);
        accountService.freezeAccount(a.getAccountNumber());
        assertEquals(AccountStatus.ACTIVE,
            accountService.unfreezeAccount(a.getAccountNumber()).getStatus());
        assertEquals(100.0, bakiye(a), TOL);
    }

    @Tag("hata")
    @Test
    void hesap_zatenDondurulmusHesapDondurma_reddedilmeli() {
        Account a = yeni("STANDARD", 0.0);
        accountService.freezeAccount(a.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
            () -> accountService.freezeAccount(a.getAccountNumber()));
    }

    @Test
    void hesap_aktiftenKapali() {
        Account a = yeni("STANDARD", 0.0);
        assertEquals(AccountStatus.CLOSED,
            accountService.closeAccount(a.getAccountNumber()).getStatus());
    }

    @Tag("hata")
    @Test
    void hesap_bakiyeliAktifHesapKapatma_reddedilmeli() {
        Account a = yeni("STANDARD", 10.0);
        assertThrows(InvalidAccountStateException.class,
            () -> accountService.closeAccount(a.getAccountNumber()));
        assertEquals(AccountStatus.ACTIVE,
            accountService.getAccount(a.getAccountNumber()).getStatus());
    }

    @Test
    void hesap_dondurulmusHesapKapatma_bakiyeSifirsa() {
        Account a = yeni("STANDARD", 0.0);
        accountService.freezeAccount(a.getAccountNumber());
        assertEquals(AccountStatus.CLOSED,
            accountService.closeAccount(a.getAccountNumber()).getStatus());
    }

    @Tag("hata")
    @Test
    void hesap_bakiyeliDondurulmusHesapKapatma_reddedilmeli() {
        Account a = yeni("STANDARD", 10.0);
        accountService.freezeAccount(a.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
            () -> accountService.closeAccount(a.getAccountNumber()));
        assertEquals(AccountStatus.FROZEN,
            accountService.getAccount(a.getAccountNumber()).getStatus());
    }

    @Test
    void hesap_kapaliHesapYenidenAcilamaz() {
        Account a = yeni("STANDARD", 0.0);
        accountService.closeAccount(a.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
            () -> accountService.unfreezeAccount(a.getAccountNumber()));
    }

    @Test
    void hesap_kapaliHesapDondurma_reddedilmeli() {
        Account a = yeni("STANDARD", 0.0);
        accountService.closeAccount(a.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
            () -> accountService.freezeAccount(a.getAccountNumber()));
    }

    @Test
    void hesap_kapaliHesapTekrarKapatma_reddedilmeli() {
        Account a = yeni("STANDARD", 0.0);
        accountService.closeAccount(a.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
            () -> accountService.closeAccount(a.getAccountNumber()));
    }

    @Test
    void transfer_ikisiDeAktif_basarili() {
        Account k = yeni("STANDARD", 100.0);
        Account h = yeni("STANDARD", 0.0);
        accountService.transfer(k.getAccountNumber(), h.getAccountNumber(), 40.0);
        assertEquals(60.0, bakiye(k), TOL);
        assertEquals(40.0, bakiye(h), TOL);
    }

    @Test
    void transfer_kaynakDondurulmus_reddedilmeli() {
        Account k = yeni("STANDARD", 100.0);
        Account h = yeni("STANDARD", 0.0);
        accountService.freezeAccount(k.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
            () -> accountService.transfer(k.getAccountNumber(), h.getAccountNumber(), 10.0));
        assertEquals(100.0, bakiye(k), TOL);
        assertEquals(0.0, bakiye(h), TOL);
    }

    @Tag("hata")
    @Test
    void transfer_hedefDondurulmus_reddedilmeli() {
        Account k = yeni("STANDARD", 100.0);
        Account h = yeni("STANDARD", 0.0);
        accountService.freezeAccount(h.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
            () -> accountService.transfer(k.getAccountNumber(), h.getAccountNumber(), 10.0));
        assertEquals(100.0, bakiye(k), TOL);
    }

    @Tag("hata")
    @Test
    void transfer_ayniHesap_reddedilmeli() {
        Account k = yeni("STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class,
            () -> accountService.transfer(k.getAccountNumber(), k.getAccountNumber(), 10.0));
        assertEquals(100.0, bakiye(k), TOL);
    }

    @Test
    void transfer_yetersizBakiye_reddedilmeli() {
        Account k = yeni("STANDARD", 100.0);
        Account h = yeni("STANDARD", 0.0);
        assertThrows(InsufficientBalanceException.class,
            () -> accountService.transfer(k.getAccountNumber(), h.getAccountNumber(), 100.01));
        assertEquals(100.0, bakiye(k), TOL);
        assertEquals(0.0, bakiye(h), TOL);
    }

    @Test
    void transfer_tamBakiye_aktarilabilmeli() {
        Account k = yeni("STANDARD", 100.0);
        Account h = yeni("STANDARD", 0.0);
        accountService.transfer(k.getAccountNumber(), h.getAccountNumber(), 100.0);
        assertEquals(0.0, bakiye(k), TOL);
        assertEquals(100.0, bakiye(h), TOL);
    }

    @Test
    void transfer_sifirTutar_reddedilmeli() {
        Account k = yeni("STANDARD", 100.0);
        Account h = yeni("STANDARD", 0.0);
        assertThrows(IllegalArgumentException.class,
            () -> accountService.transfer(k.getAccountNumber(), h.getAccountNumber(), 0.0));
    }

    @Test
    void transfer_olmayanHedef_bulunamadi() {
        Account k = yeni("STANDARD", 100.0);
        assertThrows(AccountNotFoundException.class,
            () -> accountService.transfer(k.getAccountNumber(), "9999999999", 10.0));
        assertEquals(100.0, bakiye(k), TOL);
    }

    @Test
    void transfer_gunlukCekimLimitineDahilDegil() {
        Account k = yeni("STANDARD", 9000.0);
        Account h = yeni("STANDARD", 0.0);
        accountService.transfer(k.getAccountNumber(), h.getAccountNumber(), 6000.0);
        assertEquals(3000.0, bakiye(k), TOL);
    }

    @Tag("hata")
    @Test
    void interest_standart1000_2_50Faiz() {
        Account a = yeni("STANDARD", 1000.0);
        assertEquals(1002.50, accountService.calculateInterest(a.getAccountNumber()).getBalance(), TOL);
    }

    @Tag("hata")
    @Test
    void interest_premium1000_4_17Faiz() {
        Account a = yeni("PREMIUM", 1000.0);
        assertEquals(1004.17, accountService.calculateInterest(a.getAccountNumber()).getBalance(), TOL);
    }

    @Tag("hata")
    @Test
    void interest_premium2500_50_yuvarlama() {
        Account a = yeni("PREMIUM", 2500.50);
        assertEquals(2510.92, accountService.calculateInterest(a.getAccountNumber()).getBalance(), TOL);
    }

    @Test
    void interest_dondurulmusHesap_reddedilmeli() {
        Account a = yeni("STANDARD", 1000.0);
        accountService.freezeAccount(a.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
            () -> accountService.calculateInterest(a.getAccountNumber()));
        assertEquals(1000.0, bakiye(a), TOL);
    }

    @Test
    void gecmis_enYeniIlkSirada() throws InterruptedException {
        Account a = yeni("STANDARD", 0.0);
        accountService.deposit(a.getAccountNumber(), 10.0);
        Thread.sleep(20);
        accountService.deposit(a.getAccountNumber(), 20.0);
        List<Transaction> g = accountService.getTransactionHistory(a.getAccountNumber());
        assertEquals(2, g.size());
        assertEquals(20.0, g.get(0).getAmount(), TOL);
    }

    @Test
    void gecmis_dondurulmusHesaptaSorgulanabilir() {
        Account a = yeni("STANDARD", 10.0);
        accountService.freezeAccount(a.getAccountNumber());
        assertNotNull(accountService.getTransactionHistory(a.getAccountNumber()));
    }
}