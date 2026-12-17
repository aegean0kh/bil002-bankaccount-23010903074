Feature: Aylik Faiz Uygulama
  Sistem aktif hesaba aylik faiz uygular, pasif hesaplara faiz uygulanmaz

  Scenario: Aktif hesaba aylik faiz uygulanmasi
    Given "12000" TL bakiyeli aktif bir musteri hesabi bulunur
    When hesaba aylik faiz uygulanir
    Then faiz sonrasi hesap bakiyesi "12000" TL degerinden buyuk olur

  Scenario: Dondurulmus hesaba faiz uygulanmasinin reddedilmesi
    Given "1000" TL bakiyeli aktif bir musteri hesabi bulunur
    When musteri hesabi dondurulur
    And hesaba aylik faiz uygulanmaya calisilir
    Then faiz islemi reddedilir

  @hata
  Scenario: Standart hesapta kuruslu aylik faiz yuvarlama kontrolu
    Given "1000" TL bakiyeli aktif bir musteri hesabi bulunur
    When hesaba aylik faiz uygulanir
    Then musteri hesap bakiyesi "1002.50" TL olur
