package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.service.AccountService;

public class EkSenaryoAdimlari {

    @Autowired
    private AccountService accountService;

    private Account aktifHesap;
    private Exception sonHata;

    @Given("yeni hesap acma islemi icin hazirlik yapilir")
    public void yeniHesapHazirlik() {
        aktifHesap = null;
        sonHata = null;
    }

    @When("{string} adinda ve {string} TL baslangic bakiyeli {string} hesap acilir")
    public void gecerliHesapAcilir(String sahipAdi, String bakiyeStr, String hesapTipi) {
        sonHata = null;
        aktifHesap = accountService.createAccount(sahipAdi, hesapTipi, Double.parseDouble(bakiyeStr));
    }

    @When("{string} adinda ve {string} TL baslangic bakiyeli {string} hesap acilmaya calisilir")
    public void gecersizHesapAcilmayaCalisilir(String sahipAdi, String bakiyeStr, String hesapTipi) {
        sonHata = null;
        try {
            aktifHesap = accountService.createAccount(sahipAdi, hesapTipi, Double.parseDouble(bakiyeStr));
        } catch (Exception e) {
            sonHata = e;
        }
    }

    @Then("hesap basariyla olusturulur ve bakiyesi {string} TL olur")
    public void hesapBasariylaOlusturulur(String beklenenBakiyeStr) {
        assertNotNull(aktifHesap);
        assertEquals(Double.parseDouble(beklenenBakiyeStr),
                accountService.getAccount(aktifHesap.getAccountNumber()).getBalance(), 0.001);
    }

    @Then("hesap acma islemi reddedilir")
    public void hesapAcmaReddedilir() {
        assertNotNull(sonHata);
    }

    @Given("{string} TL bakiyeli aktif bir musteri hesabi bulunur")
    public void aktifMusteriHesabiBulunur(String bakiyeStr) {
        sonHata = null;
        aktifHesap = accountService.createAccount("Musteri Hesabi", "STANDARD", Double.parseDouble(bakiyeStr));
    }

    @When("musterinin hesabindan {string} TL cekilir")
    public void musterininHesabindanParaCekilir(String tutarStr) {
        sonHata = null;
        accountService.withdraw(aktifHesap.getAccountNumber(), Double.parseDouble(tutarStr));
    }

    @When("musterinin hesabindan {string} TL cekilmeye calisilir")
    public void musterininHesabindanParaCekilmeyeCalisilir(String tutarStr) {
        sonHata = null;
        try {
            accountService.withdraw(aktifHesap.getAccountNumber(), Double.parseDouble(tutarStr));
        } catch (Exception e) {
            sonHata = e;
        }
    }

    @Then("musteri hesap bakiyesi {string} TL olur")
    public void musteriHesapBakiyesiOlmali(String beklenenBakiyeStr) {
        assertEquals(Double.parseDouble(beklenenBakiyeStr),
                accountService.getAccount(aktifHesap.getAccountNumber()).getBalance(), 0.001);
    }

    @Then("para cekme islemi reddedilir ve bakiye {string} TL kalir")
    public void paraCekmeReddedilirVeBakiyeKalir(String beklenenBakiyeStr) {
        assertNotNull(sonHata);
        assertEquals(Double.parseDouble(beklenenBakiyeStr),
                accountService.getAccount(aktifHesap.getAccountNumber()).getBalance(), 0.001);
    }

    @When("musteri hesabi dondurulur")
    public void musteriHesabiDondurulur() {
        accountService.freezeAccount(aktifHesap.getAccountNumber());
    }

    @When("dondurulmus musteri hesabi yeniden acilir")
    public void dondurulmusMusteriHesabiYenidenAcilir() {
        accountService.unfreezeAccount(aktifHesap.getAccountNumber());
    }

    @When("musteri hesabi kapatilir")
    public void musteriHesabiKapatilir() {
        accountService.closeAccount(aktifHesap.getAccountNumber());
    }

    @Then("hesap durumu {string} olur")
    public void hesapDurumuOlmali(String beklenenDurum) {
        assertEquals(AccountStatus.valueOf(beklenenDurum),
                accountService.getAccount(aktifHesap.getAccountNumber()).getStatus());
    }

    @When("hesaba aylik faiz uygulanir")
    public void hesabaAylikFaizUygulanir() {
        sonHata = null;
        accountService.calculateInterest(aktifHesap.getAccountNumber());
    }

    @Then("faiz sonrasi hesap bakiyesi {string} TL degerinden buyuk olur")
    public void faizSonrasiBakiyeBuyukOlmali(String altSinirStr) {
        assertTrue(accountService.getAccount(aktifHesap.getAccountNumber()).getBalance()
                > Double.parseDouble(altSinirStr));
    }

    @When("hesaba aylik faiz uygulanmaya calisilir")
    public void hesabaAylikFaizUygulanmayaCalisilir() {
        sonHata = null;
        try {
            accountService.calculateInterest(aktifHesap.getAccountNumber());
        } catch (Exception e) {
            sonHata = e;
        }
    }

    @Then("faiz islemi reddedilir")
    public void faizIslemiReddedilir() {
        assertNotNull(sonHata);
    }
}
