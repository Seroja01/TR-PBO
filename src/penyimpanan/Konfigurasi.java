package penyimpanan;

/**
 * Satu-satunya tempat pengaturan database.
 * Ubah tiga nilai di bawah ini kalau dijalankan di komputer lain.
 */
public final class Konfigurasi {

    public static final String URL =
            "jdbc:mysql://localhost:3306/peminjaman_lab?useSSL=false&allowPublicKeyRetrieval=true";
    public static final String PENGGUNA = "root";
    public static final String KATA_SANDI = "";

    private Konfigurasi() {
    }
}
