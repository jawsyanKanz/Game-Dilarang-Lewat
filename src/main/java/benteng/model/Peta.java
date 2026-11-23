package benteng.model;

import java.util.ArrayList;
import java.util.List;


/** Peta arena berpetak 16 x 10 beserta jalur musuh. */
public class Peta {
    public static final int UKURAN = 48;
    public static final int KOLOM = 16;
    public static final int BARIS = 10;

    /** Titik belok jalur dalam satuan petak {kolom, baris}. */
    private static final int[][] BELOKAN = {{0, 2}, {5, 2}, {5, 7}, {10, 7}, {10, 3}, {15, 3}};
    private final boolean[][] jalan = new boolean[KOLOM][BARIS];

    public Peta() {
        for (int i = 0; i < BELOKAN.length - 1; i++) {
            int[] a = BELOKAN[i];
            int[] b = BELOKAN[i + 1];
            for (int k = Math.min(a[0], b[0]); k <= Math.max(a[0], b[0]); k++) {
                for (int r = Math.min(a[1], b[1]); r <= Math.max(a[1], b[1]); r++) {
                    jalan[k][r] = true;
                }
            }
        }
    }

    public boolean dalamPeta(int kol, int baris) {
        return kol >= 0 && kol < KOLOM && baris >= 0 && baris < BARIS;
    }

    public boolean adalahJalan(int kol, int baris) {
        return jalan[kol][baris];
    }

    /** @return daftar titik tengah belokan dalam piksel, dari pintu masuk sampai benteng. */
    public List<Titik> getJalur() {
        List<Titik> hasil = new ArrayList<>();
        for (int[] t : BELOKAN) {
            hasil.add(new Titik(t[0] * UKURAN + UKURAN / 2.0, t[1] * UKURAN + UKURAN / 2.0));
        }
        return hasil;
    }
}
