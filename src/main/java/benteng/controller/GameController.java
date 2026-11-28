package benteng.controller;

import benteng.dao.PemainDAO;
import benteng.dao.SkorDAO;
import benteng.exception.BerkasGameException;
import benteng.exception.DataPemainException;
import benteng.exception.GameException;
import benteng.model.GameEngine;
import benteng.model.Menara;
import benteng.model.Pemain;
import benteng.model.SkorGame;
import benteng.model.Tingkat;
import benteng.util.BerkasGame;
import benteng.util.EksporCsv;

import javax.swing.SwingWorker;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;


/** Penghubung view, model, dan DAO. Seluruh akses ke engine dikunci agar aman terhadap game loop. */
public class GameController {
    private final PemainDAO pemainDAO = new PemainDAO();
    private final SkorDAO skorDAO = new SkorDAO();
    private final TampilanGame tampilan;
    private GameEngine engine;
    private GameLoop loop;
    private Pemain pemain;
    private Menara terpilih;
    private List<SkorGame> papanDitampilkan = new ArrayList<>();

    public GameController(TampilanGame tampilan) {
        this.tampilan = tampilan;
    }

    public GameEngine getEngine() { return engine; }
    public Menara getTerpilih() { return terpilih; }

    // ---------- Pemain (CRUD) ----------

    public List<Pemain> daftarPemain() {
        try {
            return pemainDAO.semua();
        } catch (DataPemainException e) {
            tampilan.tampilPesan(e.getMessage());
            return List.of();
        }
    }

    private String periksaNama(String nama) throws DataPemainException {
        if (nama == null || nama.isBlank()) {
            throw new DataPemainException("Nama pemain tidak boleh kosong.", null);
        }
        String bersih = nama.trim();
        if (bersih.length() > 30) {
            throw new DataPemainException("Nama pemain maksimal 30 karakter.", null);
        }
        return bersih;
    }

    public boolean tambahPemain(String nama) {
        try {
            pemainDAO.tambah(periksaNama(nama));
            return true;
        } catch (DataPemainException e) {
            tampilan.tampilPesan(e.getMessage());
            return false;
        }
    }

    public boolean ubahPemain(Pemain p, String namaBaru) {
        if (p == null) {
            tampilan.tampilPesan("Pilih pemain yang akan diubah.");
            return false;
        }
        try {
            pemainDAO.ubahNama(p.id(), periksaNama(namaBaru));
            return true;
        } catch (DataPemainException e) {
            tampilan.tampilPesan(e.getMessage());
            return false;
        }
    }

    public boolean hapusPemain(Pemain p) {
        if (p == null) {
            tampilan.tampilPesan("Pilih pemain yang akan dihapus.");
            return false;
        }
        try {
            pemainDAO.hapus(p.id());
            return true;
        } catch (DataPemainException e) {
            tampilan.tampilPesan(e.getMessage());
            return false;
        }
    }

    // ---------- Permainan ----------

    public boolean mulaiBaru(Pemain p, Tingkat tingkat) {
        if (p == null) {
            tampilan.tampilPesan("Pilih atau buat pemain terlebih dahulu.");
            return false;
        }
        mulai(p, new GameEngine(tingkat));
        return true;
    }

    public boolean lanjutkan(Pemain p, Path berkas) {
        if (p == null) {
            tampilan.tampilPesan("Pilih atau buat pemain terlebih dahulu.");
            return false;
        }
        try {
            mulai(p, BerkasGame.muat(berkas));
            return true;
        } catch (BerkasGameException e) {
            tampilan.tampilPesan(e.getMessage());
            return false;
        }
    }

    private void mulai(Pemain p, GameEngine baru) {
        hentikan();
        pemain = p;
        engine = baru;
        terpilih = null;
        loop = new GameLoop(engine, tampilan::gambarUlang, this::selesai);
        loop.mulai();
    }

    public void hentikan() {
        if (loop != null) {
            loop.hentikan();
        }
    }

    public void jeda(boolean jeda) {
        if (loop != null) {
            loop.setJeda(jeda);
        }
    }

    public void pasangMenara(String kode, int kol, int baris) {
        try {
            synchronized (engine) {
                engine.beliMenara(kode, kol, baris);
            }
        } catch (GameException e) {
            tampilan.tampilPesan(e.getMessage());
        }
        tampilan.gambarUlang();
    }

    public void pilihPetak(int kol, int baris) {
        synchronized (engine) {
            terpilih = engine.menaraDi(kol, baris);
        }
        tampilan.gambarUlang();
    }

    public void upgradeTerpilih() {
        if (terpilih == null) {
            tampilan.tampilPesan("Pilih menara terlebih dahulu.");
            return;
        }
        try {
            synchronized (engine) {
                engine.upgrade(terpilih);
            }
        } catch (GameException e) {
            tampilan.tampilPesan(e.getMessage());
        }
        tampilan.gambarUlang();
    }

    public void jualTerpilih() {
        if (terpilih == null) {
            tampilan.tampilPesan("Pilih menara terlebih dahulu.");
            return;
        }
        synchronized (engine) {
            engine.jual(terpilih);
        }
        terpilih = null;
        tampilan.gambarUlang();
    }

    public void simpanGame(Path berkas) {
        try {
            synchronized (engine) {
                BerkasGame.simpan(berkas, engine);
            }
            tampilan.tampilPesan("Permainan tersimpan.");
        } catch (BerkasGameException e) {
            tampilan.tampilPesan(e.getMessage());
        }
    }

    /** Dipanggil game loop saat permainan berakhir; skor disimpan di thread latar belakang. */
    private void selesai() {
        final boolean menang;
        final int skor;
        final int gelombang;
        final String namaTingkat;
        synchronized (engine) {
            menang = engine.isMenang();
            skor = engine.getSkor();
            gelombang = engine.getGelombang();
            namaTingkat = engine.getTingkat().getNama();
        }
        final Pemain pemainSaatIni = pemain;
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                skorDAO.simpan(pemainSaatIni.id(), skor, namaTingkat, gelombang);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    tampilan.tampilPesan(e.getCause().getMessage());
                }
                tampilan.permainanSelesai(menang, skor);
            }
        }.execute();
    }

    // ---------- Papan skor ----------

    /** Memuat papan skor dari database di thread latar belakang, lalu menyaring dan mengurutkannya. */
    public void muatPapan(String tingkat, boolean urutGelombang) {
        new SwingWorker<List<SkorGame>, Void>() {
            @Override
            protected List<SkorGame> doInBackground() throws Exception {
                return skorDAO.papan(200);
            }

            @Override
            protected void done() {
                try {
                    papanDitampilkan = filterUrut(get(), tingkat, urutGelombang);
                    tampilan.tampilPapan(papanDitampilkan);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    tampilan.tampilPesan(e.getCause().getMessage());
                }
            }
        }.execute();
    }

    /** Menyaring skor menurut tingkat dan mengurutkan dari yang terbesar memakai Comparator. */
    public static List<SkorGame> filterUrut(List<SkorGame> data, String tingkat, boolean urutGelombang) {
        Comparator<SkorGame> urut = urutGelombang
                ? Comparator.<SkorGame>comparingInt(SkorGame::gelombang)
                        .thenComparingInt(SkorGame::skor).reversed()
                : Comparator.<SkorGame>comparingInt(SkorGame::skor).reversed();
        return data.stream()
                .filter(s -> tingkat == null || tingkat.equals("Semua") || s.tingkat().equals(tingkat))
                .sorted(urut)
                .collect(Collectors.toList());
    }

    /** Mengekspor papan skor yang sedang tampil ke CSV (di thread latar belakang). */
    public void eksporPapan(Path berkas) {
        final List<SkorGame> data = new ArrayList<>(papanDitampilkan);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                EksporCsv.tulis(berkas, data);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    tampilan.tampilPesan("Papan skor berhasil diekspor ke " + berkas.getFileName() + ".");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    tampilan.tampilPesan(e.getCause().getMessage());
                }
            }
        }.execute();
    }
}
