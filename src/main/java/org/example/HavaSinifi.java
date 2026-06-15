package org.example;

/**
 * Hava sınıfına ait soyut (abstract) sınıf.
 * Tüm hava tabanlı savaş araçları bu sınıftan türetilir.
 */
public abstract class HavaSinifi extends SavasAraclari {


    public HavaSinifi(int seviyePuani, int vurus, int dayaniklilik) {
        super(seviyePuani, vurus, dayaniklilik);
    }


    public abstract String altsinif();


    public abstract int karaVurusAvantaji();


    public String sinif() {
        return "Hava";
    }


    @Override
    public void KartPuaniGoster() {
        System.out.println(getSeviyePuani()); // eskisi: seviyePuani
    }



    @Override
    public void DurumGuncelle(Oyuncu insan, Oyuncu bilgisayar, int i, int seviye_puani) {
        // Henüz implement edilmedi
    }
}

