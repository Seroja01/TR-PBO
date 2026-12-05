package data;

/** Kontrak untuk apa pun yang bisa dikenai denda saat dikembalikan. */
public interface Berdenda {
    long hitungDenda(int hariTerlambat, boolean rusak);
}
