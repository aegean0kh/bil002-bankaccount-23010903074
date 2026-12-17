Feature: Para Cekme Islemi
  Musteri aktif hesabindan para cekmek istiyor

  Scenario: Aktif hesaptan gecerli tutarda para cekme
    Given "800" TL bakiyeli aktif bir musteri hesabi bulunur
    When musterinin hesabindan "300" TL cekilir
    Then musteri hesap bakiyesi "500" TL olur

  Scenario: Yetersiz bakiye durumunda para cekme reddi
    Given "200" TL bakiyeli aktif bir musteri hesabi bulunur
    When musterinin hesabindan "500" TL cekilmeye calisilir
    Then para cekme islemi reddedilir ve bakiye "200" TL kalir