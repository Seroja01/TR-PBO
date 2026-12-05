package data;

/** Dilempar saat aturan peminjaman tidak terpenuhi. Pesannya berisi alasan penolakan. */
public class PeminjamanDitolakException extends Exception {

    public PeminjamanDitolakException(String alasan) {
        super(alasan);
    }
}
