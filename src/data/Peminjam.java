package data;

public class Peminjam {

    public static final String MAHASISWA = "MAHASISWA";
    public static final String DOSEN = "DOSEN";

    private int id;
    private String nama;
    private String identitas; // NIM atau NIP
    private String tipe;
    private String noHp;

    public Peminjam(int id, String nama, String identitas, String tipe, String noHp) {
        this.id = id;
        setNama(nama);
        setIdentitas(identitas);
        setTipe(tipe);
        setNoHp(noHp);
    }

    public Peminjam(String nama, String identitas, String tipe, String noHp) {
        this(0, nama, identitas, tipe, noHp);
    }

    public static String[] daftarTipe() {
        return new String[] {MAHASISWA, DOSEN};
    }

    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public String getNama() { return nama; }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama peminjam tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public String getIdentitas() { return identitas; }

    public void setIdentitas(String identitas) {
        String bersih = identitas == null ? "" : identitas.trim();
        if (!bersih.matches("\\d{5,20}")) {
            throw new IllegalArgumentException("NIM/NIP harus berupa angka, 5 sampai 20 digit.");
        }
        this.identitas = bersih;
    }

    public String getTipe() { return tipe; }

    public void setTipe(String tipe) {
        String bersih = tipe == null ? "" : tipe.trim().toUpperCase();
        if (!bersih.equals(MAHASISWA) && !bersih.equals(DOSEN)) {
            throw new IllegalArgumentException("Tipe peminjam harus MAHASISWA atau DOSEN.");
        }
        this.tipe = bersih;
    }

    public String getNoHp() { return noHp; }

    public void setNoHp(String noHp) {
        String bersih = noHp == null ? "" : noHp.trim();
        if (!bersih.matches("0\\d{8,13}")) {
            throw new IllegalArgumentException("Nomor HP harus diawali 0 dan 9 sampai 14 digit angka.");
        }
        this.noHp = bersih;
    }

    @Override
    public String toString() {
        return nama + " (" + identitas + ", " + tipe + ")";
    }
}
