# BIL 002 Dönem Projesi Test Raporu

- **Öğrenci Adı:** Ege Okhan
- **Öğrenci No:** 23010903074
- **Tarih:** 18 Aralık 2026
- **Kısım 1 Repo URL (BankAccount):** https://github.com/aegean0kh/bil002-bankaccount-23010903074
- **Kısım 2 Repo URL (Selenium + Cucumber):** https://github.com/aegean0kh/bil002-selenium-cucumber-23010903074

Bu rapor BYS üzerinden tek PDF olarak teslim edilir (son tarih: 18 Aralık 2026 Cuma). Bölüm 1–10 Kısım 1 (BankAccount API Testleri), Kısım 2 bölümü ise Selenium + Cucumber web otomasyonu çalışmasını kapsar.

---

# KISIM 1 — BankAccount API Testleri

## 1. Statik Test Sonuçları

| # | Araç | Dosya:Satır | Kural / Bulgu | Önem | Yorum |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | Checkstyle 3.4.0 | Tüm proje (`mvn checkstyle:check`) | 0 Checkstyle ihlali | Bilgi | Proje kod standartlarına tam uyumludur; CI statik analiz adımı hatasız geçmektedir. |
| 2 | Manuel Statik İnceleme | `AccountService.java:166` | `longValue() * annualRate / 100 / 12` tam sayı bölmesi | Kritik | Kuruş hassasiyetini keser; `R-8.3` yarım-yukarı yuvarlama kuralını ihlal eder (H-13). |
| 3 | Manuel Statik İnceleme | `AccountService.java:203` | `validateTransferParties` içinde `target` parametresi kullanılmıyor | Yüksek | Hedef hesabın `ACTIVE` durumu ve aynı hesaba transfer kontrol edilmiyor (`R-4.3`, `R-4.4`). |
| 4 | Manuel Statik İnceleme | `AccountService.java:209` | `amount >= account.getBalance()` sınır hatası | Orta | Tam bakiye çekimini engeller (`R-3.4`, H-06). |
| 5 | Manuel Statik İnceleme | `AccountService.java:222` | `total >= PREMIUM_DAILY_WITHDRAWAL_LIMIT` sınır hatası | Orta | PREMIUM hesapta tam `20.000 TL` çekimi engeller (`R-3.5`, H-07). |
| 6 | Manuel Statik İnceleme | `AccountController.java:46` | `orElse(ResponseEntity.ok(null))` | Orta | Olmayan hesapta `404 Not Found` yerine `200 OK` döner (`R-10.2`, H-14). |
| 7 | Manuel Statik İnceleme | `TransactionService.java:44` | `getDailyWithdrawalTotal` tarih filtresi içermiyor | Yüksek | Önceki günlerin çekimlerini de toplayarak günlük limit sıfırlamasını bozar (`G-6`, H-08). |
| 8 | Manuel Statik İnceleme | `Account.java:24` / `AccountService.java:233` | `accountNumber` için `unique=true` ve çakışma kontrolü yok | Yüksek | Eşzamanlı hesap açılışında benzersizlik garanti edilmez (`R-1.5`, H-15). |

---

## 2. Kara Kutu Test Vakaları

### 2.1 Denklik Sınıfı Tablosu

| Test ID | Giriş | Beklenen | Gerçekleşen | Sonuç |
| :--- | :--- | :--- | :--- | :--- |
| EP-01 | `createAccount("Test Kullanici", "STANDARD", 100.0)` | `ACTIVE` hesap oluşur, bakiye `100.0` | `ACTIVE` hesap oluştu, bakiye `100.0` | ✓ (`createAccount_gecerli_aktifOlusur`) |
| EP-02 | `createAccount("   ", "STANDARD", 10.0)` | `IllegalArgumentException` fırlatılır | `IllegalArgumentException` fırlatıldı | ✓ (`createAccount_bosAd_reddedilmeli`) |
| EP-03 | `createAccount("Ali", "standard", 10.0)` | `IllegalArgumentException` (büyük harf zorunlu) | `IllegalArgumentException` fırlatıldı | ✓ (`createAccount_gecersizTur_reddedilmeli`) |
| EP-04 | `createAccount("Ali", "STANDARD", -0.01)` | `IllegalArgumentException` fırlatılır | İstisna fırlatılmadı, negatif bakiye kabul edildi | X (`createAccount_negatifBakiye_reddedilmeli`) |
| EP-05 | `createAccount("Ali", "STANDARD", null)` | Bakiye `0.0` kabul edilir | Bakiye `0.0` olarak oluşturuldu | ✓ (`createAccount_nullBakiye_sifirKabulEdilir`) |
| EP-06 | `deposit(aktifHesap, 50.0)` (bakiye 100) | Bakiye `150.0` olur | Bakiye `150.0` oldu | ✓ (`deposit_gecerliMiktar_basarili`) |
| EP-07 | `deposit(aktifHesap, -5.0)` | `IllegalArgumentException`, bakiye değişmez | `IllegalArgumentException` fırlatıldı, bakiye korundu | ✓ (`deposit_negatifMiktar_reddedilmeli`) |
| EP-08 | `deposit(dondurulmusHesap, 10.0)` | `InvalidAccountStateException` fırlatılır | `InvalidAccountStateException` fırlatıldı | ✓ (`deposit_dondurulmusHesap_reddedilmeli`) |
| EP-09 | `deposit(kapaliHesap, 10.0)` | `InvalidAccountStateException` fırlatılır | `InvalidAccountStateException` fırlatıldı | ✓ (`deposit_kapaliHesap_reddedilmeli`) |
| EP-10 | `deposit("9999999999", 10.0)` | `AccountNotFoundException` fırlatılır | `AccountNotFoundException` fırlatıldı | ✓ (`deposit_olmayanHesap_bulunamadi`) |
| EP-11 | `deposit(aktifHesap, -1.0)` sonrası geçmiş | 1 adet `FAILED` işlem kaydı oluşur | 0 kayıt oluştu (`FAILED` kaydı yazılmadı) | X (`deposit_basarisizDeneme_failedKayitOlusur`) |
| EP-12 | `withdraw(dondurulmusHesap, 10.0)` | `InvalidAccountStateException` fırlatılır | İstisna fırlatılmadı, çekime izin verildi | X (`withdraw_dondurulmusHesap_reddedilmeli`) |
| EP-13 | `calculateInterest(dondurulmusHesap)` | `InvalidAccountStateException` fırlatılır | `InvalidAccountStateException` fırlatıldı | ✓ (`interest_dondurulmusHesap_reddedilmeli`) |

### 2.2 Sınır Değer Analizi Tablosu

| Test ID | Değişken | Sınır | Test Değeri | Beklenen | Gerçekleşen | Sonuç |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| BVA-01 | Yatırma tutarı (`deposit`) | Alt sınır (`0`) | `0.00` | `IllegalArgumentException` | İstisna fırlatılmadı (`0.0` kabul edildi) | X (`deposit_sifirTL_sinirDegeri`) |
| BVA-02 | Yatırma tutarı (`deposit`) | Min. geçerli (`0,01`) | `0.01` | Bakiye `0.01` olur | Bakiye `0.01` oldu | ✓ (`deposit_birKurus_minimumGecerli`) |
| BVA-03 | `STANDARD` yatırma | Üst sınır (`10.000`) | `10000.00` | Bakiye `10000.0` olur | Bakiye `10000.0` oldu | ✓ (`deposit_standartMaksimum_10000TL`) |
| BVA-04 | `STANDARD` yatırma | Üst sınır + 1 kr | `10000.01` | `LimitExceededException` | `LimitExceededException` fırlatıldı | ✓ (`deposit_standartMaksimumuAsan_10001TL`) |
| BVA-05 | `PREMIUM` yatırma | Üst sınır (`50.000`) | `50000.00` | Bakiye `50000.0` olur | Bakiye `50000.0` oldu | ✓ (`deposit_premiumMaksimum_50000TL`) |
| BVA-06 | `PREMIUM` yatırma | Üst sınır + 1 kr | `50000.01` | `LimitExceededException` | `LimitExceededException` fırlatıldı | ✓ (`deposit_premiumMaksimumuAsan_50000_01TL`) |
| BVA-07 | Çekim tutarı (`withdraw`) | Tam bakiye (`100`) | `100.00` | Bakiye `0.0` olur | `InsufficientBalanceException` fırlatıldı | X (`withdraw_tamBakiye_cekilebilmeli`) |
| BVA-08 | Çekim tutarı (`withdraw`) | Bakiye + 1 kr | `100.01` | `InsufficientBalanceException` | `InsufficientBalanceException` fırlatıldı | ✓ (`withdraw_bakiyedenFazla_reddedilmeli`) |
| BVA-09 | `STANDARD` günlük çekim | Günlük limit (`5.000`) | `5000.00` | Çekim başarılı, kalan `5000.0` | Çekim başarılı, kalan `5000.0` | ✓ (`withdraw_standartGunlukLimit_tam5000TL`) |
| BVA-10 | `STANDARD` günlük çekim | Günlük limit + 1 kr | `5000.00 + 0.01` | `LimitExceededException` | `LimitExceededException` fırlatıldı | ✓ (`withdraw_standartGunlukLimitAsimi_reddedilmeli`) |
| BVA-11 | Çekim tutarı (`withdraw`) | Alt sınır (`0`) | `0.00` | `IllegalArgumentException` | `IllegalArgumentException` fırlatıldı | ✓ (`withdraw_sifirMiktar_reddedilmeli`) |
| BVA-12 | `PREMIUM` günlük çekim | Günlük limit (`20.000`) | `20000.00` | Çekim başarılı, kalan `10000.0` | `LimitExceededException` fırlatıldı | X (`withdraw_premiumGunlukLimit_tam20000TL_cekilebilmeli`) |
| BVA-13 | `PREMIUM` günlük çekim | Günlük limit üstü | `25000.00` | `LimitExceededException` | `LimitExceededException` fırlatıldı | ✓ (`withdraw_gunlukLimitKontrol_premium`) |

### 2.3 Karar Tabloları

#### Transfer Kuralları Karar Tablosu

| Koşul / Eylem | K1 | K2 | K3 | K4 | K5 | K6 |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Koşul 1:** Kaynak hesap durumu | `ACTIVE` | `FROZEN` | `ACTIVE` | `ACTIVE` | `ACTIVE` | `ACTIVE` |
| **Koşul 2:** Hedef hesap durumu | `ACTIVE` | `ACTIVE` | `FROZEN` | `ACTIVE` | `ACTIVE` | `ACTIVE` |
| **Koşul 3:** Kaynak != Hedef | Evet | Evet | Evet | Hayır (Aynı) | Evet | Evet |
| **Koşul 4:** Bakiye yeterli mi (`amount <= bakiye`) | Evet (`40 <= 100`) | Evet | Evet | Evet | Hayır (`100.01 > 100`) | Evet (`100 == 100`) |
| **Eylem:** Transfer gerçekleşir mi? | Evet | Hayır (`InvalidAccountState`) | Hayır (`InvalidAccountState`) | Hayır (`IllegalArgument`) | Hayır (`InsufficientBalance`) | Evet (Tam bakiye) |
| **Test ID** | `transfer_ikisiDeAktif_basarili` | `transfer_kaynakDondurulmus_reddedilmeli` | `transfer_hedefDondurulmus_reddedilmeli` | `transfer_ayniHesap_reddedilmeli` | `transfer_yetersizBakiye_reddedilmeli` | `transfer_tamBakiye_aktarilabilmeli` |
| **Sonuç** | ✓ | ✓ | X | X | ✓ | ✓ |

#### Limit Kuralları Karar Tablosu (Hesap Türü × Tutar)

| Koşul / Eylem | L1 | L2 | L3 | L4 | L5 | L6 | L7 | L8 |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Hesap Türü** | `STANDARD` | `STANDARD` | `PREMIUM` | `PREMIUM` | `STANDARD` | `STANDARD` | `PREMIUM` | `PREMIUM` |
| **İşlem** | `deposit` | `deposit` | `deposit` | `deposit` | `withdraw` | `withdraw` | `withdraw` | `withdraw` |
| **Tutar** | `10.000,00` | `10.000,01` | `50.000,00` | `50.000,01` | `5.000,00` | `5.000,01` | `20.000,00` | `25.000,00` |
| **Beklenen** | Kabul | `LimitExceeded` | Kabul | `LimitExceeded` | Kabul | `LimitExceeded` | Kabul | `LimitExceeded` |
| **Test Metodu** | `deposit_standartMaksimum_10000TL` | `deposit_standartMaksimumuAsan_10001TL` | `deposit_premiumMaksimum_50000TL` | `deposit_premiumMaksimumuAsan_50000_01TL` | `withdraw_standartGunlukLimit_tam5000TL` | `withdraw_standartGunlukLimitAsimi_reddedilmeli` | `withdraw_premiumGunlukLimit_tam20000TL_cekilebilmeli` | `withdraw_gunlukLimitKontrol_premium` |
| **Sonuç** | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | X | ✓ |

### 2.4 Durum Geçiş Tablosu

| Test ID | Başlangıç Durumu | Olay | Beklenen Durum | Gerçekleşen Durum | Sonuç |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ST-01 | `ACTIVE` | `freezeAccount` | `FROZEN` (Başarılı) | `FROZEN` | ✓ (`hesap_aktiftenDonduruldu`) |
| ST-02 | `ACTIVE` | `unfreezeAccount` | `ACTIVE` (Reddedilir) | `InvalidAccountStateException` | ✓ (`hesap_aktifHesapDondurmaKaldirma_reddedilmeli`) |
| ST-03 | `ACTIVE` (bakiye=0) | `closeAccount` | `CLOSED` (Başarılı) | `CLOSED` | ✓ (`hesap_aktiftenKapali`) |
| ST-04 | `ACTIVE` (bakiye=10) | `closeAccount` | `ACTIVE` (Reddedilir) | İstisna atılmadı, hesap kapatıldı | X (`hesap_bakiyeliAktifHesapKapatma_reddedilmeli`) |
| ST-05 | `FROZEN` | `freezeAccount` | `FROZEN` (Reddedilir) | İstisna fırlatılmadı | X (`hesap_zatenDondurulmusHesapDondurma_reddedilmeli`) |
| ST-06 | `FROZEN` | `unfreezeAccount` | `ACTIVE` (Başarılı) | `ACTIVE` | ✓ (`hesap_donduruldutanAktife`) |
| ST-07 | `FROZEN` (bakiye=0) | `closeAccount` | `CLOSED` (Başarılı) | `CLOSED` | ✓ (`hesap_dondurulmusHesapKapatma_bakiyeSifirsa`) |
| ST-08 | `FROZEN` (bakiye=10) | `closeAccount` | `FROZEN` (Reddedilir) | İstisna atılmadı, hesap kapatıldı | X (`hesap_bakiyeliDondurulmusHesapKapatma_reddedilmeli`) |
| ST-09 | `CLOSED` | `freezeAccount` | `CLOSED` (Reddedilir) | `InvalidAccountStateException` | ✓ (`hesap_kapaliHesapDondurma_reddedilmeli`) |
| ST-10 | `CLOSED` | `unfreezeAccount` | `CLOSED` (Reddedilir) | `InvalidAccountStateException` | ✓ (`hesap_kapaliHesapYenidenAcilamaz`) |
| ST-11 | `CLOSED` | `closeAccount` | `CLOSED` (Reddedilir) | `InvalidAccountStateException` | ✓ (`hesap_kapaliHesapTekrarKapatma_reddedilmeli`) |

---

## 3. Beyaz Kutu Test Sonuçları

![JaCoCo Kapsama Raporu](img/jacoco-kapsama.png)

- **`service` Paketi Branch Coverage:** %100.00 (56/56 dal — hedef >= %80)
- **Proje Geneli Branch Coverage:** %96.67 (58/60 dal)
- **Proje Geneli Statement (Instruction) Coverage:** %90.04 (1238/1375)

| Metot | Dal (koşul) | Test Metodu | Kapsandı mı? |
| :--- | :--- | :--- | :--- |
| `AccountService.createAccount` | `ownerName` null/boş, `accountType` geçerli/geçersiz, `initialBalance` null/değerli | `AccountServiceBlackBoxTest`, `nullParametreDallari_gecersizGirdiReddedilmeli` | Evet |
| `AccountService.deposit` | `amount == null`, `amount < 0`, `requireActive`, `checkDepositLimit` (STANDARD/PREMIUM) | `AccountServiceBlackBoxTest`, `nullParametreDallari_gecersizGirdiReddedilmeli` | Evet |
| `AccountService.withdraw` | `amount == null`, `amount <= 0`, `ensureSufficientBalance`, `checkDailyWithdrawalLimit` (STANDARD/PREMIUM) | `withdraw_gunlukLimitKontrol_standart`, `withdraw_gunlukLimitKontrol_premium`, `withdraw_premiumGunlukLimitAltinda_basarili`, `withdraw_premiumGunlukLimit_tam20000TL_cekilebilmeli` | Evet |
| `AccountService.transfer` | `amount == null`, `amount <= 0`, `validateTransferParties`, `source.getBalance() < amount` | `AccountServiceBlackBoxTest`, `nullParametreDallari_gecersizGirdiReddedilmeli` | Evet |
| `AccountService.freezeAccount` / `unfreezeAccount` / `closeAccount` | `CLOSED`, `FROZEN`, `ACTIVE` durum dalları | `AccountServiceBlackBoxTest` (ST-01..ST-11) | Evet |
| `AccountService.calculateInterest` | `requireActive`, `PREMIUM` / `STANDARD` oran seçimi | `calculateInterest_standartHesap_tamBolunenBakiye_dogruFaiz`, `calculateInterest_premiumHesap_tamBolunenBakiye_dogruFaiz` | Evet |
| `TransactionService.getDailyWithdrawalTotal` | Tarih filtresi eksikliği (önceki gün çekimi) ve günlük toplam | `withdraw_oncekiGunCekimi_bugunkuLimiteDahilEdilmemeli`, `transactionService_gecmisGunlukToplamVeOzetFiltreleme_dalKontrolu` | Evet |
| `TransactionService.buildAccountSummary` | `SUCCESS` / `FAILED` filtresi, `DEPOSIT` / `WITHDRAWAL` / diğer tip dalları | `AccountServiceTddTest`, `transactionService_gecmisGunlukToplamVeOzetFiltreleme_dalKontrolu` | Evet |

*Kapsanamayan dallar ve nedenleri:* `service` paketindeki 56 dalın tamamı (**%100**) kapsanmıştır. Proje genelinde kapsanmayan yalnızca 2 dal bulunmaktadır ve ikisi de `GlobalExceptionHandler.handleOther` içindeki beklenmeyen `500 Internal Server Error` (`ex instanceof ErrorResponse`) yakalayıcısına aittir; normal iş akışında kontrolsüz sunucu hatası üretilmediği için bu dallar tetiklenmemiştir.

---

## 4. TDD Uygulaması

- **Özellik:** Hesap özeti sorgulama (`GET /api/accounts/{accountNumber}/summary` -> `AccountSummary`: güncel bakiye, toplam yatırılan, toplam çekilen, işlem sayısı).
- **Kırmızı (Red) — Commit `e7ca8a9`:** `AccountServiceTddTest` sınıfı eklendi. Henüz `AccountSummary` DTO ve `AccountService.getAccountSummary` metodu olmadığı için derleme/test başarısız oldu:
  `[ERROR] AccountServiceTddTest.java: cannot find symbol — class AccountSummary / method getAccountSummary(String)`
- **Yeşil (Green) — Commit `8e694c2`:** `AccountSummary` record DTO ve `AccountService.getAccountSummary` metodu eklenerek TDD testi geçirildi.
- **Yeniden Düzenleme (Refactor) — Commit `b61e5ad`:** Özet hesaplama sorumluluğu `TransactionService.buildAccountSummary(Account)` metoduna taşındı (`TransactionStatus.SUCCESS` filtresi eklendi), `AccountService.getAccountSummary` bu metoda delege edildi ve `AccountController` içine `GET /api/accounts/{accountNumber}/summary` REST ucu eklendi. Ardından `AccountControllerIntegrationTest.getAccountSummary_tddEndpoint_basariliVe404` ve `AccountServiceWhiteBoxTest` ile hem servis hem HTTP katmanı doğrulandı.
- **İlgili commit'ler:** `e7ca8a9` (red) -> `8e694c2` (green) -> `b61e5ad` (refactor)

---

## 5. BDD Senaryoları

Örnek dosya (`ornek_senaryo.feature`) hariç 5 ayrı `.feature` dosyası hazırlanmıştır (toplam 6 dosya, 14 senaryo). `para_cekme.feature` dosyasında `Scenario Outline` + `Examples` ile veri güdümlü senaryolar tanımlanmış; kasıtlı kusur yakalayan 2 senaryo `@hata` etiketi ile işaretlenmiştir.

| Feature Dosyası | Senaryo Sayısı | Açıklama | Sonuç |
| :--- | :--- | :--- | :--- |
| `src/test/resources/features/ornek_senaryo.feature` | 2 | Aktif hesaba para yatırma ve kayıt kontrolü; dondurulmuş hesaba para yatırma reddi | Geçti |
| `src/test/resources/features/hesap_islemleri.feature` | 2 | Aktif hesaplar arası transfer; yetersiz bakiye durumunda transfer reddi | Geçti |
| `src/test/resources/features/hesap_acma.feature` | 2 | Geçerli bilgilerle yeni hesap açma; `@hata` etiketli negatif başlangıç bakiyesi reddi | Geçti (`@hata` kusur yakaladı) |
| `src/test/resources/features/hesap_durumu.feature` | 2 | Aktif hesabı dondurma/yeniden aktifleştirme; sıfır bakiyeli hesabı kapatma | Geçti |
| `src/test/resources/features/para_cekme.feature` | 4 | Aktif hesaptan para çekme, yetersiz bakiye reddi ve `Scenario Outline` (2 örnek) | Geçti |
| `src/test/resources/features/faiz_uygulama.feature` | 3 | Aktif hesaba faiz uygulama, dondurulmuş hesaba faiz reddi ve `@hata` etiketli kuruş yuvarlama kontrolü | Geçti (`@hata` kusur yakaladı) |

---

## 6. Entegrasyon ve API Testleri

`AccountControllerIntegrationTest` ile tüm REST endpoint'leri (`MockMvc`) için başarılı ve hatalı HTTP senaryoları yazılmış; ayrıca `docs/postman/bankaccount.postman_collection.json` (17 istek, her istekte `pm.test(...)` doğrulamaları ve `{{baseUrl}}`, `{{hesapNo}}`, `{{aliciHesapNo}}`, `{{sifirHesapNo}}` değişken akışı) oluşturulup yerel ve canlı servise uygulanmıştır.

| Test ID | Metot | Endpoint | Beklenen Kod | Gerçekleşen Kod | Sonuç |
| :--- | :--- | :--- | :--- | :--- | :--- |
| API-01 | `POST` | `/api/accounts` (geçerli istek) | `201 Created` | `201 Created` | ✓ |
| API-02 | `POST` | `/api/accounts` (boş ad / bozuk JSON) | `400 Bad Request` | `400 Bad Request` | ✓ |
| API-03 | `GET` | `/api/accounts` | `200 OK` | `200 OK` | ✓ |
| API-04 | `GET` | `/api/accounts/{no}` (mevcut hesap) | `200 OK` | `200 OK` | ✓ |
| API-05 | `GET` | `/api/accounts/9999999999` (olmayan hesap) | `404 Not Found` | `200 OK` (`null`) | X (`@Tag("hata")`, H-14) |
| API-06 | `POST` | `/api/accounts/{no}/deposit` (geçerli / eksik alan / limit aşımı / 404) | `200 / 400 / 422 / 404` | `200 / 400 / 422 / 404` | ✓ |
| API-07 | `POST` | `/api/accounts/{no}/withdraw` (geçerli / negatif / yetersiz bakiye / 404) | `200 / 400 / 422 / 404` | `200 / 400 / 422 / 404` | ✓ |
| API-08 | `POST` | `/api/accounts/{no}/freeze` (aktif / kapalı / 404) | `200 / 409 / 404` | `200 / 409 / 404` | ✓ |
| API-09 | `POST` | `/api/accounts/{no}/unfreeze` (dondurulmuş / aktif) | `200 / 409` | `200 / 409` | ✓ |
| API-10 | `POST` | `/api/accounts/{no}/close` (sıfır bakiye / zaten kapalı) | `200 / 409` | `200 / 409` | ✓ |
| API-11 | `POST` | `/api/accounts/{no}/interest` (aktif / dondurulmuş / 404) | `200 / 409 / 404` | `200 / 409 / 404` | ✓ |
| API-12 | `GET` | `/api/accounts/{no}/transactions` (mevcut / 404) | `200 / 404` | `200 / 404` | ✓ |
| API-13 | `GET` | `/api/transactions/{no}` (mevcut / 404) | `200 / 404` | `200 / 404` | ✓ |
| API-14 | `POST` | `/api/transactions/transfer` (geçerli / negatif / yetersiz / 404 / 409) | `200 / 400 / 422 / 404 / 409` | `200 / 400 / 422 / 404 / 409` | ✓ |
| API-15 | `GET` | `/api/accounts/{no}/summary` (TDD ucu: mevcut / 404) | `200 / 404` | `200 / 404` | ✓ |

---

## 7. Performans Testi Sonuçları

Yük ve eşzamanlılık testleri Apache JMeter `5.6.3` kullanılarak canlı servis (`https://lab.mykucukkara.com/s/<TOKEN>/api`) üzerinde yeni açılan aktif hesaplar (`8537171186` ve `7538544915`) ile yürütülmüştür. Güvenlik kuralı gereği öğrenci token'ı rapor ve `.jmx`/`.csv` dosyalarında maskelenmiştir.

| Senaryo | Kullanıcı Sayısı | Ort. Yanıt Süresi (ms) | 90p (ms) | Throughput (istek/sn) | Hata % |
| :--- | :--- | :--- | :--- | :--- | :--- |
| Eşzamanlı Deposit (`POST /accounts/7538544915/deposit`, `10.0` TL) | 50 (2 döngü = 100 istek) | 286.07 | 501.80 | 41.88 | 0.00% |
| Eşzamanlı Transfer (`POST /transactions/transfer`, `8537171186` -> `7538544915`, `10.0` TL) | 20 (2 döngü = 40 istek) | 264.15 | 370.00 | 17.15 | 0.00% |

### Eşzamanlılık, Darboğaz ve Bakiye Tutarlılığı Bulguları

- **Eşzamanlı Deposit (`performans/bankaccount-yuk-testi.jmx` -> `performans/sonuclar/sonuc.csv`, `html-rapor`):** Başlangıç bakiyesi `1000.0` TL iken `100 x 10.0` TL'lik `200 OK` dönen istek sonunda `2000.0` TL beklenmesine rağmen bakiye `1660.0` TL olarak gerçekleşmiştir (**`340.0` TL güncelleme kaybı**).
- **Eşzamanlı Transfer (`performans/bankaccount-transfer-testi.jmx` -> `performans/sonuclar/transfer-sonuc.csv`):** Test öncesi bakiyeler `1000.0` TL ve `1660.0` TL (toplam `2660.0` TL) iken `40 x 10.0` TL'lik transfer sonunda bakiyeler `630.0` TL (`-370.0` TL) ve `2030.0` TL (`+370.0` TL) olmuştur. Toplam bakiye `2660.0` TL korunmuş ancak beklenen `400.0` TL yerine her iki tarafta `30.0` TL'lik güncelleme kaybı oluşmuştur.
- **Performans ve Kök Neden Yorumu:** Her iki senaryoda da HTTP hata oranı `%0.00`, ortalama yanıt süreleri `264–286 ms`, 90. persentil değerleri `370–502 ms` aralığındadır; yani sunucuda ciddi bir CPU/ağ darboğazı görülmemiştir. Ancak tüm istekler `200 OK` döndüğü halde bakiye eksik güncellenmektedir. Bunun nedeni okuma-güncelleme-yazma adımlarında kilit olmamasıdır (race condition / lost update). Çözüm olarak `Account` varlığında `@Version` ile iyimser kilitleme veya `SELECT ... FOR UPDATE` kötümser kilitleme kullanılmalıdır.

---

## 8. CI/CD Pipeline

![GitHub Actions Pipeline](img/github-actions.png)

- **Pipeline Adımları (`.github/workflows/ci.yml`):** Checkstyle (`mvn checkstyle:check` -> 0 ihlal) -> Derleme -> Ana Testler (`mvn test -DexcludedGroups=hata` -> yeşil) -> Hata Testleri (`mvn test -Dgroups=hata`) -> JaCoCo Raporu ve Artifact yükleme.
- **Actions Summary (`@hata` Özeti):** Toplam **21** `@hata` testi (14 Kara Kutu, 4 Beyaz Kutu, 1 Entegrasyon, 2 BDD senaryosu), hatayı yakalayan (kırmızı): **21**, geçen: **0**. Kasıtlı hatalar `src/main/` altında düzeltilmeden bırakıldığı için tüm hata testleri kasıtlı kusurları kanıtlamakta, ana pipeline ise yeşil kalmaktadır.

---

## 9. Bulunan Hatalar

Aşağıdaki 17 hata; yerel kara kutu, beyaz kutu, statik analiz, BDD, API/entegrasyon testleri ve canlı servis (`https://lab.mykucukkara.com/s/<TOKEN>/api`) / JMeter eşzamanlılık testleri ile tespit edilip kanıtlanmıştır.

| Hata No | Açıklama | İhlal Edilen Gereksinim | Yeniden Üretme Adımları | Beklenen / Gerçekleşen | Yakalayan Test | Hangi Teknikle Bulundu | Etki Seviyesi |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| H-01 | Negatif başlangıç bakiyesiyle hesap açılabiliyor | R-1.4 | `createAccount("Ali", "STANDARD", -0.01)` çağrılır | Beklenen: `IllegalArgumentException` (400) / Gerçekleşen: İstisna fırlatılmadı, negatif bakiye kabul edildi | `AccountServiceBlackBoxTest.createAccount_negatifBakiye_reddedilmeli`, `hesap_acma.feature` | EP / BDD | Yüksek |
| H-02 | Başarısız para yatırma denemesinde `FAILED` işlem kaydı oluşturulmuyor | R-2.7 / §6 | Aktif hesaba `deposit(hesap, -1.0)` yapılıp işlem geçmişi sorgulanır | Beklenen: 1 adet `DEPOSIT` `FAILED` kaydı / Gerçekleşen: 0 kayıt oluştu | `AccountServiceBlackBoxTest.deposit_basarisizDeneme_failedKayitOlusur` | EP | Düşük |
| H-03 | Başarısız para çekme denemesinde `FAILED` işlem kaydı oluşturulmuyor | R-3.8 / §6 | `100.0` TL bakiyeli hesaptan `withdraw(hesap, 500.0)` denenip geçmiş sorgulanır | Beklenen: 1 adet `WITHDRAWAL` `FAILED` kaydı / Gerçekleşen: 0 kayıt oluştu | `AccountServiceWhiteBoxTest.withdraw_basarisizDeneme_failedKayitOlusmali` | Beyaz Kutu | Düşük |
| H-04 | Para yatırmada `0.00` TL alt sınır değeri kabul ediliyor | R-2.2 | Aktif hesaba `deposit(hesap, 0.00)` çağrılır | Beklenen: `IllegalArgumentException` (400) / Gerçekleşen: `0.0` kabul edildi | `AccountServiceBlackBoxTest.deposit_sifirTL_sinirDegeri`, `deposit_sifirMiktar_reddedilmeli` | BVA | Orta |
| H-05 | Dondurulmuş (`FROZEN`) veya kapalı (`CLOSED`) hesaptan para çekimine izin veriliyor | R-3.3 | `FROZEN` veya `CLOSED` hesaptan `withdraw(hesap, 10.0)` çağrılır | Beklenen: `InvalidAccountStateException` (409) / Gerçekleşen: Çekime izin verildi (`requireActive` eksik) | `AccountServiceBlackBoxTest.withdraw_dondurulmusHesap_reddedilmeli`, `AccountServiceWhiteBoxTest.withdraw_kapaliHesap_reddedilmeli` | EP / Beyaz Kutu | Yüksek |
| H-06 | Tam bakiyenin çekilmesi reddediliyor | R-3.4 | Bakiyesi `100.0` olan hesaptan `withdraw(hesap, 100.00)` çağrılır | Beklenen: Bakiye `0.0` olur / Gerçekleşen: `InsufficientBalanceException` (`>=` hatası) | `AccountServiceBlackBoxTest.withdraw_tamBakiye_cekilebilmeli` | BVA | Orta |
| H-07 | `PREMIUM` hesapta tam `20.000,00` TL günlük çekim limiti reddediliyor | R-3.5 / §3 | Bakiyesi `30.000` TL olan `PREMIUM` hesaptan `withdraw(hesap, 20000.0)` çağrılır | Beklenen: Çekim başarılı, kalan `10.000` TL / Gerçekleşen: `LimitExceededException` (`>=` hatası) | `AccountServiceWhiteBoxTest.withdraw_premiumGunlukLimit_tam20000TL_cekilebilmeli` | BVA / Beyaz Kutu | Orta |
| H-08 | Günlük çekim limiti tarih filtresi olmadan önceki günlerin çekimlerini de topluyor | G-6 / §3 / R-3.5 | Hesaba dünkü tarihli `5.000` TL `WITHDRAWAL` kaydı eklenip bugün `1.000` TL çekilir | Beklenen: Limit gün başında sıfırlanır, çekim başarılı / Gerçekleşen: `LimitExceededException` fırlatıldı | `AccountServiceWhiteBoxTest.withdraw_oncekiGunCekimi_bugunkuLimiteDahilEdilmemeli` | Beyaz Kutu | Yüksek |
| H-09 | Hedefi dondurulmuş (`FROZEN`) hesaba transfer reddedilmiyor | R-4.3 | `ACTIVE` kaynaktan `FROZEN` hedefe `transfer` çağrılır | Beklenen: `InvalidAccountStateException` (409) / Gerçekleşen: Transfer gerçekleşti | `AccountServiceBlackBoxTest.transfer_hedefDondurulmus_reddedilmeli` | Karar Tablosu | Yüksek |
| H-10 | Bir hesaptan aynı hesaba transfere izin veriliyor | R-4.4 | `transfer(hesap, hesap, 10.0)` çağrılır | Beklenen: `IllegalArgumentException` (400) / Gerçekleşen: İşlem reddedilmedi | `AccountServiceBlackBoxTest.transfer_ayniHesap_reddedilmeli` | Karar Tablosu | Yüksek |
| H-11 | Zaten dondurulmuş (`FROZEN`) hesap tekrar dondurulabiliyor | R-5.1 | `FROZEN` durumdaki hesapta tekrar `freezeAccount` çağrılır | Beklenen: `InvalidAccountStateException` (409) / Gerçekleşen: İstisna fırlatılmadı | `AccountServiceBlackBoxTest.hesap_zatenDondurulmusHesapDondurma_reddedilmeli` | Durum Geçişi | Orta |
| H-12 | Bakiyesi sıfırdan büyük (`ACTIVE` veya `FROZEN`) hesap kapatılabiliyor | R-7.2 | Bakiyesi `10.0` olan `ACTIVE` veya `FROZEN` hesapta `closeAccount` çağrılır | Beklenen: `InvalidAccountStateException` (409) / Gerçekleşen: Hesap kapatıldı | `AccountServiceBlackBoxTest.hesap_bakiyeliAktifHesapKapatma_reddedilmeli`, `hesap_bakiyeliDondurulmusHesapKapatma_reddedilmeli` | Durum Geçişi | Kritik |
| H-13 | Aylık faiz hesabında tam sayı bölmesi kuruşları kesiyor | R-8.3 | `1000.0` TL `STANDARD`/`PREMIUM` veya `2500.50` TL `PREMIUM` hesaba `calculateInterest` çağrılır | Beklenen: `1002.50` / `1004.17` / `2510.92` / Gerçekleşen: `1002.00` / `1004.00` / `2510.50` | `AccountServiceBlackBoxTest.interest_standart1000_2_50Faiz`, `interest_premium1000_4_17Faiz`, `interest_premium2500_50_yuvarlama`, `faiz_uygulama.feature` | BVA / Beyaz Kutu / BDD | Kritik |
| H-14 | Mevcut olmayan hesap sorgulandığında `404` yerine `200 OK` (`null`) dönüyor | R-10.2 | `GET /api/accounts/9999999999` isteği gönderilir | Beklenen: `404 Not Found` / Gerçekleşen: `200 OK` ve boş gövde | `AccountControllerIntegrationTest.getAccount_bulunamayan_404Donmeli` | API / Entegrasyon | Orta |
| H-15 | Hesap numarası üretiminde benzersizlik kontrolü ve veritabanı `UNIQUE` kısıtı yok | R-1.5 | `Account.java` ve `AccountService.generateAccountNumber()` incelenir | Beklenen: Benzersiz hesap numarası garantisi / Gerçekleşen: Rastgele 10 hane kontrolsüz kaydediliyor | Statik analiz incelemesi (`Account.java:24`, `AccountService.java:233`) | Statik Analiz / Beyaz Kutu | Yüksek |
| H-16 | Eşzamanlı para yatırmada yarış durumu (race condition / lost update) oluşuyor | G-4 / R-2.5 | Canlı serviste `7538544915` hesabına (`1000.0` TL) 50 kullanıcı × 2 döngü (`100 × 10.0` TL) eşzamanlı `deposit` gönderilir | Beklenen: `2000.0` TL / Gerçekleşen: `1660.0` TL (`340.0` TL güncelleme kaybı) | `performans/bankaccount-yuk-testi.jmx` | Performans / Canlı Servis | Kritik |
| H-17 | Eşzamanlı transferde yarış durumu nedeniyle eksik bakiye hareketi oluşuyor | G-5 / R-4.6 | Canlı serviste `8537171186` -> `7538544915` yönünde 20 kullanıcı × 2 döngü (`40 × 10.0` TL) eşzamanlı `transfer` yapılır | Beklenen: `400.0` TL hareket (`600.0` / `2060.0`) / Gerçekleşen: `370.0` TL hareket (`630.0` / `2030.0`, `30.0` TL kayıp) | `performans/bankaccount-transfer-testi.jmx` | Performans / Canlı Servis | Kritik |

---

## 10. Sonuç ve Değerlendirme

- **Hangi teknik hangi tür hatayı buldu?**
  - **EP ve BVA:** Geçersiz giriş kontrolleri (`H-01`, `H-04`), eksik `FAILED` işlem kayıtları (`H-02`), sınır operatörü (`>=` yerine `>`) hataları (`H-06`, `H-07`) ve kuruş yuvarlama kusuru (`H-13`).
  - **Karar Tablosu ve Durum Geçişi:** Çoklu koşul ihlalleri (`H-09`, `H-10`) ile yasaklı durum geçişleri (`H-11`, `H-12`).
  - **Beyaz Kutu ve Statik Analiz:** Kodu okumadan fark edilmesi zor olan önceki gün çekimlerinin sıfırlanmaması (`H-08`), `CLOSED` hesaptan çekim (`H-05`), `withdraw` başarısız kayıt eksikliği (`H-03`) ve hesap numarası `unique` kısıt eksikliği (`H-15`).
  - **API / Entegrasyon:** Servis katmanında değil doğrudan controller katmanında bulunan `GET /api/accounts/{no}` `200 OK` hatası (`H-14`).
  - **Performans / Canlı Servis:** Tekil istekte hiç görünmeyen eşzamanlı yarış durumu bakiye kayıpları (`H-16`, `H-17`).
- **Yalnızca belirli bir teknikle bulunabilen hatalar:** `H-08` (tarih filtresi eksikliği) gerçek zamanı beklemeden yalnızca beyaz kutu bakış açısıyla (`TransactionRepository` ile geçmiş tarihli kayıt ekleyerek), `H-14` yalnızca HTTP/MockMvc entegrasyon testiyle, `H-16` ve `H-17` ise yalnızca canlı servis üzerinde JMeter ile paralel yük altında ortaya çıkarılabilmiştir.
- **Projeye yeniden başlasaydım neyi farklı yapardım?** İlk haftadan itibaren her test tekniği için ayrı ve düzenli commit disiplini uygular, canlı servis token'ını hiçbir zaman düz metin olarak dosyalara yazmadan en baştan JMeter/Postman ortam değişkenleriyle yönetir ve beyaz kutu testlerinde uygulamanın hatalı çıktısını onaylamak yerine her doğrulamayı doğrudan `GEREKSINIMLER.md` kurallarına dayandırırdım.

---

# KISIM 2 — Selenium + Cucumber (Web Otomasyonu)

## K2.1 Seçilen Uygulama

- **Site / uygulama:** https://www.saucedemo.com
- **Neden seçildi:** CAPTCHA/2FA gerektirmeyen, otomasyona açık, kararlı demo hesapları ve uçtan uca e-ticaret akışları (giriş, ürün listeleme, sepet yönetimi) sunması nedeniyle.
- **Test edilen akışlar (3 sayfa/işlev):** (1) Giriş akışı (`standard_user` başarılı giriş + `Scenario Outline` ile `locked_out_user`, hatalı şifre ve boş kullanıcı adı hata mesajı doğrulaması), (2) Ürünler sayfasından `Scenario Outline` ile 3 farklı ürünün sepete eklenmesi ve rozet sayacı kontrolü, (3) Sepet sayfasında (`Your Cart`) eklenen ürünün doğrulanması ve sepetten kaldırılıp sepetin boşaldığının doğrulanması.

## K2.2 Senaryo Tablosu

| Feature Dosyası | Senaryo Sayısı | Pozitif/Negatif | Scenario Outline? | Kısa Açıklama |
| :--- | :---: | :---: | :---: | :--- |
| `src/test/resources/features/login.feature` | 4 | Pozitif (1) + Negatif (3) | Evet | Geçerli giriş + `Scenario Outline` ile kilitli kullanıcı, hatalı şifre ve boş kullanıcı adı hata metinleri |
| `src/test/resources/features/cart.feature` | 4 | Pozitif (4) | Evet | `Scenario Outline` ile 3 ürünün sepete eklenip sepet sayfasında doğrulanması + sepetten ürün kaldırma |

## K2.3 Page Object Model Yapısı

| Page Sınıfı | Sorumluluğu (hangi sayfa/eleman) |
| :--- | :--- |
| `LoginPage` | Giriş formu (`#user-name`, `#password`, `#login-button`), hata mesajı (`[data-test='error']`) ve `Products` başlık kontrolü |
| `InventoryPage` | Ürün ekleme butonları (`#add-to-cart-<slug>`), sepet rozeti (`.shopping_cart_badge`) ve sepet bağlantısı (`.shopping_cart_link`) |
| `CartPage` | Sepet sayfası başlığı (`Your Cart`), eklenen ürün isimleri (`.inventory_item_name`), kaldırma butonu (`#remove-<slug>`) ve ürün sayısı (`.cart_item`) |

## K2.4 Bekleme (Wait) Stratejisi

Sabit bekleme (`Thread.sleep`) ve örtük bekleme (`implicitlyWait`) kullanılmamıştır. Tüm Page Object sınıflarında 10 saniyelik açık bekleme (`WebDriverWait`) ile `ExpectedConditions.visibilityOfElementLocated`, `visibilityOfAllElementsLocatedBy`, `elementToBeClickable` ve ürün silme sonrası `invisibilityOfElementLocated` kullanılmıştır. `Hooks` sınıfında `-Dheadless=true` parametresi desteklenmekte ve başarısız senaryolarda otomatik ekran görüntüsü (`target/screenshots/`) kaydedilmektedir.

## K2.5 Karşılaşılan Sorunlar ve Çözümler

- **UTF-8 BOM (`\ufeff`):** PowerShell ile oluşturulan Java dosyalarında BOM nedeniyle `javac` derleme hatası oluştu; tüm kaynak dosyalar BOM'suz UTF-8 (`UTF8Encoding($false)`) ile yazılarak giderildi.
- **Ürün slug bağımlılığı ve iş dili:** Gherkin senaryolarında teknik CSS/ID slug'ları yerine okunabilir ürün adları (`Sauce Labs Backpack`) kullanıldı; slug dönüşümü `InventoryPage` ve `CartPage` içinde kapsüllendi.
- **Kırılganlık ve CI uyumu:** `Hooks` sınıfına `-Dheadless=true` seçeneği ve GitHub Actions headless Chrome workflow'u eklendi; `LoginSteps` ve `CartSteps` içinde çıplak locator kullanımından kaçınıldı.

## K2.6 Çalıştırma Sonucu

`mvn test -Dheadless=true` (`CucumberRunnerTest`) çalıştırıldı; **8/8 senaryo** hatasız geçti (`BUILD SUCCESS`) ve `target/cucumber-report.html` üretildi.

![Kısım 2 Cucumber Çalıştırma Sonucu](img/kisim2-cucumber-sonuc.png)
