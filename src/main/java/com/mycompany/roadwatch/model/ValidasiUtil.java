package com.mycompany.roadwatch.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Kelas utilitas untuk memusatkan konstanta dan validasi input pada sistem RoadWatch.
 * Mencegah duplikasi logika validasi foto, tanggal, dan teks di Model, Controller, dan CLI.
 */
public final class ValidasiUtil {

    /** Panjang minimal password pengguna. */
    public static final int MIN_PANJANG_PASSWORD = 6;

    /** Panjang minimal nama jalan yang valid. */
    public static final int MIN_PANJANG_NAMA_JALAN = 3;

    /** Pola regex untuk kode laporan standar (RW-XXXX). */
    public static final String FORMAT_KODE_LAPORAN_REGEX = "RW-\\d{4}";

    /** Formatter tanggal standar tampilan (dd-MM-yyyy). */
    public static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    /** Formatter tanggal ketat untuk validasi kalender yang sah. */
    private static final DateTimeFormatter FORMAT_STRICT =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    private ValidasiUtil() {
        // Mencegah instansiasi kelas utilitas
    }

    /**
     * Memeriksa apakah nama file foto memiliki ekstensi gambar yang didukung.
     *
     * @param namaFile nama file foto yang akan diperiksa
     * @return {@code true} jika berakhiran .jpg, .jpeg, atau .png; {@code false} jika tidak
     */
    public static boolean formatFotoValid(String namaFile) {
        if (namaFile == null) {
            return false;
        }
        String bersih = namaFile.trim().toLowerCase();
        return bersih.endsWith(".jpg") || bersih.endsWith(".jpeg") || bersih.endsWith(".png");
    }

    /**
     * Memeriksa apakah string tanggal sesuai format dd-MM-yyyy dan valid secara kalender.
     *
     * @param tanggal teks tanggal yang akan divalidasi
     * @return {@code true} jika tanggal valid, {@code false} jika format atau nilainya salah
     */
    public static boolean tanggalValid(String tanggal) {
        if (tanggal == null || tanggal.trim().isEmpty()) {
            return false;
        }
        try {
            LocalDate.parse(tanggal.trim(), FORMAT_STRICT);
            return true;
        } catch (DateTimeParseException ex) {
            return false;
        }
    }

    /**
     * Memvalidasi bahwa nilai teks tidak null dan tidak kosong setelah di-trim.
     *
     * @param nilai     nilai teks yang diperiksa
     * @param namaField nama field untuk pesan error
     * @return nilai teks yang sudah di-trim
     * @throws IllegalArgumentException jika nilai null atau kosong
     */
    public static String wajibIsi(String nilai, String namaField) {
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new IllegalArgumentException(namaField + " tidak boleh kosong.");
        }
        return nilai.trim();
    }
}
