package data;

public class AlatTampilan extends Alat {

    // GANTI angka ini sesuai temuan di laporan lapangan.
    private static final long DENDA_PER_HARI = 15000;
    private static final int PERSEN_GANTI_RUSAK = 75;
    private static final int BATAS_HARI = 1;

    public AlatTampilan(int id, String nama, int stok, long harga, boolean butuhIzin) {
        super(id, nama, stok, harga, butuhIzin);
    }

    public AlatTampilan(String nama, int stok, long harga, boolean butuhIzin) {
        super(nama, stok, harga, butuhIzin);
    }

    @Override
    public String getKategori() {
        return TAMPILAN;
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
