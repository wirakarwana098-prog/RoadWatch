package com.mycompany.roadwatch.controller;

import com.mycompany.roadwatch.model.Dashboard;
import com.mycompany.roadwatch.model.Laporan;
import com.mycompany.roadwatch.model.SistemRoadWatch;
import com.mycompany.roadwatch.model.ValidasiUtil;
import java.util.ArrayList;

/**
 * Controller untuk menangani seluruh alur interaksi pada portal publik:
 * pembuatan laporan baru, pemfilteran daftar prioritas, dan pelacakan kode laporan.
 */
public class PublicController {

    private final SistemRoadWatch sistem;
    private final Dashboard dashboard;

    /**
     * Membuat PublicController yang terhubung dengan model {@link SistemRoadWatch} dan {@link Dashboard}.
     *
     * @param sistem    instance sistem utama
     * @param dashboard instance dashboard statistik
     */
    public PublicController(SistemRoadWatch sistem, Dashboard dashboard) {
        this.sistem = sistem;
        this.dashboard = dashboard;
    }

    /**
     * Mengambil laporan dengan skor prioritas tertinggi saat ini.
     *
     * @return laporan prioritas teratas, atau {@code null} jika belum ada laporan
     */
    public Laporan ambilLaporanTeratas() {
        ArrayList<Laporan> urut = sistem.urutkanPrioritas();
        return urut.isEmpty() ? null : urut.get(0);
    }

    /**
     * Mengambil total titik laporan yang tercatat.
     *
     * @return jumlah laporan
     */
    public int ambilTotalLaporan() {
        return sistem.getDaftarLaporan().size();
    }

    /**
     * Mengambil jumlah laporan berdasarkan status tertentu.
     *
     * @param status status laporan
     * @return jumlah laporan pada status tersebut
     */
    public int ambilJumlahByStatus(String status) {
        return dashboard.hitungByStatus(status);
    }

    /**
     * Mengambil persentase penyelesaian laporan.
     *
     * @return persentase selesai (0 - 100)
     */
    public int ambilPersentaseSelesai() {
        return dashboard.hitungPersentaseSelesai();
    }

    /**
     * Mengambil total akumulasi pelapor dari seluruh laporan.
     *
     * @return total akumulasi pelapor
     */
    public int ambilTotalPelapor() {
        return dashboard.hitungTotalPelapor();
    }

    /**
     * Memvalidasi dan mengirim laporan baru atau menggabungkannya jika lokasi sudah ada.
     *
     * @param jalan   nama jalan
     * @param kec     nama kecamatan
     * @param tingkat teks tingkat kerusakan (misalnya "Berat (Bobot 3)" atau "Berat")
     * @param foto    nama file foto bukti
     * @return pesan hasil pengiriman laporan untuk ditampilkan ke pengguna
     * @throws IllegalArgumentException jika ada input yang tidak valid
     */
    public String kirimLaporan(String jalan, String kec, String tingkat, String foto) {
        String jalanBersih = jalan == null ? "" : jalan.trim();
        if (jalanBersih.length() < ValidasiUtil.MIN_PANJANG_NAMA_JALAN) {
            throw new IllegalArgumentException(
                    "Nama jalan wajib diisi (minimal " + ValidasiUtil.MIN_PANJANG_NAMA_JALAN + " karakter).");
        }
        if (kec == null || kec.trim().isEmpty()) {
            throw new IllegalArgumentException("Pilih kecamatan terlebih dahulu.");
        }
        if (tingkat == null || tingkat.trim().isEmpty()) {
            throw new IllegalArgumentException("Pilih tingkat kerusakan terlebih dahulu.");
        }
        String fotoBersih = foto == null ? "" : foto.trim();
        if (fotoBersih.isEmpty()) {
            throw new IllegalArgumentException("Nama file foto wajib diisi.");
        }
        if (!ValidasiUtil.formatFotoValid(fotoBersih)) {
            throw new IllegalArgumentException("Format foto harus .jpg, .jpeg, atau .png.");
        }

        boolean gabung = sistem.cariLaporanByLokasi(jalanBersih, kec) != null;
        String tingkatMurni = tingkat.split(" ")[0];
        String kode = sistem.tambahLaporan(jalanBersih, kec, tingkatMurni, fotoBersih);

        if (gabung) {
            return "Lokasi ini sudah pernah dilaporkan, laporanmu digabung dengan laporan "
                    + kode + " sehingga prioritasnya naik.\n\nSimpan kode ini untuk mengecek status.";
        }
        return "Laporan baru berhasil dikirim.\nKode laporan: " + kode
                + "\n\nSimpan kode ini untuk mengecek status.";
    }

    /**
     * Mengambil daftar laporan yang telah difilter dan diurutkan untuk tabel prioritas publik.
     *
     * @param filterStatus    status yang dipilih (atau "Semua Status")
     * @param filterKecamatan kecamatan yang dipilih (atau "Semua Kecamatan")
     * @param filterTingkat   tingkat kerusakan yang dipilih (atau "Semua Tingkat")
     * @param urutan          kriteria pengurutan
     * @return daftar laporan hasil filter dan pengurutan
     */
    public ArrayList<Laporan> ambilDaftarPrioritas(String filterStatus, String filterKecamatan,
            String filterTingkat, String urutan) {
        ArrayList<Laporan> data = new ArrayList<>();
        for (Laporan l : sistem.urutkanPrioritas()) {
            boolean cocokStatus = "Semua Status".equals(filterStatus) || l.getStatus().equals(filterStatus);
            boolean cocokKec = "Semua Kecamatan".equals(filterKecamatan) || l.getKecamatan().equals(filterKecamatan);
            boolean cocokTingkat = "Semua Tingkat".equals(filterTingkat)
                    || l.getTingkatKerusakan().equals(filterTingkat);
            if (cocokStatus && cocokKec && cocokTingkat) {
                data.add(l);
            }
        }

        if ("Pelapor Terbanyak".equals(urutan)) {
            data.sort((a, b) -> Integer.compare(b.getJumlahPelapor(), a.getJumlahPelapor()));
        } else if ("Laporan Terbaru".equals(urutan)) {
            data.sort((a, b) -> {
                int banding = b.getTanggalLaporan().compareTo(a.getTanggalLaporan());
                return banding != 0 ? banding : b.getKodeLaporan().compareTo(a.getKodeLaporan());
            });
        } else if ("Urutan Awal (ID Laporan)".equals(urutan)) {
            data.sort((a, b) -> a.getKodeLaporan().compareTo(b.getKodeLaporan()));
        }
        return data;
    }

    /**
     * Mencari laporan publik berdasarkan kode RW-XXXX dengan validasi format.
     *
     * @param inputKode kode laporan yang diinputkan pengguna
     * @return objek {@link Laporan} jika ditemukan
     * @throws IllegalArgumentException jika kode kosong, format salah, atau tidak ditemukan
     */
    public Laporan cariLaporanPublik(String inputKode) {
        String kode = inputKode == null ? "" : inputKode.trim().toUpperCase();
        if (kode.isEmpty()) {
            throw new IllegalArgumentException("Masukkan kode laporan terlebih dahulu.");
        }
        if (!kode.matches(ValidasiUtil.FORMAT_KODE_LAPORAN_REGEX)) {
            throw new IllegalArgumentException("Format kode: RW- diikuti 4 angka, contoh: RW-0001.");
        }
        Laporan l = sistem.cariLaporanByKode(kode);
        if (l == null) {
            throw new IllegalArgumentException("Laporan dengan kode " + kode + " tidak ditemukan.");
        }
        return l;
    }
}
