package bengkel.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/** Pembantu pemformatan rupiah dan tanggal. */
public final class Format {

    public static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private Format() {
    }

    public static String rupiah(long nilai) {
        DecimalFormatSymbols simbol = new DecimalFormatSymbols(Locale.ROOT);
        simbol.setGroupingSeparator('.');
        return "Rp" + new DecimalFormat("#,##0", simbol).format(nilai);
    }

    public static String tanggal(LocalDate tgl) {
        return tgl == null ? "-" : tgl.format(TANGGAL);
    }

    /** Membaca teks yyyy-MM-dd; melempar IllegalArgumentException berpesan ramah bila salah. */
    public static LocalDate parseTanggal(String teks, String namaField) {
        try {
            return LocalDate.parse(teks == null ? "" : teks.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(namaField + " harus berformat yyyy-MM-dd (contoh: 2026-12-19).");
        }
    }
}
