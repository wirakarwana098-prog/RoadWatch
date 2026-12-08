package com.mycompany.roadwatch.model;

/**
 * Merepresentasikan Petugas PUPR yang berwenang memverifikasi laporan,
 * mengubah status penanganan, dan mencatat tindak lanjut lapangan.
 */
public class Petugas extends Pengguna {

    /**
     * Membuat akun Petugas PUPR baru.
     *
     * @param idPengguna ID petugas (misalnya P001)
     * @param nama       nama lengkap petugas
     * @param username   username login
     * @param password   password minimal 6 karakter
     * @throws IllegalArgumentException jika data tidak valid
     */
    public Petugas(String idPengguna, String nama, String username, String password) {
        super(idPengguna, nama, username, password);
    }

    /**
     * Mengembalikan peran petugas.
     *
     * @return {@code "Petugas PUPR"}
     */
    @Override
    public String getPeran() {
        return "Petugas PUPR";
    }

    /**
     * Menampilkan menu CLI untuk Petugas PUPR.
     */
    @Override
    public void tampilkanMenu() {
        System.out.println("=== MENU PETUGAS PUPR ===");
        tampilkanPilihanPetugas();
        System.out.println("0. Logout");
    }

    /**
     * Menampilkan opsi menu inti yang dimiliki oleh Petugas maupun Admin.
     */
    protected void tampilkanPilihanPetugas() {
        System.out.println("1. Lihat laporan masuk");
        System.out.println("2. Verifikasi laporan");
        System.out.println("3. Ubah status laporan");
        System.out.println("4. Catat tindak lanjut");
        System.out.println("5. Lihat prioritas");
    }

    /**
     * Memverifikasi laporan yang masih berstatus {@code Baru}.
     *
     * @param laporan objek laporan yang akan diverifikasi
     * @param valid   {@code true} untuk menerima laporan, {@code false} untuk menolak
     * @throws IllegalArgumentException jika laporan null
     * @throws IllegalStateException    jika laporan tidak lagi berstatus Baru
     */
    public void verifikasiLaporan(Laporan laporan, boolean valid) {
        if (laporan == null) {
            throw new IllegalArgumentException("Laporan tidak boleh null.");
        }
        if (!Laporan.STATUS_BARU.equals(laporan.getStatus())) {
            throw new IllegalStateException(
                    "Laporan ini sudah diverifikasi (status: " + laporan.getStatus() + ").");
        }
        laporan.setStatus(valid ? Laporan.STATUS_TERVERIFIKASI : Laporan.STATUS_DITOLAK);
    }

    /**
     * Mengubah status laporan mengikuti alur transisi yang sah:
     * {@code Terverifikasi -> Dalam Penanganan -> Selesai}.
     *
     * @param laporan    objek laporan yang statusnya akan diubah
     * @param statusBaru status tujuan
     * @throws IllegalArgumentException jika laporan null
     * @throws IllegalStateException    jika transisi status tidak sah
     */
    public void ubahStatus(Laporan laporan, String statusBaru) {
        if (laporan == null) {
            throw new IllegalArgumentException("Laporan tidak boleh null.");
        }
        String sekarang = laporan.getStatus();
        boolean transisiKePenanganan = Laporan.STATUS_TERVERIFIKASI.equals(sekarang)
                && Laporan.STATUS_DALAM_PENANGANAN.equals(statusBaru);
        boolean transisiKeSelesai = Laporan.STATUS_DALAM_PENANGANAN.equals(sekarang)
                && Laporan.STATUS_SELESAI.equals(statusBaru);

        if (!transisiKePenanganan && !transisiKeSelesai) {
            throw new IllegalStateException(
                    "Perubahan status tidak sah: dari " + sekarang + " ke " + statusBaru + ".");
        }
        laporan.setStatus(statusBaru);
    }

    /**
     * Menambahkan catatan tindak lanjut ke dalam riwayat laporan.
     *
     * @param laporan objek laporan target
     * @param tindak  objek tindak lanjut yang dicatat
     * @throws IllegalArgumentException jika laporan atau tindak lanjut null
     */
    public void catatTindakLanjut(Laporan laporan, TindakLanjut tindak) {
        if (laporan == null || tindak == null) {
            throw new IllegalArgumentException("Laporan dan tindak lanjut tidak boleh null.");
        }
        laporan.tambahTindakLanjut(tindak);
    }
}
