package benteng.model;

import java.util.List;

/** Musuh standar: seimbang, tanpa kemampuan khusus. */
public class MusuhBiasa extends Musuh {
    public MusuhBiasa(List<Titik> jalur, double pengaliHp) {
        super(jalur, 40 * pengaliHp, 60, 10);
    }

    @Override public String getNama() { return "Prajurit"; }
    @Override public int getWarna() { return 0xE74C3C; }
}
