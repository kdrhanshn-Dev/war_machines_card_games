package org.example;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 🔹 Oyuncu bilgisini ve seçim mantığını tutan sınıf.
 * - Skor, kart listeleri, yerleştirilen kart indeksleri
 * - Bilgisayar için rastgele seçim; insan için manuel seçim
 */
public class Oyuncu {

    // Görselde ve loglarda görünen oyuncu adı
    public String oyuncuAdi;

    // Oyuncu kimliği (0: bilgisayar, 1: insan) ve skor
    int oyuncuID, skor;

    // Oyuncunun elindeki kartlar
    public List<SavasAraclari> kartListesi = new ArrayList<>();

    // Oyun alanına yerleşen kartların indeksleri (3 kutu)
    public ArrayList<Integer> placed_cards = new ArrayList<>();

    // Kart seçilebilirlik durumu (true: seçilebilir)
    public ArrayList<Boolean> disabled_cards = new ArrayList<>();

    // Geçici seçilebilirlik listesi (UI akışı için)
    public ArrayList<Boolean> temp_disabled_cards = new ArrayList<>();

    // Rastgele seçimler için
    static Random random = new Random();

    // UI tarafında bir reset bayrağı (kullanım yerine göre)
    boolean disable_reset = false;

    /**
     * Ana kurucu: oyuncu kimliği, adı ve skoru alır.
     * 3 kutuluk oyun alanı için başlangıçta -1 (boş) ataması yapılır.
     */
    Oyuncu(int oyuncuID, String oyuncuAdi, int skor) {
        this.oyuncuAdi = oyuncuAdi;
        this.oyuncuID = oyuncuID;
        this.skor = skor;

        // 3 kutu için başlangıçta "yerleştirilmemiş" (=-1)
        for (int i = 0; i < 3; i++) {
            placed_cards.add(-1);
        }
    }

    /**
     * Varsayılan kurucu: NULL ad, -1 ID, 0 skor.
     */
    Oyuncu() {
        this.oyuncuAdi = "NULL";
        this.oyuncuID = -1;
        this.skor = 0;
    }

    /**
     * Skoru ekrana çizer. Konum, oyuncu kimliğine göre değişir.
     * @param g Graphics bağlamı
     */
    public void SkorGoster(Graphics g) {
        if (oyuncuID == 0) {
            g.drawString(oyuncuAdi + " : " + skor, 20, 700 / 2 - 140);
        } else if (oyuncuID == 1) {
            g.drawString(oyuncuAdi + " : " + skor, 20, 700 / 2 + 150);
        }
    }

    /**
     * Kart seçim mantığı:
     * - Bilgisayar (oyuncuID==0): 3 farklı kart indeksi seçmeye çalışır.
     *   * Mevcut seçilebilir (enabled) kartları dikkate alır.
     *   * Aynı turda aynı kart indeksini tekrar seçmemeye çalışır.
     *   * 2 kart kalınca önceki seçime göre kalan uygun kartı zorlar.
     * - İnsan (oyuncuID==1): Dışarıdan verilen (a, b) -> placed_cards[a] = b ataması yapar.
     *
     * @param a Kutunun indeksi (insan için)
     * @param b Kartın indeksi (insan için)
     */
    public void kartSec(int a, int b) {
        if (oyuncuID == 0) {
            // Bilgisayar mantığı
            int store1 = -1, store2 = -1; // Son iki seçim (tekrarları engellemek için)

            for (int i = 0; i < 3; i++) {
                int rand = -1;

                while (true) {
                    // 🔹 Seçilebilir kartların indekslerini topla
                    ArrayList<Integer> enabled_cards = new ArrayList<>();
                    for (int j = 0; j < disabled_cards.size(); j++) {
                        if (disabled_cards.get(j)) {
                            enabled_cards.add(j);
                        }
                    }

                    // 🔹 Seçilebilir kart sayısına göre davranış
                    if (enabled_cards.size() >= 3) {
                        // Geniş havuz: tüm kart listesinden (0..n-1)
                        rand = random.nextInt(kartListesi.size());
                    } else if (enabled_cards.size() == 2) {
                        // 2 kart kaldıysa, önce önceki seçim yoksa rastgele biri;
                        // varsa diğeri zorlanır ve tüm kartlar tekrar seçilebilir yapılır.
                        if (store1 == -1) {
                            rand = random.nextInt(2);
                            rand = enabled_cards.get(rand);
                        } else {
                            for (int j = 0; j < enabled_cards.size(); j++) {
                                if (enabled_cards.get(j) != store1) {
                                    rand = enabled_cards.get(j);
                                    for (int k = 0; k < disabled_cards.size(); k++) {
                                        disabled_cards.set(k, true);
                                    }
                                    break;
                                }
                            }
                        }
                        break;
                    } else {
                        // Tek kart kaldı: onu seç ve tüm kartları tekrar etkinleştir
                        rand = enabled_cards.get(0);
                        for (int j = 0; j < disabled_cards.size(); j++) {
                            disabled_cards.set(j, true);
                        }
                    }

                    // 🔹 Aynı kartı tekrar seçme; seçilen kart o an seçilebilir olmalı
                    if (rand == store1 || rand == store2 || !disabled_cards.get(rand)) {
                        continue;
                    }
                    break;
                }

                // Son seçimleri güncelle ve kutuya yerleştir
                store2 = store1;
                store1 = rand;
                placed_cards.set(i, rand);
            }

        } else if (oyuncuID == 1) {
            // İnsan oyuncu: dışarıdan verilen indeks ataması
            placed_cards.set(a, b);
        }
    }
}
