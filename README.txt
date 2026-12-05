TUGAS RANCANG PBO - PEMINJAMAN ALAT LABORATORIUM
================================================

CARA MENJALANKAN
1. Pasang MySQL, jalankan.
2. Impor data:      mysql -u root < peminjaman_lab.sql
3. Siapkan JAR MySQL Connector/J (mysql-connector-j-x.x.x.jar) dari situs MySQL.
4. Cek setelan database di src/penyimpanan/Konfigurasi.java (URL, pengguna, kata sandi).
5. Dari folder ini:
     javac -d out $(find src -name "*.java")          (Windows: lihat catatan di bawah)
     java -cp out:mysql-connector-j-x.x.x.jar tampilan.Main
   Windows: pakai titik koma, bukan titik dua:
     dir /s /b src\*.java > daftar.txt
     javac -d out @daftar.txt
     java -cp "out;mysql-connector-j-x.x.x.jar" tampilan.Main

STRUKTUR
  src/data          class data dan aturan (Alat + 4 turunan, Peminjam, Peminjaman, exception)
  src/penyimpanan   JDBC: Konfigurasi, Koneksi, AlatDao, PeminjamDao, PeminjamanDao
  src/layanan       alur kerja: LayananPeminjaman (jembatan tampilan <-> data <-> database)
  src/tampilan      Swing: Main, JendelaUtama, PanelAlat, FormAlat, PanelPeminjaman, PanelRekap

PEMETAAN ENAM ANGKA MINIMAL
  8 class di luar tampilan      : 16 (Alat, AlatAudio, AlatDokumentasi, AlatTampilan, PerlengkapanRuangan,
                                  Peminjam, Peminjaman, PeminjamanDitolakException, Teks, Berdenda,
                                  Konfigurasi, Koneksi, AlatDao, PeminjamDao, PeminjamanDao, LayananPeminjaman)
  1 abstract + 3 turunan        : Alat -> AlatAudio, AlatDokumentasi, AlatTampilan, PerlengkapanRuangan
  1 abstract method wajib       : Alat.getKategori(), getBatasHariPinjam(), hitungDenda()
  3 method @Override            : getKategori, getBatasHariPinjam, hitungDenda (di tiap turunan), Alat.toString
  1 exception buatan sendiri    : PeminjamanDitolakException
  3 tampilan dari satu jendela  : JendelaUtama -> PanelAlat (+FormAlat), PanelPeminjaman, PanelRekap

PEMETAAN KONSEP (untuk laporan akhir)
  Enkapsulasi    : semua field private + setter yang memvalidasi (Alat.setStok, Peminjam.setNoHp, dst)
  Konstruktor    : Alat(...), Peminjam(...), Peminjaman(...) dua bentuk
  Overloading    : Alat.bolehDipinjam() / bolehDipinjam(boolean); konstruktor Alat, Peminjam, Peminjaman
  Pewarisan      : AlatAudio, AlatDokumentasi, AlatTampilan, PerlengkapanRuangan extends Alat
  Abstract class : Alat
  Interface      : Berdenda (diimplementasi Alat); BisaDisegarkan (diimplementasi tiga panel)
  Overriding     : hitungDenda, getKategori, getBatasHariPinjam, toString
  Polimorfisme   : Peminjaman.kembalikan() memanggil alat.hitungDenda(); Alat.buat() mengembalikan turunan
  Koleksi objek  : List<Alat>, List<Peminjaman> (ArrayList) di DAO, layanan, dan panel
  Exception      : PeminjamanDitolakException; IllegalArgumentException/IllegalStateException dari setter;
                   SQLException ditangkap di tampilan
  Operasi String : trim/toUpperCase/matches di Peminjam dan Alat; StringBuilder + String.format di Peminjaman.buatNota
  Package        : data, penyimpanan, layanan, tampilan
  Static         : Alat.buat(), Alat.daftarKategori(), Teks.rupiah(), Koneksi.buka(), LayananPeminjaman.parseTanggal()

ATURAN YANG MASIH ANGKA SEMENTARA (WAJIB DIGANTI SESUAI LAPORAN LAPANGAN)
  - Denda per hari, persen ganti rugi kalau rusak, dan batas hari pinjam: konstanta di
    AlatAudio, AlatDokumentasi, AlatTampilan, PerlengkapanRuangan.
  - Alat mana yang butuh surat/izin: kolom butuh_izin di peminjaman_lab.sql.
  - Peminjam yang masih punya alat lewat jatuh tempo ditolak: LayananPeminjaman.pinjam().
  - Alat rusak tidak masuk stok lagi: PeminjamanDao.kembali().
  - Kategori alat (AUDIO, DOKUMENTASI, TAMPILAN, PERLENGKAPAN) harus sama dengan temuan di lab.
  Kalau lab nyata punya aturan lain, ubah di tempat-tempat itu dan catat di laporan.
