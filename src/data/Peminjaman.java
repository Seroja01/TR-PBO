package data;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Peminjaman {

    private int id;
    private final Alat alat;
    private final Peminjam peminjam;
    private final int jumlah;
    private final LocalDate tglPinjam;
    private final LocalDate tglJatuhTempo;
    private LocalDate tglKembali;
    private boolean rusak;
    private long denda;

    /** Peminjaman baru. Aturan penolakan dicek di sini, sebelum ada yang disimpan. */
    public Peminjaman(Alat alat, Peminjam peminjam, int jumlah, LocalDate tglPinjam, boolean adaIzin)
            throws PeminjamanDitolakException {
        if (alat == null || peminjam == null || tglPinjam == null) {
            throw new IllegalArgumentException("Alat, peminjam, dan tanggal pinjam wajib ada.");
        }
        if (jumlah <= 0) {
            throw new PeminjamanDitolakException("Jumlah yang dipinjam harus lebih dari 0.");
        }
        if (!alat.bolehDipinjam()) {
            throw new PeminjamanDitolakException("Stok " + alat.getNama() + " sedang habis.");
        }
        if (jumlah > alat.getStok()) {
            throw new PeminjamanDitolakException("Stok " + alat.getNama() + " tidak cukup. Tersedia "
                    + alat.getStok() + ", diminta " + jumlah + ".");
        }
        if (!alat.bolehDipinjam(adaIzin)) {
            throw new PeminjamanDitolakException(alat.getNama() + " hanya bisa dipinjam dengan surat/izin peminjaman.");
        }
        this.alat = alat;
        this.peminjam = peminjam;
        this.jumlah = jumlah;
        this.tglPinjam = tglPinjam;
        this.tglJatuhTempo = tglPinjam.plusDays(alat.getBatasHariPinjam());
    }

    /** Peminjaman yang dibaca dari database, tanpa pengecekan ulang. */
    public Peminjaman(int id, Alat alat, Peminjam peminjam, int jumlah, LocalDate tglPinjam,
                      LocalDate tglJatuhTempo, LocalDate tglKembali, boolean rusak, long denda) {
        this.id = id;
        this.alat = alat;
        this.peminjam = peminjam;
        this.jumlah = jumlah;
        this.tglPinjam = tglPinjam;
        this.tglJatuhTempo = tglJatuhTempo;
        this.tglKembali = tglKembali;
        this.rusak = rusak;
        this.denda = denda;
    }

    public int hitungHariTerlambat(LocalDate tanggal) {
        return (int) Math.max(0, ChronoUnit.DAYS.between(tglJatuhTempo, tanggal));
    }

    public boolean isSelesai() {
        return tglKembali != null;
    }

    public boolean isTerlambat(LocalDate hariIni) {
        return !isSelesai() && hariIni.isAfter(tglJatuhTempo);
    }

    /** Menutup peminjaman dan menghitung denda lewat aturan jenis alatnya (polimorfisme). */
    public void kembalikan(LocalDate tanggal, boolean kondisiRusak) {
        if (isSelesai()) {
            throw new IllegalStateException("Peminjaman ini sudah dikembalikan.");
        }
        if (tanggal == null || tanggal.isBefore(tglPinjam)) {
            throw new IllegalArgumentException("Tanggal kembali tidak boleh sebelum tanggal pinjam ("
                    + Teks.tanggal(tglPinjam) + ").");
        }
        this.tglKembali = tanggal;
        this.rusak = kondisiRusak;
        this.denda = alat.hitungDenda(hitungHariTerlambat(tanggal), kondisiRusak) * jumlah;
    }

    public String buatNota() {
        StringBuilder nota = new StringBuilder();
        nota.append("========= NOTA PEMINJAMAN ALAT LAB =========\n");
        nota.append(String.format("No. Peminjaman : %d%n", id));
        nota.append(String.format("Peminjam       : %s%n", peminjam.getNama()));
        nota.append(String.format("NIM/NIP        : %s (%s)%n", peminjam.getIdentitas(), peminjam.getTipe()));
        nota.append(String.format("Alat           : %s x%d%n", alat.getNama(), jumlah));
        nota.append(String.format("Kategori       : %s%n", alat.getKategori()));
        nota.append(String.format("Tanggal pinjam : %s%n", Teks.tanggal(tglPinjam)));
        nota.append(String.format("Jatuh tempo    : %s%n", Teks.tanggal(tglJatuhTempo)));
        if (isSelesai()) {
            nota.append(String.format("Tanggal kembali: %s%n", Teks.tanggal(tglKembali)));
            nota.append(String.format("Terlambat      : %d hari%n", hitungHariTerlambat(tglKembali)));
            nota.append(String.format("Kondisi        : %s%n", rusak ? "RUSAK" : "Baik"));
            nota.append("--------------------------------------------\n");
            nota.append(String.format("TOTAL DENDA    : %s%n", Teks.rupiah(denda)));
        } else {
            nota.append("Status         : Belum dikembalikan\n");
        }
        nota.append("============================================\n");
        return nota.toString();
    }

    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public Alat getAlat() { return alat; }

    public Peminjam getPeminjam() { return peminjam; }

    public int getJumlah() { return jumlah; }

    public LocalDate getTglPinjam() { return tglPinjam; }

    public LocalDate getTglJatuhTempo() { return tglJatuhTempo; }

    public LocalDate getTglKembali() { return tglKembali; }

    public boolean isRusak() { return rusak; }

    public long getDenda() { return denda; }
}
