package com.mycompany.roadwatch.controller;

import com.mycompany.roadwatch.model.Admin;
import com.mycompany.roadwatch.model.Dashboard;
import com.mycompany.roadwatch.model.Laporan;
import com.mycompany.roadwatch.model.Pengguna;
import com.mycompany.roadwatch.model.Petugas;
import com.mycompany.roadwatch.model.SistemRoadWatch;
import com.mycompany.roadwatch.model.TindakLanjut;
import com.mycompany.roadwatch.model.ValidasiUtil;
import java.util.ArrayList;

/**
 * Controller untuk menangani seluruh alur interaksi pada panel internal
 * Petugas dan Administrator PUPR (autentikasi, verifikasi, progres, dan manajemen petugas).
 */
public class PanelController {

    private static final int BATAS_TOP_DASHBOARD = 5;

    private final SistemRoadWatch sistem;
    private final Dashboard dashboard;
    private Pengguna penggunaAktif;

    /**
     * Membuat PanelController yang terhubung dengan model {@link SistemRoadWatch} dan {@link Dashboard}.
     *
     * @param sistem    instance sistem utama
     * @param dashboard instance dashboard statistik
     */
    public PanelController(SistemRoadWatch sistem, Dashboard dashboard) {
        this.sistem = sistem;
        this.dashboard = dashboard;
    }

    /**
     * Memproses login pengguna ke panel internal.
     *
     * @param username username login
     * @param password password login
     * @return objek {@link Pengguna} yang berhasil login
     * @throws IllegalArgumentException jika kredensial kosong atau salah
     */
    public Pengguna login(String username, String password) {
        String userBersih = username == null ? "" : username.trim();
        String pass = password == null ? "" : password;
        if (userBersih.isEmpty() || pass.isEmpty()) {
            throw new IllegalArgumentException("Username dan password wajib diisi.");
        }
        Pengguna p = sistem.login(userBersih, pass);
        if (p == null) {
            throw new IllegalArgumentException("Username atau password salah.");
        }
        this.penggunaAktif = p;
        return p;
    }

    /**
     * Menghapus sesi pengguna yang sedang login.
     */
    public void logout() {
        this.penggunaAktif = null;
    }

    /**
     * Mengambil pengguna yang sedang login.
     *
     * @return {@link Pengguna} aktif, atau {@code null} jika belum login
     */
    public Pengguna getPenggunaAktif() {
        return penggunaAktif;
    }

    /**
     * Memeriksa apakah pengguna aktif memiliki peran Administrator.
     *
     * @return {@code true} jika pengguna aktif adalah {@link Admin}
     */
    public boolean isAdminAktif() {
        return penggunaAktif instanceof Admin;
    }

    /**
     * Mengambil daftar top 5 laporan dengan skor prioritas tertinggi untuk dashboard panel.
     *
     * @return daftar maksimal 5 {@link Laporan}
     */
    public ArrayList<Laporan> ambilTopPrioritasDashboard() {
        ArrayList<Laporan> urut = sistem.urutkanPrioritas();
        ArrayList<Laporan> hasil = new ArrayList<>();
        for (int i = 0; i < urut.size() && i < BATAS_TOP_DASHBOARD; i++) {
            hasil.add(urut.get(i));
        }
        return hasil;
    }

    /**
     * Mengambil statistik ringkasan untuk dashboard panel.
     *
     * @return array berisi [total, baru, terverifikasi, dalamPenanganan, selesai, totalPelapor]
     */
    public int[] ambilStatistikDashboard() {
        return new int[]{
            sistem.getDaftarLaporan().size(),
            dashboard.hitungByStatus(Laporan.STATUS_BARU),
            dashboard.hitungByStatus(Laporan.STATUS_TERVERIFIKASI),
            dashboard.hitungByStatus(Laporan.STATUS_DALAM_PENANGANAN),
            dashboard.hitungByStatus(Laporan.STATUS_SELESAI),
            dashboard.hitungTotalPelapor()
        };
    }

    /**
     * Mengambil daftar laporan terfilter berdasarkan kata kunci pencarian dan status.
     *
     * @param kataKunci    kata kunci kode, nama jalan, atau kecamatan
     * @param filterStatus status yang dipilih (atau "Semua Status")
     * @return daftar {@link Laporan} yang cocok
     */
    public ArrayList<Laporan> cariLaporanPanel(String kataKunci, String filterStatus) {
        ArrayList<Laporan> hasil = new ArrayList<>();
        String kata = kataKunci == null ? "" : kataKunci.trim().toLowerCase();
        for (Laporan l : sistem.urutkanPrioritas()) {
            boolean cocokStatus = "Semua Status".equals(filterStatus) || l.getStatus().equals(filterStatus);
            boolean cocokKata = kata.isEmpty()
                    || l.getKodeLaporan().toLowerCase().contains(kata)
                    || l.getNamaJalan().toLowerCase().contains(kata)
                    || l.getKecamatan().toLowerCase().contains(kata);
            if (cocokStatus && cocokKata) {
                hasil.add(l);
            }
        }
        return hasil;
    }

    /**
     * Mencari satu laporan berdasarkan kode.
     *
     * @param kode kode laporan
     * @return objek {@link Laporan} atau {@code null}
     */
    public Laporan cariLaporanByKode(String kode) {
        return sistem.cariLaporanByKode(kode);
    }

    /**
     * Memverifikasi laporan baru oleh petugas aktif.
     *
     * @param laporan laporan yang diverifikasi
     * @param valid   {@code true} untuk menerima, {@code false} untuk menolak
     * @throws IllegalStateException jika belum login sebagai Petugas atau status bukan Baru
     */
    public void verifikasiLaporan(Laporan laporan, boolean valid) {
        pastikanPetugasAktif().verifikasiLaporan(laporan, valid);
    }

    /**
     * Mengambil daftar laporan yang siap ditindaklanjuti (Terverifikasi atau Dalam Penanganan).
     *
     * @return daftar {@link Laporan} untuk halaman Update Progres
     */
    public ArrayList<Laporan> ambilLaporanProgres() {
        ArrayList<Laporan> hasil = new ArrayList<>();
        for (Laporan l : sistem.urutkanPrioritas()) {
            if (Laporan.STATUS_TERVERIFIKASI.equals(l.getStatus())
                    || Laporan.STATUS_DALAM_PENANGANAN.equals(l.getStatus())) {
                hasil.add(l);
            }
        }
        return hasil;
    }

    /**
     * Mencatat tindak lanjut baru pada laporan dan mengubah status Terverifikasi menjadi Dalam Penanganan.
     *
     * @param laporan laporan target
     * @param catatan deskripsi tindakan perbaikan
     * @param pj      penanggung jawab lapangan
     * @param tanggal tanggal rencana (dd-MM-yyyy)
     * @throws IllegalArgumentException jika input kosong atau format tanggal tidak valid
     */
    public void catatTindakLanjut(Laporan laporan, String catatan, String pj, String tanggal) {
        String catatanBersih = ValidasiUtil.wajibIsi(catatan, "Catatan tindakan");
        String pjBersih = ValidasiUtil.wajibIsi(pj, "Penanggung jawab");
        String tglBersih = ValidasiUtil.wajibIsi(tanggal, "Tanggal rencana");
        if (!ValidasiUtil.tanggalValid(tglBersih)) {
            throw new IllegalArgumentException("Gunakan format dd-MM-yyyy dengan tanggal yang benar.");
        }
        Petugas petugas = pastikanPetugasAktif();
        petugas.catatTindakLanjut(laporan, new TindakLanjut(catatanBersih, pjBersih, tglBersih));
        if (Laporan.STATUS_TERVERIFIKASI.equals(laporan.getStatus())) {
            petugas.ubahStatus(laporan, Laporan.STATUS_DALAM_PENANGANAN);
        }
    }

    /**
     * Menandai laporan telah selesai ditangani beserta tanggal selesai dan foto bukti sesudah perbaikan.
     *
     * @param laporan laporan yang diselesaikan
     * @param tanggal tanggal selesai (dd-MM-yyyy)
     * @param foto    nama file foto sesudah (.jpg, .jpeg, atau .png)
     * @throws IllegalArgumentException jika input tidak valid
     * @throws IllegalStateException    jika laporan belum dalam penanganan atau belum punya tindak lanjut
     */
    public void tandaiSelesai(Laporan laporan, String tanggal, String foto) {
        if (!Laporan.STATUS_DALAM_PENANGANAN.equals(laporan.getStatus())
                || laporan.getDaftarTindakLanjut().isEmpty()) {
            throw new IllegalStateException(
                    "Catat tindak lanjut terlebih dahulu agar status menjadi Dalam Penanganan.");
        }
        String tglBersih = ValidasiUtil.wajibIsi(tanggal, "Tanggal selesai");
        String fotoBersih = ValidasiUtil.wajibIsi(foto, "Foto sesudah");
        if (!ValidasiUtil.tanggalValid(tglBersih)) {
            throw new IllegalArgumentException("Gunakan format dd-MM-yyyy dengan tanggal yang benar.");
        }
        if (!ValidasiUtil.formatFotoValid(fotoBersih)) {
            throw new IllegalArgumentException("Format foto harus .jpg, .jpeg, atau .png.");
        }

        ArrayList<TindakLanjut> riwayat = laporan.getDaftarTindakLanjut();
        riwayat.get(riwayat.size() - 1).tandaiSelesai(tglBersih, fotoBersih);
        pastikanPetugasAktif().ubahStatus(laporan, Laporan.STATUS_SELESAI);
    }

    /**
     * Mengambil daftar seluruh pengguna/petugas terdaftar.
     *
     * @return daftar {@link Pengguna}
     */
    public ArrayList<Pengguna> ambilDaftarPengguna() {
        return sistem.getDaftarPengguna();
    }

    /**
     * Menghasilkan ID petugas baru secara otomatis.
     *
     * @return ID petugas berikutnya
     */
    public String buatIdPetugasBaru() {
        return sistem.buatIdPetugasBaru();
    }

    /**
     * Mencari pengguna berdasarkan username.
     *
     * @param username username yang dicari
     * @return objek {@link Pengguna} atau {@code null}
     */
    public Pengguna cariPengguna(String username) {
        return sistem.cariPenggunaByUsername(username);
    }

    /**
     * Menambahkan akun petugas baru ke sistem.
     *
     * @param id       ID petugas
     * @param nama     nama lengkap
     * @param username username login
     * @param password password minimal 6 karakter
     * @throws IllegalArgumentException jika data tidak valid atau username sudah dipakai
     */
    public void tambahPetugas(String id, String nama, String username, String password) {
        Petugas baru = new Petugas(id, nama, username, password);
        sistem.tambahPengguna(baru);
    }

    /**
     * Menghapus akun petugas yang dipilih (tidak dapat menghapus diri sendiri maupun Admin).
     *
     * @param username username petugas yang akan dihapus
     * @return {@code true} jika berhasil dihapus, {@code false} jika akun Admin
     * @throws IllegalStateException jika mencoba menghapus akun yang sedang login
     */
    public boolean hapusPetugas(String username) {
        if (penggunaAktif != null && penggunaAktif.getUsername().equals(username)) {
            throw new IllegalStateException("Akun yang sedang dipakai tidak dapat dihapus.");
        }
        return sistem.hapusPetugas(username);
    }

    /**
     * Mengatur ulang password milik pengguna target.
     *
     * @param target       pengguna yang passwordnya diubah
     * @param passwordBaru password baru minimal 6 karakter
     * @throws IllegalArgumentException jika target null atau password kurang dari 6 karakter
     */
    public void resetPassword(Pengguna target, String passwordBaru) {
        if (target == null) {
            throw new IllegalArgumentException("Pengguna target tidak ditemukan.");
        }
        target.setPassword(passwordBaru);
    }

    private Petugas pastikanPetugasAktif() {
        if (!(penggunaAktif instanceof Petugas)) {
            throw new IllegalStateException("Sesi petugas tidak valid. Silakan login ulang.");
        }
        return (Petugas) penggunaAktif;
    }
}
