package org.example;

import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * - Oyun akışını yöneten yardımcı sınıf.
 * - Global oyun ayarları (tur sayısı, başlangıç seviye, round vs.)
 * - Oyuncu referansları
 * - Saldırı hesaplama (sınıflar arası avantajlar)
 * - Kart dağıtımı ve log dosyasına yazım
 */
public class Oyun {

    // --- Oyun konfigürasyonları / durum ---
    public static int toplamHamleSayisi = 5;  // Menüden değişir
    public static int baslangicSeviye = 0;    // Menüden değişir
    public static int roundNum = 1;

    // Oyuncular
    public static Oyuncu insan;
    public static Oyuncu bilgisayar;

    // Rastgele seçimler için
    static Random random = new Random();

    // Loglayıcı
    private static final Logger logger = Logger.getLogger(Oyun.class.getName());

    /**
     * Uygulama giriş noktası.
     * - Oyuncuları oluşturur
     * - Log dosyasını sıfırlar/başlatır
     * - Ana Frame'i başlatır
     */
    public static void main(String[] args) {
        insan = new Oyuncu(1, "Oyuncu", 0);
        bilgisayar = new Oyuncu(0, "Bilgisayar", 0);

        // Log dosyası başlığı
        try {
            FileWriter writer = new FileWriter("sonuc.txt");
            writer.write(">>-------------------------------------------------GAME LOG----------------------------------------------------<<\n");
            writer.close();
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Error opening file", e);
        }

        // Ana pencere
        new Frame(Oyun.insan, Oyun.bilgisayar);
    }

    public static void eslesmeSaldiriCiftYon(Oyuncu p1, Oyuncu p2, int i) {
        SavasAraclari k1 = p1.kartListesi.get(p1.placed_cards.get(i));
        SavasAraclari k2 = p2.kartListesi.get(p2.placed_cards.get(i));
        if (k1 == null || k2 == null) return;

        k1.DurumGuncelle(p2, p1, i, 0);

        if (k2.getDayaniklilik() > 0) {
            k2.DurumGuncelle(p1, p2, i, 0);
        }
    }


    // --- Tur başı “1 kart kaldıysa +2 kart ver ve bu turun sonunda oyunu bitir” ---
    public static int eldeCanliKartSayisi(Oyuncu o) {
        int c = 0;
        for (SavasAraclari k : o.kartListesi) {
            if (k != null && k.getDayaniklilik() > 0) c++;
        }
        return c;
    }

    public static boolean turBasiBirKartKuraliUygulaVeBayrakla(Oyuncu o) {
        if (eldeCanliKartSayisi(o) == 1) {
            kartDagit(o, 2); // 3'e tamamla
            return true;     // bu turun sonunda oyun biter
        }
        return false;
    }

    public static String kartAdi(SavasAraclari k) {
        if (k instanceof HavaSinifi hs)   return hs.altsinif();
        if (k instanceof KaraSinifi ks)   return ks.altsinif();
        if (k instanceof DenizSinifi ds)  return ds.altsinif();
        return "Kart";
    }



    public static int SaldiriHesapla(SavasAraclari A, SavasAraclari B) {

        if (A instanceof Siha temp && B instanceof DenizSinifi) {
            return temp.getVurus() + temp.denizVurusAvantaji();
        } else if (A instanceof KFS temp && B instanceof HavaSinifi) {
            return temp.getVurus() + temp.havaVurusAvantaji();
        } else if (A instanceof Sida temp && B instanceof KaraSinifi) {
            return temp.getVurus() + temp.karaVurusAvantaji();
        }

        if (A instanceof HavaSinifi temp && B instanceof KaraSinifi) {
            return temp.getVurus() + temp.karaVurusAvantaji();
        } else if (A instanceof KaraSinifi temp && B instanceof DenizSinifi) {
            return temp.getVurus() + temp.denizVurusAvantaji();
        } else if (A instanceof DenizSinifi temp && B instanceof HavaSinifi) {
            return temp.getVurus() + temp.havaVurusAvantaji();
        }

        return A.getVurus();
    }


    /**
     * Verilen oyuncuya rastgele kart dağıtır.
     * Skor ≥ 20 ise geniş havuz (0..5), değilse dar havuz (0..2).
     */
    public static void kartDagit(Oyuncu oyuncu, int dagitmaAdedi) {
        for (int i = 1; i <= dagitmaAdedi; i++) {

            int select = (oyuncu.skor >= 20) ? random.nextInt(6) : random.nextInt(3);

            SavasAraclari Select = null;
            switch (select) {
                case 0:
                    Select = new Ucak(baslangicSeviye, 10, 20);
                    if (roundNum != 1) dosyaYaz("\n--->> " + oyuncu.oyuncuAdi + "'a verilen kart: Ucak\n");
                    else               dosyaYaz("Ucak ");
                    break;
                case 1:
                    Select = new Obus(baslangicSeviye, 10, 20);
                    if (roundNum != 1) dosyaYaz("\n--->> " + oyuncu.oyuncuAdi + "'a verilen kart: Obüs\n");
                    else               dosyaYaz("Obüs ");
                    break;
                case 2:
                    Select = new Firkateyn(baslangicSeviye, 10, 25);
                    if (roundNum != 1) dosyaYaz("\n--->> " + oyuncu.oyuncuAdi + "'a verilen kart: Fırkateyn\n");
                    else               dosyaYaz("Firkateyn ");
                    break;
                case 3:
                    Select = new Siha(baslangicSeviye, 10, 15);
                    if (roundNum != 1) dosyaYaz("\n--->> " + oyuncu.oyuncuAdi + "'a verilen kart: Siha\n");
                    else               dosyaYaz("Siha ");
                    break;
                case 4:
                    Select = new KFS(baslangicSeviye, 10, 10);
                    if (roundNum != 1) dosyaYaz("\n--->> " + oyuncu.oyuncuAdi + "'a verilen kart: KFS\n");
                    else               dosyaYaz("KFS ");
                    break;
                case 5:
                    Select = new Sida(baslangicSeviye, 10, 15);
                    if (roundNum != 1) dosyaYaz("\n--->> " + oyuncu.oyuncuAdi + "'a verilen kart: Sida\n");
                    else               dosyaYaz("Sida ");
                    break;
                default:
                    break;
            }

            oyuncu.kartListesi.add(Select);
            oyuncu.disabled_cards.add(true);
            oyuncu.temp_disabled_cards.add(true);
        }
    }

    // --- Bitiş kontrolleri / beraberlik kırma ---
    public static boolean toplamHamleBittiMi() {
        return roundNum > toplamHamleSayisi;
    }

    private static int toplamDayaniklilik(Oyuncu o) {
        int sum = 0;
        for (SavasAraclari k : o.kartListesi) {
            if (k != null && k.getDayaniklilik() > 0) sum += k.getDayaniklilik();
        }
        return sum;
    }


    public static void oyunuBitirSkorlariHesaplaVeYaz() {
        // Berabere ise kalan dayanıklılık farkını kazanana ekle
        if (insan.skor == bilgisayar.skor) {
            int insanCan = toplamDayaniklilik(insan);
            int pcCan    = toplamDayaniklilik(bilgisayar);
            if (insanCan != pcCan) {
                if (insanCan > pcCan) insan.skor += (insanCan - pcCan);
                else                   bilgisayar.skor += (pcCan - insanCan);
            }
        }
        // Sonucu yaz
        dosyaYaz("\n==> OYUN BİTTİ\n");
        dosyaYaz("Skorlar -> " + insan.oyuncuAdi + ": " + insan.skor + " | " + bilgisayar.oyuncuAdi + ": " + bilgisayar.skor + "\n");
        if (insan.skor > bilgisayar.skor) {
            dosyaYaz("Kazanan: " + insan.oyuncuAdi + "\n");
        } else if (bilgisayar.skor > insan.skor) {
            dosyaYaz("Kazanan: " + bilgisayar.oyuncuAdi + "\n");
        } else {
            dosyaYaz("Sonuç: Beraberlik\n");
        }
    }

    // --- Log yazıcı ---
    public static void dosyaYaz(String content) {
        try (FileWriter fileWriter = new FileWriter("sonuc.txt", true)) {
            fileWriter.write(content);
        } catch (IOException e) {
            System.out.println("Dosyaya yazarken hata olustu");
            logger.log(Level.SEVERE, "Error appending to file", e);
        }
    }
}
