Feature: Hesap Acma Islemi
  Musteri yeni bir banka hesabi acmak istiyor

  Scenario: Gecerli bilgilerle yeni hesap acma
    Given yeni hesap acma islemi icin hazirlik yapilir
    When "Selim Okhan" adinda ve "1200" TL baslangic bakiyeli "STANDARD" hesap acilir
    Then hesap basariyla olusturulur ve bakiyesi "1200" TL olur

  @hata
  Scenario: Negatif baslangic bakiyesi ile hesap acma reddi
    Given yeni hesap acma islemi icin hazirlik yapilir
    When "Selim Okhan" adinda ve "-50" TL baslangic bakiyeli "STANDARD" hesap acilmaya calisilir
    Then hesap acma islemi reddedilir