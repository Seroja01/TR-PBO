package tampilan;

import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import layanan.LayananPeminjaman;
import penyimpanan.Konfigurasi;
import penyimpanan.Koneksi;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // pakai tampilan bawaan
        }
        Thread.setDefaultUncaughtExceptionHandler((t, e) ->
                JOptionPane.showMessageDialog(null, "Terjadi kesalahan: " + e.getMessage()));

        SwingUtilities.invokeLater(() -> {
            try {
                Koneksi.cek();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                        "Tidak bisa terhubung ke database.\n" + e.getMessage()
                        + "\n\nPeriksa: MySQL sudah jalan, file peminjaman_lab.sql sudah diimpor,"
                        + "\nJAR MySQL Connector/J ada di classpath, dan setelan di Konfigurasi.java:\n"
                        + Konfigurasi.URL,
                        "Koneksi gagal", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
            new JendelaUtama(new LayananPeminjaman()).setVisible(true);
        });
    }
}
