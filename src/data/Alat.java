package data;

public abstract class Alat implements Berdenda {

    public static final String AUDIO = "AUDIO";
    public static final String DOKUMENTASI = "DOKUMENTASI";
    public static final String TAMPILAN = "TAMPILAN";
    public static final String PERLENGKAPAN = "PERLENGKAPAN";

    private int id;
    private String nama;
    private int stok;
    private long harga;
    private boolean butuhIzin;

    protected Alat(int id, String nama, int stok, long harga, boolean butuhIzin) {
        this.id = id;
        setNama(nama);
        setStok(stok);
        setHarga(harga);
        this.butuhIzin = butuhIzin;
    }

    // Overloading konstruktor: dipakai saat alat baru belum punya id dari database.
    protected Alat(String nama, int stok, long harga, boolean butuhIzin) {
        this(0, nama, stok, harga, butuhIzin);
    }

    /** Wajib diisi tiap turunan: kode kategori yang juga disimpan di database. */
    public abstract String getKategori();

    /** Wajib diisi tiap turunan: lama pinjam maksimal sebelum dianggap terlambat. */
    public abstract int getBatasHariPinjam();

    /** Wajib diisi tiap turunan: tiap jenis alat punya tarif denda sendiri. */
    @Override
    public abstract long hitungDenda(int hariTerlambat, boolean rusak);

    // Overloading method: boleh dipinjam tanpa/dengan memperhitungkan izin.
    public boolean bolehDipinjam() {
        return stok > 0;
    }

    public boolean bolehDipinjam(boolean adaIzin) {
        return bolehDipinjam() && (!butuhIzin || adaIzin);
    }

    /** Hitungan denda yang sama untuk semua jenis, tarifnya dikirim oleh turunan. */
    protected long hitungDendaDasar(int hariTerlambat, boolean rusak, long dendaPerHari, int persenGantiRusak) {
        long total = Math.max(0, hariTerlambat) * dendaPerHari;
        if (rusak) {
            total += harga * persenGantiRusak / 100;
        }
        return total;
    }

    /** Pabrik objek: memilih turunan yang sesuai dari kode kategori. */
    public static Alat buat(String kategori, int id, String nama, int stok, long harga, boolean butuhIzin) {
        String k = kategori == null ? "" : kategori.trim().toUpperCase();
        switch (k) {
            case AUDIO:
                return new AlatAudio(id, nama, stok, harga, butuhIzin);
            case DOKUMENTASI:
                return new AlatDokumentasi(id, nama, stok, harga, butuhIzin);
            case TAMPILAN:
                return new AlatTampilan(id, nama, stok, harga, butuhIzin);
            case PERLENGKAPAN:
                return new PerlengkapanRuangan(id, nama, stok, harga, butuhIzin);
            default:
                throw new IllegalArgumentException("Kategori alat tidak dikenal: " + kategori);
        }
    }

    public static String[] daftarKategori() {
        return new String[] {AUDIO, DOKUMENTASI, TAMPILAN, PERLENGKAPAN};
    }

    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public String getNama() { return nama; }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama alat tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public int getStok() { return stok; }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh minus.");
        }
        this.stok = stok;
    }

    public long getHarga() { return harga; }

    public void setHarga(long harga) {
        if (harga < 0) {
            throw new IllegalArgumentException("Harga tidak boleh minus.");
        }
        this.harga = harga;
    }

    public boolean isButuhIzin() { return butuhIzin; }

    public void setButuhIzin(boolean butuhIzin) { this.butuhIzin = butuhIzin; }

    @Override
    public String toString() {
        return nama + " [" + getKategori() + "] stok: " + stok;
    }
}
