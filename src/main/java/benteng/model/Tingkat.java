package benteng.model;

/** Tingkat kesulitan permainan (dua level sesuai syarat Game). */
public enum Tingkat {
    MUDAH("Mudah", 150, 20, 1.0),
    SULIT("Sulit", 125, 12, 1.4);

    private final String nama;
    private final int uangAwal;
    private final int nyawaAwal;
    private final double pengaliHp;

    Tingkat(String nama, int uangAwal, int nyawaAwal, double pengaliHp) {
        this.nama = nama; this.uangAwal = uangAwal; this.nyawaAwal = nyawaAwal; this.pengaliHp = pengaliHp;
    }

    public String getNama() { return nama; }
    public int getUangAwal() { return uangAwal; }
    public int getNyawaAwal() { return nyawaAwal; }
    public double getPengaliHp() { return pengaliHp; }

    @Override public String toString() { return nama; }
}
