package org.example;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("SavasAraclari — taban kapsülleme ve hasar/puan mantığı")
class SavasAraclariTest {

    @Test
    void constructorFieldsAreStored() {
        Ucak u = new Ucak(5, 10, 20);
        assertEquals(5, u.getSeviyePuani());
        assertEquals(10, u.getVurus());
        assertEquals(20, u.getDayaniklilik());
    }

    @Test
    void verilenHasarBaslangictaVurusaEsit() {
        // Somut kartlar kurucuda verilenHasar = vuruş yapar
        Ucak u = new Ucak(5, 10, 20);
        assertEquals(10, u.getVerilenHasar());
    }

    @Test
    void damageReducesDurability() {
        Ucak u = new Ucak(5, 10, 20);
        u.damage(8);
        assertEquals(12, u.getDayaniklilik());
        u.damage(20);
        assertEquals(-8, u.getDayaniklilik()); // negatife düşebilir (kart yok edildi)
    }

    @Test
    void addSeviyePuaniAccumulates() {
        Ucak u = new Ucak(5, 10, 20);
        u.addSeviyePuani(7);
        assertEquals(12, u.getSeviyePuani());
    }

    @Test
    void settersUpdateState() {
        Ucak u = new Ucak(5, 10, 20);
        u.setDayaniklilik(30);
        u.setVerilenHasar(13);
        assertEquals(30, u.getDayaniklilik());
        assertEquals(13, u.getVerilenHasar());
    }
}
