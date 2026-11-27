package benteng.model;

import java.util.List;


/** Musuh yang berjalan menyusuri jalur menuju benteng. */
public abstract class Musuh extends GameObject {
    protected double hp;
    private final double hpMaks;
    private final double kecepatan;
    private final int hadiah;
    private final List<Titik> jalur;
    private int indeksTujuan = 1;
    private double jarakTempuh;
    private double faktorLambat = 1.0;
    private double sisaLambat;
    private boolean sampaiUjung;

    protected Musuh(List<Titik> jalur, double hp, double kecepatan, int hadiah) {
        super(jalur.get(0).x(), jalur.get(0).y());
        this.jalur = jalur;
        this.hp = hp;
        this.hpMaks = hp;
        this.kecepatan = kecepatan;
        this.hadiah = hadiah;
    }

    /** Bergerak sepanjang jalur; kelebihan jarak di belokan diteruskan ke segmen berikutnya. */
    @Override
    public void update(double dt) {
        if (sisaLambat > 0) {
            sisaLambat -= dt;
            if (sisaLambat <= 0) {
                faktorLambat = 1.0;
            }
        }
        double sisaGerak = kecepatan * faktorLambat * dt;
        while (sisaGerak > 0 && !sampaiUjung) {
            Titik tujuan = jalur.get(indeksTujuan);
            double dx = tujuan.x() - x;
            double dy = tujuan.y() - y;
            double jarak = Math.hypot(dx, dy);
            if (jarak <= sisaGerak) {
                x = tujuan.x();
                y = tujuan.y();
                sisaGerak -= jarak;
                jarakTempuh += jarak;
                indeksTujuan++;
                if (indeksTujuan >= jalur.size()) {
                    sampaiUjung = true;
                }
            } else {
                x += dx / jarak * sisaGerak;
                y += dy / jarak * sisaGerak;
                jarakTempuh += sisaGerak;
                sisaGerak = 0;
            }
        }
    }

    /** Mengurangi HP sesuai aturan jenis musuh (lihat hitungDamage). */
    public void terimaDamage(double damage) {
        hp -= hitungDamage(damage);
    }

    /** Dapat di-override: jenis musuh tertentu punya pelindung. */
    protected double hitungDamage(double damage) {
        return damage;
    }

    /** Memperlambat musuh selama durasi detik. Musuh tertentu boleh mengubah efeknya. */
    public void perlambat(double faktor, double durasi) {
        faktorLambat = Math.min(faktorLambat, faktor);
        sisaLambat = durasi;
    }

    public boolean isMati() { return hp <= 0; }
    public boolean isSampaiUjung() { return sampaiUjung; }
    public double getHp() { return hp; }
    public double getHpMaks() { return hpMaks; }
    public int getHadiah() { return hadiah; }
    public double getJarakTempuh() { return jarakTempuh; }
}
