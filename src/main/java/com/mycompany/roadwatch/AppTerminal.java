package com.mycompany.roadwatch;

import com.mycompany.roadwatch.model.Admin;
import com.mycompany.roadwatch.model.Dashboard;
import com.mycompany.roadwatch.model.Laporan;
import com.mycompany.roadwatch.model.Pengguna;
import com.mycompany.roadwatch.model.Petugas;
import com.mycompany.roadwatch.model.SistemRoadWatch;
import com.mycompany.roadwatch.model.TindakLanjut;
import com.mycompany.roadwatch.model.ValidasiUtil;
import java.util.Scanner;

/**
 * Antarmuka berbasis terminal (CLI) untuk sistem RoadWatch Lampung.
 */
public class AppTerminal {

    private static final Scanner INPUT = new Scanner(System.in);
    private static final SistemRoadWatch SISTEM = new SistemRoadWatch();
    private static final Dashboard DASHBOARD = new Dashboard(SISTEM);

    /**
     * Titik masuk utama aplikasi mode terminal.
     *
     * @param args argumen baris perintah
     */
    public static void main(String[] args) {
        menuUtama();
    }

    private static String bacaTeks(String pertanyaan) {
        String hasil = "";
        while (hasil.isEmpty()) {
            System.out.print(pertanyaan);
            hasil = INPUT.nextLine().trim();
            if (hasil.isEmpty()) {
                System.out.println("Input tidak boleh kosong.");
            }
        }
        return hasil;
    }

    private static void menuUtama() {
        boolean jalan = true;
        while (jalan) {
            System.out.println("\n=== ROADWATCH LAMPUNG ===");
            System.out.println("1. Lapor jalan rusak");
            System.out.println("2. Cek status laporan");
            System.out.println("3. Lihat daftar laporan");
            System.out.println("4. Lihat dashboard");
            System.out.println("5. Login petugas / admin");
            System.out.println("0. Keluar");
            System.out.print("Pilih: ");
            String pilihan = INPUT.nextLine().trim();
            switch (pilihan) {
                case "1":
                    menuLapor();
                    break;
                case "2":
                    menuCekStatus();
                    break;
                case "3":
                    SISTEM.tampilkanSemuaLaporan();
                    break;
                case "4":
                    DASHBOARD.tampilkan();
                    break;
                case "5":
                    menuLogin();
                    break;
                case "0":
                    jalan = false;
                    System.out.println("Terima kasih.");
                    break;
                default:
                    System.out.println("Pilihan tidak valid.");
            }
        }
    }

    private static void menuLapor() {
        System.out.println("\n--- Lapor jalan rusak ---");
        System.out.println("Tips: cek dulu menu 3 agar tidak melapor dobel.");
        String jalan = bacaTeks("Nama jalan        : ");
        String kec = bacaTeks("Kecamatan         : ");

        String tingkat = bacaTeks("Tingkat (ringan/sedang/berat): ").toLowerCase();
        while (!tingkat.equals("ringan") && !tingkat.equals("sedang") && !tingkat.equals("berat")) {
            System.out.println("Pilihan harus ringan, sedang, atau berat.");
            tingkat = bacaTeks("Tingkat (ringan/sedang/berat): ").toLowerCase();
        }

        String foto = bacaTeks("Nama file foto (.jpg/.png): ");
        while (!ValidasiUtil.formatFotoValid(foto)) {
            System.out.println("Foto harus berakhiran .jpg, .jpeg, atau .png.");
            foto = bacaTeks("Nama file foto (.jpg/.png): ");
        }

        try {
            boolean sudahAda = SISTEM.cariLaporanByLokasi(jalan, kec) != null;
            String kode = SISTEM.tambahLaporan(jalan, kec, tingkat, foto);
            if (sudahAda) {
                System.out.println("Lokasi ini sudah pernah dilaporkan. Jumlah pelapor ditambah.");
            } else {
                System.out.println("Laporan diterima.");
            }
            System.out.println("Kode laporan Anda: " + kode);
            System.out.println("Simpan kode ini untuk mengecek status laporan.");
        } catch (IllegalArgumentException ex) {
            System.out.println("Gagal menyimpan laporan: " + ex.getMessage());
        }
    }

    private static void menuCekStatus() {
        String kode = bacaTeks("Masukkan kode laporan: ");
        Laporan l = SISTEM.cariLaporanByKode(kode);
        if (l == null) {
            System.out.println("Kode tidak ditemukan.");
        } else {
            l.tampilkanDetail();
        }
    }

    private static void menuLogin() {
        String user = bacaTeks("Username: ");
        String pass = bacaTeks("Password: ");
        Pengguna p = SISTEM.login(user, pass);
        if (p == null) {
            System.out.println("Login gagal. Username atau password salah.");
        } else if (!(p instanceof Petugas)) {
            System.out.println("Akun ini tidak punya akses petugas.");
        } else {
            System.out.println("Selamat datang, " + p.getNama() + " (" + p.getPeran() + ")");
            menuPetugas(p);
        }
    }

    private static void menuPetugas(Pengguna p) {
        Petugas petugas = (Petugas) p;
        boolean aktif = true;
        while (aktif) {
            System.out.println();
            p.tampilkanMenu();
            System.out.print("Pilih: ");
            String pilihan = INPUT.nextLine().trim();
            switch (pilihan) {
                case "1":
                    SISTEM.tampilkanLaporanByStatus(Laporan.STATUS_BARU);
                    break;
                case "2":
                    prosesVerifikasi(petugas);
                    break;
                case "3":
                    prosesUbahStatus(petugas);
                    break;
                case "4":
                    prosesTindakLanjut(petugas);
                    break;
                case "5":
                    SISTEM.tampilkanPrioritas();
                    break;
                case "6":
                    if (p instanceof Admin) {
                        prosesTambahPetugas();
                    } else {
                        System.out.println("Menu ini khusus admin.");
                    }
                    break;
                case "7":
                    if (p instanceof Admin) {
                        SISTEM.tampilkanDaftarPetugas();
                    } else {
                        System.out.println("Menu ini khusus admin.");
                    }
                    break;
                case "0":
                    aktif = false;
                    System.out.println("Anda telah logout.");
                    break;
                default:
                    System.out.println("Pilihan tidak valid.");
            }
        }
    }

    private static void prosesVerifikasi(Petugas petugas) {
        Laporan l = SISTEM.cariLaporanByKode(bacaTeks("Kode laporan: "));
        if (l == null) {
            System.out.println("Kode tidak ditemukan.");
            return;
        }
        l.tampilkanDetail();
        String jawab = bacaTeks("Laporan valid? (y/n): ");
        boolean valid = jawab.equalsIgnoreCase("y");
        try {
            petugas.verifikasiLaporan(l, valid);
            System.out.println("Laporan " + l.getKodeLaporan() + " berstatus " + l.getStatus() + ".");
        } catch (RuntimeException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private static void prosesTindakLanjut(Petugas petugas) {
        Laporan l = SISTEM.cariLaporanByKode(bacaTeks("Kode laporan: "));
        if (l == null) {
            System.out.println("Kode tidak ditemukan.");
            return;
        }
        String catatan = bacaTeks("Catatan tindakan: ");
        String pj = bacaTeks("Penanggung jawab: ");
        String tgl = bacaTeks("Tanggal rencana (dd-MM-yyyy): ");
        while (!ValidasiUtil.tanggalValid(tgl)) {
            System.out.println("Format tanggal tidak valid (gunakan dd-MM-yyyy).");
            tgl = bacaTeks("Tanggal rencana (dd-MM-yyyy): ");
        }
        try {
            petugas.catatTindakLanjut(l, new TindakLanjut(catatan, pj, tgl));
            if (Laporan.STATUS_TERVERIFIKASI.equals(l.getStatus())) {
                petugas.ubahStatus(l, Laporan.STATUS_DALAM_PENANGANAN);
            }
            System.out.println("Tindak lanjut dicatat. Status: " + l.getStatus() + ".");
        } catch (RuntimeException ex) {
            System.out.println("Gagal mencatat tindak lanjut: " + ex.getMessage());
        }
    }

    private static void prosesUbahStatus(Petugas petugas) {
        Laporan l = SISTEM.cariLaporanByKode(bacaTeks("Kode laporan: "));
        if (l == null) {
            System.out.println("Kode tidak ditemukan.");
            return;
        }
        System.out.println("Status sekarang: " + l.getStatus());
        System.out.println("1. Dalam Penanganan");
        System.out.println("2. Selesai");
        String pilih = bacaTeks("Ubah ke: ");
        switch (pilih) {
            case "1":
                try {
                    petugas.ubahStatus(l, Laporan.STATUS_DALAM_PENANGANAN);
                    System.out.println("Status diubah menjadi " + l.getStatus() + ".");
                } catch (RuntimeException ex) {
                    System.out.println(ex.getMessage());
                }
                break;
            case "2":
                prosesSelesai(petugas, l);
                break;
            default:
                System.out.println("Pilihan tidak valid.");
        }
    }

    private static void prosesSelesai(Petugas petugas, Laporan l) {
        if (!Laporan.STATUS_DALAM_PENANGANAN.equals(l.getStatus())) {
            System.out.println("Status Selesai hanya dari Dalam Penanganan.");
            return;
        }
        if (l.getDaftarTindakLanjut().isEmpty()) {
            System.out.println("Catat tindak lanjut dulu (menu 4).");
            return;
        }
        String tgl = bacaTeks("Tanggal selesai (dd-MM-yyyy): ");
        while (!ValidasiUtil.tanggalValid(tgl)) {
            System.out.println("Format tanggal tidak valid (gunakan dd-MM-yyyy).");
            tgl = bacaTeks("Tanggal selesai (dd-MM-yyyy): ");
        }
        String foto = bacaTeks("Foto sesudah (.jpg/.png): ");
        while (!ValidasiUtil.formatFotoValid(foto)) {
            System.out.println("Foto harus berakhiran .jpg, .jpeg, atau .png.");
            foto = bacaTeks("Foto sesudah (.jpg/.png): ");
        }
        try {
            int terakhir = l.getDaftarTindakLanjut().size() - 1;
            l.getDaftarTindakLanjut().get(terakhir).tandaiSelesai(tgl, foto);
            petugas.ubahStatus(l, Laporan.STATUS_SELESAI);
            System.out.println("Status diubah menjadi Selesai.");
        } catch (RuntimeException ex) {
            System.out.println("Gagal menyelesaikan laporan: " + ex.getMessage());
        }
    }

    private static void prosesTambahPetugas() {
        String user = bacaTeks("Username petugas baru: ");
        if (SISTEM.usernameSudahDipakai(user)) {
            System.out.println("Username sudah dipakai.");
            return;
        }
        String id = bacaTeks("ID petugas: ");
        String nama = bacaTeks("Nama petugas: ");
        String pass = bacaTeks("Password (min 6 karakter): ");
        while (pass.length() < ValidasiUtil.MIN_PANJANG_PASSWORD) {
            System.out.println("Password minimal " + ValidasiUtil.MIN_PANJANG_PASSWORD + " karakter.");
            pass = bacaTeks("Password (min 6 karakter): ");
        }
        try {
            SISTEM.tambahPengguna(new Petugas(id, nama, user, pass));
            System.out.println("Petugas ditambahkan.");
        } catch (IllegalArgumentException ex) {
            System.out.println("Gagal menambah petugas: " + ex.getMessage());
        }
    }
}
