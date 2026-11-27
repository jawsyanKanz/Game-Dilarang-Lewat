package benteng.model;

import java.util.List;

/** Musuh berlapis baja: lambat dan tebal, setiap serangan dikurangi 3 poin (minimal 1). */
public class MusuhTank extends Musuh {
    public static final double ARMOR = 3;

    public MusuhTank(List<Titik> jalur, double pengaliHp) {
        super(jalur, 120 * pengaliHp, 40, 25);
    }

    @Override
    protected double hitungDamage(double damage) {
        return Math.max(1, damage - ARMOR);
    }

    @Override public String getNama() { return "Baja"; }
    @Override public int getWarna() { return 0x6C3483; }
}
