package data;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Pembantu format tampilan. Semua method static. */
public final class Teks {

    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private Teks() {
    }

    public static String rupiah(long jumlah) {
        return "Rp" + String.format(Locale.US, "%,d", jumlah).replace(',', '.');
    }

    public static String tanggal(LocalDate tanggal) {
        return tanggal == null ? "-" : tanggal.format(FORMAT_TANGGAL);
    }
}
