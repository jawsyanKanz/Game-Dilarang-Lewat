package benteng.model;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;


/** Menara pertahanan. Cara menyerang ditentukan oleh turunan lewat method serang(). */
public abstract class Menara extends GameObject implements DapatDisimpan {
    public static final int LEVEL_MAKS = 3;

    protected double damage;
    protected final double jangkauan;
    protected final double jeda;
    protected double sisaJeda;
    protected int level = 1;
    private final int harga;

    protected Menara(double x, double y, int harga, double damage, double jangkauan, double jeda) {
        super(x, y);
        this.harga = harga;
        this.damage = damage;
        this.jangkauan = jangkauan;
        this.jeda = jeda;
    }

    @Override
    public void update(double dt) {
        if (sisaJeda > 0) {
            sisaJeda -= dt;
        }
    }

    /**
     * Menyerang musuh sesuai karakter menara masing-masing (polimorfisme).
     * @param semua daftar seluruh musuh di arena
     * @param efek  daftar efek tampilan yang boleh ditambah
     */
    public abstract void serang(List<Musuh> semua, List<Efek> efek);

    /** @return kode jenis menara, dipakai berkas simpan dan MenaraFactory. */
    public abstract String getKode();

    protected boolean siapTembak() { return sisaJeda <= 0; }
    protected void mulaiJeda() { sisaJeda = jeda; }

    protected double jarakKe(Musuh m) {
        return Math.hypot(m.getX() - x, m.getY() - y);
    }

    /** Menyaring musuh hidup yang ada dalam jangkauan memakai lambda. */
    protected List<Musuh> dalamJangkauan(List<Musuh> semua) {
        return semua.stream()
                .filter(m -> !m.isMati() && jarakKe(m) <= jangkauan)
                .collect(Collectors.toList());
    }

    /** Memilih musuh yang paling jauh berjalan (paling dekat ke benteng). */
    protected Musuh terdepan(List<Musuh> kandidat) {
        return kandidat.stream()
                .max(Comparator.comparingDouble(Musuh::getJarakTempuh))
                .orElse(null);
    }

    public boolean bisaUpgrade() { return level < LEVEL_MAKS; }
    public int biayaUpgrade() { return harga * level; }

    public void naikLevel() {
        level++;
        damage *= 1.5;
    }

    public int nilaiJual() { return (int) (harga * 0.7); }
    public int getHarga() { return harga; }
    public int getLevel() { return level; }
    public double getDamage() { return damage; }
    public double getJangkauan() { return jangkauan; }
    public int getKolom() { return (int) (x / Peta.UKURAN); }
    public int getBaris() { return (int) (y / Peta.UKURAN); }

    @Override
    public String keBaris() {
        return String.join(";", "MENARA", getKode(), String.valueOf((int) x), String.valueOf((int) y),
                String.valueOf(level));
    }
}
