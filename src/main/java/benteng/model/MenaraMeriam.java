package benteng.model;

import java.util.List;

/** Menara lambat dengan ledakan area: semua musuh dekat target ikut terkena. */
public class MenaraMeriam extends Menara {
    public static final int HARGA = 100;
    private static final double RADIUS_LEDAK = 50;

    public MenaraMeriam(double x, double y) {
        super(x, y, HARGA, 25, 150, 1.5);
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
        for (Musuh m : semua) {
            double jarakLedak = Math.hypot(m.getX() - target.getX(), m.getY() - target.getY());
            if (!m.isMati() && jarakLedak <= RADIUS_LEDAK) {
                m.terimaDamage(damage);
            }
        }
        efek.add(new Efek(x, y, target.getX(), target.getY(), getWarna()));
        mulaiJeda();
    }

    @Override public String getNama() { return "Meriam"; }
    @Override public String getKode() { return "MERIAM"; }
    @Override public int getWarna() { return 0xE67E22; }
}
