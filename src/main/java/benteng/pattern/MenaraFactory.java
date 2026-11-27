package benteng.pattern;

import benteng.exception.GameException;
import benteng.model.Menara;
import benteng.model.MenaraEs;
import benteng.model.MenaraMeriam;
import benteng.model.MenaraPanah;

import java.util.List;


/**
 * Design pattern: Factory Method.
 * Alasan (3 kalimat): Kode pemanggil (GameEngine, BerkasGame) cukup mengetahui kode teks seperti "PANAH"
 * dan tidak perlu mengenal tiap kelas turunan Menara. Pembuatan menara terkumpul di satu tempat sehingga
 * aturan pembuatan tidak tersebar. Pola ini tidak mengubah perilaku, hanya memusatkan cara membuat objek.
 * Dua kemungkinan nyata yang membuatnya perlu:
 * (1) Jenis menara baru (misalnya Menara Petir) cukup ditambahkan satu baris case di sini.
 * (2) Memulihkan menara dari berkas simpan hanya berbekal kode teks, tanpa rantai if/instanceof.
 */
public final class MenaraFactory {
    private MenaraFactory() { }

    public static Menara buat(String kode, double x, double y) throws GameException {
        switch (kode) {
            case "PANAH":  return new MenaraPanah(x, y);
            case "MERIAM": return new MenaraMeriam(x, y);
            case "ES":     return new MenaraEs(x, y);
            default:       throw new GameException("Jenis menara tidak dikenal: " + kode);
        }
    }

    public static List<String> daftarKode() {
        return List.of("PANAH", "MERIAM", "ES");
    }
}
