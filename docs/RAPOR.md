# BIL 002 Dönem Projesi Test Raporu

* **Öğrenci Adı:** Ege Okhan
* **Öğrenci No:** 23010903074
* **Tarih:** 16 Aralık 2026
* **Kısım 1 Repo URL (BankAccount):** https://github.com/aegean0kh/bil002-bankaccount-23010903074
* **Kısım 2 Repo URL (Selenium + Cucumber):** [Kısım 2 reposu oluşturulunca buraya eklenecek]

---

# KISIM 1 — BankAccount API Testleri

## 1. Statik Test Sonuçları

| # | Araç | Dosya:Satır | Kural / Bulgu | Önem | Yorum |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | Checkstyle 3.4.0 | Tüm proje (`mvn checkstyle:check`) | 0 Checkstyle ihlali | Bilgi | Proje kod standartlarına tam uyumludur; pipeline statik analiz adımı hatasız geçmektedir. |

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

* **Branch Coverage:** %[target/site/jacoco/index.html açılınca yazılacak — hedef >= %80]
* **Statement Coverage:** %[target/site/jacoco/index.html açılınca yazılacak]

| Metot | Dal (koşul) | Test Metodu | Kapsandı mı? |
| :--- | :--- | :--- | :--- |
| [Beyaz kutu testleri yazılınca doldurulacak] | | | |

---

## 4. TDD Uygulaması

* **Özellik:** [Seçilecek özellik: örn. `GET /api/accounts/{no}/summary`]
* **Kırmızı (Red):** [Yazılan başarısız test ve hata çıktısı]
* **Yeşil (Green):** [Testi geçiren en küçük kod değişikliği]
* **Yeniden düzenleme (Refactor):** [Yapılan iyileştirme]
* **İlgili commit'ler:** [red, green, refactor commit hash'leri]

---

## 5. BDD Senaryoları

| Feature Dosyası | Senaryo Sayısı | Açıklama | Sonuç |
| :--- | :--- | :--- | :--- |
| [En az 5 yeni `.feature` dosyası eklenince doldurulacak] | | | |

---

## 6. Entegrasyon ve API Testleri

| Test ID | Metot | Endpoint | Beklenen Kod | Gerçekleşen Kod | Sonuç |
| :--- | :--- | :--- | :--- | :--- | :--- |
| API-01 | [Controller/Postman testleri tamamlanınca doldurulacak] | | | | |

---

## 7. Performans Testi Sonuçları

| Senaryo | Kullanıcı Sayısı | Ort. Yanıt Süresi (ms) | 90p (ms) | Throughput (istek/sn) | Hata % |
| :--- | :--- | :--- | :--- | :--- | :--- |
| [JMeter canlı servis testi koşulunca doldurulacak] | | | | | |

---

## 8. CI/CD Pipeline

![GitHub Actions Pipeline](img/github-actions.png)

---

## 9. Bulunan Hatalar

| Hata No | Açıklama | Hangi Teknikle Bulundu | Etki Seviyesi |
| :--- | :--- | :--- | :--- |
| H-01 | Negatif başlangıç bakiyesi ile hesap açılmasına izin veriliyor (`R-1.4`) | Denklik Sınıfı Bölümleme (EP) | Yüksek |
| H-02 | `0 TL` tutarlı para yatırma işlemi reddedilmiyor (`R-2.2`) | EP / Sınır Değer Analizi (BVA) | Yüksek |
| H-03 | Reddedilen para yatırma denemesinde `FAILED` işlem kaydı oluşturulmuyor (`R-2.7`, `§6`) | Denklik Sınıfı Bölümleme (EP) | Düşük |
| H-04 | Hesap bakiyesinin tamamının tek seferde çekilmesine izin verilmiyor (`R-3.4`) | Sınır Değer Analizi (BVA) | Orta |
| H-05 | Dondurulmuş (`FROZEN`) hesaptan para çekme işlemi engellenmiyor (`R-3.3`, `§4.3`) | Denklik Sınıfı Bölümleme (EP) | Kritik |
| H-06 | Zaten `FROZEN` durumundaki hesabın tekrar dondurulması reddedilmiyor (`R-5.1`, `§4.2`) | Durum Geçiş Testi | Orta |
| H-07 | Bakiyesi sıfırdan büyük olan `ACTIVE` hesabın kapatılmasına izin veriliyor (`R-7.2`, `§4.2`) | Durum Geçiş Testi | Kritik |
| H-08 | Bakiyesi sıfırdan büyük olan `FROZEN` hesabın kapatılmasına izin veriliyor (`R-7.2`, `§4.2`) | Durum Geçiş Testi | Kritik |
| H-09 | Hedef hesabı `FROZEN` olan transfer işlemi reddedilmiyor (`R-4.3`, `§4.3`) | Karar Tablosu | Yüksek |
| H-10 | Kaynak ve hedef hesabın aynı olduğu kendi kendine transfer reddedilmiyor (`R-4.4`) | Karar Tablosu | Yüksek |
| H-11 | `STANDARD` hesapta aylık faiz hesaplamasında kuruş kısmı kesiliyor (`1002.50` yerine `1002.0`) (`R-8.3`) | Kara Kutu / Fonksiyonel Test | Kritik |
| H-12 | `PREMIUM` hesapta aylık faiz hesaplamasında kuruş kısmı kesiliyor (`1004.17` yerine `1004.0`) (`R-8.3`) | Kara Kutu / Fonksiyonel Test | Kritik |
| H-13 | `PREMIUM` hesapta küsuratlı bakiyede aylık faiz yuvarlaması hatalı çalışıyor (`2510.92` yerine `2510.5`) (`R-8.3`) | Kara Kutu / Fonksiyonel Test | Kritik |

### Bulunan Hataların Detayları

* **H-01**
  * **İhlal edilen gereksinim:** `R-1.4` (`initialBalance` negatif ise reddedilir).
  * **Yeniden üretme adımları:** `accountService.createAccount("Ali", "STANDARD", -0.01)` çağrılır.
  * **Beklenen / Gerçekleşen:** `IllegalArgumentException` fırlatılarak işlemin reddedilmesi beklenirken, hesap `-0.01` bakiye ile oluşturuldu.
  * **Yakalayan test:** `AccountServiceBlackBoxTest.createAccount_negatifBakiye_reddedilmeli`

* **H-02**
  * **İhlal edilen gereksinim:** `R-2.2` (`amount <= 0` — 0 dahil — reddedilir).
  * **Yeniden üretme adımları:** `ACTIVE` bir hesap açılır ve `deposit(hesapNo, 0.0)` çağrılır.
  * **Beklenen / Gerçekleşen:** `IllegalArgumentException` fırlatılması beklenirken istisna fırlatılmadı.
  * **Yakalayan test:** `AccountServiceBlackBoxTest.deposit_sifirMiktar_reddedilmeli` / `deposit_sifirTL_sinirDegeri`

* **H-03**
  * **İhlal edilen gereksinim:** `R-2.7` ve `§6` (Reddedilen para yatırma denemesinde `DEPOSIT` tipinde, `FAILED` durumunda işlem kaydı oluşturulur).
  * **Yeniden üretme adımları:** `ACTIVE` hesaba `deposit(hesapNo, -1.0)` ile geçersiz tutar yatırılmaya çalışılır ve `getTransactionHistory(hesapNo)` sorgulanır.
  * **Beklenen / Gerçekleşen:** İşlem geçmişinde 1 adet `FAILED` kayıt bulunması beklenirken liste boş (`0` kayıt) döndü.
  * **Yakalayan test:** `AccountServiceBlackBoxTest.deposit_basarisizDeneme_failedKayitOlusur`

* **H-04**
  * **İhlal edilen gereksinim:** `R-3.4` (`amount <= bakiye` olmalıdır; bakiyenin tamamı çekilebilir).
  * **Yeniden üretme adımları:** `100.0 TL` bakiyeli `STANDARD` hesaptan `withdraw(hesapNo, 100.0)` ile tam bakiye çekilmeye çalışılır.
  * **Beklenen / Gerçekleşen:** İşlemin başarılı olup bakiyenin `0.0` olması beklenirken `InsufficientBalanceException` fırlatıldı.
  * **Yakalayan test:** `AccountServiceBlackBoxTest.withdraw_tamBakiye_cekilebilmeli`

* **H-05**
  * **İhlal edilen gereksinim:** `R-3.3` ve `§4.3` (`FROZEN` hesaptan para çekme reddedilir).
  * **Yeniden üretme adımları:** `100.0 TL` bakiyeli hesap `freezeAccount` ile dondurulur, ardından `withdraw(hesapNo, 10.0)` çağrılır.
  * **Beklenen / Gerçekleşen:** `InvalidAccountStateException` fırlatılması beklenirken çekim işlemine izin verildi.
  * **Yakalayan test:** `AccountServiceBlackBoxTest.withdraw_dondurulmusHesap_reddedilmeli`

* **H-06**
  * **İhlal edilen gereksinim:** `R-5.1` ve `§4.2` (Zaten `FROZEN` olan hesap tekrar dondurulmak istendiğinde reddedilir).
  * **Yeniden üretme adımları:** Bir hesap `freezeAccount` ile dondurulur ve ikinci kez `freezeAccount(hesapNo)` çağrılır.
  * **Beklenen / Gerçekleşen:** `InvalidAccountStateException` beklenirken istisna fırlatılmadı.
  * **Yakalayan test:** `AccountServiceBlackBoxTest.hesap_zatenDondurulmusHesapDondurma_reddedilmeli`

* **H-07**
  * **İhlal edilen gereksinim:** `R-7.2` ve `§4.2` (Bakiye tam olarak `0` olmalıdır; bakiyesi olan hesap kapatılamaz).
  * **Yeniden üretme adımları:** `10.0 TL` bakiyeli `ACTIVE` hesap için `closeAccount(hesapNo)` çağrılır.
  * **Beklenen / Gerçekleşen:** `InvalidAccountStateException` beklenirken istisna atılmadı ve bakiyeli hesap kapatıldı.
  * **Yakalayan test:** `AccountServiceBlackBoxTest.hesap_bakiyeliAktifHesapKapatma_reddedilmeli`

* **H-08**
  * **İhlal edilen gereksinim:** `R-7.2` ve `§4.2` (`FROZEN` durumda bile bakiye ≠ 0 ise hesap kapatılamaz).
  * **Yeniden üretme adımları:** `10.0 TL` bakiyeli hesap önce `freezeAccount` ile dondurulur, ardından `closeAccount(hesapNo)` çağrılır.
  * **Beklenen / Gerçekleşen:** `InvalidAccountStateException` beklenirken istisna atılmadı ve bakiyeli dondurulmuş hesap kapatıldı.
  * **Yakalayan test:** `AccountServiceBlackBoxTest.hesap_bakiyeliDondurulmusHesapKapatma_reddedilmeli`

* **H-09**
  * **İhlal edilen gereksinim:** `R-4.3` ve `§4.3` (Hedef hesap `FROZEN` ise transfer reddedilir).
  * **Yeniden üretme adımları:** Kaynak `ACTIVE` (`100.0 TL`), hedef `FROZEN` iken `transfer(kaynak, hedef, 10.0)` çağrılır.
  * **Beklenen / Gerçekleşen:** `InvalidAccountStateException` beklenirken istisna fırlatılmadı.
  * **Yakalayan test:** `AccountServiceBlackBoxTest.transfer_hedefDondurulmus_reddedilmeli`

* **H-10**
  * **İhlal edilen gereksinim:** `R-4.4` (Bir hesaptan aynı hesaba transfer reddedilir: `fromAccount == toAccount`).
  * **Yeniden üretme adımları:** `100.0 TL` bakiyeli hesap için `transfer(hesapNo, hesapNo, 10.0)` çağrılır.
  * **Beklenen / Gerçekleşen:** `IllegalArgumentException` beklenirken istisna fırlatılmadı.
  * **Yakalayan test:** `AccountServiceBlackBoxTest.transfer_ayniHesap_reddedilmeli`

* **H-11**
  * **İhlal edilen gereksinim:** `R-8.3` (Aylık faiz `(bakiye * 0.03) / 12` formülüyle hesaplanır ve kuruşa yuvarlanır).
  * **Yeniden üretme adımları:** `1000.0 TL` bakiyeli `STANDARD` hesaba `calculateInterest(hesapNo)` uygulanır.
  * **Beklenen / Gerçekleşen:** Yeni bakiyenin `1002.50` olması gerekirken ondalık kısım atılarak `1002.0` döndü.
  * **Yakalayan test:** `AccountServiceBlackBoxTest.interest_standart1000_2_50Faiz`

* **H-12**
  * **İhlal edilen gereksinim:** `R-8.3` (Aylık faiz `(bakiye * 0.05) / 12` formülüyle hesaplanır ve 2 ondalığa yarım yukarı yuvarlanır).
  * **Yeniden üretme adımları:** `1000.0 TL` bakiyeli `PREMIUM` hesaba `calculateInterest(hesapNo)` uygulanır.
  * **Beklenen / Gerçekleşen:** Yeni bakiyenin `1004.17` olması gerekirken `1004.0` döndü.
  * **Yakalayan test:** `AccountServiceBlackBoxTest.interest_premium1000_4_17Faiz`

* **H-13**
  * **İhlal edilen gereksinim:** `R-8.3` (Küsuratlı bakiyede aylık faiz 2 ondalık basamağa yarım yukarı yuvarlanır).
  * **Yeniden üretme adımları:** `2500.50 TL` bakiyeli `PREMIUM` hesaba `calculateInterest(hesapNo)` uygulanır.
  * **Beklenen / Gerçekleşen:** Yeni bakiyenin `2510.92` olması gerekirken `2510.5` döndü.
  * **Yakalayan test:** `AccountServiceBlackBoxTest.interest_premium2500_50_yuvarlama`

---

## 10. Sonuç ve Değerlendirme

[Tüm test teknikleri tamamlandıktan sonra hangi tekniğin hangi hataları bulduğu ve genel değerlendirme eklenecek]

---

# KISIM 2 — Selenium + Cucumber (Web Otomasyonu)

## K2.1 Seçilen Uygulama
* **Site / uygulama:** [Seçilecek demo site, örn. `https://www.saucedemo.com`]
* **Neden seçildi:** [Doldurulacak]
* **Test edilen akışlar (en az 2):** [Doldurulacak]

## K2.2 Senaryo Tablosu

| Feature Dosyası | Senaryo Sayısı | Pozitif/Negatif | Scenario Outline? | Kısa Açıklama |
| :--- | :--- | :--- | :--- | :--- |
| [Kısım 2 tamamlanınca doldurulacak] | | | | |

## K2.3 Page Object Model Yapısı

| Page Sınıfı | Sorumluluğu (hangi sayfa/eleman) |
| :--- | :--- |
| [Kısım 2 tamamlanınca doldurulacak] | |

## K2.4 Bekleme (Wait) Stratejisi
[WebDriverWait / ExpectedConditions kullanımı eklenecek]

## K2.5 Karşılaşılan Sorunlar ve Çözümler
[Doldurulacak]

## K2.6 Çalıştırma Sonucu
[mvn test çıktısı veya Cucumber HTML raporu ekran görüntüsü eklenecek]