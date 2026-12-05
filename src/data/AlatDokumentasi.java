package data;

public class AlatDokumentasi extends Alat {

    // GANTI angka ini sesuai temuan di laporan lapangan.
    private static final long DENDA_PER_HARI = 25000;
    private static final int PERSEN_GANTI_RUSAK = 100;
    private static final int BATAS_HARI = 3;

    public AlatDokumentasi(int id, String nama, int stok, long harga, boolean butuhIzin) {
        super(id, nama, stok, harga, butuhIzin);
    }

    public AlatDokumentasi(String nama, int stok, long harga, boolean butuhIzin) {
        super(nama, stok, harga, butuhIzin);
    }

    @Override
    public String getKategori() {
        return DOKUMENTASI;
    }

    @Override
    public int getBatasHariPinjam() {
        return BATAS_HARI;
    }

    @Override
    public long hitungDenda(int hariTerlambat, boolean rusak) {
        return hitungDendaDasar(hariTerlambat, rusak, DENDA_PER_HARI, PERSEN_GANTI_RUSAK);
    }
}
