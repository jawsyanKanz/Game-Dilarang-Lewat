package benteng.model;

/** Kelas dasar semua benda di arena (menara dan musuh). Tidak berisi kode menggambar. */
public abstract class GameObject {
    protected double x;
    protected double y;

    protected GameObject(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getX() { return x; }
    public double getY() { return y; }

    /** @return nama jenis benda, dipakai untuk tampilan. */
    public abstract String getNama();

    /** @return warna RGB (0xRRGGBB) yang dipakai view; view tidak perlu tahu jenis konkret objek. */
    public abstract int getWarna();

    /** Memajukan keadaan benda sebesar dt detik. */
    public abstract void update(double dt);
}
