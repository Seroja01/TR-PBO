package penyimpanan;

import data.Alat;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AlatDao {

    /** Daftar kolom dengan awalan a_, dipakai juga oleh query gabungan di PeminjamanDao. */
    static final String KOLOM = "a.id AS a_id, a.nama AS a_nama, a.jenis AS a_jenis, a.stok AS a_stok, "
            + "a.harga AS a_harga, a.butuh_izin AS a_butuh_izin";

    static Alat bacaBaris(ResultSet rs) throws SQLException {
        return Alat.buat(rs.getString("a_jenis"), rs.getInt("a_id"), rs.getString("a_nama"),
                rs.getInt("a_stok"), rs.getLong("a_harga"), rs.getBoolean("a_butuh_izin"));
    }

    public List<Alat> semua() throws SQLException {
        List<Alat> hasil = new ArrayList<>();
        try (Connection c = Koneksi.buka();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT " + KOLOM + " FROM alat a ORDER BY a.nama")) {
            while (rs.next()) {
                hasil.add(bacaBaris(rs));
            }
        }
        return hasil;
    }

    public Alat cari(int id) throws SQLException {
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM + " FROM alat a WHERE a.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? bacaBaris(rs) : null;
            }
        }
    }

    public void tambah(Alat alat) throws SQLException {
        String sql = "INSERT INTO alat (nama, jenis, stok, harga, butuh_izin) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, alat.getNama());
            ps.setString(2, alat.getKategori());
            ps.setInt(3, alat.getStok());
            ps.setLong(4, alat.getHarga());
            ps.setBoolean(5, alat.isButuhIzin());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    alat.setId(kunci.getInt(1));
                }
            }
        }
    }

    public void ubah(Alat alat) throws SQLException {
        String sql = "UPDATE alat SET nama = ?, jenis = ?, stok = ?, harga = ?, butuh_izin = ? WHERE id = ?";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, alat.getNama());
            ps.setString(2, alat.getKategori());
            ps.setInt(3, alat.getStok());
            ps.setLong(4, alat.getHarga());
            ps.setBoolean(5, alat.isButuhIzin());
            ps.setInt(6, alat.getId());
            ps.executeUpdate();
        }
    }

    public void hapus(int id) throws SQLException {
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement("DELETE FROM alat WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
