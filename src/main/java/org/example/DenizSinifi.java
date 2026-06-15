package org.example;

// Deniz sınıfına ait soyut (abstract) sınıf
// Tüm deniz tabanlı savaş araçları bu sınıftan türetilecek
public abstract class DenizSinifi extends SavasAraclari {

    // Constructor: Savaş aracının temel özelliklerini alır
    public DenizSinifi(int seviyePuani, int vurus, int dayaniklilik) {
        super(seviyePuani, vurus, dayaniklilik);
    }

    //  Alt sınıfın (örneğin: Fırkateyn, Denizaltı vb.) ismini döndürmeli
    public abstract String altsinif();

    //  Hava sınıfına karşı vuruş avantajını belirleyen metot
    public abstract int havaVurusAvantaji();

    //  Bu sınıfın türü "Deniz" olarak sabit döndürülür
    public String sinif() {
        return "Deniz";
    }

    //  Kartın seviye puanını gösteren metot
    @Override
    public void KartPuaniGoster() {
        System.out.println(getSeviyePuani()); // eskisi: seviyePuani
    }


    //  Kartın durumunu güncellemek için metot
    //  (boş bırakıldı, alt sınıflarda ihtiyaca göre doldurulabilir)
    @Override
    public void DurumGuncelle(Oyuncu insan, Oyuncu bilgisayar, int i, int seviye_puani) {
        // Henüz implement edilmedi
    }
}

