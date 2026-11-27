package benteng.dao;

import benteng.exception.DataPemainException;
import benteng.model.SkorGame;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO papan skor: menyimpan hasil permainan dan membaca skor tertinggi. */
public class SkorDAO {
    public void simpan(int idPemain, int skor, String tingkat, int gelombang) throws DataPemainException {
        String sql = "INSERT INTO skor(id_pemain, skor, tingkat, gelombang) VALUES (?, ?, ?, ?)";
        try (Connection k = Koneksi.ambil(); PreparedStatement ps = k.prepareStatement(sql)) {
            ps.setInt(1, idPemain);
            ps.setInt(2, skor);
            ps.setString(3, tingkat);
            ps.setInt(4, gelombang);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataPemainException("Skor gagal disimpan ke database.", e);
        }
    }

    public List<SkorGame> papan(int batas) throws DataPemainException {
        String sql = "SELECT p.nama, s.skor, s.tingkat, s.gelombang, s.waktu "
                + "FROM skor s JOIN pemain p ON p.id = s.id_pemain ORDER BY s.skor DESC LIMIT ?";
        List<SkorGame> hasil = new ArrayList<>();
        try (Connection k = Koneksi.ambil(); PreparedStatement ps = k.prepareStatement(sql)) {
            ps.setInt(1, batas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new SkorGame(rs.getString("nama"), rs.getInt("skor"),
                            rs.getString("tingkat"), rs.getInt("gelombang"),
                            rs.getTimestamp("waktu").toString()));
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new DataPemainException(
                    "Papan skor tidak dapat dimuat. Pastikan MySQL menyala dan db_benteng sudah dibuat.", e);
        }
    }
}
