package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Step definitions for account transfer scenarios.
 */
public class HesapIslemleriAdimlari {

    @Autowired
    private AccountService accountService;

    private Account gonderen;
    private Account alici;
    private Exception yakalananHata;

    @Given("sender account with balance {string} and receiver account with balance {string} exist")
    public void hesaplarMevcut(String gonderenBakiye, String aliciBakiye) {
        gonderen = accountService.createAccount("Gonderen Kullanici", "STANDARD", Double.parseDouble(gonderenBakiye));
        alici = accountService.createAccount("Alici Kullanici", "STANDARD", Double.parseDouble(aliciBakiye));
        yakalananHata = null;
    }

    @When("{string} TL is transferred from sender account to receiver account")
    public void transferYapilir(String tutar) {
        try {
            accountService.transfer(gonderen.getAccountNumber(), alici.getAccountNumber(), Double.parseDouble(tutar));
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    @Then("sender account balance should be {string} TL")
    public void gonderenBakiyeKontrol(String beklenen) {
        double gercek = accountService.getAccount(gonderen.getAccountNumber()).getBalance();
        assertEquals(Double.parseDouble(beklenen), gercek, 0.001);
    }

    @Then("receiver account balance should be {string} TL")
    public void aliciBakiyeKontrol(String beklenen) {
        double gercek = accountService.getAccount(alici.getAccountNumber()).getBalance();
        assertEquals(Double.parseDouble(beklenen), gercek, 0.001);
    }

    @Then("transfer operation should be rejected")
    public void transferReddedilmeli() {
        assertNotNull(yakalananHata, "Transfer isleminin reddedilmesi bekleniyordu");
    }
}