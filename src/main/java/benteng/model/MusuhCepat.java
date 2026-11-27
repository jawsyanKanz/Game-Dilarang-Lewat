package benteng.model;

import java.util.List;

/** Musuh lincah: HP rendah, tetapi efek perlambat dari Menara Es hanya setengah kuat. */
public class MusuhCepat extends Musuh {
    public MusuhCepat(List<Titik> jalur, double pengaliHp) {
        super(jalur, 25 * pengaliHp, 110, 12);
    }

    @Override
    public void perlambat(double faktor, double durasi) {
        super.perlambat(Math.max(faktor, 0.8), durasi);
    }

    @Override public String getNama() { return "Pelari"; }
    @Override public int getWarna() { return 0xF1C40F; }
}
