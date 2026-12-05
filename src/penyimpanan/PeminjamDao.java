package penyimpanan;

import data.Peminjam;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class PeminjamDao {

    /** Daftar kolom dengan awalan p_, dipakai juga oleh query gabungan di PeminjamanDao. */
    static final String KOLOM = "p.id AS p_id, p.nama AS p_nama, p.identitas AS p_identitas, "
            + "p.tipe AS p_tipe, p.no_hp AS p_no_hp";

    static Peminjam bacaBaris(ResultSet rs) throws SQLException {
        return new Peminjam(rs.getInt("p_id"), rs.getString("p_nama"), rs.getString("p_identitas"),
                rs.getString("p_tipe"), rs.getString("p_no_hp"));
    }

    public Peminjam cariIdentitas(String identitas) throws SQLException {
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM + " FROM peminjam p WHERE p.identitas = ?")) {
            ps.setString(1, identitas);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? bacaBaris(rs) : null;
            }
        }
    }

    public void simpan(Peminjam peminjam) throws SQLException {
        String sql = "INSERT INTO peminjam (nama, identitas, tipe, no_hp) VALUES (?, ?, ?, ?)";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, peminjam.getNama());
            ps.setString(2, peminjam.getIdentitas());
            ps.setString(3, peminjam.getTipe());
            ps.setString(4, peminjam.getNoHp());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    peminjam.setId(kunci.getInt(1));
                }
            }
        }
    }

    public void ubah(Peminjam peminjam) throws SQLException {
        String sql = "UPDATE peminjam SET nama = ?, tipe = ?, no_hp = ? WHERE id = ?";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, peminjam.getNama());
            ps.setString(2, peminjam.getTipe());
            ps.setString(3, peminjam.getNoHp());
            ps.setInt(4, peminjam.getId());
            ps.executeUpdate();
        }
    }
}
