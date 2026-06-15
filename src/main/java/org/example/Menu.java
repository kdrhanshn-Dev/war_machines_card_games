package org.example;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.util.logging.*;

/**
 * - Oyun başlangıç menüsü paneli.
 * - Arka plan görseli üzerine metinler ve değer göstergeleri (tur sayısı / başlangıç seviyesi)
 * - Artır / Azalt / Varsayılana ayarla butonları
 * - Uzun basış (hold) ile sürekli artırma/azaltma zamanlayıcıları
 */
public class Menu extends JPanel implements ActionListener {

    // Panel boyutları
    int WIDTH, HEIGHT;

    // Oyuncu adı girişi
    JTextField textField = new JTextField();

    // Oyuncu referansları
    Oyuncu insan, bilgisayar;

    // Sol sütun (Toplam Tur)
    JButton up_button  = new JButton(">"),
            down_button = new JButton("<"),
            default_button = new JButton("Varsayılana Ayarla");

    // Sağ sütun (Başlangıç Seviyesi)
    JButton up_button1  = new JButton(">"),
            down_button1 = new JButton("<"),
            default_button1 = new JButton("Varsayılana Ayarla");

    // Arka plan görseli
    public Image background;

    // Loglayıcı
    private static final Logger logger = Logger.getLogger(Menu.class.getName());

    /* --- Görsel sabitler / grid düzeni --- */
    private static final Font LABEL_FONT = new Font("Copperplate Gothic Bold", Font.PLAIN, 16);
    private static final Font VALUE_FONT = new Font("Monospaced", Font.BOLD, 24); // sabit genişlikli font
    private static final Color TEXT_COLOR = Color.WHITE;

    // Sütun merkezleri
    private int CENTER_X, LEFT_X, RIGHT_X;
    private static final int COLUMN_SPACING = 300; // sütunlar arası merkez uzaklığı

    // Dikey konum sabitleri
    private static final int TITLE_Y = 80;
    private static final int INPUT_Y = 300;
    private static final int LABEL_Y = 430;
    private static final int VALUE_Y = 470;
    private static final int BUTTON_Y = 490;


    public Menu(int WIDTH, int HEIGHT, Oyuncu insan, Oyuncu bilgisayar) {
        this.WIDTH = WIDTH;
        this.HEIGHT = HEIGHT;
        this.insan = insan;
        this.bilgisayar = bilgisayar;

        // Sütun merkezleri
        CENTER_X = WIDTH / 2;
        LEFT_X   = CENTER_X - COLUMN_SPACING;
        RIGHT_X  = CENTER_X + COLUMN_SPACING;

        // Panel temel ayarları
        setPreferredSize(new Dimension(this.WIDTH, this.HEIGHT));
        setFocusable(true);
        setLayout(null);

        // Arka planı diskteki dosyadan yükle
        try {
            background = ImageIO.read(new File("Files/MenuBG.png"));
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Error loading texture: Files/MenuBG.png", e);
        }

        // Başlık
        JLabel title = new JLabel("Savaş Makineleri Kart Oyunu");
        title.setHorizontalAlignment(JLabel.CENTER);
        title.setVerticalAlignment(JLabel.TOP);
        title.setForeground(Color.white);
        title.setFont(new Font("Copperplate Gothic Bold", Font.ITALIC, 70));
        title.setBounds(0, TITLE_Y, WIDTH, 100);
        add(title);

        // Oyuncu adı alanı
        textField.setHorizontalAlignment(JTextField.CENTER);
        textField.setBounds(CENTER_X - 125, INPUT_Y, 250, 30);
        textField.setFont(new Font("Copperplate Gothic Bold", Font.PLAIN, 15));
        textField.setText(insan.oyuncuAdi);
        add(textField);

        /* --- Hold’lu artış/azalış zamanlayıcıları --- */
        javax.swing.Timer up_holdTimer = new javax.swing.Timer(
                100, e -> { Oyun.toplamHamleSayisi++; repaint(); }
        );
        up_holdTimer.setInitialDelay(500);

        javax.swing.Timer down_holdTimer = new javax.swing.Timer(
                100, e -> { if (Oyun.toplamHamleSayisi > 1) { Oyun.toplamHamleSayisi--; repaint(); } }
        );
        down_holdTimer.setInitialDelay(500);

        javax.swing.Timer up_holdTimer1 = new javax.swing.Timer(
                100, e -> { Oyun.baslangicSeviye++; repaint(); }
        );
        up_holdTimer1.setInitialDelay(500);

        javax.swing.Timer down_holdTimer1 = new javax.swing.Timer(
                100, e -> { if (Oyun.baslangicSeviye > 1) { Oyun.baslangicSeviye--; repaint(); } }
        );
        down_holdTimer1.setInitialDelay(500);

        /* --- Buton ölçüleri/konumları (sütun merkezine göre) --- */
        int smallW = 40, smallH = 25, defW = 120, defH = 25, gap = 10;

        // SOL sütun (Toplam Tur)
        down_button.setBounds(LEFT_X - (defW / 2 + gap + smallW), BUTTON_Y, smallW, smallH);
        default_button.setBounds(LEFT_X - defW / 2, BUTTON_Y, defW, defH);
        up_button.setBounds(LEFT_X + (defW / 2 + gap), BUTTON_Y, smallW, smallH);

        // SAĞ sütun (Başlangıç Seviyesi)
        down_button1.setBounds(RIGHT_X - (defW / 2 + gap + smallW), BUTTON_Y, smallW, smallH);
        default_button1.setBounds(RIGHT_X - defW / 2, BUTTON_Y, defW, defH);
        up_button1.setBounds(RIGHT_X + (defW / 2 + gap), BUTTON_Y, smallW, smallH);

        // Buton stilleri
        styleButton(down_button);  styleButton(up_button);  styleButton(default_button);
        styleButton(down_button1); styleButton(up_button1); styleButton(default_button1);

        // Butonları panele ekle
        add(down_button); add(default_button); add(up_button);
        add(down_button1); add(default_button1); add(up_button1);

        /* --- Aksiyon bağlama + hold davranışı --- */
        up_button.addActionListener(this);
        down_button.addActionListener(this);
        default_button.addActionListener(this);

        up_button1.addActionListener(this);
        down_button1.addActionListener(this);
        default_button1.addActionListener(this);

        addHold(up_button, up_holdTimer);
        addHold(down_button, down_holdTimer);
        addHold(up_button1, up_holdTimer1);
        addHold(down_button1, down_holdTimer1);
    }

    /**
     * Buton görsel stil ayarları.
     */
    private void styleButton(JButton b) {
        b.setFont(new Font("Copperplate Gothic Bold", Font.BOLD, 12));
        b.setFocusable(false);
        b.setHorizontalAlignment(SwingConstants.CENTER);
    }

    /**
     * Uzun basış (hold) davranışı: Mouse basılıyken timer başlar, bırakınca durur.
     */
    private void addHold(JButton b, javax.swing.Timer t) {
        b.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { if (!t.isRunning()) t.start(); }
            @Override public void mouseReleased(MouseEvent e) { t.stop(); }
        });
    }


    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    private void drawCenteredText(Graphics2D g2, String text, int centerX, int baselineY, Font font) {
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();
        int x = centerX - fm.stringWidth(text) / 2;

        // Hafif gölge
        g2.setColor(new Color(0, 0, 0, 140));
        g2.drawString(text, x + 2, baselineY + 2);

        // Asıl metin
        g2.setColor(TEXT_COLOR);
        g2.drawString(text, x, baselineY);
    }


    private void drawPill(Graphics2D g2, int centerX, int baselineY, String text) {
        g2.setFont(VALUE_FONT);
        FontMetrics fm = g2.getFontMetrics();
        int textW = fm.stringWidth(text);
        int textH = fm.getAscent(); // baseline’dan yukarı

        int padX = 14, padY = 8;
        int w = textW + padX * 2;
        int h = textH + padY * 2;

        int topY = baselineY - textH - padY;
        int leftX = centerX - w / 2;

        g2.setColor(new Color(0, 0, 0, 120));
        g2.fillRoundRect(leftX, topY, w, h, 16, 16);
    }


    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        // Arka plan
        g2.drawImage(background, 0, 0, this);

        // Yazı ve şekiller için anti-alias
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Üst metinler
        drawCenteredText(g2, "Oyuncu adını giriniz!", CENTER_X, 280, LABEL_FONT);
        drawCenteredText(g2, "Toplam Tur Sayısını Seç", LEFT_X, LABEL_Y, LABEL_FONT);
        drawCenteredText(g2, "Başlangıç Seviyesini Seç", RIGHT_X, LABEL_Y, LABEL_FONT);

        // Değerler (iki hane, sıfır doldurmalı)
        String turText = String.format("%02d", Oyun.toplamHamleSayisi);
        String seviyeText = String.format("%02d", Oyun.baslangicSeviye);

        // (Opsiyonel) arka plan kapsülleri
        drawPill(g2, LEFT_X, VALUE_Y, turText);
        drawPill(g2, RIGHT_X, VALUE_Y, seviyeText);

        // Değerleri yaz
        drawCenteredText(g2, turText, LEFT_X, VALUE_Y, VALUE_FONT);
        drawCenteredText(g2, seviyeText, RIGHT_X, VALUE_Y, VALUE_FONT);

        g2.dispose();
    }


    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();

        // Sol sütun (Toplam Tur)
        if (src == up_button) {
            Oyun.toplamHamleSayisi++;
        } else if (src == down_button) {
            if (Oyun.toplamHamleSayisi > 1) Oyun.toplamHamleSayisi--;
        } else if (src == default_button) {
            Oyun.toplamHamleSayisi = 5;
        }

        // Sağ sütun (Başlangıç Seviyesi)
        if (src == up_button1) {
            Oyun.baslangicSeviye++;
        } else if (src == down_button1) {
            if (Oyun.baslangicSeviye > 0) Oyun.baslangicSeviye--;
        } else if (src == default_button1) {
            Oyun.baslangicSeviye = 0;
        }

        // Yeniden çiz
        repaint();
    }
}

