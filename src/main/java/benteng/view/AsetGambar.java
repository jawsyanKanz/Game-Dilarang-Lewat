package benteng.view;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/** Memuat gambar PNG dari folder resources/gambar dan menyimpannya agar tidak dibaca berulang. */
public final class AsetGambar {
    private static final Map<String, BufferedImage> CACHE = new HashMap<>();

    private AsetGambar() { }

    /** @return gambar bernama {nama}.png, atau null bila berkas tidak ada atau gagal dibaca. */
    public static BufferedImage ambil(String nama) {
        if (CACHE.containsKey(nama)) {
            return CACHE.get(nama);
        }
        BufferedImage gambar = null;
        try (InputStream in = AsetGambar.class.getResourceAsStream("/gambar/" + nama + ".png")) {
            if (in != null) {
                gambar = ImageIO.read(in);
            } else {
                System.err.println("Gambar tidak ditemukan: " + nama + ".png (memakai bentuk bawaan)");
            }
        } catch (IOException e) {
            System.err.println("Gagal membaca gambar " + nama + ": " + e.getMessage());
        }
        CACHE.put(nama, gambar);
        return gambar;
    }
}
