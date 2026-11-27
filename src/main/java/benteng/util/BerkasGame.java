package benteng.util;

import benteng.exception.BerkasGameException;
import benteng.exception.GameException;
import benteng.model.GameEngine;
import benteng.model.Menara;
import benteng.model.Tingkat;
import benteng.pattern.MenaraFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;


/** Simpan dan lanjutkan permainan lewat berkas teks. */
public final class BerkasGame {
    private BerkasGame() { }

    /** Baris pertama berisi STATUS, baris berikutnya berisi satu MENARA per baris. */
    public static void simpan(Path berkas, GameEngine engine) throws BerkasGameException {
        List<String> baris = new ArrayList<>();
        baris.add(engine.keBaris());
        engine.getMenara().forEach(m -> baris.add(m.keBaris()));
        try {
            Files.write(berkas, baris);
        } catch (IOException e) {
            throw new BerkasGameException("Berkas permainan gagal disimpan: " + e.getMessage(), e);
        }
    }

    /** Membaca berkas simpan dan membangun kembali GameEngine. */
    public static GameEngine muat(Path berkas) throws BerkasGameException {
        List<String> baris;
        try {
            baris = Files.readAllLines(berkas);
        } catch (IOException e) {
            throw new BerkasGameException("Berkas permainan tidak dapat dibaca: " + e.getMessage(), e);
        }
        try {
            String[] s = baris.get(0).split(";");
            if (!s[0].equals("STATUS") || s.length != 6) {
                throw new IllegalArgumentException("Baris STATUS tidak valid");
            }
            GameEngine engine = new GameEngine(Tingkat.valueOf(s[1]), Integer.parseInt(s[2]),
                    Integer.parseInt(s[3]), Integer.parseInt(s[4]), Integer.parseInt(s[5]));
            for (String b : baris.subList(1, baris.size())) {
                String[] m = b.split(";");
                if (!m[0].equals("MENARA") || m.length != 5) {
                    throw new IllegalArgumentException("Baris MENARA tidak valid");
                }
                Menara menara = MenaraFactory.buat(m[1], Double.parseDouble(m[2]), Double.parseDouble(m[3]));
                for (int i = 1; i < Integer.parseInt(m[4]); i++) {
                    menara.naikLevel();
                }
                engine.tambahMenaraTanpaBiaya(menara);
            }
            return engine;
        } catch (IndexOutOfBoundsException | IllegalArgumentException e) {
            throw new BerkasGameException("Isi berkas permainan rusak atau bukan berkas simpan game ini.", e);
        } catch (GameException e) {
            throw new BerkasGameException("Berkas berisi menara yang tidak dikenal: " + e.getMessage(), e);
        }
    }
}
