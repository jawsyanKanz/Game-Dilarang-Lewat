package benteng.model;

/** Profil pemain yang tersimpan di tabel pemain MySQL. */
public record Pemain(int id, String nama) {
    @Override public String toString() { return nama; }
}
