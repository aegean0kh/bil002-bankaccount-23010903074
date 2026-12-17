Feature: Aylik Faiz Uygulama
  Sistem aktif hesaba aylik faiz uygular

  Scenario: Aktif hesaba aylik faiz uygulanmasi
    Given "1000" TL bakiyeli aktif bir musteri hesabi bulunur
    When hesaba aylik faiz uygulanir
    Then faiz sonrasi hesap bakiyesi "1000" TL degerinden buyuk olur