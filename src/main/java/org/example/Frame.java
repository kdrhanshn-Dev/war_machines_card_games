package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * 🔹 Oyunun ana penceresi.
 * - Açılışta menüyü gösterir.
 * - "Oyna" butonuna basılınca oyun ekranına (GamePanel) geçiş yapar.
 */
public class Frame extends JFrame implements ActionListener {

    // Pencere boyutları
    int WIDTH = 1200, HEIGHT = 700;

    // Ekran merkezine yerleştirmek için hesaplanan konum
    Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
    int screenWidth = (int) screenSize.getWidth() / 2 - (WIDTH / 2);
    int screenHeight = (int) screenSize.getHeight() / 2 - (HEIGHT / 2);

    // Oyuncu referansları
    Oyuncu insan;
    Oyuncu bilgisayar;

    // Ekran bileşenleri
    GamePanel gamePanel;
    Menu menu;

    // Menünün "Oyna" butonu
    JButton button = new JButton("Oyna");


    Frame(Oyuncu insan, Oyuncu bilgisayar) {
        // Oyuncuları bağla
        this.insan = insan;
        this.bilgisayar = bilgisayar;

        // Panelleri hazırla
        menu = new Menu(WIDTH, HEIGHT, insan, bilgisayar);
        gamePanel = new GamePanel(WIDTH, HEIGHT, insan, bilgisayar);

        // Pencere temel ayarları
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setTitle("Savaş Makineleri Kart Oyunu");
        this.setResizable(false);
        this.setLocation(screenWidth, screenHeight);
        this.setSize(WIDTH, HEIGHT);

        // İlk açılışta menüyü göster
        this.add(menu);

        // "Oyna" butonu görsel ve davranış ayarları
        button.setFont(new Font("Copperplate Gothic Bold", Font.BOLD, 14));
        button.setBounds((WIDTH / 2) - 30, 600, 80, 30);
        button.setFocusable(false);
        button.addActionListener(this);
        menu.add(button);

        // Pencereyi görünür yap
        this.setVisible(true);
    }


    @Override
    public void actionPerformed(ActionEvent e) {
        Frame frame = this;

        if (e.getSource() == button) {

            // Oyunculara başlangıç kartlarını dağıt ve logla
            Oyun.dosyaYaz("\n--> " + insan.oyuncuAdi + "'a verilen kartlar --> ");
            Oyun.kartDagit(insan, 6);
            Oyun.dosyaYaz("\n--> " + bilgisayar.oyuncuAdi + "'a verilen kartlar --> ");
            Oyun.kartDagit(bilgisayar, 6);
            Oyun.dosyaYaz("\n");

            // Oyun paneli için kart konumlarını ayarla ve oyuncu adını menüden çek
            gamePanel.setCardPositions();
            gamePanel.insan.oyuncuAdi = menu.textField.getText();

            // Menü panelini kaldır, oyun panelini göster
            frame.getContentPane().remove(menu);
            frame.getContentPane().add(gamePanel);
            frame.getContentPane().revalidate(); // Yerleşimi güncelle
            frame.getContentPane().repaint();    // Yeniden çizim iste
            gamePanel.requestFocus();            // Klavye odağını oyun paneline ver
        }
    }
}

