package benteng.model;

import java.util.List;

/** Menara pendukung: damage kecil, tetapi memperlambat semua musuh dalam jangkauan. */
public class MenaraEs extends Menara {
    public static final int HARGA = 75;

    public MenaraEs(double x, double y) {
        super(x, y, HARGA, 4, 110, 1.0);
    }

    @Override
    public void serang(List<Musuh> semua, List<Efek> efek) {
        if (!siapTembak()) {
            return;
        }
        List<Musuh> sasaran = dalamJangkauan(semua);
        if (sasaran.isEmpty()) {
            return;
        }
        for (Musuh m : sasaran) {
            m.terimaDamage(damage);
            m.perlambat(0.5, 2.0);
            efek.add(new Efek(x, y, m.getX(), m.getY(), getWarna()));
        }
        mulaiJeda();
    }

    @Override public String getNama() { return "Es"; }
    @Override public String getKode() { return "ES"; }
    @Override public int getWarna() { return 0x1ABC9C; }
}
