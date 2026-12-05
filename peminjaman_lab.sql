-- Jalankan di MySQL: mysql -u root < peminjaman_lab.sql
DROP DATABASE IF EXISTS peminjaman_lab;
CREATE DATABASE peminjaman_lab CHARACTER SET utf8mb4;
USE peminjaman_lab;

CREATE TABLE alat (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nama        VARCHAR(100) NOT NULL,
    jenis       VARCHAR(20)  NOT NULL,
    stok        INT          NOT NULL DEFAULT 0,
    harga       BIGINT       NOT NULL DEFAULT 0,
    butuh_izin  BOOLEAN      NOT NULL DEFAULT FALSE,
    CONSTRAINT cek_jenis CHECK (jenis IN ('AUDIO','DOKUMENTASI','TAMPILAN','PERLENGKAPAN')),
    CONSTRAINT cek_stok  CHECK (stok >= 0)
);

CREATE TABLE peminjam (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    nama       VARCHAR(100) NOT NULL,
    identitas  VARCHAR(20)  NOT NULL UNIQUE,
    tipe       VARCHAR(10)  NOT NULL,
    no_hp      VARCHAR(20)  NOT NULL,
    CONSTRAINT cek_tipe CHECK (tipe IN ('MAHASISWA','DOSEN'))
);

CREATE TABLE peminjaman (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    alat_id         INT    NOT NULL,
    peminjam_id     INT    NOT NULL,
    jumlah          INT    NOT NULL,
    tgl_pinjam      DATE   NOT NULL,
    tgl_jatuh_tempo DATE   NOT NULL,
    tgl_kembali     DATE   NULL,
    rusak           BOOLEAN NOT NULL DEFAULT FALSE,
    denda           BIGINT  NOT NULL DEFAULT 0,
    FOREIGN KEY (alat_id)     REFERENCES alat(id),
    FOREIGN KEY (peminjam_id) REFERENCES peminjam(id)
);

INSERT INTO alat (nama, jenis, stok, harga, butuh_izin) VALUES
 ('Sound System Aula',    'AUDIO',        1,  3500000, FALSE),
 ('Mic Wireless',         'AUDIO',        4,   800000, FALSE),
 ('Kamera Sony FX3',      'DOKUMENTASI',  1, 45000000, TRUE),
 ('Switcher ATEM Mini',   'DOKUMENTASI',  1, 12000000, TRUE),
 ('Proyektor Epson',      'TAMPILAN',     2,  6000000, FALSE),
 ('TV Monitor Kecil',     'TAMPILAN',     1,  2500000, FALSE),
 ('Konverter HDMI-VGA',   'TAMPILAN',     5,   150000, FALSE),
 ('Kursi Lipat',          'PERLENGKAPAN',10,   150000, TRUE),
 ('Meja Bundar',          'PERLENGKAPAN', 4,   500000, FALSE);

INSERT INTO peminjam (nama, identitas, tipe, no_hp) VALUES
 ('Andi Pratama',   '672023001', 'MAHASISWA', '081234567801'),
 ('Budi Santoso',   '198501012010', 'DOSEN',  '081234567802'),
 ('Citra Lestari',  '672023003', 'MAHASISWA', '081234567803');

-- Dua peminjaman sudah selesai (denda terisi), dua masih berjalan (satu sudah terlambat).
INSERT INTO peminjaman (alat_id, peminjam_id, jumlah, tgl_pinjam, tgl_jatuh_tempo, tgl_kembali, rusak, denda) VALUES
 (3, 1, 1, CURDATE() - INTERVAL 10 DAY, CURDATE() - INTERVAL 7 DAY, CURDATE() - INTERVAL 5 DAY, FALSE, 50000),
 (5, 3, 1, CURDATE() - INTERVAL 8 DAY,  CURDATE() - INTERVAL 7 DAY, CURDATE() - INTERVAL 4 DAY, FALSE, 45000);

INSERT INTO peminjaman (alat_id, peminjam_id, jumlah, tgl_pinjam, tgl_jatuh_tempo) VALUES
 (1, 2, 1, CURDATE() - INTERVAL 5 DAY, CURDATE() - INTERVAL 4 DAY),
 (2, 3, 1, CURDATE() - INTERVAL 1 DAY, CURDATE());
