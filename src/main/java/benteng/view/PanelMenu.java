package benteng.view;

import benteng.controller.GameController;
import benteng.model.Pemain;
import benteng.model.SkorGame;
import benteng.model.Tingkat;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;


/** Layar menu: kelola pemain (CRUD), pilih tingkat, mulai/lanjutkan, dan papan skor. */
public class PanelMenu extends JPanel {
    private final MainFrame frame;
    private final GameController controller;
    private final DefaultListModel<Pemain> modelPemain = new DefaultListModel<>();
    private final JList<Pemain> daftar = new JList<>(modelPemain);
    private final JTextField isiNama = new JTextField(14);
    private final JComboBox<Tingkat> pilihTingkat = new JComboBox<>(Tingkat.values());
    private final DefaultTableModel modelSkor = new DefaultTableModel(
            new Object[]{"#", "Pemain", "Skor", "Tingkat", "Gel.", "Waktu"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final JComboBox<String> filterTingkat = new JComboBox<>(new String[]{"Semua", "Mudah", "Sulit"});
    private final JCheckBox urutGelombang = new JCheckBox("Urutkan menurut gelombang");

    public PanelMenu(MainFrame frame, GameController controller) {
        this.frame = frame;
        this.controller = controller;
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setPreferredSize(new Dimension(980, 540));
        add(buatPanelPemain(), BorderLayout.WEST);
        add(buatPanelSkor(), BorderLayout.CENTER);
    }

    private JPanel buatPanelPemain() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(BorderFactory.createTitledBorder("Pemain"));
        p.setPreferredSize(new Dimension(300, 0));
        daftar.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        p.add(new JScrollPane(daftar), BorderLayout.CENTER);

        JPanel bawah = new JPanel(new GridLayout(0, 1, 4, 4));
        JPanel baris1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        baris1.add(new JLabel("Nama:"));
        baris1.add(isiNama);
        bawah.add(baris1);

        JButton tambah = new JButton("Tambah");
        tambah.addActionListener(e -> {
            if (controller.tambahPemain(isiNama.getText())) {
                isiNama.setText("");
                muatPemain();
            }
        });
        JButton ubah = new JButton("Ubah Nama");
        ubah.addActionListener(e -> {
            if (controller.ubahPemain(daftar.getSelectedValue(), isiNama.getText())) {
                isiNama.setText("");
                muatPemain();
            }
        });
        JButton hapus = new JButton("Hapus");
        hapus.addActionListener(e -> hapusPemain());
        JPanel baris2 = new JPanel(new GridLayout(1, 3, 4, 0));
        baris2.add(tambah);
        baris2.add(ubah);
        baris2.add(hapus);
        bawah.add(baris2);

        JPanel baris3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        baris3.add(new JLabel("Tingkat:"));
        baris3.add(pilihTingkat);
        bawah.add(baris3);

        JButton baru = new JButton("Main Baru");
        baru.addActionListener(e -> {
            if (controller.mulaiBaru(daftar.getSelectedValue(), (Tingkat) pilihTingkat.getSelectedItem())) {
                frame.tampilGame();
            }
        });
        JButton lanjut = new JButton("Lanjutkan dari Berkas");
        lanjut.addActionListener(e -> lanjutkan());
        bawah.add(baru);
        bawah.add(lanjut);
        p.add(bawah, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buatPanelSkor() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(BorderFactory.createTitledBorder("Papan Skor"));
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        atas.add(new JLabel("Tingkat:"));
        atas.add(filterTingkat);
        atas.add(urutGelombang);
        JButton muat = new JButton("Muat Ulang");
        muat.addActionListener(e -> muatPapan());
        JButton ekspor = new JButton("Ekspor CSV");
        ekspor.addActionListener(e -> eksporPapan());
        atas.add(muat);
        atas.add(ekspor);
        p.add(atas, BorderLayout.NORTH);
        p.add(new JScrollPane(new JTable(modelSkor)), BorderLayout.CENTER);
        return p;
    }

    private void hapusPemain() {
        Pemain p = daftar.getSelectedValue();
        if (p == null) {
            controller.hapusPemain(null);
            return;
        }
        int ya = JOptionPane.showConfirmDialog(this,
                "Hapus pemain \"" + p.nama() + "\" beserta seluruh skornya?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ya == JOptionPane.YES_OPTION && controller.hapusPemain(p)) {
            segarkan();
        }
    }

    private void lanjutkan() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION
                && controller.lanjutkan(daftar.getSelectedValue(), fc.getSelectedFile().toPath())) {
            frame.tampilGame();
        }
    }

    private void eksporPapan() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File("papan-skor.csv"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            controller.eksporPapan(fc.getSelectedFile().toPath());
        }
    }

    private void muatPemain() {
        modelPemain.clear();
        controller.daftarPemain().forEach(modelPemain::addElement);
    }

    private void muatPapan() {
        controller.muatPapan((String) filterTingkat.getSelectedItem(), urutGelombang.isSelected());
    }

    /** Memuat ulang daftar pemain dan papan skor. */
    public void segarkan() {
        muatPemain();
        muatPapan();
    }

    public void isiPapan(List<SkorGame> data) {
        modelSkor.setRowCount(0);
        int no = 1;
        for (SkorGame s : data) {
            modelSkor.addRow(new Object[]{no++, s.namaPemain(), s.skor(), s.tingkat(), s.gelombang(), s.waktu()});
        }
    }
}
