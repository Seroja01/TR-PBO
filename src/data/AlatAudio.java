package data;

public class AlatAudio extends Alat {

    // GANTI angka ini sesuai temuan di laporan lapangan.
    private static final long DENDA_PER_HARI = 10000;
    private static final int PERSEN_GANTI_RUSAK = 50;
    private static final int BATAS_HARI = 1;

    public AlatAudio(int id, String nama, int stok, long harga, boolean butuhIzin) {
        super(id, nama, stok, harga, butuhIzin);
    }

    public AlatAudio(String nama, int stok, long harga, boolean butuhIzin) {
        super(nama, stok, harga, butuhIzin);
    }

    @Override
    public String getKategori() {
        return AUDIO;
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
