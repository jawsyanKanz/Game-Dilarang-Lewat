package benteng.controller;

import benteng.model.SkorGame;

import java.util.List;

/** Kontrak antara controller dan view: controller tidak perlu tahu kelas Swing yang dipakai. */
public interface TampilanGame {
    void gambarUlang();

    void tampilPesan(String pesan);

    void permainanSelesai(boolean menang, int skor);

    void tampilPapan(List<SkorGame> data);
}
