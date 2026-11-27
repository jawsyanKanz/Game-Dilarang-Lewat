package benteng.model;

/** Garis tembakan singkat yang hanya dipakai untuk tampilan. */
public class Efek {
    public final double x1, y1, x2, y2;
    public final int warna;
    public double sisaWaktu = 0.12;

    public Efek(double x1, double y1, double x2, double y2, int warna) {
        this.x1 = x1; this.y1 = y1; this.x2 = x2; this.y2 = y2; this.warna = warna;
    }
}
