package org.example;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Oyun.SaldiriHesapla — sınıf avantajı tabanlı saldırı hesabı")
class SaldiriHesaplaTest {

    // Tüm kartlar vuruş=10 ile kurulur; beklenen = 10 + avantaj.

    @Test
    void havaKarayaAvantajli() {
        // Hava > Kara: Uçak (karaVurusAvantaji=10)
        int dmg = Oyun.SaldiriHesapla(new Ucak(0, 10, 20), new Obus(0, 10, 20));
        assertEquals(20, dmg);
    }

    @Test
    void karaDenizeAvantajli() {
        // Kara > Deniz: Obüs (denizVurusAvantaji=5)
        int dmg = Oyun.SaldiriHesapla(new Obus(0, 10, 20), new Firkateyn(0, 10, 25));
        assertEquals(15, dmg);
    }

    @Test
    void denizHavayaAvantajli() {
        // Deniz > Hava: Fırkateyn (havaVurusAvantaji=5)
        int dmg = Oyun.SaldiriHesapla(new Firkateyn(0, 10, 25), new Ucak(0, 10, 20));
        assertEquals(15, dmg);
    }

    @Test
    void kfsHavayaKarsiOzelBonus() {
        // Özel: KFS vs Hava (havaVurusAvantaji=20) — genel Kara>Hava kuralı yokken devreye girer
        int dmg = Oyun.SaldiriHesapla(new KFS(0, 10, 10), new Ucak(0, 10, 20));
        assertEquals(30, dmg);
    }

    @Test
    void sihaDenizeKarsiOzelBonus() {
        // Özel: Siha vs Deniz (denizVurusAvantaji=10)
        int dmg = Oyun.SaldiriHesapla(new Siha(0, 10, 15), new Firkateyn(0, 10, 25));
        assertEquals(20, dmg);
    }

    @Test
    void sidaKarayaKarsiOzelBonus() {
        // Özel: Sida vs Kara (karaVurusAvantaji=10) — normalde Deniz>Kara avantajı yok
        int dmg = Oyun.SaldiriHesapla(new Sida(0, 10, 15), new Obus(0, 10, 20));
        assertEquals(20, dmg);
    }

    @Test
    void ayniSinifAvantajVermez() {
        // Hava vs Hava → avantaj yok, sadece taban vuruş
        assertEquals(10, Oyun.SaldiriHesapla(new Ucak(0, 10, 20), new Siha(0, 10, 15)));
        // Kara vs Kara → avantaj yok
        assertEquals(10, Oyun.SaldiriHesapla(new Obus(0, 10, 20), new KFS(0, 10, 10)));
    }
}
