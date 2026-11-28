package benteng.view;

import benteng.controller.GameController;
import benteng.model.Efek;
import benteng.model.GameEngine;
import benteng.model.Menara;
import benteng.model.MenaraEs;
import benteng.model.MenaraMeriam;
import benteng.model.MenaraPanah;
import benteng.model.Musuh;
import benteng.model.Peta;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JToggleButton;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

// ATRIBUSI AI (Claude): kode menggambar Java2D, skala layar penuh, dan tata letak panel samping.
/** Layar permainan: kanvas Java2D di tengah (ikut membesar), panel kontrol di kanan. */
public class PanelGame extends JPanel {
    private static final int U = Peta.UKURAN;

    private final MainFrame frame;
    private final GameController controller;
    private final Kanvas kanvas = new Kanvas();
    private final JLabel lblUang = new JLabel();
    private final JLabel lblNyawa = new JLabel();
    private final JLabel lblGelombang = new JLabel();
    private final JLabel lblSkor = new JLabel();
    private final JLabel lblInfo = new JLabel(" ");
    private final JLabel lblStatus = new JLabel(" ");
    private final JToggleButton btnJeda = new JToggleButton("Jeda");
    private final ButtonGroup grup = new ButtonGroup();
    private final JRadioButton radioPilih = new JRadioButton("Pilih menara", true);
    private String mode = "";

    public PanelGame(MainFrame frame, GameController controller) {
        this.frame = frame;
        this.controller = controller;
        setLayout(new BorderLayout());
        add(kanvas, BorderLayout.CENTER);
        add(buatPanelSamping(), BorderLayout.EAST);
    }

    private JPanel buatPanelSamping() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.setPreferredSize(new Dimension(220, 0));
        for (JLabel l : new JLabel[]{lblUang, lblNyawa, lblGelombang, lblSkor}) {
            l.setFont(l.getFont().deriveFont(Font.BOLD, 14f));
            p.add(l);
        }
        p.add(new JLabel(" "));
        p.add(new JLabel("Klik petak untuk:"));
        tambahRadio(p, radioPilih, "");
        tambahRadio(p, new JRadioButton("Panah (" + MenaraPanah.HARGA + ")"), "PANAH");
        tambahRadio(p, new JRadioButton("Meriam (" + MenaraMeriam.HARGA + ")"), "MERIAM");
        tambahRadio(p, new JRadioButton("Es (" + MenaraEs.HARGA + ")"), "ES");
        p.add(new JLabel(" "));
        p.add(lblInfo);
        JButton upgrade = new JButton("Upgrade");
        upgrade.addActionListener(e -> controller.upgradeTerpilih());
        JButton jual = new JButton("Jual");
        jual.addActionListener(e -> controller.jualTerpilih());
        p.add(upgrade);
        p.add(jual);
        p.add(new JLabel(" "));
        btnJeda.addActionListener(e -> {
            controller.jeda(btnJeda.isSelected());
            btnJeda.setText(btnJeda.isSelected() ? "Lanjut" : "Jeda");
        });
        JButton simpan = new JButton("Simpan Game");
        simpan.addActionListener(e -> simpanGame());
        JButton penuh = new JButton("Layar Penuh (F11)");
        penuh.addActionListener(e -> frame.alihkanLayarPenuh());
        JButton menu = new JButton("Kembali ke Menu");
        menu.addActionListener(e -> frame.tampilMenu());
        p.add(btnJeda);
        p.add(simpan);
        p.add(penuh);
        p.add(menu);
        p.add(new JLabel(" "));
        p.add(lblStatus);
        return p;
    }

    private void tambahRadio(JPanel p, JRadioButton r, String kode) {
        r.addActionListener(e -> mode = kode);
        grup.add(r);
        p.add(r);
    }

    private void simpanGame() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File("simpan-benteng.txt"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            controller.simpanGame(fc.getSelectedFile().toPath());
        }
    }

    /** Mengembalikan tampilan ke keadaan awal setiap permainan baru dimulai. */
    public void reset() {
        mode = "";
        radioPilih.setSelected(true);
        btnJeda.setSelected(false);
        btnJeda.setText("Jeda");
        lblStatus.setText(" ");
        segarkan();
    }

    public void setStatus(String teks) {
        lblStatus.setText("<html>" + teks + "</html>");
    }

    /** Memperbarui label info lalu menggambar ulang kanvas. */
    public void segarkan() {
        GameEngine e = controller.getEngine();
        if (e == null) {
            return;
        }
        synchronized (e) {
            lblUang.setText("Uang: " + e.getUang());
            lblNyawa.setText("Nyawa: " + e.getNyawa());
            lblGelombang.setText("Gelombang: " + e.getGelombang() + "/" + GameEngine.TOTAL_GELOMBANG);
            lblSkor.setText("Skor: " + e.getSkor());
            Menara t = controller.getTerpilih();
            if (t == null) {
                lblInfo.setText("<html>Klik menara untuk<br>melihat info.</html>");
            } else {
                lblInfo.setText("<html>" + t.getNama() + " Lv " + t.getLevel()
                        + "<br>Damage: " + String.format("%.1f", t.getDamage())
                        + "<br>Upgrade: " + (t.bisaUpgrade() ? t.biayaUpgrade() : "maks")
                        + "<br>Jual: " + t.nilaiJual() + "</html>");
            }
        }
        kanvas.repaint();
    }

    /** Kanvas penggambar arena. Hanya membaca keadaan engine, tidak mengubahnya. */
    private class Kanvas extends JPanel {
        private double skala = 1;
        private int geserX;
        private int geserY;

        Kanvas() {
            setBackground(Color.BLACK);
            setPreferredSize(new Dimension(Peta.KOLOM * U, Peta.BARIS * U));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (controller.getEngine() == null) {
                        return;
                    }
                    hitungSkala();
                    int kol = (int) Math.floor((e.getX() - geserX) / skala / U);
                    int baris = (int) Math.floor((e.getY() - geserY) / skala / U);
                    if (kol < 0 || kol >= Peta.KOLOM || baris < 0 || baris >= Peta.BARIS) {
                        return;
                    }
                    if (mode.isEmpty()) {
                        controller.pilihPetak(kol, baris);
                    } else {
                        controller.pasangMenara(mode, kol, baris);
                    }
                }
            });
        }

        /** Menghitung skala dan posisi agar arena selalu di tengah dengan perbandingan sisi tetap. */
        private void hitungSkala() {
            double lebarArena = Peta.KOLOM * U;
            double tinggiArena = Peta.BARIS * U;
            skala = Math.min(getWidth() / lebarArena, getHeight() / tinggiArena);
            geserX = (int) ((getWidth() - lebarArena * skala) / 2);
            geserY = (int) ((getHeight() - tinggiArena * skala) / 2);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            GameEngine e = controller.getEngine();
            if (e == null) {
                return;
            }
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            hitungSkala();
            g.translate(geserX, geserY);
            g.scale(skala, skala);
            synchronized (e) {
                gambarPeta(g, e.getPeta());
                gambarMenara(g, e);
                for (Musuh m : e.getMusuh()) {
                    gambarMusuh(g, m);
                }
                for (Efek ef : e.getEfek()) {
                    g.setColor(new Color(ef.warna));
                    g.setStroke(new BasicStroke(2f));
                    g.drawLine((int) ef.x1, (int) ef.y1, (int) ef.x2, (int) ef.y2);
                }
            }
        }

        private void gambarPeta(Graphics2D g, Peta peta) {
            BufferedImage rumput = AsetGambar.ambil("rumput");
            BufferedImage jalan = AsetGambar.ambil("jalan");
            for (int k = 0; k < Peta.KOLOM; k++) {
                for (int r = 0; r < Peta.BARIS; r++) {
                    BufferedImage img = peta.adalahJalan(k, r) ? jalan : rumput;
                    if (img != null) {
                        g.drawImage(img, k * U, r * U, U, U, null);
                    } else {
                        g.setColor(peta.adalahJalan(k, r) ? new Color(0xC8A27A)
                                : ((k + r) % 2 == 0 ? new Color(0x7DCEA0) : new Color(0x73C595)));
                        g.fillRect(k * U, r * U, U, U);
                    }
                }
            }
        }

        private void gambarMenara(Graphics2D g, GameEngine e) {
            Menara dipilih = controller.getTerpilih();
            for (Menara t : e.getMenara()) {
                int cx = (int) t.getX();
                int cy = (int) t.getY();
                if (t == dipilih) {
                    int r = (int) t.getJangkauan();
                    g.setColor(new Color(255, 255, 255, 70));
                    g.fillOval(cx - r, cy - r, 2 * r, 2 * r);
                    g.setColor(Color.WHITE);
                    g.drawOval(cx - r, cy - r, 2 * r, 2 * r);
                }
                BufferedImage img = AsetGambar.ambil("menara_" + t.getKode().toLowerCase());
                if (img != null) {
                    g.drawImage(img, cx - 24, cy - 24, 48, 48, null);
                    g.setColor(Color.WHITE);
                    g.drawString("Lv" + t.getLevel(), cx - 10, cy + 22);
                } else {
                    g.setColor(new Color(t.getWarna()));
                    g.fillOval(cx - 16, cy - 16, 32, 32);
                    g.setColor(Color.WHITE);
                    g.drawString(t.getNama().substring(0, 1) + t.getLevel(), cx - 7, cy + 5);
                }
            }
        }

        private void gambarMusuh(Graphics2D g, Musuh m) {
            int cx = (int) m.getX();
            int cy = (int) m.getY();
            BufferedImage img = AsetGambar.ambil("musuh_" + m.getNama().toLowerCase());
            if (img != null) {
                g.drawImage(img, cx - 16, cy - 16, 32, 32, null);
            } else {
                g.setColor(new Color(m.getWarna()));
                g.fillOval(cx - 10, cy - 10, 20, 20);
            }
            g.setColor(Color.DARK_GRAY);
            g.fillRect(cx - 12, cy - 17, 24, 4);
            g.setColor(Color.GREEN);
            g.fillRect(cx - 12, cy - 17, (int) (24 * Math.max(0, m.getHp()) / m.getHpMaks()), 4);
        }
    }
}