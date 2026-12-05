package tampilan;

import data.Alat;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.GridLayout;
import java.awt.Window;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import layanan.LayananPeminjaman;

/** Tampilan 2: isian untuk menambah atau mengubah alat. */
public class FormAlat extends JDialog {

    private final LayananPeminjaman layanan;
    private final Alat awal; // null kalau menambah
    private final JTextField isianNama = new JTextField(20);
    private final JComboBox<String> pilihKategori = new JComboBox<>(Alat.daftarKategori());
    private final JTextField isianStok = new JTextField();
    private final JTextField isianHarga = new JTextField();
    private final JCheckBox cekIzin = new JCheckBox("Wajib ada surat/izin peminjaman");

    public FormAlat(Window pemilik, LayananPeminjaman layanan, Alat awal) {
        super(pemilik, awal == null ? "Tambah Alat" : "Ubah Alat", Dialog.ModalityType.APPLICATION_MODAL);
        this.layanan = layanan;
        this.awal = awal;

        JPanel isi = new JPanel(new GridLayout(0, 2, 6, 6));
        isi.setBorder(new EmptyBorder(12, 12, 6, 12));
        isi.add(new JLabel("Nama alat"));
        isi.add(isianNama);
        isi.add(new JLabel("Kategori"));
        isi.add(pilihKategori);
        isi.add(new JLabel("Stok tersedia (angka)"));
        isi.add(isianStok);
        isi.add(new JLabel("Harga alat, Rp (angka)"));
        isi.add(isianHarga);
        isi.add(new JLabel("Syarat"));
        isi.add(cekIzin);

        JButton simpan = new JButton("Simpan");
        JButton batal = new JButton("Batal");
        JPanel tombol = new JPanel();
        tombol.add(simpan);
        tombol.add(batal);

        add(isi, BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);

        if (awal != null) {
            isianNama.setText(awal.getNama());
            pilihKategori.setSelectedItem(awal.getKategori());
            isianStok.setText(String.valueOf(awal.getStok()));
            isianHarga.setText(String.valueOf(awal.getHarga()));
            cekIzin.setSelected(awal.isButuhIzin());
        }

        simpan.addActionListener(e -> simpan());
        batal.addActionListener(e -> dispose());
        pack();
        setLocationRelativeTo(pemilik);
    }

    private void simpan() {
        try {
            String kategori = (String) pilihKategori.getSelectedItem();
            int stok = Integer.parseInt(isianStok.getText().trim());
            long harga = Long.parseLong(isianHarga.getText().trim());
            if (awal == null) {
                layanan.tambahAlat(kategori, isianNama.getText(), stok, harga, cekIzin.isSelected());
            } else {
                layanan.ubahAlat(awal.getId(), kategori, isianNama.getText(), stok, harga, cekIzin.isSelected());
            }
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Stok dan harga harus berupa angka bulat (tanpa huruf, titik, atau koma).");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan ke database: " + ex.getMessage());
        }
    }
}
