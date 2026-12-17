package tr.edu.sakarya.bil002.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class AccountControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String hesapOlustur(String ad, String tur, double bakiye) throws Exception {
        String body = String.format(java.util.Locale.US,
                "{\"ownerName\":\"%s\",\"accountType\":\"%s\",\"initialBalance\":%.2f}", ad, tur, bakiye);
        MvcResult result = mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("accountNumber").asText();
    }

    @Test
    void createAccount_gecerliIstek_201Donmeli() throws Exception {
        String body = """
                {
                  "ownerName": "Test Kullanici",
                  "accountType": "STANDARD",
                  "initialBalance": 1000.0
                }
                """;
        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").isNotEmpty())
                .andExpect(jsonPath("$.ownerName").value("Test Kullanici"))
                .andExpect(jsonPath("$.accountType").value("STANDARD"))
                .andExpect(jsonPath("$.balance").value(1000.0))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void createAccount_gecersizGirdiVeBozukJson_400Donmeli() throws Exception {
        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ownerName\":\"\",\"accountType\":\"STANDARD\",\"initialBalance\":100.0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{bozuk-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getAllAccounts_200ListeDonmeli() throws Exception {
        hesapOlustur("Liste Musteri", "STANDARD", 200.0);
        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getAccount_mevcutHesap_200Donmeli() throws Exception {
        String no = hesapOlustur("Detay Musteri", "STANDARD", 300.0);
        mockMvc.perform(get("/api/accounts/{no}", no))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value(no))
                .andExpect(jsonPath("$.balance").value(300.0));
    }

    @Test
    @Tag("hata")
    void getAccount_bulunamayan_404Donmeli() throws Exception {
        mockMvc.perform(get("/api/accounts/9999999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void deposit_basariliVeHataliDurumlar() throws Exception {
        String no = hesapOlustur("Yatirma Musteri", "STANDARD", 500.0);

        mockMvc.perform(post("/api/accounts/{no}/deposit", no)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":250.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(750.0));

        mockMvc.perform(post("/api/accounts/{no}/deposit", no)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(post("/api/accounts/{no}/deposit", no)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":15000.0}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));

        mockMvc.perform(post("/api/accounts/9999999999/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":100.0}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void withdraw_basariliVeHataliDurumlar() throws Exception {
        String no = hesapOlustur("Cekme Musteri", "STANDARD", 500.0);

        mockMvc.perform(post("/api/accounts/{no}/withdraw", no)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":150.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(350.0));

        mockMvc.perform(post("/api/accounts/{no}/withdraw", no)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":-10.0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(post("/api/accounts/{no}/withdraw", no)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":900.0}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));

        mockMvc.perform(post("/api/accounts/9999999999/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":10.0}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void freezeUnfreezeClose_basariliVeHataliDurumlar() throws Exception {
        String no = hesapOlustur("Durum Musteri", "STANDARD", 0.0);

        mockMvc.perform(post("/api/accounts/{no}/unfreeze", no))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        mockMvc.perform(post("/api/accounts/{no}/freeze", no))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FROZEN"));

        mockMvc.perform(post("/api/accounts/{no}/deposit", no)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":50.0}"))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/accounts/{no}/unfreeze", no))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        mockMvc.perform(post("/api/accounts/{no}/close", no))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));

        mockMvc.perform(post("/api/accounts/{no}/close", no))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/accounts/{no}/freeze", no))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/accounts/9999999999/freeze"))
                .andExpect(status().isNotFound());
    }

    @Test
    void interest_basariliVeHataliDurumlar() throws Exception {
        String no = hesapOlustur("Faiz Musteri", "STANDARD", 12000.0);

        mockMvc.perform(post("/api/accounts/{no}/interest", no))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(12030.0));

        mockMvc.perform(post("/api/accounts/{no}/freeze", no))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/accounts/{no}/interest", no))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/accounts/9999999999/interest"))
                .andExpect(status().isNotFound());
    }

    @Test
    void transactionsVeAlternatifYol_basariliVe404() throws Exception {
        String no = hesapOlustur("Gecmis Musteri", "STANDARD", 500.0);
        mockMvc.perform(post("/api/accounts/{no}/deposit", no)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":100.0}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/accounts/{no}/transactions", no))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("DEPOSIT"));

        mockMvc.perform(get("/api/transactions/{no}", no))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("DEPOSIT"));

        mockMvc.perform(get("/api/accounts/9999999999/transactions"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/transactions/9999999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void transfer_basariliVeHataliDurumlar() throws Exception {
        String k = hesapOlustur("Gonderen", "STANDARD", 500.0);
        String h = hesapOlustur("Alici", "STANDARD", 100.0);

        String okBody = String.format("{\"fromAccount\":\"%s\",\"toAccount\":\"%s\",\"amount\":200.0}", k, h);
        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(okBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(200.0));

        String badBody = String.format("{\"fromAccount\":\"%s\",\"toAccount\":\"%s\",\"amount\":-5.0}", k, h);
        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badBody))
                .andExpect(status().isBadRequest());

        String lowBody = String.format("{\"fromAccount\":\"%s\",\"toAccount\":\"%s\",\"amount\":9999.0}", k, h);
        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(lowBody))
                .andExpect(status().isUnprocessableEntity());

        String nfBody = String.format("{\"fromAccount\":\"%s\",\"toAccount\":\"9999999999\",\"amount\":10.0}", k);
        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nfBody))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/accounts/{no}/freeze", k))
                .andExpect(status().isOk());

        String frBody = String.format("{\"fromAccount\":\"%s\",\"toAccount\":\"%s\",\"amount\":10.0}", k, h);
        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(frBody))
                .andExpect(status().isConflict());
    }

    @Test
    void getAccountSummary_tddEndpoint_basariliVe404() throws Exception {
        String no = hesapOlustur("Ozet Musteri", "STANDARD", 1000.0);
        mockMvc.perform(post("/api/accounts/{no}/deposit", no)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":400.0}"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/accounts/{no}/withdraw", no)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":150.0}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/accounts/{no}/summary", no))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value(no))
                .andExpect(jsonPath("$.currentBalance").value(1250.0))
                .andExpect(jsonPath("$.totalDeposited").value(400.0))
                .andExpect(jsonPath("$.totalWithdrawn").value(150.0))
                .andExpect(jsonPath("$.transactionCount").value(2));

        mockMvc.perform(get("/api/accounts/9999999999/summary"))
                .andExpect(status().isNotFound());
    }
}
