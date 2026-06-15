package org.example;

import javax.imageio.ImageIO;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * HavaSinifi'ndan türeyen "Siha" kartı.
 *    - Görsel (texture) yükleme
 *    - Sınıf / alt sınıf bilgisi
 *    - Kara/Deniz vuruş avantajları
 *    - Savaş sırasında durum güncelleme akışı
 */
public class Siha extends HavaSinifi {

    // Kartın görseli (GUI çizimi için kullanılacak)
    public Image texture;

    // Loglayıcı
    private static final Logger logger = Logger.getLogger(Siha.class.getName());


    public Siha(int seviyePuani, int vurus, int dayaniklilik) {
        super(seviyePuani, vurus, dayaniklilik);

        try {
            //  Kart görselini diskteki dosyadan yükle
            texture = ImageIO.read(new File("Files/Siha.png"));
        } catch (IOException e) {
            //  Yükleme başarısız olursa logla (oyun akışını bozmaz)
            logger.log(Level.SEVERE, "Error loading texture: Files/Siha.png", e);
        }

        //  Başlangıçta verilen hasarı vuruş gücüne eşitle
        // constructor içinde:
        setVerilenHasar(getVurus());

    }


    public String sinif() {
        return super.sinif();
    }


    @Override
    public String altsinif() {
        return "Siha";
    }


    @Override
    public int karaVurusAvantaji() {
        return 10;
    }


    public int denizVurusAvantaji() {
        return 10;
    }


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
