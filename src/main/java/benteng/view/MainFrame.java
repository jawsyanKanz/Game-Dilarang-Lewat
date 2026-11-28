package benteng.view;

import benteng.controller.GameController;
import benteng.controller.TampilanGame;
import benteng.model.SkorGame;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.CardLayout;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

/** Jendela utama: berpindah antara layar menu dan layar permainan, mendukung layar penuh (F11). */
public class MainFrame extends JFrame implements TampilanGame {
    private final CardLayout kartu = new CardLayout();
    private final JPanel isi = new JPanel(kartu);
    private final GameController controller = new GameController(this);
    private final PanelMenu menu;
    private final PanelGame game;
    private volatile boolean dalamGame;
    private boolean layarPenuh;

    public MainFrame() {
        super("Benteng Nusantara - Tower Defense");
        setIconImage(AsetGambar.ambil("ikon"));
        menu = new PanelMenu(this, controller);
        game = new PanelGame(this, controller);
        isi.add(menu, "menu");
        isi.add(game, "game");
        add(isi);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                controller.hentikan();
                dispose();
                System.exit(0);
            }
        });
        pasangTombolPintas();
        pack();
        setLocationRelativeTo(null);
        tampilMenu();
    }

    /** F11 untuk berpindah layar penuh, Esc untuk keluar dari layar penuh. */
    private void pasangTombolPintas() {
        var peta = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        var aksi = getRootPane().getActionMap();
        peta.put(KeyStroke.getKeyStroke("F11"), "layarPenuh");
        aksi.put("layarPenuh", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                alihkanLayarPenuh();
            }
        });
        peta.put(KeyStroke.getKeyStroke("ESCAPE"), "keluarPenuh");
        aksi.put("keluarPenuh", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                aturLayarPenuh(false);
            }
        });
    }

    public void alihkanLayarPenuh() {
        aturLayarPenuh(!layarPenuh);
    }

    /** Berpindah antara layar penuh dan jendela biasa. Game loop tidak terpengaruh karena berjalan di thread lain. */
    private void aturLayarPenuh(boolean penuh) {
        if (penuh == layarPenuh) {
            return;
        }
        layarPenuh = penuh;
        GraphicsDevice layar = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        dispose(); // setUndecorated hanya boleh dipanggil saat jendela belum tampil
        setUndecorated(penuh);
        if (penuh) {
            if (layar.isFullScreenSupported()) {
                layar.setFullScreenWindow(this);
            } else {
                setExtendedState(JFrame.MAXIMIZED_BOTH);
                setVisible(true);
            }
        } else {
            layar.setFullScreenWindow(null);
            setExtendedState(JFrame.NORMAL);
            pack();
            setLocationRelativeTo(null);
            setVisible(true);
        }
    }

    public void tampilMenu() {
        controller.hentikan();
        dalamGame = false;
        kartu.show(isi, "menu");
        menu.segarkan();
    }

    public void tampilGame() {
        dalamGame = true;
        game.reset();
        kartu.show(isi, "game");
    }

    @Override
    public void gambarUlang() {
        SwingUtilities.invokeLater(game::segarkan);
    }

    @Override
    public void tampilPesan(String pesan) {
        SwingUtilities.invokeLater(() -> {
            if (dalamGame) {
                game.setStatus(pesan);
            } else {
                JOptionPane.showMessageDialog(this, pesan, "Benteng Nusantara", JOptionPane.INFORMATION_MESSAGE);
            }
        });
    }

    @Override
    public void permainanSelesai(boolean menang, int skor) {
        SwingUtilities.invokeLater(() -> {
            String teks = menang ? "Selamat! Benteng bertahan sampai gelombang terakhir." : "Benteng jatuh. Coba lagi!";
            JOptionPane.showMessageDialog(this, teks + "\nSkor akhir: " + skor, "Permainan Selesai",
                    JOptionPane.INFORMATION_MESSAGE);
            tampilMenu();
        });
    }

    @Override
    public void tampilPapan(List<SkorGame> data) {
        SwingUtilities.invokeLater(() -> menu.isiPapan(data));
    }
}