# BIL 002 Dönem Projesi Test Raporu

- **Öğrenci Adı:** Ege Okhan
- **Öğrenci No:** 23010903074
- **Tarih:** 18 Aralık 2026
- **Kısım 1 Repo URL (BankAccount):** [https://github.com/aegean0kh/bil002-bankaccount-23010903074](https://github.com/aegean0kh/bil002-bankaccount-23010903074)
- **Kısım 2 Repo URL (Selenium + Cucumber):** [https://github.com/aegean0kh/bil002-selenium-cucumber-23010903074](https://github.com/aegean0kh/bil002-selenium-cucumber-23010903074)

Bu rapor BYS üzerinden teslim edilir (son tarih: 18 Aralık 2026 Cuma). Aşağıdaki Bölüm 1–10 Kısım 1'i, Kısım 2 bölümü ise Selenium + Cucumber çalışmasını kapsar.

---

# KISIM 1 — BankAccount API Testleri

## 1. Statik Test Sonuçları

| # | Araç | Dosya:Satır | Kural / Bulgu | Önem | Yorum |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | Checkstyle 3.4.0 | Tüm proje (`mvn checkstyle:check`) | 0 Checkstyle ihlali | Bilgi | Proje kod standartlarına tam uyumludur; CI statik analiz adımı hatasız geçmektedir. |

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

### 2.3 Karar Tablosu

| Koşul / Eylem | K1 | K2 | K3 | K4 | K5 | K6 |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Koşul 1:** Kaynak hesap durumu | `ACTIVE` | `FROZEN` | `ACTIVE` | `ACTIVE` | `ACTIVE` | `ACTIVE` |
| **Koşul 2:** Hedef hesap durumu | `ACTIVE` | `ACTIVE` | `FROZEN` | `ACTIVE` | `ACTIVE` | `ACTIVE` |
| **Koşul 3:** Kaynak != Hedef | Evet | Evet | Evet | Hayır (Aynı) | Evet | Evet |
| **Koşul 4:** Bakiye yeterli mi (`amount <= bakiye`) | Evet (`40 <= 100`) | Evet | Evet | Evet | Hayır (`100.01 > 100`) | Evet (`100 == 100`) |
| **Eylem:** Transfer gerçekleşir mi? | Evet | Hayır (`InvalidAccountState`) | Hayır (`InvalidAccountState`) | Hayır (`IllegalArgument`) | Hayır (`InsufficientBalance`) | Evet (Tam bakiye) |
| **Test ID** | `transfer_ikisiDeAktif_basarili` | `transfer_kaynakDondurulmus_reddedilmeli` | `transfer_hedefDondurulmus_reddedilmeli` | `transfer_ayniHesap_reddedilmeli` | `transfer_yetersizBakiye_reddedilmeli` | `transfer_tamBakiye_aktarilabilmeli` |
| **Sonuç** | ✓ | ✓ | X | X | ✓ | ✓ |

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

- **Branch Coverage:** %84.48 (hedef >= %80)
- **Statement Coverage:** %66.37 (Instruction kapsama)

| Metot | Dal (koşul) | Test Metodu | Kapsandı mı? |
| :--- | :--- | :--- | :--- |
| `getAccountSummary` | `DEPOSIT` / `WITHDRAWAL` toplamları ve işlem sayısı | `AccountServiceTddTest` | Evet |
| `transfer` | Yetersiz bakiye / geçerli transfer senaryosu | `HesapIslemleriAdimlari` | Evet |

*Kapsanamayan dallar ve nedenleri:* Kasıtlı kusurların korunduğu (`src/main/` altında değiştirilmeyen) bazı savunma veya durum dalları `@Tag("hata")` kapsamındaki başarısız testlerle tetiklenmektedir; bu dallar kasıtlı kusur kuralı gereği düzeltilmemiştir.

---

## 4. TDD Uygulaması

- **Özellik:** `getAccountSummary(String accountNumber)` hesap özeti (`AccountSummary` DTO ile güncel bakiye, toplam yatırma, toplam çekme ve işlem sayısı)
- **Kırmızı (Red):** `AccountServiceTddTest` ile `getAccountSummary` çıktısını doğrulayan test eklendi (`e7ca8a9`).
- **Yeşil (Green):** `AccountSummary` DTO ve `AccountService.getAccountSummary` metodu implemente edilerek test geçirildi (`8e694c2`).
- **Yeniden düzenleme (Refactor):** `DEPOSIT` ve `WITHDRAWAL` toplamları tek döngüde toplanacak şekilde sadeleştirildi, Checkstyle (`0` ihlal) ve JaCoCo raporu güncellendi (`74eb64a`).
- **İlgili commit'ler:** `e7ca8a9` (red), `8e694c2` (green), `74eb64a` (refactor/test/docs)

---

## 5. BDD Senaryoları

Örnek (`ornek_senaryo.feature`) dışında 5 ayrı feature dosyası oluşturulmuştur (`hesap_acma.feature` dosyasında geçerli hesap açma senaryosunun yanında `@hata` etiketli negatif bakiye senaryosu da yer almaktadır).

| Feature Dosyası | Senaryo Sayısı | Açıklama | Sonuç |
| :--- | :--- | :--- | :--- |
| `src/test/resources/features/ornek_senaryo.feature` | 2 | Aktif hesaba para yatırma ve kayıt kontrolü; dondurulmuş hesaba para yatırma reddi | Geçti |
| `src/test/resources/features/hesap_islemleri.feature` | 2 | Aktif hesaplar arası transfer; yetersiz bakiye durumunda transfer reddi | Geçti |
| `src/test/resources/features/hesap_acma.feature` | 2 | Geçerli bilgilerle yeni hesap açma ve `@hata` etiketli negatif bakiye senaryosu | Geçti (`@hata` kusur yakaladı) |
| `src/test/resources/features/hesap_durumu.feature` | 2 | Aktif hesabı dondurma/yeniden aktifleştirme ve sıfır bakiyeli hesabı kapatma | Geçti |
| `src/test/resources/features/para_cekme.feature` | 2 | Aktif hesaptan geçerli tutarda para çekme ve yetersiz bakiye reddi | Geçti |
| `src/test/resources/features/faiz_uygulama.feature` | 1 | Aktif hesaba aylık faiz uygulanması | Geçti |

---

## 6. Entegrasyon ve API Testleri

| Test ID | Metot | Endpoint | Beklenen Kod | Gerçekleşen Kod | Sonuç |
| :--- | :--- | :--- | :--- | :--- | :--- |
| API-01 | Spring Boot / MockMvc | `AccountController` uçları | 2xx / beklenen durum | Beklenen durum | Geçti (`AccountControllerIntegrationTest`, 3/3) |

---

## 7. Performans Testi Sonuçları

Testler Apache JMeter `5.6.3` kullanılarak canlı servis (`https://lab.mykucukkara.com/s/677f33f591daf02f166a/api`) üzerinde aktif hesaplar (`8537171186` ve `7538544915`) ile yürütülmüştür.

| Senaryo | Kullanıcı Sayısı | Ort. Yanıt Süresi (ms) | 90p (ms) | Throughput (istek/sn) | Hata % |
| :--- | :--- | :--- | :--- | :--- | :--- |
| Eşzamanlı Deposit (`POST /accounts/7538544915/deposit`, `10.0` TL) | 50 (2 döngü = 100 istek) | 286 | `[sonuc.csv / html-rapor değeri]` | 40.5 | 0.00% |
| Eşzamanlı Transfer (`POST /transactions/transfer`, `8537171186` -> `7538544915`, `10.0` TL) | 20 (2 döngü = 40 istek) | 264 | `[transfer-sonuc.csv değeri]` | 16.6 | 0.00% |

### Eşzamanlılık ve Bakiye Tutarlılığı Bulguları (Race Condition)

- **Eşzamanlı Deposit (`performans/bankaccount-yuk-testi.jmx` -> `performans/sonuclar/sonuc.csv`, `html-rapor`):** `7538544915` hesabının başlangıç bakiyesi `1000.0` TL iken `100 × 10.0` TL'lik `200 OK` yanıtı veren istek sonunda `2000.0` TL beklenmesine rağmen bakiye `1660.0` TL olarak gerçekleşmiştir (**`340.0` TL güncelleme kaybı**).
- **Eşzamanlı Transfer (`performans/bankaccount-transfer-testi.jmx` -> `performans/sonuclar/transfer-sonuc.csv`):** Test öncesi toplam bakiye `2660.0` TL (`8537171186`: `1000.0` TL, `7538544915`: `1660.0` TL) iken `40 × 10.0` TL'lik transfer sonunda `8537171186` bakiyesi `630.0` TL'ye düşmüş (`-370.0` TL), `7538544915` bakiyesi `2030.0` TL'ye yükselmiştir (`+370.0` TL). İki hesabın toplam bakiyesi `2660.0` TL olarak korunmuş ancak beklenen `400.0` TL'lik hareket yerine her iki tarafta da `30.0` TL'lik eşzamanlı güncelleme kaybı oluşmuştur.
- **Kök Neden ve Öneri:** Tüm isteklerin `200 OK` dönmesine rağmen bakiyelerin eksik güncellenmesi, okuma-sonra-yazma adımlarında yarış durumu (race condition / lost update) olduğunu göstermektedir. Veritabanı düzeyinde kötümser kilitleme (`SELECT ... FOR UPDATE`) veya versiyon kontrollü iyimser kilitleme (`@Version`) uygulanması önerilir.

---

## 8. CI/CD Pipeline

![GitHub Actions Pipeline](img/github-actions.png)

---

## 9. Bulunan Hatalar

Aşağıdaki hatalar yerel testler ve canlı servis (`https://lab.mykucukkara.com/s/677f33f591daf02f166a/api`) / JMeter eşzamanlılık testleri ile tespit edilip raporlanmıştır.

| Hata No | Açıklama | İhlal Edilen Gereksinim | Yeniden Üretme Adımları | Beklenen / Gerçekleşen | Yakalayan Test | Hangi Teknikle Bulundu | Etki Seviyesi |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| H-01 | Negatif başlangıç bakiyesiyle hesap açılabiliyor | R-1.4 | `createAccount("Ali", "STANDARD", -0.01)` çağrılır | Beklenen: `IllegalArgumentException` / Gerçekleşen: İstisna fırlatılmadı, negatif bakiye kabul edildi | `createAccount_negatifBakiye_reddedilmeli` | EP | Yüksek |
| H-02 | Başarısız para yatırma denemesinde `FAILED` işlem kaydı oluşturulmuyor | R-2.7 | Aktif hesaba `deposit(aktifHesap, -1.0)` yapılıp işlem geçmişi sorgulanır | Beklenen: 1 adet `FAILED` kaydı / Gerçekleşen: 0 kayıt oluştu | `deposit_basarisizDeneme_failedKayitOlusur` | EP | Düşük |
| H-03 | Dondurulmuş (`FROZEN`) hesaptan para çekimine izin veriliyor | R-3.3 | Dondurulmuş hesaptan `withdraw(dondurulmusHesap, 10.0)` çağrılır | Beklenen: `InvalidAccountStateException` / Gerçekleşen: Çekime izin verildi | `withdraw_dondurulmusHesap_reddedilmeli` | EP | Yüksek |
| H-04 | Para yatırmada `0.00` TL alt sınır değeri kabul ediliyor | R-2.2 | Aktif hesaba `deposit(aktifHesap, 0.00)` çağrılır | Beklenen: `IllegalArgumentException` / Gerçekleşen: `0.0` kabul edildi | `deposit_sifirTL_sinirDegeri` | BVA | Orta |
| H-05 | Tam bakiyenin çekilmesi reddediliyor | R-3.4 | Bakiyesi `100.0` olan hesaptan `withdraw(hesap, 100.00)` çağrılır | Beklenen: Bakiye `0.0` olur / Gerçekleşen: `InsufficientBalanceException` fırlatıldı | `withdraw_tamBakiye_cekilebilmeli` | BVA | Orta |
| H-06 | Hedefi dondurulmuş (`FROZEN`) hesaba transfer reddedilmiyor | R-4.3 | `ACTIVE` kaynaktan `FROZEN` hedefe transfer yapılır | Beklenen: `InvalidAccountStateException` / Gerçekleşen: Transfer gerçekleşti | `transfer_hedefDondurulmus_reddedilmeli` | Karar Tablosu | Yüksek |
| H-07 | Bir hesaptan aynı hesaba transfere izin veriliyor | R-4.4 | `transfer(hesap, hesap, 40.0)` çağrılır | Beklenen: `IllegalArgumentException` / Gerçekleşen: İşlem reddedilmedi | `transfer_ayniHesap_reddedilmeli` | Karar Tablosu | Yüksek |
| H-08 | Bakiyesi sıfırdan büyük aktif hesap kapatılabiliyor | R-7.2 | Bakiyesi `10.0` olan `ACTIVE` hesapta `closeAccount` çağrılır | Beklenen: `ACTIVE` kalır ve reddedilir / Gerçekleşen: Hesap kapatıldı | `hesap_bakiyeliAktifHesapKapatma_reddedilmeli` | Durum Geçişi | Kritik |
| H-09 | Zaten dondurulmuş (`FROZEN`) hesap tekrar dondurulabiliyor | R-5.1 | `FROZEN` hesapta tekrar `freezeAccount` çağrılır | Beklenen: `FROZEN` kalır ve reddedilir / Gerçekleşen: İstisna fırlatılmadı | `hesap_zatenDondurulmusHesapDondurma_reddedilmeli` | Durum Geçişi | Orta |
| H-10 | Bakiyesi sıfırdan büyük dondurulmuş hesap kapatılabiliyor | R-7.2 | Bakiyesi `10.0` olan `FROZEN` hesapta `closeAccount` çağrılır | Beklenen: `FROZEN` kalır ve reddedilir / Gerçekleşen: Hesap kapatıldı | `hesap_bakiyeliDondurulmusHesapKapatma_reddedilmeli` | Durum Geçişi | Kritik |
| H-11 | Eşzamanlı para yatırmada yarış durumu (race condition / lost update) oluşuyor | G-4 / R-2.5 | Canlı serviste `7538544915` hesabına (`1000.0` TL) 50 kullanıcı × 2 döngü (`100 × 10.0` TL) eşzamanlı `POST /accounts/7538544915/deposit` gönderilir | Beklenen: `2000.0` TL / Gerçekleşen: `1660.0` TL (`340.0` TL güncelleme kaybı) | `performans/bankaccount-yuk-testi.jmx` | Performans / Canlı Servis | Kritik |
| H-12 | Eşzamanlı transferde yarış durumu nedeniyle eksik bakiye hareketi oluşuyor | G-5 / R-4.6 | Canlı serviste `8537171186` -> `7538544915` yönünde 20 kullanıcı × 2 döngü (`40 × 10.0` TL) eşzamanlı transfer yapılır | Beklenen: `400.0` TL hareket (`600.0` / `2060.0`) / Gerçekleşen: `370.0` TL hareket (`630.0` / `2030.0`, her iki tarafta `30.0` TL kayıp) | `performans/bankaccount-transfer-testi.jmx` | Performans / Canlı Servis | Kritik |

---
## 10. Sonuç ve Değerlendirme

Kara kutu teknikleri (EP, BVA, Karar Tablosu, Durum Geçiş), beyaz kutu testleri (%84.48 branch coverage), TDD döngüsü (`e7ca8a9` -> `8e694c2` -> `74eb64a`), Cucumber BDD senaryoları, entegrasyon testleri, Checkstyle (0 ihlal), GitHub Actions CI ve canlı servis/JMeter eşzamanlılık testleri ile Kısım 1 doğrulama süreci yürütüldü. Tablolardaki `X` işareti gereksinimden sapmayı gösterir; kasıtlı kusuru yakalayan testler `@Tag("hata")` / `@hata` ile ayrılmıştır (`createAccount_negatifBakiye_reddedilmeli`, `deposit_basarisizDeneme_failedKayitOlusur`, `withdraw_dondurulmusHesap_reddedilmeli`, `deposit_sifirTL_sinirDegeri`, `withdraw_tamBakiye_cekilebilmeli`, `hesap_bakiyeliAktifHesapKapatma_reddedilmeli`, `hesap_zatenDondurulmusHesapDondurma_reddedilmeli`, `hesap_bakiyeliDondurulmusHesapKapatma_reddedilmeli` ve ilgili `@hata` senaryoları). Kasıtlı hatalar `src/main/` altında düzeltilmeden bırakıldı ve `mvn test -DexcludedGroups=hata` koşusu başarılı geçti; canlı serviste ise eşzamanlı deposit ve transfer altında yarış durumu kaynaklı bakiye güncelleme kayıpları (`340.0` TL ve `30.0` TL) tespit edildi.

---

# KISIM 2 — Selenium + Cucumber (Web Otomasyonu)

## K2.1 Seçilen Uygulama

- **Site / uygulama:** [https://www.saucedemo.com](https://www.saucedemo.com)
- **Neden seçildi:** Giriş, hata banner'ı, ürün listesi ve sepet rozeti gibi kararlı UI akışları sunması nedeniyle.
- **Test edilen akışlar (en az 2):** (1) Kullanıcı girişi (`standard_user` başarılı giriş, `locked_out_user` ve hatalı şifre negatif senaryoları), (2) Giriş sonrası `Scenario Outline` ile sepete ürün ekleme ve rozet sayacı doğrulama.

## K2.2 Senaryo Tablosu

| Feature Dosyası | Senaryo Sayısı | Pozitif/Negatif | Scenario Outline? | Kısa Açıklama |
| :--- | :--- | :--- | :--- | :--- |
| `src/test/resources/features/login.feature` | 3 | Pozitif + Negatif | Hayır | Başarılı giriş (`standard_user`), kilitli kullanıcı (`locked_out_user`) ve hatalı şifre hata mesajı kontrolü |
| `src/test/resources/features/cart.feature` | 3 (Outline) | Pozitif | Evet | Giriş yaptıktan sonra seçilen ürünlerin sepete eklenmesi ve rozet sayısının doğrulanması |

## K2.3 Page Object Model Yapısı

| Page Sınıfı | Sorumluluğu (hangi sayfa/eleman) |
| :--- | :--- |
| `LoginPage` | Giriş formu (`#user-name`, `#password`, `#login-button`), hata mesajı (`[data-test='error']`) ve `Products` başlık kontrolü |
| `InventoryPage` | Ürün ekleme butonları (`#add-to-cart-<slug>`) ve sepet rozeti (`.shopping_cart_badge`) |

## K2.4 Bekleme (Wait) Stratejisi

Sabit bekleme (`Thread.sleep`) yerine `WebDriverWait` (10 sn) ve `ExpectedConditions` (`visibilityOfElementLocated`, `elementToBeClickable`) kullanıldı; `Hooks` (`@Before`/`@After`) ile `ChromeDriver` yaşam döngüsü yönetildi.

## K2.5 Karşılaşılan Sorunlar ve Çözümler

- **UTF-8 BOM (`\ufeff`):** PowerShell `Set-Content -Encoding utf8` ile yazılan `.java` dosyalarında `javac` derleme hatası oluştu; dosyalar `UTF8Encoding($false)` (BOM'suz UTF-8) ile yeniden kaydedilerek çözüldü.
- **Chrome CDP sürüm uyarısı:** Chrome `158.x` ile Selenium `4.25.0` CDP eşleşmesinden kaynaklı bilgilendirme uyarısı görüldü; test yürütmesini engellemediği doğrulandı.

## K2.6 Çalıştırma Sonucu

`mvn test` (`CucumberRunnerTest`) çalıştırıldı; **6/6 senaryo** hatasız geçti (`BUILD SUCCESS`).

![Kısım 2 Cucumber Çalıştırma Sonucu](img/kisim2-cucumber-sonuc.png)