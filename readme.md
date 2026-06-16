# Savaş Makineleri Kart Oyunu

[![CI](https://github.com/kdrhanshn-Dev/war_machines_card_games/actions/workflows/ci.yml/badge.svg)](https://github.com/kdrhanshn-Dev/war_machines_card_games/actions/workflows/ci.yml)

Java (Swing) ile geliştirilen, sınıf avantajlarına dayalı sıra tabanlı bir **kart savaşı** oyunudur. Oyuncu ve bilgisayar her turda **3’er kart** yerleştirir; eşleşen kartlar **çift yönlü** saldırı yapar. Öldürülen karta göre **seviye puanı** ve **skor** kazanılır; oyun sonunda en yüksek skor kazanır (eşitlikte yaşayan kartların **toplam dayanıklılık farkı** kazanana eklenir).

---

## İçindekiler
- [Özellikler](#özellikler)
- [Ekran Görüntüleri](#ekran-görüntüleri)
- [Gereksinimler](#gereksinimler)
- [Kurulum & Çalıştırma](#kurulum--çalıştırma)
- [Oynanış](#oynanış)
- [Kartlar ve Avantajlar](#kartlar-ve-avantajlar)
- [Mimari — OOP Tasarımı](#mimari--oop-tasarımı)
- [Proje Yapısı](#proje-yapısı)
- [Ayarlar & Loglama](#ayarlar--loglama)
- [Geliştirme Rehberi](#geliştirme-rehberi)
- [Test Senaryoları](#test-senaryoları)
- [Bilinen Sorunlar](#bilinen-sorunlar)
- [Katkı](#katkı)
- [Lisans](#lisans)

---

## Özellikler
- 🃏 **6 Kart Tipi**: Uçak, SİHA, Obüs, KFS, Fırkateyn, SİDA.
- ⚔️ **Sınıf Avantajları**: Hava > Kara, Kara > Deniz, Deniz > Hava + bazı türlere özel bonuslar.
- 🔁 **Çift Yönlü Savaş**: Savunan kart hayattaysa misilleme yapar.
- 🧮 **Puanlama**: Ölen kartın **seviye puanı** kadar (min **10**) eleyen karta ve skoruna eklenir.
- 🧱 **Kapsülleme**: Temel alanlar `private`, tüm erişimler `getter/setter` ile.
- 🖼️ **Okunabilir UI**: Kart üstünde SP/AT/HP değerleri renkli “pill”ler ile (HP düşükse sarı/kırmızı uyarı).
- 📝 **Log**: `sonuc.txt` dosyasına tur/darbe/ölüm/puan/sonuç detayları yazılır.

---

## Ekran Görüntüleri

**Menü** — Oyuncu adı, toplam tur sayısı ve başlangıç seviyesi seçimi:

![Menü ekranı](docs/menu.png)

**Oyun Alanı** — Üst sıra bilgisayar, alt sıra oyuncu; sürükle‑bırak; HAZIR butonu; kart üstü istatistikler:

![Oyun alanı](docs/gameplay.png)

---

## Gereksinimler
- **JDK 17** veya üzeri
- Platform: Windows / macOS / Linux

> *IDE önerisi:* IntelliJ IDEA / Eclipse / VS Code (Java eklentisiyle)

---

## Kurulum & Çalıştırma

### 1) Kaynakları Alın
```bash
git clone <repo-url>
cd <proje-dizini>
```

### 2) Kaynak Yapısı
- `src/main/java/org/example/*.java`
- `Files/` klasörü: **görseller** (CardBack.png, GameBG2.png, MenuBG.png, Ucak.png, Siha.png, Obus.png, KFS.png, Firkateyn.png, Sida.png)

> `Files/` klasörünün **çalışma dizininizde** mevcut olduğundan emin olun. Oyun bu dosyalara **göreceli** yolla erişir.

### 3) Derleme (Javac)
```bash
# Linux/macOS
mkdir -p out
javac -d out src/main/java/org/example/*.java

# Windows (PowerShell)
mkdir out
javac -d out src\main\java\org\example\*.java
```

### 4) Çalıştırma
```bash
# Çalışma dizininizde Files/ klasörü ve out/ klasörü olmalı
java -cp out org.example.Oyun
```

### (Opsiyonel) Yürütülebilir JAR
```bash
jar --create --file dist/savas-makineleri.jar --main-class org.example.Oyun -C out .
# Çalıştır
java -jar dist/savas-makineleri.jar
```

---

## Oynanış
1. **Başlangıç**: Her iki tarafa 6’şar kart verilir.
2. **Yerleştirme**: Oyuncu **3 kartı** alt kutulara sürükleyip bırakır; bilgisayar 3 kart seçer.
3. **Çatışma**: HAZIR butonu ile sırasıyla 3 eşleşme oynanır. Avantajlı sınıf **ek hasar** uygular. Savunan ölmediyse **misilleme** yapar.
4. **Ödüllendirme**: Ölen kartın **seviye puanı** (min 10) eleyen karta ve **skora** eklenir.
5. **Tur Sonu**: Hasarlar resetlenir, ölü kartlar desteden çıkar, seçimler sıfırlanır, her iki tarafa **1’er kart** verilir.
6. **Bitiş**: Toplam tur bittiğinde skorlar karşılaştırılır; **eşitse**, yaşayan kartların toplam **dayanıklılık farkı** kazanana **eklenir**.

> **Gizli kart**: Bilgisayarın elindeki kartlar kapalıdır; yerleştirdiğinde açılır.

---

## Kartlar ve Avantajlar

| Kart        | Sınıf | Temel Vuruş (AT) | Dayanıklılık (HP) | Özel Avantaj |
|-------------|:-----:|:-----------------:|:-----------------:|--------------|
| **Uçak**    | Hava  | 10                | 20                | Hava → Kara +10 |
| **SİHA**    | Hava  | 10                | 15                | Hava → Kara +10; **SİHA → Deniz +10** |
| **Obüs**    | Kara  | 10                | 20                | Kara → Deniz +5/10 (sınıfa göre) |
| **KFS**     | Kara  | 10                | 10                | **KFS → Hava +20** |
| **Fırkateyn** | Deniz | 10               | 25                | Deniz → Hava +5/10 (sınıfa göre) |
| **SİDA**    | Deniz | 10                | 15                | **SİDA → Kara +10** |

> Avantajlar `Oyun.SaldiriHesapla(A,B)` içinde işlenir. Avantaj yoksa **hasar = vuruş**.

---

## Mimari — OOP Tasarımı
- **Kapsülleme**: `SavasAraclari` alanları `private`; `get*/set*` ve küçük yardımcılar (`addSeviyePuani`, `damage`) ile yönetilir.
- **Kalıtım**: Soyut taban → ara soyutlar → somut kartlar zinciri.
- **Polimorfizm**: Kartların `DurumGuncelle(...)` ve `altsinif()` farklı davranır; saldırı hesabı dinamik tür ile avantaj uygular.
- **Katmanlar**: `Oyun` (controller), `GamePanel/Menu/Frame` (UI), `SavasAraclari*` (domain), `sonuc.txt` (log).

### UML Sınıf Diyagramı

![UML sınıf diyagramı](docs/class-diagram.png)

`SavasAraclari` soyut tabanından `HavaSinifi`, `KaraSinifi`, `DenizSinifi` ara sınıfları, onlardan da somut kart tipleri (`Ucak`, `Siha`, `Obus`, `KFS`, `Firkateyn`, `Sida`) türetilir. `Oyun` denetleyici; `GamePanel`, `Menu` ve `Frame` arayüz katmanını oluşturur.

---

## Proje Yapısı
```
project-root/
├─ Files/
│  ├─ CardBack.png
│  ├─ GameBG2.png
│  ├─ MenuBG.png
│  ├─ Ucak.png  Siha.png  Obus.png  KFS.png  Firkateyn.png  Sida.png
├─ src/
│  └─ main/
│     └─ java/
│        └─ org/
│           └─ example/
│              ├─ Oyun.java
│              ├─ Frame.java
│              ├─ Menu.java
│              ├─ GamePanel.java
│              ├─ SavasAraclari.java (abstract)
│              ├─ HavaSinifi.java (abstract)
│              ├─ KaraSinifi.java (abstract)
│              ├─ DenizSinifi.java (abstract)
│              ├─ Ucak.java  Siha.java  Obus.java  KFS.java  Firkateyn.java  Sida.java
│              └─ Oyuncu.java
├─ sonuc.txt   (oyun logu, runtime'da oluşur)
└─ README.md
```

---

## Ayarlar & Loglama
- **Menü**: Oyuncu adı, `toplamHamleSayisi` ve `baslangicSeviye` UI’dan ayarlanır (uzun basma ile adım adım artış/azalış).
- **Log**: Her turda dağıtım, hasar, yok edilme, kart puanı ve ara skorlar `sonuc.txt` dosyasına yazılır. Oyun sonunda toplam skorlar ve kazanan raporlanır.

---

## Geliştirme Rehberi
- **Kod Stili**: Java 17, `private` alan + `getter/setter` zorunlu. Sihirli sayılar minimumda; avantaj değerleri sabitler veya metotlarla yönetilir.
- **Kaynaklar**: `Files/` altındaki görseller **göreceli yol** ile yüklenir; çalışma dizininizde bulunmalıdır.
- **UI**: Kart üstü istatistik çiziminde renkli “pill”ler ve otomatik kontrast seçimi kullanılır.
- **Hata Ayıklama**: Log dosyası senaryoların doğrulanması için kullanılır. Gerekirse `Logger` seviyelerini artırın.

---

## Test Senaryoları
1. **Avantaj Matrisi**: Hava→Kara, Kara→Deniz, Deniz→Hava; SİHA→Deniz, KFS→Hava, SİDA→Kara — beklenen ek hasar uygulanıyor mu?
2. **Çift Yön Saldırı**: Savunan ölmediyse misilleme geliyor mu, sırası doğru mu?
3. **Ödül Kuralı**: Öldürmede saldıran karta **max(10, savunan.SP)** ekleniyor mu ve skor aynı miktarda artıyor mu?
4. **Eşitlik Sonu**: Tur limiti dolup skorlar eşitse, yaşayan dayanıklılık farkı doğru tarafa ekleniyor mu?
5. **Kaynak Yükleme**: Tüm `Files/*.png` dosyaları mevcut değilse hata düzgün loglanıyor mu ve oyun çalışmaya devam ediyor mu?

---

## Bilinen Sorunlar
- Çok küçük ekran çözünürlüklerinde kart ve kutu yerleşimi üst üste gelebilir (min 1200×700 önerilir).
- Görsellerin bulunmaması durumunda kartlar “boş” çizilebilir; log uyarı verir.

---

## Katkı
1. Fork → Yeni branch → Değişiklikler → Test → Pull Request.
2. Kod incelemesinde: sınıf avantajları, UI okunabilirliği ve log formatı kontrol edilir.

---

## Lisans
Bu proje eğitim amaçlıdır. Aksi belirtilmedikçe telif hakları proje sahibine aittir.

