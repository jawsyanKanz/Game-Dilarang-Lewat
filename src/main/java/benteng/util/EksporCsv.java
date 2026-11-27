package benteng.util;

import benteng.exception.BerkasGameException;
import benteng.model.SkorGame;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Ekspor papan skor ke berkas CSV. */
public final class EksporCsv {
    private EksporCsv() { }

    public static void tulis(Path berkas, List<SkorGame> data) throws BerkasGameException {
        try (BufferedWriter w = Files.newBufferedWriter(berkas, StandardCharsets.UTF_8)) {
            w.write("peringkat,pemain,skor,tingkat,gelombang,waktu");
            w.newLine();
            int no = 1;
            for (SkorGame s : data) {
                w.write(no++ + ",\"" + s.namaPemain().replace("\"", "\"\"") + "\"," + s.skor() + ","
                        + s.tingkat() + "," + s.gelombang() + "," + s.waktu());
                w.newLine();
            }
        } catch (IOException e) {
            throw new BerkasGameException("Berkas CSV gagal ditulis: " + e.getMessage(), e);
        }
    }
}
