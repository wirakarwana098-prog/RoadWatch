package com.mycompany.roadwatch.model;

import java.util.ArrayList;

/**
 * Menyediakan perhitungan agregasi statistik laporan dan ringkasan dashboard
 * untuk {@link SistemRoadWatch}.
 */
public class Dashboard {

    private static final int BATAS_PERINGKAT_TOP = 5;
    private final SistemRoadWatch sistem;

    /**
     * Membuat objek Dashboard yang terhubung ke instance {@link SistemRoadWatch}.
     *
     * @param sistem instance sistem utama
     * @throws IllegalArgumentException jika sistem bernilai null
     */
    public Dashboard(SistemRoadWatch sistem) {
        if (sistem == null) {
            throw new IllegalArgumentException("SistemRoadWatch tidak boleh null.");
        }
        this.sistem = sistem;
    }

    /**
     * Menghitung jumlah laporan berdasarkan status tertentu.
     *
     * @param status status laporan yang dihitung
     * @return jumlah laporan yang memiliki status tersebut
     */
    public int hitungByStatus(String status) {
        if (status == null) {
            return 0;
        }
        int jumlah = 0;
        for (Laporan l : sistem.getDaftarLaporan()) {
            if (l.getStatus().equals(status)) {
                jumlah++;
            }
        }
        return jumlah;
    }

    /**
     * Menghitung jumlah laporan berdasarkan tingkat kerusakan tertentu.
     *
     * @param tingkat tingkat kerusakan yang dihitung (Ringan, Sedang, atau Berat)
     * @return jumlah laporan dengan tingkat kerusakan tersebut
     */
    public int hitungByTingkat(String tingkat) {
        if (tingkat == null) {
            return 0;
        }
        int jumlah = 0;
        for (Laporan l : sistem.getDaftarLaporan()) {
            if (l.getTingkatKerusakan().equals(tingkat)) {
                jumlah++;
            }
        }
        return jumlah;
    }

    /**
     * Menghitung total akumulasi pelapor dari seluruh titik laporan.
     *
     * @return total akumulasi jumlah pelapor
     */
    public int hitungTotalPelapor() {
        int total = 0;
        for (Laporan l : sistem.getDaftarLaporan()) {
            total += l.getJumlahPelapor();
        }
        return total;
    }

    /**
     * Menghitung persentase laporan yang berstatus Selesai (0 - 100).
     *
     * @return persentase penyelesaian dalam bilangan bulat
     */
    public int hitungPersentaseSelesai() {
        int total = sistem.getDaftarLaporan().size();
        if (total == 0) {
            return 0;
        }
        return (hitungByStatus(Laporan.STATUS_SELESAI) * 100) / total;
    }

    /**
     * Mencetak ringkasan status laporan ke output standar (mode CLI).
     */
    public void tampilkanRingkasanStatus() {
        int total = sistem.getDaftarLaporan().size();
        int selesai = hitungByStatus(Laporan.STATUS_SELESAI);
        System.out.println("--- Ringkasan Status ---");
        System.out.println("Total laporan      : " + total);
        System.out.println("Baru               : " + hitungByStatus(Laporan.STATUS_BARU));
        System.out.println("Terverifikasi      : " + hitungByStatus(Laporan.STATUS_TERVERIFIKASI));
        System.out.println("Dalam Penanganan   : " + hitungByStatus(Laporan.STATUS_DALAM_PENANGANAN));
        System.out.println("Selesai            : " + selesai);
        System.out.println("Ditolak            : " + hitungByStatus(Laporan.STATUS_DITOLAK));
        if (total > 0) {
            double persen = selesai * 100.0 / total;
            System.out.println("Persentase selesai : " + String.format("%.1f", persen) + "%");
        } else {
            System.out.println("Persentase selesai : 0%");
        }
    }

    /**
     * Mencetak sebaran jumlah laporan berdasarkan tingkat kerusakan (mode CLI).
     */
    public void tampilkanSebaranKerusakan() {
        System.out.println("--- Sebaran Tingkat Kerusakan ---");
        System.out.println("Ringan : " + hitungByTingkat(Laporan.TINGKAT_RINGAN));
        System.out.println("Sedang : " + hitungByTingkat(Laporan.TINGKAT_SEDANG));
        System.out.println("Berat  : " + hitungByTingkat(Laporan.TINGKAT_BERAT));
    }

    /**
     * Mencetak 5 jalan dengan skor prioritas tertinggi (mode CLI).
     */
    public void tampilkanPeringkatJalan() {
        System.out.println("--- Peringkat Jalan Paling Prioritas (Top 5) ---");
        ArrayList<Laporan> urut = sistem.urutkanPrioritas();
        if (urut.isEmpty()) {
            System.out.println("Belum ada laporan.");
            return;
        }
        int batas = Math.min(BATAS_PERINGKAT_TOP, urut.size());
        for (int i = 0; i < batas; i++) {
            Laporan l = urut.get(i);
            System.out.println((i + 1) + ". " + l.getNamaJalan() + " (" + l.getKecamatan() + ")"
                    + " | " + l.getTingkatKerusakan()
                    + " | " + l.getJumlahPelapor() + " pelapor"
                    + " | skor " + l.hitungSkorPrioritas());
        }
    }

    /**
     * Mencetak daftar laporan perbaikan yang telah selesai (mode CLI).
     */
    public void tampilkanPerbaikanTerbaru() {
        System.out.println("--- Perbaikan Terbaru (Selesai) ---");
        boolean ada = false;
        for (Laporan l : sistem.getDaftarLaporan()) {
            if (l.getStatus().equals(Laporan.STATUS_SELESAI)) {
                System.out.println("- " + l.getNamaJalan() + " (" + l.getKecamatan()
                        + ") [" + l.getKodeLaporan() + "]");
                ada = true;
            }
        }
        if (!ada) {
            System.out.println("Belum ada perbaikan yang selesai.");
        }
    }

    /**
     * Mencetak seluruh bagian dashboard ke output standar (mode CLI).
     */
    public void tampilkan() {
        System.out.println();
        System.out.println("=========== DASHBOARD ROADWATCH LAMPUNG ===========");
        tampilkanRingkasanStatus();
        System.out.println();
        tampilkanSebaranKerusakan();
        System.out.println();
        tampilkanPeringkatJalan();
        System.out.println();
        tampilkanPerbaikanTerbaru();
        System.out.println("===================================================");
    }
}
