package tampilan;

import data.Peminjaman;
import data.Teks;
import java.awt.BorderLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import layanan.LayananPeminjaman;

/** Tampilan 3b: rekap pengembalian beserta denda, dan nota tiap baris yang dipilih. */
public class PanelRekap extends JPanel implements BisaDisegarkan {

    private final LayananPeminjaman layanan;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] {"ID", "Alat", "Peminjam", "Jml", "Pinjam", "Kembali", "Rusak", "Denda"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final JTextArea nota = new JTextArea();
    private final JLabel total = new JLabel(" ");
    private List<Peminjaman> data = new ArrayList<>();

    public PanelRekap(LayananPeminjaman layanan) {
        this.layanan = layanan;
        setLayout(new BorderLayout(6, 6));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        nota.setEditable(false);
        nota.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        nota.setText("Pilih satu baris untuk melihat notanya.");

        JSplitPane belah = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(tabel), new JScrollPane(nota));
        belah.setResizeWeight(0.6);

        total.setFont(total.getFont().deriveFont(Font.BOLD));
        add(belah, BorderLayout.CENTER);
        add(total, BorderLayout.SOUTH);

        tabel.getSelectionModel().addListSelectionListener(e -> {
            int baris = tabel.getSelectedRow();
            if (!e.getValueIsAdjusting() && baris >= 0 && baris < data.size()) {
                nota.setText(data.get(baris).buatNota());
                nota.setCaretPosition(0);
            }
        });
    }

    @Override
    public void segarkan() {
        try {
            data = layanan.daftarSelesai();
            model.setRowCount(0);
            for (Peminjaman p : data) {
                model.addRow(new Object[] {p.getId(), p.getAlat().getNama(), p.getPeminjam().getNama(),
                        p.getJumlah(), Teks.tanggal(p.getTglPinjam()), Teks.tanggal(p.getTglKembali()),
                        p.isRusak() ? "Ya" : "Tidak", Teks.rupiah(p.getDenda())});
            }
            total.setText("  " + data.size() + " pengembalian, total denda: "
                    + Teks.rupiah(layanan.totalDenda(data)));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat rekap: " + ex.getMessage());
        }
    }
}
