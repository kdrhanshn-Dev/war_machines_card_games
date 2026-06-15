package org.example;

import javax.imageio.ImageIO;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DenizSinifi'ndan türeyen "Firkateyn" kartı.
 * Görsel (texture) yükleme, sınıf/alt-sınıf bilgisi,
 * hava vuruş avantajı ve durum güncelleme mantığını içerir.
 */
public class Firkateyn extends DenizSinifi {

    // Kartın görseli (texture). GUI tarafında çizim için kullanılır.
    public Image texture;


    private static final Logger logger = Logger.getLogger(Siha.class.getName());

    /**
     * Kurucu: Temel kart niteliklerini alır ve kart görselini diskteki dosyadan yüklemeyi dener.
     *
     * @param seviyePuani Kartın seviye puanı
     * @param vurus       Kartın vuruş gücü
     * @param dayaniklilik Kartın dayanıklılığı
     */
    public Firkateyn(int seviyePuani, int vurus, int dayaniklilik) {
        super(seviyePuani, vurus, dayaniklilik);

        try {
            // Kart görselini yükle
            texture = ImageIO.read(new File("Files/Firkateyn.png"));
        } catch (IOException e) {
            // Görsel yüklemesi başarısız olursa logla
            logger.log(Level.SEVERE, "Error loading texture: Files/Firkateyn.png", e);
        }

            // Başlangıçta verilen hasarı vuruş gücüne eşitle
        // constructor içinde:
        setVerilenHasar(getVurus());

    }


    public String sinif() {
        return super.sinif();
    }


    @Override
    public String altsinif() {
        return "Firkateyn";
    }


    @Override
    public int havaVurusAvantaji() {
        return 5;
    }

    /**
     * Savaş sırasında kartların durumunu günceller.
     * - Verilen hasarı hesaplar,
     * - Günlük dosyasına (log) durum yazar,
     * - Dayanıklılığı düşürür,
     * - Kart yok olursa seviye puanı/score artışı uygular.
     *
     * @param hasarAlan     Hasarı alan oyuncu
     * @param hasarVeren    Hasarı veren oyuncu
     * @param i             Aynı kutu/indeks
     * @param seviye_puani  Ödül olarak eklenecek seviye puanı (üst sınırı koşula bağlı)
     */
    @Override
    public void DurumGuncelle(Oyuncu hasarAlan, Oyuncu hasarVeren, int i, int seviye_puani){
        SavasAraclari saldiranKart = hasarVeren.kartListesi.get(hasarVeren.placed_cards.get(i));
        SavasAraclari savunanKart  = hasarAlan.kartListesi.get(hasarAlan.placed_cards.get(i));
        String hedefAdi = Oyun.kartAdi(savunanKart);

        saldiranKart.setVerilenHasar(Oyun.SaldiriHesapla(saldiranKart, savunanKart));

        if (saldiranKart.getVerilenHasar() >= savunanKart.getDayaniklilik()) {
            Oyun.dosyaYaz("--->> " + (i+1) + ". kutuda " + hasarAlan.oyuncuAdi
                    + " tarafındaki " + hedefAdi + " kartı " + saldiranKart.getVerilenHasar()
                    + " hasar alarak yok edildi !\n");
        } else {
            Oyun.dosyaYaz("--->> " + (i+1) + ". kutuda " + hasarAlan.oyuncuAdi
                    + " tarafındaki " + hedefAdi + " kartının dayanıklılığı " + savunanKart.getDayaniklilik()
                    + "’den " + saldiranKart.getVerilenHasar() + " hasar alarak "
                    + (savunanKart.getDayaniklilik() - saldiranKart.getVerilenHasar()) + " oldu.\n");
        }

        savunanKart.setDayaniklilik(savunanKart.getDayaniklilik() - saldiranKart.getVerilenHasar());

        if (savunanKart.getDayaniklilik() <= 0) {
            int kazanilacak = Math.max(10, savunanKart.getSeviyePuani());
            saldiranKart.addSeviyePuani(kazanilacak);
            hasarVeren.skor += kazanilacak;
        }
    }




    @Override
    public void KartPuaniGoster(){
        Oyun.dosyaYaz("--> Bu " + altsinif() + " kartinin seviye puani: " + getSeviyePuani() + "\n\n");
    }

}


