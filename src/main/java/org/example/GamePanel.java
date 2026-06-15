package org.example;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Timer;
import java.util.TimerTask;
import java.util.logging.Level;
import java.util.logging.Logger;

public class GamePanel extends JPanel implements ActionListener {
    int WIDTH,HEIGHT;
    Oyuncu insan,bilgisayar;
    ArrayList<Rectangle> insan_kartlar = new ArrayList<>();
    ArrayList<Rectangle> bilgisayar_kartlar = new ArrayList<>();
    ArrayList<Rectangle> play_boxes = new ArrayList<>();
    ArrayList<Point> temp_location = new ArrayList<>();
    ArrayList<Point> temp_location_pc = new ArrayList<>();
    JButton ready;
    int selectedRect = -1;
    boolean placed_error = false;
    boolean tur = false;
    boolean isAdded_insan = false,isAdded_pc = false,gameOver=false,gonnaSetTrue=false,gonnaSetTrue_pc=false;
    Point dragOffset;
    public Image closed_texture;
    public Image background;
    private static final Logger logger = Logger.getLogger(GamePanel.class.getName());

    private static final int CARD_W = 80;
    private static final int CARD_H = 120;
    private static final int GUTTER  = 70;   // kartlar arası yatay boşluk
    private static final int ROW_GAP = 180;  // üst-alt sıralar arası dikey boşluk
    private static final int MARGIN  = 25;   // sağ/sol ve üst/alt minimum pay

    private int startXFor(int count) {
        int total = count * CARD_W + (count - 1) * GUTTER;
        return Math.max(MARGIN, (WIDTH - total) / 2);
    }

    GamePanel(int WIDTH, int HEIGHT, Oyuncu insan, Oyuncu bilgisayar){
        this.insan = insan;
        this.bilgisayar = bilgisayar;
        this.WIDTH = WIDTH;
        this.HEIGHT = HEIGHT;
        this.setPreferredSize(new Dimension(this.WIDTH,this.HEIGHT));
        this.setFocusable(true);
        this.setLayout(null);

        try {
            closed_texture = ImageIO.read(new File("Files/CardBack.png"));
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Error loading texture: Files/CardBack.png", e);
        }
        try {
            background = ImageIO.read(new File("Files/GameBG2.png"));
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Error loading texture: Files/GameBG2.png", e);
        }

        int startX = startXFor(3);
        int stepX  = CARD_W + GUTTER;

        int topY    = (HEIGHT - (2 * CARD_H + ROW_GAP)) / 2;
        int bottomY = topY + CARD_H + ROW_GAP;

        // ÜST SIRA: 0,1,2
        for (int col = 0; col < 3; col++) {
            int x = startX + col * stepX;
            play_boxes.add(new Rectangle(x, topY, CARD_W, CARD_H));
        }

        // ALT SIRA: 3,4,5  (insan buraya bırakıyor)
        for (int col = 0; col < 3; col++) {
            int x = startX + col * stepX;
            play_boxes.add(new Rectangle(x, bottomY, CARD_W, CARD_H));
        }


        int btnW = 100, btnH = 30;
        ready = new JButton("HAZIR");
        ready.setBounds(WIDTH - MARGIN - btnW, topY + CARD_H/2 - btnH/2, btnW, btnH);
        ready.setFocusable(false);
        ready.addActionListener(this);
        ready.setFont(new Font("Copperplate Gothic Bold", Font.PLAIN, 15));
        this.add(ready);


        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                for (int i=0; i<insan_kartlar.size(); i++) {
                    if (insan_kartlar.get(i).contains(e.getPoint()) && !tur && insan.disabled_cards.get(i) && !gameOver) {

                        selectedRect = i;
                        dragOffset = new Point(e.getX() - insan_kartlar.get(i).x, e.getY() - insan_kartlar.get(i).y);
                    }
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                for (int j=0; j<insan_kartlar.size(); j++) {
                    for (int i=3; i<6; i++) {
                        if (play_boxes.get(i).contains(e.getPoint()) && j==selectedRect && insan.placed_cards.get(i-3) == -1) {

                            insan_kartlar.get(j).x = play_boxes.get(i).x;
                            insan_kartlar.get(j).y = play_boxes.get(i).y;
                            placed_error = false;
                            for (int k = 0; k < 3; k++) {
                                if(insan.placed_cards.get(k) == j){insan.kartSec(k,-1);}
                            }
                            insan.kartSec(i-3,j);
                            if(gonnaSetTrue){
                                ArrayList<Integer> enabled_cards = new ArrayList<>();
                                int placed_test=0;
                                for (int k = 0; k < insan.disabled_cards.size(); k++) {
                                    if(insan.temp_disabled_cards.get(k)){enabled_cards.add(k);}
                                }
                                for (int k = 0; k < 3; k++) {
                                    for (Integer enabledCard : enabled_cards) {
                                        if (Objects.equals(insan.placed_cards.get(k), enabledCard)) {placed_test++;}
                                    }
                                }
                                if(placed_test==enabled_cards.size()){
                                    for (int k = 0; k < insan.disabled_cards.size(); k++) {
                                        insan.disabled_cards.set(k,true);
                                    }
                                }else{
                                    for (int k = 0; k < insan.disabled_cards.size(); k++) {
                                        insan.disabled_cards.set(k,insan.temp_disabled_cards.get(k));
                                    }
                                }
                            }
                            break;
                        }else if(j==selectedRect){
                            insan_kartlar.get(j).x = temp_location.get(j).x;
                            insan_kartlar.get(j).y = temp_location.get(j).y;
                            for (int k = 0; k < 3; k++) {
                                if(insan.placed_cards.get(k) == j){insan.kartSec(k,-1);}
                            }
                            if(gonnaSetTrue){
                                ArrayList<Integer> enabled_cards = new ArrayList<>();
                                int placed_test=0;
                                for (int a = 0; a < insan.disabled_cards.size(); a++) {
                                    if(insan.temp_disabled_cards.get(a)){enabled_cards.add(a);}
                                }
                                for (int a = 0; a < 3; a++) {
                                    for (Integer enabledCard : enabled_cards) {
                                        if (Objects.equals(insan.placed_cards.get(a), enabledCard)) {placed_test++;}
                                    }
                                }
                                if(placed_test!=enabled_cards.size()){
                                    for (int a = 0; a < insan.disabled_cards.size(); a++) {
                                        insan.disabled_cards.set(a,insan.temp_disabled_cards.get(a));
                                    }
                                    for (int a = 0; a < insan.disabled_cards.size(); a++) {
                                        if(!insan.disabled_cards.get(a)){
                                            insan_kartlar.get(a).x = temp_location.get(a).x;
                                            insan_kartlar.get(a).y = temp_location.get(a).y;
                                            for (int k = 0; k < 3; k++) {
                                                if(insan.placed_cards.get(k) == a){insan.kartSec(k,-1);}
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                repaint();
                selectedRect = -1;
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                for (int i=0; i<insan_kartlar.size(); i++) {
                    if (i==selectedRect) {
                        insan_kartlar.get(i).setLocation(e.getX() - dragOffset.x, e.getY() - dragOffset.y);
                        repaint();
                    }
                }
            }
        });
    }
    // Metni hafif gölgeli (outline gibi) çizer
    private void drawOutlinedText(Graphics2D g2, String text, int x, int y) {
        g2.setColor(new Color(0, 0, 0, 180)); // gölge
        g2.drawString(text, x + 1, y + 1);
        g2.setColor(Color.WHITE);             // esas metin
        g2.drawString(text, x, y);
    }

    // Küçük yarı saydam "chip" arka plan + metin
    private void drawStatChip(Graphics2D g2, String text, int leftX, int baselineY) {
        FontMetrics fm = g2.getFontMetrics();
        int textW = fm.stringWidth(text);
        int textH = fm.getAscent();

        int padX = 6, padY = 4;
        int w = textW + padX * 2;
        int h = textH + padY;

        int topY = baselineY - textH - (padY / 2);

        // yarı saydam koyu arka plan
        g2.setColor(new Color(0, 0, 0, 140));
        g2.fillRoundRect(leftX - 2, topY - 2, w + 4, h + 4, 10, 10);

        // metni chip içine yaz
        drawOutlinedText(g2, text, leftX + padX, baselineY);
    }

    // Kartın üç istatistiğini aynı stile çizer
    private void drawCardStats(Graphics2D g2, SavasAraclari k, Rectangle r) {
        // Konumları mevcut düzenine yakın tuttum:
        // SP sol üst, AT sol alt, HP sağ alt
        String sp = String.valueOf(k.getSeviyePuani());
        String at = String.valueOf(k.getVerilenHasar());
        String hp = String.valueOf(k.getDayaniklilik());

        // Yazı tipini burada set etmek okunabilirliği artırır (kalın, küçük)
        Font old = g2.getFont();
        g2.setFont(new Font("Monospaced", Font.BOLD, 12));

        // Sol üst (SP)
        drawStatChip(g2, sp, r.x + 6, r.y + 18);

        // Sol alt (AT)
        drawStatChip(g2, at, r.x + 6, r.y + r.height - 8);

        // Sağ alt (HP) — metin genişliğine göre sağa dayama
        FontMetrics fm = g2.getFontMetrics();
        int hpW = fm.stringWidth(hp);
        drawStatChip(g2, hp, r.x + r.width - hpW - 18, r.y + r.height - 8);

        g2.setFont(old);
    }




    public void paintComponent(Graphics g){
        super.paintComponent(g);
        draw(g);
    }
    public void drawTextsUcak(Ucak temp, int i, Graphics g, Graphics2D g2, ArrayList<Rectangle> cards, Oyuncu oyuncu){
        if (temp.texture != null) {Rectangle r = cards.get(i); g.drawImage(temp.texture, r.x, r.y, r.width, r.height, this);}
        if(!oyuncu.disabled_cards.get(i)){
            g2.setColor(new Color(255, 120, 120, 75));
            g2.fill(new RoundRectangle2D.Double(cards.get(i).x,cards.get(i).y,cards.get(i).width,cards.get(i).height, 25, 25));
        }
        g.setColor(Color.white);
        g.setFont(new Font("Copperplate Gothic Bold",Font.PLAIN,15));
        g.setFont(new Font("Copperplate Gothic Bold",Font.PLAIN,10));
        drawCardStats(g2, temp, cards.get(i));


    }
    public void drawTextsSiha(Siha temp, int i, Graphics g, Graphics2D g2, ArrayList<Rectangle> cards, Oyuncu oyuncu){
        if (temp.texture != null) {Rectangle r = cards.get(i); g.drawImage(temp.texture, r.x, r.y, r.width, r.height, this);}
        if(!oyuncu.disabled_cards.get(i)){
            g2.setColor(new Color(255, 120, 120, 75));
            g2.fill(new RoundRectangle2D.Double(cards.get(i).x,cards.get(i).y,cards.get(i).width,cards.get(i).height, 25, 25));
        }
        g.setColor(Color.white);
        g.setFont(new Font("Copperplate Gothic Bold",Font.PLAIN,15));
        g.setFont(new Font("Copperplate Gothic Bold",Font.PLAIN,10));
        drawCardStats(g2, temp, cards.get(i));


    }
    public void drawTextsObus(Obus temp, int i, Graphics g, Graphics2D g2, ArrayList<Rectangle> cards, Oyuncu oyuncu){
        if (temp.texture != null) {Rectangle r = cards.get(i); g.drawImage(temp.texture, r.x, r.y, r.width, r.height, this);}
        if(!oyuncu.disabled_cards.get(i)){
            g2.setColor(new Color(255, 120, 120, 75));
            g2.fill(new RoundRectangle2D.Double(cards.get(i).x,cards.get(i).y,cards.get(i).width,cards.get(i).height, 25, 25));
        }
        g.setColor(Color.white);
        g.setFont(new Font("Copperplate Gothic Bold",Font.PLAIN,15));
        g.setFont(new Font("Copperplate Gothic Bold",Font.PLAIN,10));
        drawCardStats(g2, temp, cards.get(i));


    }
    public void drawTextsKFS(KFS temp, int i, Graphics g, Graphics2D g2, ArrayList<Rectangle> cards, Oyuncu oyuncu){
        if (temp.texture != null) {Rectangle r = cards.get(i); g.drawImage(temp.texture, r.x, r.y, r.width, r.height, this);}
        if(!oyuncu.disabled_cards.get(i)){
            g2.setColor(new Color(255, 120, 120, 75));
            g2.fill(new RoundRectangle2D.Double(cards.get(i).x,cards.get(i).y,cards.get(i).width,cards.get(i).height, 25, 25));
        }
        g.setColor(Color.white);
        g.setFont(new Font("Copperplate Gothic Bold",Font.PLAIN,15));
        g.setFont(new Font("Copperplate Gothic Bold",Font.PLAIN,10));
        drawCardStats(g2, temp, cards.get(i));


    }
    public void drawTextsFirkateyn(Firkateyn temp, int i, Graphics g, Graphics2D g2, ArrayList<Rectangle> cards, Oyuncu oyuncu){
        if (temp.texture != null) {Rectangle r = cards.get(i); g.drawImage(temp.texture, r.x, r.y, r.width, r.height, this);}
        if(!oyuncu.disabled_cards.get(i)){
            g2.setColor(new Color(255, 120, 120, 75));
            g2.fill(new RoundRectangle2D.Double(cards.get(i).x,cards.get(i).y,cards.get(i).width,cards.get(i).height, 25, 25));
        }
        g.setColor(Color.white);
        g.setFont(new Font("Copperplate Gothic Bold",Font.PLAIN,15));
        g.setFont(new Font("Copperplate Gothic Bold",Font.PLAIN,10));
        drawCardStats(g2, temp, cards.get(i));


    }
    public void drawTextsSida(Sida temp, int i, Graphics g, Graphics2D g2, ArrayList<Rectangle> cards, Oyuncu oyuncu){
        if (temp.texture != null) {Rectangle r = cards.get(i); g.drawImage(temp.texture, r.x, r.y, r.width, r.height, this);}
        if(!oyuncu.disabled_cards.get(i)){
            g2.setColor(new Color(255, 120, 120, 75));
            g2.fill(new RoundRectangle2D.Double(cards.get(i).x,cards.get(i).y,cards.get(i).width,cards.get(i).height, 25, 25));
        }
        g.setColor(Color.white);
        g.setFont(new Font("Copperplate Gothic Bold",Font.PLAIN,15));
        g.setFont(new Font("Copperplate Gothic Bold",Font.PLAIN,10));
        drawCardStats(g2, temp, cards.get(i));


    }

    public void draw(Graphics g){
        // Graphics2D kopyası
        Graphics2D g2 = (Graphics2D) g.create();

        // Arka planı panel boyutuna ölçekleyerek çiz
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.drawImage(background, 0, 0, getWidth(), getHeight(), this);

        // Metin/renk ayarları
        g2.setColor(Color.white);
        g2.setFont(new Font("Copperplate Gothic Bold", Font.PLAIN, 15));

        // Skorlar
        insan.SkorGoster(g2);        // Graphics2D, Graphics'ın alt sınıfı olduğundan geçerlidir
        bilgisayar.SkorGoster(g2);

        // Round yazısı
        if (Oyun.roundNum <= Oyun.toplamHamleSayisi) {
            g2.drawString("ROUND " + Oyun.roundNum, 20, HEIGHT / 2 + 5);
        }

        // Oyun alanı slot çerçeveleri (r.width-3 gibi kırpmalara gerek yok)
        g2.setColor(new Color(255, 255, 255, 160));
        for (Rectangle r : play_boxes) {
            g2.draw(new java.awt.geom.RoundRectangle2D.Double(r.x, r.y, r.width, r.height, 25, 25));
        }

        // Oyuncu kartları
        for (int i = 0; i < insan.kartListesi.size(); i++) {
            if (insan.kartListesi.get(i) instanceof Ucak temp) {
                drawTextsUcak(temp, i, g, g2, insan_kartlar, insan);
            } else if (insan.kartListesi.get(i) instanceof Siha temp) {
                drawTextsSiha(temp, i, g, g2, insan_kartlar, insan);
            } else if (insan.kartListesi.get(i) instanceof Obus temp) {
                drawTextsObus(temp, i, g, g2, insan_kartlar, insan);
            } else if (insan.kartListesi.get(i) instanceof KFS temp) {
                drawTextsKFS(temp, i, g, g2, insan_kartlar, insan);
            } else if (insan.kartListesi.get(i) instanceof Firkateyn temp) {
                drawTextsFirkateyn(temp, i, g, g2, insan_kartlar, insan);
            } else if (insan.kartListesi.get(i) instanceof Sida temp) {
                drawTextsSida(temp, i, g, g2, insan_kartlar, insan);
            }
        }

        // Bilgisayar kartları
        for (int i = 0; i < bilgisayar.kartListesi.size(); i++) {
            boolean placed = false;
            for (int j = 0; j < 3; j++) {
                if (bilgisayar.placed_cards.get(j) == i) { placed = true; break; }
            }
            if (placed) {
                if (bilgisayar.kartListesi.get(i) instanceof Ucak temp) {
                    drawTextsUcak(temp, i, g, g2, bilgisayar_kartlar, bilgisayar);
                } else if (bilgisayar.kartListesi.get(i) instanceof Siha temp) {
                    drawTextsSiha(temp, i, g, g2, bilgisayar_kartlar, bilgisayar);
                } else if (bilgisayar.kartListesi.get(i) instanceof Obus temp) {
                    drawTextsObus(temp, i, g, g2, bilgisayar_kartlar, bilgisayar);
                } else if (bilgisayar.kartListesi.get(i) instanceof KFS temp) {
                    drawTextsKFS(temp, i, g, g2, bilgisayar_kartlar, bilgisayar);
                } else if (bilgisayar.kartListesi.get(i) instanceof Firkateyn temp) {
                    drawTextsFirkateyn(temp, i, g, g2, bilgisayar_kartlar, bilgisayar);
                } else if (bilgisayar.kartListesi.get(i) instanceof Sida temp) {
                    drawTextsSida(temp, i, g, g2, bilgisayar_kartlar, bilgisayar);
                }
            } else {
                // Kapalı kart: görüntüyü kart rect boyutuna sığdır
                Rectangle r = bilgisayar_kartlar.get(i);
                g2.drawImage(closed_texture, r.x, r.y, r.width, r.height, this);
            }
        }

        // Uyarı
        if (placed_error) {
            g2.setColor(Color.red);
            g2.setFont(new Font("Copperplate Gothic Bold", Font.PLAIN, 12));
            g2.drawString("3 kart yerleştirmeniz gerekiyor", 840, 355);
        }

        // Oyun sonu yazısı
        if (gameOver) {
            Font endGameText = new Font("Copperplate Gothic Bold", Font.PLAIN, 45);
            FontMetrics metrics = g2.getFontMetrics(endGameText);
            g2.setColor(Color.RED);
            g2.setFont(endGameText);

            if (insan.skor == bilgisayar.skor) {
                int insan_toplam = 0, bilgisayar_toplam = 0;
                for (int i = 0; i < insan.kartListesi.size(); i++)
                    insan_toplam += insan.kartListesi.get(i).getDayaniklilik();
                for (int i = 0; i < bilgisayar.kartListesi.size(); i++)
                    bilgisayar_toplam += bilgisayar.kartListesi.get(i).getDayaniklilik();

                if (insan_toplam > bilgisayar_toplam) {
                    int x = (WIDTH - metrics.stringWidth(insan.oyuncuAdi + " WINS !")) / 2;
                    int y = ((HEIGHT - metrics.getHeight()) / 2) + metrics.getAscent();
                    g2.drawString(insan.oyuncuAdi + " WINS !", x, y);
                    Oyun.dosyaYaz("\n------->> " + insan.oyuncuAdi + " WINS !");
                } else if (insan_toplam == bilgisayar_toplam) {
                    int x = (WIDTH - metrics.stringWidth("DRAW !")) / 2;
                    int y = ((HEIGHT - metrics.getHeight()) / 2) + metrics.getAscent();
                    g2.drawString(" DRAW !", x, y);
                    Oyun.dosyaYaz("\n------->> DRAW !");
                } else {
                    int x = (WIDTH - metrics.stringWidth(bilgisayar.oyuncuAdi + " WINS !")) / 2;
                    int y = ((HEIGHT - metrics.getHeight()) / 2) + metrics.getAscent();
                    g2.drawString(bilgisayar.oyuncuAdi + " WINS !", x, y);
                    Oyun.dosyaYaz("\n------->> " + bilgisayar.oyuncuAdi + " WINS !");
                }
            } else {
                if (insan.skor > bilgisayar.skor) {
                    int x = (WIDTH - metrics.stringWidth(insan.oyuncuAdi + " WINS !")) / 2;
                    int y = ((HEIGHT - metrics.getHeight()) / 2) + metrics.getAscent();
                    g2.drawString(insan.oyuncuAdi + " WINS !", x, y);
                    Oyun.dosyaYaz("\n------->> " + insan.oyuncuAdi + " WINS !");
                } else {
                    int x = (WIDTH - metrics.stringWidth(bilgisayar.oyuncuAdi + " WINS !")) / 2;
                    int y = ((HEIGHT - metrics.getHeight()) / 2) + metrics.getAscent();
                    g2.drawString(bilgisayar.oyuncuAdi + " WINS !", x, y);
                    Oyun.dosyaYaz("\n------->> " + bilgisayar.oyuncuAdi + " WINS !");
                }
            }
        }

        // Kopyayı bırak
        g2.dispose();
    }


    public void setCardPositions(){
        insan_kartlar.clear();
        bilgisayar_kartlar.clear();
        temp_location.clear();
        temp_location_pc.clear();

        int step = CARD_W + GUTTER;

        // --- Oyuncu alt sıra ---
        int startXHuman = startXFor(insan.kartListesi.size());
        int yHuman = HEIGHT - (MARGIN + CARD_H);
        for (int i = 0; i < insan.kartListesi.size(); i++) {
            Rectangle r = new Rectangle(startXHuman + i * step, yHuman, CARD_W, CARD_H);
            insan_kartlar.add(r);
            temp_location.add(new Point(r.x, r.y));
        }

        // --- Bilgisayar üst sıra ---
        int startXCPU = startXFor(bilgisayar.kartListesi.size());
        int yCPU = MARGIN;
        for (int i = 0; i < bilgisayar.kartListesi.size(); i++) {
            Rectangle r = new Rectangle(startXCPU + i * step, yCPU, CARD_W, CARD_H);
            bilgisayar_kartlar.add(r);
            temp_location_pc.add(new Point(r.x, r.y));
        }
    }


    public void turn() {
        // Bilgisayar tarafı yerleştirme stratejisi (mevcudu koruyorum)
        bilgisayar.kartSec(0, 0);

        // --- TUR BAŞI: “1 kart kaldıysa +2 kart ver; bu turun sonunda bitir” kuralı ---
        boolean insanOneCardFlag = Oyun.turBasiBirKartKuraliUygulaVeBayrakla(insan);
        boolean pcOneCardFlag    = Oyun.turBasiBirKartKuraliUygulaVeBayrakla(bilgisayar);

        // Mevcut bitiriş akışında kullanılan bayraklar
        if (insanOneCardFlag) isAdded_insan = true;
        if (pcOneCardFlag)    isAdded_pc    = true;

        // Yeni kartlar geldiyse, UI pozisyonlarını güncelle
        if (insanOneCardFlag || pcOneCardFlag) {
            setCardPositions();
            repaint();
        }

        Timer timer = new Timer();
        TimerTask task = new TimerTask() {
            int finalI = -1;  // 0..2: CPU kartlarını yukarı kutulara taşı, 3: round start log, 3..5: 3 eşleşme, 6: round cleanup

            @Override
            public void run() {
                // Bilgisayar kartlarının üst kutulara animasyonla taşınması (mevcut görsel davranışı koru)
                if (finalI >= 0 && finalI != 3 && finalI != 4 && finalI != 5 && finalI != 6) {
                    try {
                        bilgisayar_kartlar.get(bilgisayar.placed_cards.get(finalI)).x = play_boxes.get(finalI).x;
                        bilgisayar_kartlar.get(bilgisayar.placed_cards.get(finalI)).y = play_boxes.get(finalI).y;
                    } catch (Exception ignore) {}
                }

                // Round başlangıç log’u (isteğe bağlı; mevcut düzenini korudum)
                if (finalI == 3) {
                    Oyun.dosyaYaz("\n------->> ROUND " + Oyun.roundNum + " Starting >>------------------------------------------------------------------------------------\n\n");
                }

                // 3 eşleşmenin her biri: tek çağrıyla çift yönlü saldırı (insan -> pc, hayattaysa pc -> insan)
                if (finalI >= 3 && finalI != 6) {
                    tur = false;
                    int idx = finalI - 3;

                    // Çift yön saldırı
                    Oyun.eslesmeSaldiriCiftYon(insan, bilgisayar, idx);

                    // (Opsiyonel) Kart puanlarını logla
                    try {
                        SavasAraclari insanKart = insan.kartListesi.get(insan.placed_cards.get(idx));
                        SavasAraclari aiKart    = bilgisayar.kartListesi.get(bilgisayar.placed_cards.get(idx));
                        if (insanKart != null) insanKart.KartPuaniGoster();
                        if (aiKart != null)    aiKart.KartPuaniGoster();
                    } catch (Exception ignore) {}

                    // Görsel vurgu için küçük yer değiştirme (mevcut animasyon davranışı)
                    try {
                        insan_kartlar.get(insan.placed_cards.get(idx)).y -= 28;
                        bilgisayar_kartlar.get(bilgisayar.placed_cards.get(idx)).y += 28;
                    } catch (Exception ignore) {}
                }

                // Round cleanup ve bitiş kontrolleri
                if (finalI >= 6) {
                    // Tur sonunda hasar değerlerini sıfırla ve kartları tekrar seçilebilir yap
                    for (int i = 0; i < 3; i++) {
                        try {
                            insan.kartListesi.get(insan.placed_cards.get(i))
                                    .setVerilenHasar( insan.kartListesi.get(insan.placed_cards.get(i)).getVurus() );
                            bilgisayar.kartListesi.get(bilgisayar.placed_cards.get(i))
                                    .setVerilenHasar( bilgisayar.kartListesi.get(bilgisayar.placed_cards.get(i)).getVurus() );

                            insan.disabled_cards.set(insan.placed_cards.get(i), false);
                            bilgisayar.disabled_cards.set(bilgisayar.placed_cards.get(i), false);
                        } catch (Exception ignore) {}
                    }
                    if (bilgisayar.disable_reset) {
                        for (int i = 0; i < bilgisayar.disabled_cards.size(); i++) bilgisayar.disabled_cards.set(i, true);
                        bilgisayar.disable_reset = false;
                    }
                    if (insan.disable_reset) {
                        for (int i = 0; i < insan.disabled_cards.size(); i++) insan.disabled_cards.set(i, true);
                        insan.disable_reset = false;
                    }

                    // Yok olan kartları destelerden çıkar ve indeksleri düzelt
                    for (int i = 0; i < 3; i++) {
                        try {
                            // İnsan
                            if (insan.kartListesi.get(insan.placed_cards.get(i)).getDayaniklilik() <= 0) {
                                int rem = insan.placed_cards.get(i);
                                insan.kartListesi.remove(rem);
                                insan_kartlar.remove(rem);
                                insan.disabled_cards.remove(rem);
                                insan.temp_disabled_cards.remove(rem);
                                for (int j = 0; j < 3; j++) {
                                    if (insan.placed_cards.get(j) > rem) {
                                        insan.kartSec(j, insan.placed_cards.get(j) - 1);
                                    }
                                }
                            }
                            // Bilgisayar
                            if (bilgisayar.kartListesi.get(bilgisayar.placed_cards.get(i)).getDayaniklilik() <= 0) {
                                int rem = bilgisayar.placed_cards.get(i);
                                bilgisayar.kartListesi.remove(rem);
                                bilgisayar_kartlar.remove(rem);
                                bilgisayar.disabled_cards.remove(rem);
                                bilgisayar.temp_disabled_cards.remove(rem);
                                for (int j = 0; j < 3; j++) {
                                    if (bilgisayar.placed_cards.get(j) > rem) {
                                        bilgisayar.placed_cards.set(j, bilgisayar.placed_cards.get(j) - 1);
                                    }
                                }
                            }
                        } catch (Exception ignore) {}
                    }

                    // Yerleşimleri sıfırla
                    for (int i = 0; i < 3; i++) {
                        try { insan.kartSec(i, -1); } catch (Exception ignore) {}
                        try { bilgisayar.placed_cards.set(i, -1); } catch (Exception ignore) {}
                    }

                    // Skor logları ve round bitiş yazısı
                    Oyun.dosyaYaz("-->> " + insan.oyuncuAdi + "'in skoru --> " + insan.skor + "\n");
                    Oyun.dosyaYaz("-->> " + bilgisayar.oyuncuAdi + "'in skoru --> " + bilgisayar.skor + "\n\n");
                    Oyun.dosyaYaz("------->> ROUND " + Oyun.roundNum + " Ending >>--------------------------------------------------------------------------------------\n");

                    // 1) Round limiti: bitir + sonuçları yazdır
                    if (Oyun.roundNum == Oyun.toplamHamleSayisi) {
                        gameOver = true;
                        Oyun.oyunuBitirSkorlariHesaplaVeYaz();
                        timer.cancel();
                    }

                    // 2) Tur başında +2 kart verildiyse, bu turun sonunda bitir + sonuçları yazdır
                    if (isAdded_pc || isAdded_insan) {
                        gameOver = true;
                        Oyun.oyunuBitirSkorlariHesaplaVeYaz();
                        timer.cancel();
                    }

                    // 3) Kart kalmadıysa bitir + sonuçları yazdır
                    int number1 = 0;
                    for (int i = 0; i < insan.disabled_cards.size(); i++) {
                        if (insan.disabled_cards.get(i)) number1++;
                    }
                    if (number1 == 0) {
                        gameOver = true;
                        Oyun.oyunuBitirSkorlariHesaplaVeYaz();
                        timer.cancel();
                    }
                    if (number1 < 2) {
                        gonnaSetTrue = true;
                        for (int i = 0; i < insan.disabled_cards.size(); i++) {
                            insan.temp_disabled_cards.set(i, insan.disabled_cards.get(i));
                        }
                    }

                    int number2 = 0;
                    for (int i = 0; i < bilgisayar.disabled_cards.size(); i++) {
                        if (bilgisayar.disabled_cards.get(i)) number2++;
                    }
                    if (number2 == 0) {
                        gameOver = true;
                        Oyun.oyunuBitirSkorlariHesaplaVeYaz();
                        timer.cancel();
                    }
                    if (number2 < 2) {
                        gonnaSetTrue_pc = true;
                        for (int i = 0; i < bilgisayar.disabled_cards.size(); i++) {
                            bilgisayar.temp_disabled_cards.set(i, bilgisayar.disabled_cards.get(i));
                        }
                    }

                    // Oyun bitmediyse yeni raunda hazırlan
                    if (!gameOver) {
                        Oyun.roundNum++;

                        // Mevcut oyunun döngüsünü korumak için her tur 1 kart çekme davranışını koruyorum
                        Oyun.kartDagit(insan, 1);
                        int number1a = 0;
                        for (int i = 0; i < insan.disabled_cards.size(); i++) { if (insan.disabled_cards.get(i)) number1a++; }
                        if (number1a <= 3) insan.disable_reset = true;

                        Oyun.kartDagit(bilgisayar, 1);
                        int number2a = 0;
                        for (int i = 0; i < bilgisayar.disabled_cards.size(); i++) { if (bilgisayar.disabled_cards.get(i)) number2a++; }
                        if (number2a <= 3) bilgisayar.disable_reset = true;

                        ready.setEnabled(true);
                        timer.cancel();
                    }

                    setCardPositions();
                }

                finalI++;
                repaint();
            }
        };
        timer.scheduleAtFixedRate(task, 0, 1000);
    }


    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getSource()==ready){
            for (int i = 0; i < 3; i++) {
                if(insan.placed_cards.get(i) == -1){
                    placed_error=true;
                    repaint();
                }
            }
            if(!placed_error){
                gonnaSetTrue = false;
                ready.setEnabled(false);
                tur = true;
                turn();
            }
        }
    }
}

