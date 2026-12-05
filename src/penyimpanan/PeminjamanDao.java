package penyimpanan;

import data.Alat;
import data.Peminjam;
import data.Peminjaman;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PeminjamanDao {

    private static final String SELECT_DASAR =
            "SELECT m.id AS m_id, m.jumlah AS m_jumlah, m.tgl_pinjam AS m_tgl_pinjam, "
            + "m.tgl_jatuh_tempo AS m_tgl_jatuh_tempo, m.tgl_kembali AS m_tgl_kembali, "
            + "m.rusak AS m_rusak, m.denda AS m_denda, "
            + AlatDao.KOLOM + ", " + PeminjamDao.KOLOM
            + " FROM peminjaman m JOIN alat a ON a.id = m.alat_id JOIN peminjam p ON p.id = m.peminjam_id ";

    private static LocalDate keTanggal(Date d) {
        return d == null ? null : d.toLocalDate();
    }

    private Peminjaman bacaBaris(ResultSet rs) throws SQLException {
        Alat alat = AlatDao.bacaBaris(rs);
        Peminjam peminjam = PeminjamDao.bacaBaris(rs);
        return new Peminjaman(rs.getInt("m_id"), alat, peminjam, rs.getInt("m_jumlah"),
                keTanggal(rs.getDate("m_tgl_pinjam")), keTanggal(rs.getDate("m_tgl_jatuh_tempo")),
                keTanggal(rs.getDate("m_tgl_kembali")), rs.getBoolean("m_rusak"), rs.getLong("m_denda"));
    }

    private List<Peminjaman> ambil(String kondisiDanUrutan) throws SQLException {
        List<Peminjaman> hasil = new ArrayList<>();
        try (Connection c = Koneksi.buka();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(SELECT_DASAR + kondisiDanUrutan)) {
            while (rs.next()) {
                hasil.add(bacaBaris(rs));
            }
        }
        return hasil;
    }

    public List<Peminjaman> aktif() throws SQLException {
        return ambil("WHERE m.tgl_kembali IS NULL ORDER BY m.tgl_jatuh_tempo, m.id");
    }

    public List<Peminjaman> selesai() throws SQLException {
        return ambil("WHERE m.tgl_kembali IS NOT NULL ORDER BY m.tgl_kembali DESC, m.id DESC");
    }

    public Peminjaman cari(int id) throws SQLException {
        List<Peminjaman> hasil = ambil("WHERE m.id = " + id);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    public int hitungTerlambat(int idPeminjam, LocalDate hariIni) throws SQLException {
        String sql = "SELECT COUNT(*) FROM peminjaman WHERE peminjam_id = ? AND tgl_kembali IS NULL "
                + "AND tgl_jatuh_tempo < ?";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPeminjam);
            ps.setDate(2, Date.valueOf(hariIni));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** Simpan peminjaman baru sekaligus kurangi stok. Keduanya berhasil atau keduanya batal. */
    public void pinjam(Peminjaman p) throws SQLException {
        try (Connection c = Koneksi.buka()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE alat SET stok = stok - ? WHERE id = ? AND stok >= ?")) {
                    ps.setInt(1, p.getJumlah());
                    ps.setInt(2, p.getAlat().getId());
                    ps.setInt(3, p.getJumlah());
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Stok alat berubah saat diproses. Muat ulang lalu coba lagi.");
                    }
                }
                String sql = "INSERT INTO peminjaman (alat_id, peminjam_id, jumlah, tgl_pinjam, tgl_jatuh_tempo) "
                        + "VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, p.getAlat().getId());
                    ps.setInt(2, p.getPeminjam().getId());
                    ps.setInt(3, p.getJumlah());
                    ps.setDate(4, Date.valueOf(p.getTglPinjam()));
                    ps.setDate(5, Date.valueOf(p.getTglJatuhTempo()));
                    ps.executeUpdate();
                    try (ResultSet kunci = ps.getGeneratedKeys()) {
                        if (kunci.next()) {
                            p.setId(kunci.getInt(1));
                        }
                    }
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Simpan pengembalian dan kembalikan stok. Alat yang rusak tidak masuk stok lagi. */
    public void kembali(Peminjaman p) throws SQLException {
        try (Connection c = Koneksi.buka()) {
            c.setAutoCommit(false);
            try {
                String sql = "UPDATE peminjaman SET tgl_kembali = ?, rusak = ?, denda = ? "
                        + "WHERE id = ? AND tgl_kembali IS NULL";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    if (p.getTglKembali() == null) {
                        ps.setNull(1, Types.DATE);
                    } else {
                        ps.setDate(1, Date.valueOf(p.getTglKembali()));
                    }
                    ps.setBoolean(2, p.isRusak());
                    ps.setLong(3, p.getDenda());
                    ps.setInt(4, p.getId());
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Peminjaman ini sudah dikembalikan sebelumnya.");
                    }
                }
                if (!p.isRusak()) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE alat SET stok = stok + ? WHERE id = ?")) {
                        ps.setInt(1, p.getJumlah());
                        ps.setInt(2, p.getAlat().getId());
                        ps.executeUpdate();
                    }
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
