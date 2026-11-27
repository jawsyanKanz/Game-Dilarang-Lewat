package benteng.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Pembuat koneksi MySQL. Alamat, pengguna, dan sandi dapat diubah lewat variabel lingkungan. */
public final class Koneksi {
    private static final String URL =
            System.getenv().getOrDefault("BENTENG_DB_URL", "jdbc:mysql://localhost:3306/db_benteng");
    private static final String PENGGUNA = System.getenv().getOrDefault("BENTENG_DB_USER", "root");
    private static final String SANDI = System.getenv().getOrDefault("BENTENG_DB_PASS", "");

    private Koneksi() { }

    public static Connection ambil() throws SQLException {
        return DriverManager.getConnection(URL, PENGGUNA, SANDI);
    }
}
