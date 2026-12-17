Feature: Hesap Durumu Yonetimi
  Musteri veya sistem hesap durumunu dondurma, acma ve kapatma islemlerini yonetir

  Scenario: Aktif hesabi dondurma ve yeniden aktiflestirme
    Given "400" TL bakiyeli aktif bir musteri hesabi bulunur
    When musteri hesabi dondurulur
    Then hesap durumu "FROZEN" olur
    When dondurulmus musteri hesabi yeniden acilir
    Then hesap durumu "ACTIVE" olur

  Scenario: Bakiyesi sifir olan hesabi kapatma
    Given "0" TL bakiyeli aktif bir musteri hesabi bulunur
    When musteri hesabi kapatilir
    Then hesap durumu "CLOSED" olur