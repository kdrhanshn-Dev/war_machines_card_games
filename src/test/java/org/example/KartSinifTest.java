package org.example;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Kartlar — sınıf, alt sınıf ve avantaj değerleri")
class KartSinifTest {

    @Test
    void ucak() {
        Ucak u = new Ucak(0, 10, 20);
        assertEquals("Hava", u.sinif());
        assertEquals("Uçak", u.altsinif());
        assertEquals(10, u.karaVurusAvantaji());
    }

    @Test
    void obus() {
        Obus o = new Obus(0, 10, 20);
        assertEquals("Kara", o.sinif());
        assertEquals("Obüs", o.altsinif());
        assertEquals(5, o.denizVurusAvantaji());
    }

    @Test
    void firkateyn() {
        Firkateyn f = new Firkateyn(0, 10, 25);
        assertEquals("Deniz", f.sinif());
        assertEquals("Firkateyn", f.altsinif());
        assertEquals(5, f.havaVurusAvantaji());
    }

    @Test
    void kfsKaraAmaUcakAvciAvantajli() {
        KFS k = new KFS(0, 10, 10);
        assertEquals("Kara", k.sinif());
        assertEquals(20, k.havaVurusAvantaji());
        assertEquals(10, k.denizVurusAvantaji());
    }

    @Test
    void sidaDenizAmaKaraVeHavaAvantajli() {
        Sida s = new Sida(0, 10, 15);
        assertEquals("Deniz", s.sinif());
        assertEquals("Sida", s.altsinif());
        assertEquals(10, s.havaVurusAvantaji());
        assertEquals(10, s.karaVurusAvantaji());
    }
}
