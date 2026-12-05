package layanan;

import data.Alat;
import data.Peminjam;
import data.Peminjaman;
import data.PeminjamanDitolakException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import penyimpanan.AlatDao;
import penyimpanan.PeminjamDao;
import penyimpanan.PeminjamanDao;

/**
 * Tempat semua alur kerja dan aturan yang melibatkan database.
 * Class tampilan hanya memanggil method di sini.
 */
public class LayananPeminjaman {

    private final AlatDao alatDao = new AlatDao();
    private final PeminjamDao peminjamDao = new PeminjamDao();
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();

    public static LocalDate parseTanggal(String teks) {
        try {
            return LocalDate.parse(teks == null ? "" : teks.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Tanggal harus berformat yyyy-MM-dd, contoh 2026-12-08.");
        }
    }

    public LocalDate hariIni() {
        return LocalDate.now();
    }

    public String hariIniTeks() {
        return hariIni().toString();
    }

    // ---------- alat ----------

    public List<Alat> daftarAlat() throws SQLException {
        return alatDao.semua();
    }

    public void tambahAlat(String kategori, String nama, int stok, long harga, boolean butuhIzin)
            throws SQLException {
        alatDao.tambah(Alat.buat(kategori, 0, nama, stok, harga, butuhIzin));
    }

    public void ubahAlat(int id, String kategori, String nama, int stok, long harga, boolean butuhIzin)
            throws SQLException {
        alatDao.ubah(Alat.buat(kategori, id, nama, stok, harga, butuhIzin));
    }

    public void hapusAlat(int id) throws SQLException {
        try {
            alatDao.hapus(id);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException("Alat tidak bisa dihapus karena sudah punya riwayat peminjaman.");
        }
    }

    // ---------- peminjaman ----------

    public Peminjaman pinjam(int alatId, String nama, String identitas, String tipe, String noHp,
                             String tglPinjamTeks, int jumlah, boolean adaIzin)
            throws PeminjamanDitolakException, SQLException {
        LocalDate tgl = parseTanggal(tglPinjamTeks);
        Alat alat = alatDao.cari(alatId);
        if (alat == null) {
            throw new IllegalArgumentException("Alat tidak ditemukan. Muat ulang daftar alat.");
        }
        Peminjam baru = new Peminjam(nama, identitas, tipe, noHp);

        // Aturan alat dan stok dicek dulu, sebelum ada data yang ditulis.
        Peminjaman peminjaman = new Peminjaman(alat, baru, jumlah, tgl, adaIzin);

        Peminjam ada = peminjamDao.cariIdentitas(baru.getIdentitas());
        if (ada != null && peminjamanDao.hitungTerlambat(ada.getId(), tgl) > 0) {
            throw new PeminjamanDitolakException(
                    ada.getNama() + " masih punya alat yang lewat jatuh tempo dan belum dikembalikan.");
        }
        if (ada == null) {
            peminjamDao.simpan(baru);
        } else {
            baru.setId(ada.getId());
            peminjamDao.ubah(baru);
        }
        peminjamanDao.pinjam(peminjaman);
        return peminjaman;
    }

    public Peminjaman kembalikan(int idPeminjaman, String tglKembaliTeks, boolean rusak) throws SQLException {
        LocalDate tgl = parseTanggal(tglKembaliTeks);
        Peminjaman p = peminjamanDao.cari(idPeminjaman);
        if (p == null) {
            throw new IllegalArgumentException("Data peminjaman tidak ditemukan.");
        }
        p.kembalikan(tgl, rusak);
        peminjamanDao.kembali(p);
        return p;
    }

    public List<Peminjaman> daftarAktif() throws SQLException {
        return peminjamanDao.aktif();
    }

    public List<Peminjaman> daftarSelesai() throws SQLException {
        return peminjamanDao.selesai();
    }

    public long totalDenda(List<Peminjaman> daftar) {
        long total = 0;
        for (Peminjaman p : daftar) {
            total += p.getDenda();
        }
        return total;
    }
}
