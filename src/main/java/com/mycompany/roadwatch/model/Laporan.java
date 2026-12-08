package com.mycompany.roadwatch.model;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Merepresentasikan laporan kerusakan jalan di Kota Bandar Lampung beserta
 * perhitungan skor prioritas dan riwayat tindak lanjutnya.
 */
public class Laporan {

    /** Status awal saat laporan baru dikirim oleh warga. */
    public static final String STATUS_BARU = "Baru";
    /** Status setelah laporan diverifikasi valid oleh petugas. */
    public static final String STATUS_TERVERIFIKASI = "Terverifikasi";
    /** Status saat tim lapangan mulai menangani kerusakan jalan. */
    public static final String STATUS_DALAM_PENANGANAN = "Dalam Penanganan";
    /** Status setelah perbaikan selesai dan foto bukti diunggah. */
    public static final String STATUS_SELESAI = "Selesai";
    /** Status jika laporan ditolak saat verifikasi. */
    public static final String STATUS_DITOLAK = "Ditolak";

    /** Tingkat kerusakan ringan. */
    public static final String TINGKAT_RINGAN = "Ringan";
    /** Tingkat kerusakan sedang. */
    public static final String TINGKAT_SEDANG = "Sedang";
    /** Tingkat kerusakan berat. */
    public static final String TINGKAT_BERAT = "Berat";

    private static final int BOBOT_RINGAN = 1;
    private static final int BOBOT_SEDANG = 2;
    private static final int BOBOT_BERAT = 3;
    private static final int PENGALI_SKOR_PRIORITAS = 10;

    private final String kodeLaporan;
    private final String namaJalan;
    private final String kecamatan;
    private String tingkatKerusakan;
    private String foto;
    private String status;
    private int jumlahPelapor;
    private final LocalDate tanggalLaporan;
    private final ArrayList<TindakLanjut> daftarTindakLanjut;

    /**
     * Membuat objek Laporan kerusakan jalan baru.
     *
     * @param kodeLaporan      kode unik laporan (format RW-XXXX)
     * @param namaJalan        nama jalan lokasi kerusakan
     * @param kecamatan        nama kecamatan lokasi kerusakan
     * @param tingkatKerusakan tingkat kerusakan (Ringan, Sedang, atau Berat)
     * @param foto             nama file foto bukti (.jpg, .jpeg, atau .png)
     * @throws IllegalArgumentException jika ada parameter kosong atau tidak valid
     */
    public Laporan(String kodeLaporan, String namaJalan, String kecamatan,
            String tingkatKerusakan, String foto) {
        this.kodeLaporan = ValidasiUtil.wajibIsi(kodeLaporan, "Kode laporan");
        this.namaJalan = ValidasiUtil.wajibIsi(namaJalan, "Nama jalan");
        this.kecamatan = ValidasiUtil.wajibIsi(kecamatan, "Kecamatan");
        this.status = STATUS_BARU;
        this.jumlahPelapor = 1;
        this.tanggalLaporan = LocalDate.now();
        this.daftarTindakLanjut = new ArrayList<>();
        setTingkatKerusakan(tingkatKerusakan);
        setFoto(foto);
    }

    /**
     * Mengatur tingkat kerusakan jalan.
     *
     * @param tingkatKerusakan tingkat kerusakan ("ringan", "sedang", atau "berat")
     * @throws IllegalArgumentException jika tingkat kerusakan tidak valid
     */
    public void setTingkatKerusakan(String tingkatKerusakan) {
        String tingkat = ValidasiUtil.wajibIsi(tingkatKerusakan, "Tingkat kerusakan").toLowerCase();
        switch (tingkat) {
            case "ringan":
                this.tingkatKerusakan = TINGKAT_RINGAN;
                break;
            case "sedang":
                this.tingkatKerusakan = TINGKAT_SEDANG;
                break;
            case "berat":
                this.tingkatKerusakan = TINGKAT_BERAT;
                break;
            default:
                throw new IllegalArgumentException(
                        "Tingkat kerusakan harus Ringan, Sedang, atau Berat.");
        }
    }

    /**
     * Mengatur nama file foto bukti kerusakan.
     *
     * @param foto nama file foto (.jpg, .jpeg, atau .png)
     * @throws IllegalArgumentException jika nama file kosong atau format tidak valid
     */
    public void setFoto(String foto) {
        String bersih = ValidasiUtil.wajibIsi(foto, "Nama file foto");
        if (!ValidasiUtil.formatFotoValid(bersih)) {
            throw new IllegalArgumentException("Format foto harus .jpg, .jpeg, atau .png.");
        }
        this.foto = bersih;
    }

    /**
     * Mengubah status laporan jika termasuk status resmi sistem.
     *
     * @param status status baru laporan
     * @throws IllegalArgumentException jika status tidak dikenal
     */
    public void setStatus(String status) {
        if (STATUS_BARU.equals(status)
                || STATUS_TERVERIFIKASI.equals(status)
                || STATUS_DALAM_PENANGANAN.equals(status)
                || STATUS_SELESAI.equals(status)
                || STATUS_DITOLAK.equals(status)) {
            this.status = status;
        } else {
            throw new IllegalArgumentException("Status tidak dikenal: " + status);
        }
    }

    /**
     * Menambah jumlah pelapor sebanyak 1 saat ditemukan laporan ganda di lokasi sama.
     */
    public void tambahPelapor() {
        this.jumlahPelapor++;
    }

    /**
     * Memeriksa apakah nama jalan dan kecamatan cocok dengan laporan ini (case-insensitive).
     *
     * @param jalan nama jalan yang dicari
     * @param kec   nama kecamatan yang dicari
     * @return {@code true} jika kedua field cocok, {@code false} jika tidak
     */
    public boolean cocokDenganLokasi(String jalan, String kec) {
        if (jalan == null || kec == null) {
            return false;
        }
        return this.namaJalan.equalsIgnoreCase(jalan.trim())
                && this.kecamatan.equalsIgnoreCase(kec.trim());
    }

    /**
     * Mengembalikan bobot numerik berdasarkan tingkat kerusakan.
     *
     * @return 1 untuk Ringan, 2 untuk Sedang, 3 untuk Berat, atau 0 jika tidak terdefinisi
     */
    public int bobotKerusakan() {
        switch (this.tingkatKerusakan) {
            case TINGKAT_RINGAN:
                return BOBOT_RINGAN;
            case TINGKAT_SEDANG:
                return BOBOT_SEDANG;
            case TINGKAT_BERAT:
                return BOBOT_BERAT;
            default:
                return 0;
        }
    }

    /**
     * Menghitung skor prioritas penanganan dengan rumus {@code (bobot * 10) + jumlahPelapor}.
     *
     * @return skor prioritas laporan
     */
    public int hitungSkorPrioritas() {
        return (bobotKerusakan() * PENGALI_SKOR_PRIORITAS) + this.jumlahPelapor;
    }

    /**
     * Menambahkan catatan tindak lanjut baru ke daftar riwayat laporan.
     *
     * @param tindak objek {@link TindakLanjut} yang akan ditambahkan
     * @throws IllegalArgumentException jika tindak lanjut bernilai null
     */
    public void tambahTindakLanjut(TindakLanjut tindak) {
        if (tindak == null) {
            throw new IllegalArgumentException("Tindak lanjut tidak boleh null.");
        }
        this.daftarTindakLanjut.add(tindak);
    }

    /**
     * Mengambil kode unik laporan.
     *
     * @return kode laporan
     */
    public String getKodeLaporan() {
        return kodeLaporan;
    }

    /**
     * Mengambil nama jalan lokasi kerusakan.
     *
     * @return nama jalan
     */
    public String getNamaJalan() {
        return namaJalan;
    }

    /**
     * Mengambil nama kecamatan lokasi kerusakan.
     *
     * @return nama kecamatan
     */
    public String getKecamatan() {
        return kecamatan;
    }

    /**
     * Mengambil tingkat kerusakan jalan.
     *
     * @return tingkat kerusakan
     */
    public String getTingkatKerusakan() {
        return tingkatKerusakan;
    }

    /**
     * Mengambil nama file foto bukti kerusakan.
     *
     * @return nama file foto
     */
    public String getFoto() {
        return foto;
    }

    /**
     * Mengambil status terkini laporan.
     *
     * @return status laporan
     */
    public String getStatus() {
        return status;
    }

    /**
     * Mengambil total warga yang melaporkan lokasi ini.
     *
     * @return jumlah pelapor
     */
    public int getJumlahPelapor() {
        return jumlahPelapor;
    }

    /**
     * Mengambil tanggal laporan pertama kali dibuat.
     *
     * @return tanggal laporan
     */
    public LocalDate getTanggalLaporan() {
        return tanggalLaporan;
    }

    /**
     * Mengambil daftar riwayat tindak lanjut pada laporan ini.
     *
     * @return daftar {@link TindakLanjut}
     */
    public ArrayList<TindakLanjut> getDaftarTindakLanjut() {
        return daftarTindakLanjut;
    }

    /**
     * Mencetak ringkasan laporan dalam satu baris (untuk mode CLI).
     */
    public void tampilkanRingkas() {
        System.out.println(kodeLaporan + " | " + namaJalan + " | " + kecamatan
                + " | " + tingkatKerusakan + " | " + status + " | pelapor: " + jumlahPelapor);
    }

    /**
     * Mencetak detail lengkap laporan beserta riwayat tindak lanjut (untuk mode CLI).
     */
    public void tampilkanDetail() {
        System.out.println("Kode laporan   : " + kodeLaporan);
        System.out.println("Jalan          : " + namaJalan);
        System.out.println("Kecamatan      : " + kecamatan);
        System.out.println("Tingkat        : " + tingkatKerusakan);
        System.out.println("Foto           : " + foto);
        System.out.println("Status         : " + status);
        System.out.println("Jumlah pelapor : " + jumlahPelapor);
        System.out.println("Tanggal lapor  : " + tanggalLaporan);
        if (daftarTindakLanjut.isEmpty()) {
            System.out.println("Tindak lanjut  : belum ada");
        } else {
            System.out.println("Riwayat tindak lanjut:");
            for (int i = 0; i < daftarTindakLanjut.size(); i++) {
                System.out.println("  " + (i + 1) + ".");
                daftarTindakLanjut.get(i).tampilkan();
            }
        }
    }
}
