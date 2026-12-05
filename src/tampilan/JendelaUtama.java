package tampilan;

import java.awt.Component;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import layanan.LayananPeminjaman;

public class JendelaUtama extends JFrame {

    public JendelaUtama(LayananPeminjaman layanan) {
        setTitle("Peminjaman Alat Laboratorium");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Daftar Alat", new PanelAlat(layanan));
        tab.addTab("Peminjaman & Pengembalian", new PanelPeminjaman(layanan));
        tab.addTab("Rekap & Nota", new PanelRekap(layanan));
        tab.addChangeListener(e -> segarkanTabAktif(tab));
        add(tab);
        segarkanTabAktif(tab);
    }

    private void segarkanTabAktif(JTabbedPane tab) {
        Component aktif = tab.getSelectedComponent();
        if (aktif instanceof BisaDisegarkan) {
            ((BisaDisegarkan) aktif).segarkan();
        }
    }
}
