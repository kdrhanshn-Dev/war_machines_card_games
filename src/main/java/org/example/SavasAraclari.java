package org.example;

/**
 * Tüm savaş araçları için soyut temel sınıf.
 * Kapsülleme: alanlar private, erişim için getter/setter kullanılır.
 */
public abstract class SavasAraclari {

    private int seviyePuani;
    private int vurus;
    private int dayaniklilik;
    private int verilenHasar;

    public SavasAraclari(int seviyePuani, int vurus, int dayaniklilik){
        this.seviyePuani   = seviyePuani;
        this.vurus         = vurus;
        this.dayaniklilik  = dayaniklilik;
        this.verilenHasar  = 0;
    }

    // --- Getter / Setter ---
    public int getSeviyePuani() { return seviyePuani; }
    public void setSeviyePuani(int seviyePuani) { this.seviyePuani = seviyePuani; }
    public void addSeviyePuani(int delta) { this.seviyePuani += delta; }

    public int getVurus() { return vurus; }
    public void setVurus(int vurus) { this.vurus = vurus; }

    public int getDayaniklilik() { return dayaniklilik; }
    public void setDayaniklilik(int dayaniklilik) { this.dayaniklilik = dayaniklilik; }
    public void damage(int amount) { this.dayaniklilik -= amount; }

    public int getVerilenHasar() { return verilenHasar; }
    public void setVerilenHasar(int verilenHasar) { this.verilenHasar = verilenHasar; }

    // Soyut API
    public abstract String sinif();
    public abstract void KartPuaniGoster();
    public abstract void DurumGuncelle(Oyuncu hasarAlan, Oyuncu hasarVeren, int i, int seviye_puani);
}
