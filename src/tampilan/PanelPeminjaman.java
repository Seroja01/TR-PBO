package tampilan;

import data.Alat;
import data.Peminjam;
import data.Peminjaman;
import data.PeminjamanDitolakException;
import data.Teks;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import layanan.LayananPeminjaman;

/** Tampilan 3a: isian peminjaman, daftar yang sedang dipinjam, dan tombol pengembalian. */
public class PanelPeminjaman extends JPanel implements BisaDisegarkan {

    private final LayananPeminjaman layanan;
    private final JComboBox<Alat> pilihAlat = new JComboBox<>();
    private final JTextField isianNama = new JTextField();
    private final JTextField isianIdentitas = new JTextField();
    private final JComboBox<String> pilihTipe = new JComboBox<>(Peminjam.daftarTipe());
    private final JTextField isianHp = new JTextField();
    private final JTextField isianJumlah = new JTextField("1");
    private final JTextField isianTanggal = new JTextField();
    private final JCheckBox cekIzin = new JCheckBox("Ada surat/izin peminjaman");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] {"ID", "Alat", "Peminjam", "Jml", "Pinjam", "Jatuh tempo", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private List<Peminjaman> data = new ArrayList<>();

    public PanelPeminjaman(LayananPeminjaman layanan) {
        this.layanan = layanan;
        setLayout(new BorderLayout(6, 6));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel form = new JPanel(new GridLayout(0, 4, 6, 6));
        form.setBorder(new TitledBorder("Catat peminjaman baru"));
        form.add(new JLabel("Alat"));
        form.add(pilihAlat);
        form.add(new JLabel("Jumlah (angka)"));
        form.add(isianJumlah);
        form.add(new JLabel("Nama peminjam"));
        form.add(isianNama);
        form.add(new JLabel("NIM/NIP (angka)"));
        form.add(isianIdentitas);
        form.add(new JLabel("Tipe"));
        form.add(pilihTipe);
        form.add(new JLabel("No. HP (08...)"));
        form.add(isianHp);
        form.add(new JLabel("Tanggal pinjam (yyyy-MM-dd)"));
        form.add(isianTanggal);
        form.add(cekIzin);
        JButton pinjam = new JButton("Pinjamkan");
        form.add(pinjam);

        JPanel bawah = new JPanel();
        JButton kembali = new JButton("Kembalikan yang dipilih");
        JButton muat = new JButton("Muat ulang");
        bawah.add(kembali);
        bawah.add(muat);

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.setBorder(new TitledBorder("Sedang dipinjam"));
        tengah.add(new JScrollPane(tabel), BorderLayout.CENTER);
        tengah.add(bawah, BorderLayout.SOUTH);

        setBorder(new EmptyBorder(6, 6, 6, 6));
        add(form, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);

        pinjam.addActionListener(e -> pinjam());
        kembali.addActionListener(e -> kembalikan());
        muat.addActionListener(e -> segarkan());
    }

    private void pinjam() {
        try {
            Alat alat = (Alat) pilihAlat.getSelectedItem();
            if (alat == null) {
                JOptionPane.showMessageDialog(this, "Belum ada alat. Tambahkan dulu di tab Daftar Alat.");
                return;
            }
            int jumlah = Integer.parseInt(isianJumlah.getText().trim());
            Peminjaman p = layanan.pinjam(alat.getId(), isianNama.getText(), isianIdentitas.getText(),
                    (String) pilihTipe.getSelectedItem(), isianHp.getText(), isianTanggal.getText(),
                    jumlah, cekIzin.isSelected());
            JOptionPane.showMessageDialog(this, "Peminjaman dicatat.\nJatuh tempo: "
                    + Teks.tanggal(p.getTglJatuhTempo()));
            bersihkanForm();
            segarkan();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah harus berupa angka bulat.");
        } catch (PeminjamanDitolakException ex) {
            JOptionPane.showMessageDialog(this, "Peminjaman ditolak: " + ex.getMessage());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan ke database: " + ex.getMessage());
        }
    }

    private void kembalikan() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih dulu peminjaman yang dikembalikan.");
            return;
        }
        Peminjaman dipilih = data.get(baris);
        JTextField isianKembali = new JTextField(layanan.hariIniTeks());
        JCheckBox cekRusak = new JCheckBox("Alat dikembalikan dalam keadaan rusak");
        Object[] isi = {"Tanggal kembali (yyyy-MM-dd):", isianKembali, cekRusak};
        int jawab = JOptionPane.showConfirmDialog(this, isi, "Pengembalian " + dipilih.getAlat().getNama(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (jawab != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            Peminjaman hasil = layanan.kembalikan(dipilih.getId(), isianKembali.getText(), cekRusak.isSelected());
            JTextArea nota = new JTextArea(hasil.buatNota());
            nota.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            nota.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(nota), "Nota", JOptionPane.INFORMATION_MESSAGE);
            segarkan();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan pengembalian: " + ex.getMessage());
        }
    }

    private void bersihkanForm() {
        isianNama.setText("");
        isianIdentitas.setText("");
        isianHp.setText("");
        isianJumlah.setText("1");
        cekIzin.setSelected(false);
    }

    @Override
    public void segarkan() {
        try {
            Alat terpilih = (Alat) pilihAlat.getSelectedItem();
            DefaultComboBoxModel<Alat> modelAlat = new DefaultComboBoxModel<>();
            Alat pilihanBaru = null;
            for (Alat a : layanan.daftarAlat()) {
                modelAlat.addElement(a);
                if (terpilih != null && a.getId() == terpilih.getId()) {
                    pilihanBaru = a;
                }
            }
            pilihAlat.setModel(modelAlat);
            if (pilihanBaru != null) {
                pilihAlat.setSelectedItem(pilihanBaru);
            }
            if (isianTanggal.getText().trim().isEmpty()) {
                isianTanggal.setText(layanan.hariIniTeks());
            }

            data = layanan.daftarAktif();
            model.setRowCount(0);
            for (Peminjaman p : data) {
                model.addRow(new Object[] {p.getId(), p.getAlat().getNama(), p.getPeminjam().getNama(),
                        p.getJumlah(), Teks.tanggal(p.getTglPinjam()), Teks.tanggal(p.getTglJatuhTempo()),
                        p.isTerlambat(layanan.hariIni()) ? "TERLAMBAT" : "Dipinjam"});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + ex.getMessage());
        }
    }
}
