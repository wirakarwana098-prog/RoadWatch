package com.mycompany.roadwatch.model;

import java.util.ArrayList;

/**
 * Pusat manajemen data dan logika bisnis utama sistem RoadWatch Lampung.
 * Mengelola daftar laporan kerusakan jalan, daftar pengguna, autentikasi,
 * deteksi laporan ganda, serta pemeringkatan prioritas.
 */
public class SistemRoadWatch {

    private final ArrayList<Laporan> daftarLaporan;
    private final ArrayList<Pengguna> daftarPengguna;
    private int penghitungKode;

    /**
     * Menginisialisasi sistem RoadWatch beserta data awal (seed) pengguna dan laporan.
     */
    public SistemRoadWatch() {
        this.daftarLaporan = new ArrayList<>();
        this.daftarPengguna = new ArrayList<>();
        this.penghitungKode = 0;
        isiDataAwal();
    }

    private void isiDataAwal() {
        daftarPengguna.add(new Admin("A001", "Administrator", "admin", "admin123"));
        daftarPengguna.add(new Petugas("P001", "Wira Karwana", "wira", "wira123"));

        tambahLaporan("Jl. Soekarno-Hatta", "Rajabasa", "berat", "lubang1.jpg");
        tambahLaporan("Jl. ZA Pagar Alam", "Kedaton", "sedang", "lubang2.jpg");
        tambahLaporan("Jl. Teuku Umar", "Kedaton", "ringan", "lubang3.jpg");
        tambahLaporan("Jl. Imam Bonjol", "Tanjung Karang Pusat", "berat", "lubang4.jpg");
        tambahLaporan("Jl. Kartini", "Tanjung Karang Pusat", "ringan", "lubang5.jpg");
        tambahLaporan("Jl. Diponegoro", "Enggal", "sedang", "lubang6.jpg");
        tambahLaporan("Jl. Pangeran Antasari", "Kedaton", "berat", "lubang7.jpg");
        // Dua laporan berikut sengaja sama lokasinya untuk menyimulasikan akumulasi pelapor
        tambahLaporan("Jl. Soekarno-Hatta", "Rajabasa", "berat", "lubang8.jpg");
        tambahLaporan("Jl. Soekarno-Hatta", "Rajabasa", "berat", "lubang9.jpg");

        cariLaporanByKode("RW-0004").setStatus(Laporan.STATUS_TERVERIFIKASI);
        cariLaporanByKode("RW-0005").setStatus(Laporan.STATUS_SELESAI);
        cariLaporanByKode("RW-0006").setStatus(Laporan.STATUS_DALAM_PENANGANAN);
        cariLaporanByKode("RW-0007").setStatus(Laporan.STATUS_DITOLAK);
    }

    private String buatKodeLaporan() {
        penghitungKode++;
        return "RW-" + String.format("%04d", penghitungKode);
    }

    /**
     * Menghasilkan ID petugas baru secara berurutan (format P001, P002, dst.).
     *
     * @return ID petugas baru yang unik
     */
    public String buatIdPetugasBaru() {
        int maks = 0;
        for (Pengguna p : daftarPengguna) {
            String id = p.getIdPengguna();
            if (id.startsWith("P")) {
                try {
                    int angka = Integer.parseInt(id.substring(1));
                    if (angka > maks) {
                        maks = angka;
                    }
                } catch (NumberFormatException ex) {
                    // Abaikan ID berawalan P yang tidak diikuti angka murni
                }
            }
        }
        return String.format("P%03d", maks + 1);
    }

    /**
     * Mencari laporan berdasarkan kode laporan (case-insensitive).
     *
     * @param kode kode laporan yang dicari
     * @return objek {@link Laporan} jika ditemukan, atau {@code null} jika tidak ada
     */
    public Laporan cariLaporanByKode(String kode) {
        if (kode == null) {
            return null;
        }
        String bersih = kode.trim();
        for (Laporan l : daftarLaporan) {
            if (l.getKodeLaporan().equalsIgnoreCase(bersih)) {
                return l;
            }
        }
        return null;
    }

    /**
     * Mencari laporan berdasarkan kecocokan nama jalan dan kecamatan.
     *
     * @param jalan nama jalan
     * @param kec   nama kecamatan
     * @return objek {@link Laporan} jika ditemukan, atau {@code null} jika belum ada
     */
    public Laporan cariLaporanByLokasi(String jalan, String kec) {
        for (Laporan l : daftarLaporan) {
            if (l.cocokDenganLokasi(jalan, kec)) {
                return l;
            }
        }
        return null;
    }

    /**
     * Menambahkan laporan baru atau menggabungkan pelapor jika lokasi sudah pernah dilaporkan.
     *
     * @param jalan   nama jalan lokasi kerusakan
     * @param kec     nama kecamatan
     * @param tingkat tingkat kerusakan (Ringan, Sedang, atau Berat)
     * @param foto    nama file foto bukti
     * @return kode laporan baru atau kode laporan lama yang digabungkan
     * @throws IllegalArgumentException jika ada data input yang tidak valid
     */
    public String tambahLaporan(String jalan, String kec, String tingkat, String foto) {
        String jalanBersih = ValidasiUtil.wajibIsi(jalan, "Nama jalan");
        String kecBersih = ValidasiUtil.wajibIsi(kec, "Kecamatan");
        Laporan lama = cariLaporanByLokasi(jalanBersih, kecBersih);
        if (lama != null) {
            lama.tambahPelapor();
            return lama.getKodeLaporan();
        }
        String kode = buatKodeLaporan();
        Laporan baru = new Laporan(kode, jalanBersih, kecBersih, tingkat, foto);
        daftarLaporan.add(baru);
        return kode;
    }

    /**
     * Mencetak seluruh laporan secara ringkas (untuk mode CLI).
     */
    public void tampilkanSemuaLaporan() {
        if (daftarLaporan.isEmpty()) {
            System.out.println("Belum ada laporan.");
            return;
        }
        for (Laporan l : daftarLaporan) {
            l.tampilkanRingkas();
        }
    }

    /**
     * Mencetak daftar laporan dengan status tertentu (untuk mode CLI).
     *
     * @param status status laporan yang ingin ditampilkan
     */
    public void tampilkanLaporanByStatus(String status) {
        boolean ada = false;
        for (Laporan l : daftarLaporan) {
            if (l.getStatus().equals(status)) {
                l.tampilkanRingkas();
                ada = true;
            }
        }
        if (!ada) {
            System.out.println("Tidak ada laporan berstatus " + status + ".");
        }
    }

    /**
     * Mengembalikan salinan daftar laporan yang diurutkan dari skor prioritas tertinggi ke terendah.
     *
     * @return {@link ArrayList} laporan terurut berdasarkan skor prioritas menurun
     */
    public ArrayList<Laporan> urutkanPrioritas() {
        ArrayList<Laporan> salinan = new ArrayList<>(daftarLaporan);
        salinan.sort((a, b) -> Integer.compare(b.hitungSkorPrioritas(), a.hitungSkorPrioritas()));
        return salinan;
    }

    /**
     * Mencetak peringkat prioritas seluruh laporan beserta skornya (untuk mode CLI).
     */
    public void tampilkanPrioritas() {
        ArrayList<Laporan> urut = urutkanPrioritas();
        if (urut.isEmpty()) {
            System.out.println("Belum ada laporan.");
            return;
        }
        for (int i = 0; i < urut.size(); i++) {
            System.out.print((i + 1) + ". ");
            urut.get(i).tampilkanRingkas();
            System.out.println("   Skor prioritas: " + urut.get(i).hitungSkorPrioritas());
        }
    }

    /**
     * Memverifikasi login pengguna berdasarkan username dan password.
     *
     * @param user username pengguna
     * @param pass password pengguna
     * @return objek {@link Pengguna} jika valid, atau {@code null} jika gagal
     */
    public Pengguna login(String user, String pass) {
        if (user == null || pass == null) {
            return null;
        }
        for (Pengguna p : daftarPengguna) {
            if (p.login(user, pass)) {
                return p;
            }
        }
        return null;
    }

    /**
     * Mencari pengguna berdasarkan username.
     *
     * @param username username yang dicari
     * @return objek {@link Pengguna} jika ditemukan, atau {@code null} jika tidak ada
     */
    public Pengguna cariPenggunaByUsername(String username) {
        if (username == null) {
            return null;
        }
        for (Pengguna p : daftarPengguna) {
            if (p.getUsername().equals(username)) {
                return p;
            }
        }
        return null;
    }

    /**
     * Memeriksa apakah username sudah terdaftar pada sistem.
     *
     * @param user username yang akan diperiksa
     * @return {@code true} jika sudah dipakai, {@code false} jika masih tersedia
     */
    public boolean usernameSudahDipakai(String user) {
        return cariPenggunaByUsername(user) != null;
    }

    /**
     * Menambahkan akun pengguna baru ke sistem.
     *
     * @param p objek {@link Pengguna} yang akan ditambahkan
     * @throws IllegalArgumentException jika pengguna null atau username sudah dipakai
     */
    public void tambahPengguna(Pengguna p) {
        if (p == null) {
            throw new IllegalArgumentException("Pengguna tidak boleh null.");
        }
        if (usernameSudahDipakai(p.getUsername())) {
            throw new IllegalArgumentException("Username " + p.getUsername() + " sudah digunakan.");
        }
        daftarPengguna.add(p);
    }

    /**
     * Mencetak daftar seluruh pengguna/petugas ke output standar (untuk mode CLI).
     */
    public void tampilkanDaftarPetugas() {
        for (int i = 0; i < daftarPengguna.size(); i++) {
            Pengguna p = daftarPengguna.get(i);
            System.out.println((i + 1) + ". " + p.getNama() + " | " + p.getUsername()
                    + " | " + p.getPeran());
        }
    }

    /**
     * Mengambil daftar seluruh laporan pada sistem.
     *
     * @return daftar {@link Laporan}
     */
    public ArrayList<Laporan> getDaftarLaporan() {
        return daftarLaporan;
    }

    /**
     * Mengambil daftar seluruh pengguna pada sistem.
     *
     * @return daftar {@link Pengguna}
     */
    public ArrayList<Pengguna> getDaftarPengguna() {
        return daftarPengguna;
    }

    /**
     * Menghapus akun petugas berdasarkan username. Akun {@link Admin} dilindungi
     * agar tidak dapat dihapus.
     *
     * @param username username petugas yang akan dihapus
     * @return {@code true} jika berhasil dihapus, {@code false} jika tidak ditemukan atau merupakan Admin
     */
    public boolean hapusPetugas(String username) {
        if (username == null) {
            return false;
        }
        for (int i = 0; i < daftarPengguna.size(); i++) {
            Pengguna p = daftarPengguna.get(i);
            if (p.getUsername().equals(username)) {
                if (p instanceof Admin) {
                    return false;
                }
                daftarPengguna.remove(i);
                return true;
            }
        }
        return false;
    }
}
