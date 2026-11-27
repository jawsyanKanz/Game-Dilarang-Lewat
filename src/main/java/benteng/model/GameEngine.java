package benteng.model;

import benteng.exception.DanaTidakCukupException;
import benteng.exception.GameException;
import benteng.exception.PetakTidakValidException;
import benteng.pattern.MenaraFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;


/**
 * Mesin permainan: menyimpan seluruh keadaan dan aturan. Tidak ada kode menggambar atau Swing di sini,
 * sehingga seluruh logika dapat diuji dengan JUnit.
 */
public class GameEngine implements DapatDisimpan {
    public static final int TOTAL_GELOMBANG = 10;
    private static final double JEDA_ANTAR_GELOMBANG = 3.0;

    private final Peta peta = new Peta();
    private final List<Titik> jalur = peta.getJalur();
    private final Tingkat tingkat;
    private final List<Menara> daftarMenara = new ArrayList<>();
    private final List<Musuh> daftarMusuh = new ArrayList<>();
    private final List<Efek> daftarEfek = new ArrayList<>();

    private int uang;
    private int nyawa;
    private int skor;
    private int gelombang;
    private int sisaSpawn;
    private int urutanSpawn;
    private double timerSpawn;
    private double jedaGelombang = JEDA_ANTAR_GELOMBANG;
    private boolean selesai;
    private boolean menang;

    public GameEngine(Tingkat tingkat) {
        this(tingkat, 0, tingkat.getUangAwal(), tingkat.getNyawaAwal(), 0);
    }

    public GameEngine(Tingkat tingkat, int gelombang, int uang, int nyawa, int skor) {
        this.tingkat = tingkat;
        this.gelombang = gelombang;
        this.uang = uang;
        this.nyawa = nyawa;
        this.skor = skor;
    }

    /**
     * Membeli dan memasang menara di petak (kol, baris).
     * @throws PetakTidakValidException bila petak di luar peta, di jalur, atau sudah terisi
     * @throws DanaTidakCukupException bila uang kurang dari harga menara
     */
    public Menara beliMenara(String kode, int kol, int baris) throws GameException {
        if (!peta.dalamPeta(kol, baris)) {
            throw new PetakTidakValidException("Petak berada di luar peta.");
        }
        if (peta.adalahJalan(kol, baris)) {
            throw new PetakTidakValidException("Menara tidak boleh dibangun di jalur musuh.");
        }
        if (menaraDi(kol, baris) != null) {
            throw new PetakTidakValidException("Petak ini sudah ada menaranya.");
        }
        Menara menara = MenaraFactory.buat(kode,
                kol * Peta.UKURAN + Peta.UKURAN / 2.0, baris * Peta.UKURAN + Peta.UKURAN / 2.0);
        if (uang < menara.getHarga()) {
            throw new DanaTidakCukupException(menara.getHarga(), uang);
        }
        uang -= menara.getHarga();
        daftarMenara.add(menara);
        return menara;
    }

    /** Dipakai saat memulihkan permainan dari berkas: menara dipasang tanpa memotong uang. */
    public void tambahMenaraTanpaBiaya(Menara menara) {
        daftarMenara.add(menara);
    }

    /** Menaikkan level menara bila uang cukup dan level belum maksimum. */
    public void upgrade(Menara menara) throws GameException {
        if (!menara.bisaUpgrade()) {
            throw new GameException("Menara sudah mencapai level maksimum.");
        }
        int biaya = menara.biayaUpgrade();
        if (uang < biaya) {
            throw new DanaTidakCukupException(biaya, uang);
        }
        uang -= biaya;
        menara.naikLevel();
    }

    /** Menjual menara dengan harga 70% dari harga beli. */
    public void jual(Menara menara) {
        if (daftarMenara.remove(menara)) {
            uang += menara.nilaiJual();
        }
    }

    public Menara menaraDi(int kol, int baris) {
        return daftarMenara.stream()
                .filter(m -> m.getKolom() == kol && m.getBaris() == baris)
                .findFirst()
                .orElse(null);
    }

    /** Memajukan permainan sebesar dt detik: spawn musuh, gerak, serangan, hadiah, dan kondisi akhir. */
    public void update(double dt) {
        if (selesai) {
            return;
        }
        aturGelombang(dt);
        if (selesai) {
            return;
        }
        for (Musuh m : daftarMusuh) {
            m.update(dt);
        }
        for (Menara t : daftarMenara) {
            t.update(dt);
            t.serang(daftarMusuh, daftarEfek);
        }
        Iterator<Musuh> it = daftarMusuh.iterator();
        while (it.hasNext()) {
            Musuh m = it.next();
            if (m.isMati()) {
                uang += m.getHadiah();
                skor += m.getHadiah();
                it.remove();
            } else if (m.isSampaiUjung()) {
                nyawa--;
                it.remove();
            }
        }
        for (Efek e : daftarEfek) {
            e.sisaWaktu -= dt;
        }
        daftarEfek.removeIf(e -> e.sisaWaktu <= 0);
        if (nyawa <= 0) {
            selesai = true;
            menang = false;
        }
    }

    private void aturGelombang(double dt) {
        if (sisaSpawn > 0) {
            timerSpawn -= dt;
            if (timerSpawn <= 0) {
                daftarMusuh.add(buatMusuh());
                sisaSpawn--;
                timerSpawn = 0.9;
            }
        } else if (daftarMusuh.isEmpty()) {
            if (gelombang >= TOTAL_GELOMBANG) {
                selesai = true;
                menang = true;
                skor += nyawa * 50;
                return;
            }
            jedaGelombang -= dt;
            if (jedaGelombang <= 0) {
                mulaiGelombang();
            }
        }
    }

    private void mulaiGelombang() {
        gelombang++;
        sisaSpawn = 5 + 2 * gelombang;
        urutanSpawn = 0;
        timerSpawn = 0;
        jedaGelombang = JEDA_ANTAR_GELOMBANG;
        if (gelombang > 1) {
            uang += 20;
        }
    }

    /** Memilih jenis musuh menurut urutan; polimorfisme membuat pemanggil tidak perlu tahu jenisnya. */
    private Musuh buatMusuh() {
        double pengali = tingkat.getPengaliHp() * (1 + 0.15 * (gelombang - 1));
        int pola = urutanSpawn % 4;
        urutanSpawn++;
        if (pola == 2) {
            return new MusuhCepat(jalur, pengali);
        }
        if (pola == 3 && gelombang >= 3) {
            return new MusuhTank(jalur, pengali);
        }
        return new MusuhBiasa(jalur, pengali);
    }

    /** Saat disimpan di tengah gelombang, gelombang itu diulang dari awal ketika dilanjutkan. */
    public int getGelombangUntukSimpan() {
        boolean sedangBerlangsung = sisaSpawn > 0 || !daftarMusuh.isEmpty();
        return sedangBerlangsung ? gelombang - 1 : gelombang;
    }

    @Override
    public String keBaris() {
        return String.join(";", "STATUS", tingkat.name(), String.valueOf(getGelombangUntukSimpan()),
                String.valueOf(uang), String.valueOf(nyawa), String.valueOf(skor));
    }

    public Peta getPeta() { return peta; }
    public Tingkat getTingkat() { return tingkat; }
    public List<Menara> getMenara() { return Collections.unmodifiableList(daftarMenara); }
    public List<Musuh> getMusuh() { return Collections.unmodifiableList(daftarMusuh); }
    public List<Efek> getEfek() { return Collections.unmodifiableList(daftarEfek); }
    public int getUang() { return uang; }
    public int getNyawa() { return nyawa; }
    public int getSkor() { return skor; }
    public int getGelombang() { return gelombang; }
    public boolean isSelesai() { return selesai; }
    public boolean isMenang() { return menang; }
}
