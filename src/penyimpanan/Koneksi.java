package penyimpanan;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Koneksi {

    private Koneksi() {
    }

    public static Connection buka() throws SQLException {
        return DriverManager.getConnection(Konfigurasi.URL, Konfigurasi.PENGGUNA, Konfigurasi.KATA_SANDI);
    }

    /** Dipakai saat aplikasi mulai, supaya salah setelan ketahuan di awal. */
    public static void cek() throws SQLException {
        try (Connection c = buka()) {
            c.isValid(2);
        }
    }
}
