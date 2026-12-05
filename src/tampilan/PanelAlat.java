package tampilan;

import data.Alat;
import data.Teks;
import java.awt.BorderLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.Window;
import layanan.LayananPeminjaman;

/** Tampilan 1: daftar alat. Tombol Tambah/Ubah membuka FormAlat (tampilan 2). */
public class PanelAlat extends JPanel implements BisaDisegarkan {

    private final LayananPeminjaman layanan;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] {"ID", "Nama", "Kategori", "Stok", "Harga", "Perlu izin", "Batas (hari)"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private List<Alat> data = new ArrayList<>();

    public PanelAlat(LayananPeminjaman layanan) {
        this.layanan = layanan;
        setLayout(new BorderLayout(6, 6));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton tambah = new JButton("Tambah");
        JButton ubah = new JButton("Ubah");
        JButton hapus = new JButton("Hapus");
        JButton muat = new JButton("Muat ulang");
        JPanel tombol = new JPanel();
        tombol.add(tambah);
        tombol.add(ubah);
        tombol.add(hapus);
        tombol.add(muat);

        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);

        tambah.addActionListener(e -> bukaForm(null));
        ubah.addActionListener(e -> {
            Alat dipilih = alatTerpilih();
            if (dipilih != null) {
                bukaForm(dipilih);
            }
        });
        hapus.addActionListener(e -> hapusTerpilih());
        muat.addActionListener(e -> segarkan());
    }

    private Alat alatTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih dulu satu alat di tabel.");
            return null;
        }
        return data.get(baris);
    }

    private void bukaForm(Alat alat) {
        Window pemilik = SwingUtilities.getWindowAncestor(this);
        new FormAlat(pemilik, layanan, alat).setVisible(true);
        segarkan();
    }

    private void hapusTerpilih() {
        Alat alat = alatTerpilih();
        if (alat == null) {
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this, "Hapus alat \"" + alat.getNama() + "\"?",
                "Konfirmasi hapus", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            layanan.hapusAlat(alat.getId());
            segarkan();
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus: " + ex.getMessage());
        }
    }

    @Override
    public void segarkan() {
        try {
            data = layanan.daftarAlat();
            model.setRowCount(0);
            for (Alat a : data) {
                model.addRow(new Object[] {a.getId(), a.getNama(), a.getKategori(), a.getStok(),
                        Teks.rupiah(a.getHarga()), a.isButuhIzin() ? "Ya" : "Tidak", a.getBatasHariPinjam()});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data alat: " + ex.getMessage());
        }
    }
}
