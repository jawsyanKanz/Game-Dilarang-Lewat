package benteng.model;

import java.util.List;

/** Menara cepat bertarget tunggal: menyerang musuh terdepan dalam jangkauan. */
public class MenaraPanah extends Menara {
    public static final int HARGA = 50;

    public MenaraPanah(double x, double y) {
        super(x, y, HARGA, 12, 130, 0.6);
    }

    @Override
    public void serang(List<Musuh> semua, List<Efek> efek) {
        if (!siapTembak()) {
            return;
        }
        Musuh target = terdepan(dalamJangkauan(semua));
        if (target == null) {
            return;
        }
        target.terimaDamage(damage);
        efek.add(new Efek(x, y, target.getX(), target.getY(), getWarna()));
        mulaiJeda();
    }

    @Override public String getNama() { return "Panah"; }
    @Override public String getKode() { return "PANAH"; }
    @Override public int getWarna() { return 0x2980B9; }
}
