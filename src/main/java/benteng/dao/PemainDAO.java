package benteng.dao;

import benteng.exception.DataPemainException;
import benteng.model.Pemain;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;


/** DAO profil pemain: operasi CRUD pada tabel pemain. */
public class PemainDAO {
    private static final String PESAN_KONEKSI =
            "Tidak dapat terhubung ke database. Pastikan MySQL menyala dan db_benteng sudah dibuat.";

    public Pemain tambah(String nama) throws DataPemainException {
        String sql = "INSERT INTO pemain(nama) VALUES (?)";
        try (Connection k = Koneksi.ambil();
             PreparedStatement ps = k.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nama);
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                kunci.next();
                return new Pemain(kunci.getInt(1), nama);
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DataPemainException("Nama pemain \"" + nama + "\" sudah dipakai.", e);
        } catch (SQLException e) {
            throw new DataPemainException(PESAN_KONEKSI, e);
        }
    }

    public List<Pemain> semua() throws DataPemainException {
        String sql = "SELECT id, nama FROM pemain ORDER BY nama";
        List<Pemain> hasil = new ArrayList<>();
        try (Connection k = Koneksi.ambil();
             PreparedStatement ps = k.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Pemain(rs.getInt("id"), rs.getString("nama")));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DataPemainException(PESAN_KONEKSI, e);
        }
    }

    public void ubahNama(int id, String namaBaru) throws DataPemainException {
        String sql = "UPDATE pemain SET nama = ? WHERE id = ?";
        try (Connection k = Koneksi.ambil(); PreparedStatement ps = k.prepareStatement(sql)) {
            ps.setString(1, namaBaru);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DataPemainException("Nama pemain \"" + namaBaru + "\" sudah dipakai.", e);
        } catch (SQLException e) {
            throw new DataPemainException(PESAN_KONEKSI, e);
        }
    }

    /** Menghapus pemain beserta seluruh skornya (ON DELETE CASCADE). */
    public void hapus(int id) throws DataPemainException {
        String sql = "DELETE FROM pemain WHERE id = ?";
        try (Connection k = Koneksi.ambil(); PreparedStatement ps = k.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataPemainException(PESAN_KONEKSI, e);
        }
    }
}
