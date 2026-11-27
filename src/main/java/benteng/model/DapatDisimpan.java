package benteng.model;

/**
 * Benda yang keadaannya harus ditulis ke berkas simpan permainan.
 * Dipakai oleh Menara (dan turunannya) dan GameEngine, karena hanya keduanya yang perlu dipulihkan
 * saat pemain memilih "Lanjutkan". Musuh sengaja tidak memakai interface ini.
 */
public interface DapatDisimpan {
    /** @return satu baris teks berformat KODE;nilai;nilai yang mewakili keadaan objek. */
    String keBaris();
}
