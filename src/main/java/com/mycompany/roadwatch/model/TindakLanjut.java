package com.mycompany.roadwatch.model;

/**
 * Merepresentasikan catatan tindak lanjut perbaikan jalan untuk sebuah {@link Laporan}.
 */
public class TindakLanjut {

    private final String catatan;
    private final String penanggungJawab;
    private final String tanggalRencana;
    private String tanggalSelesai;
    private String fotoSesudah;

    /**
     * Membuat catatan tindak lanjut baru sebelum perbaikan selesai.
     *
     * @param catatan         deskripsi tindakan perbaikan yang direncanakan
     * @param penanggungJawab nama tim atau petugas penanggung jawab
     * @param tanggalRencana  tanggal rencana pengerjaan (format dd-MM-yyyy)
     * @throws IllegalArgumentException jika ada parameter yang kosong
     */
    public TindakLanjut(String catatan, String penanggungJawab, String tanggalRencana) {
        this.catatan = ValidasiUtil.wajibIsi(catatan, "Catatan tindakan");
        this.penanggungJawab = ValidasiUtil.wajibIsi(penanggungJawab, "Penanggung jawab");
        this.tanggalRencana = ValidasiUtil.wajibIsi(tanggalRencana, "Tanggal rencana");
        this.tanggalSelesai = "-";
        this.fotoSesudah = "-";
    }

    /**
     * Menandai tindak lanjut ini telah selesai beserta bukti foto sesudah perbaikan.
     *
     * @param tanggal     tanggal penyelesaian (format dd-MM-yyyy)
     * @param fotoSesudah nama file foto sesudah perbaikan (.jpg, .jpeg, atau .png)
     * @throws IllegalArgumentException jika tanggal kosong atau format foto tidak valid
     */
    public void tandaiSelesai(String tanggal, String fotoSesudah) {
        String tanggalBersih = ValidasiUtil.wajibIsi(tanggal, "Tanggal selesai");
        if (!ValidasiUtil.formatFotoValid(fotoSesudah)) {
            throw new IllegalArgumentException("Foto sesudah harus berakhiran .jpg, .jpeg, atau .png.");
        }
        this.tanggalSelesai = tanggalBersih;
        this.fotoSesudah = fotoSesudah.trim();
    }

    /**
     * Mengambil catatan tindakan perbaikan.
     *
     * @return teks catatan tindakan
     */
    public String getCatatan() {
        return catatan;
    }

    /**
     * Mengambil nama penanggung jawab perbaikan.
     *
     * @return nama penanggung jawab
     */
    public String getPenanggungJawab() {
        return penanggungJawab;
    }

    /**
     * Mengambil tanggal rencana pengerjaan.
     *
     * @return tanggal rencana
     */
    public String getTanggalRencana() {
        return tanggalRencana;
    }

    /**
     * Mengambil tanggal penyelesaian perbaikan.
     *
     * @return tanggal selesai atau {@code "-"} jika belum selesai
     */
    public String getTanggalSelesai() {
        return tanggalSelesai;
    }

    /**
     * Mengambil nama file foto sesudah perbaikan.
     *
     * @return nama file foto atau {@code "-"} jika belum selesai
     */
    public String getFotoSesudah() {
        return fotoSesudah;
    }

    /**
     * Mencetak detail tindak lanjut ke output standar (untuk mode CLI).
     */
    public void tampilkan() {
        System.out.println("     Catatan          : " + catatan);
        System.out.println("     Penanggung jawab : " + penanggungJawab);
        System.out.println("     Tanggal rencana  : " + tanggalRencana);
        System.out.println("     Tanggal selesai  : " + tanggalSelesai);
        System.out.println("     Foto sesudah     : " + fotoSesudah);
    }
}
