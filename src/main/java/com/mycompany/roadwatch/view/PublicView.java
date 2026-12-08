package com.mycompany.roadwatch.view;

import com.mycompany.roadwatch.controller.PublicController;
import com.mycompany.roadwatch.model.Laporan;
import java.util.ArrayList;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;

/**
 * View untuk seluruh halaman portal publik RoadWatch Lampung
 * (Beranda, Buat Laporan, Daftar Prioritas, dan Cek Laporan).
 */
public class PublicView {

    private static final String[] TINGKAT_FILTER = {
        "Semua Tingkat", Laporan.TINGKAT_BERAT, Laporan.TINGKAT_SEDANG, Laporan.TINGKAT_RINGAN
    };
    private static final String[] URUTAN = {
        "Prioritas Tertinggi", "Pelapor Terbanyak", "Laporan Terbaru", "Urutan Awal (ID Laporan)"
    };

    private final PublicController controller;
    private final Stage stage;
    private final Consumer<Integer> navigasiHalaman;

    private String fStatus = UiComponents.STATUS_FILTER[0];
    private String fKecamatan = "Semua Kecamatan";
    private String fTingkat = TINGKAT_FILTER[0];
    private String fUrut = URUTAN[0];
    private String kodeCekPublik = "";

    /**
     * Membuat PublicView yang terhubung ke {@link PublicController}.
     *
     * @param controller      controller portal publik
     * @param stage           stage utama aplikasi
     * @param navigasiHalaman callback perpindahan halaman publik (0: Beranda, 1: Lapor, 2: Prioritas, 3: Cek)
     */
    public PublicView(PublicController controller, Stage stage, Consumer<Integer> navigasiHalaman) {
        this.controller = controller;
        this.stage = stage;
        this.navigasiHalaman = navigasiHalaman;
    }

    /**
     * Merender halaman publik sesuai indeks halaman aktif.
     *
     * @param halaman indeks halaman (0: Beranda, 1: Lapor, 2: Prioritas, 3: Cek)
     * @return {@link Node} konten halaman
     */
    public Node renderHalaman(int halaman) {
        switch (halaman) {
            case 1:
                return buatHalamanLapor();
            case 2:
                return buatHalamanPrioritas();
            case 3:
                return buatHalamanCekPublik();
            default:
                return buatBeranda();
        }
    }

    private Node buatBeranda() {
        VBox v = new VBox();
        v.setAlignment(Pos.TOP_CENTER);
        v.getChildren().addAll(buatHero(), buatStatStrip(), buatFitur(), buatCta());
        return v;
    }

    private Node buatHero() {
        Laporan teratas = controller.ambilLaporanTeratas();

        Text t1 = new Text("Laporkan ");
        t1.getStyleClass().add("judul-hero");
        Text t2 = new Text("jalan rusak");
        t2.getStyleClass().addAll("judul-hero", "ungu");
        Text t3 = new Text(" lebih cepat.");
        t3.getStyleClass().add("judul-hero");
        TextFlow judul = new TextFlow(t1, t2, t3);
        judul.setPrefWidth(570);
        judul.setMaxWidth(570);

        Label sub = UiComponents.teksBungkus("Bantu wujudkan perjalanan yang lebih aman di Bandar Lampung. "
                + "Laporkan titik kerusakan jalan, gabungkan suara warga di lokasi yang sama, "
                + "dan pantau urutan prioritas perbaikannya secara transparan.", 470, "sub-hero");

        Button lapor = UiComponents.tombol("Lapor Sekarang  ↗", "btn-gelap");
        lapor.setOnAction(e -> navigasiHalaman.accept(1));
        Button lacak = UiComponents.tombol("Lacak Laporan  →", "btn-ghost");
        lacak.setOnAction(e -> navigasiHalaman.accept(3));
        HBox aksi = new HBox(14, lapor, lacak);
        aksi.setAlignment(Pos.CENTER_LEFT);

        VBox kiri = new VBox(22, judul, sub, aksi);
        kiri.setAlignment(Pos.CENTER_LEFT);
        kiri.setPrefWidth(580);
        kiri.setMinWidth(480);

        HBox isi = new HBox(30, kiri, buatVisualHero(teratas));
        isi.setAlignment(Pos.CENTER);
        isi.setMaxWidth(1140);
        isi.setPadding(new Insets(0, 24, 0, 24));

        HBox hero = new HBox(isi);
        hero.setAlignment(Pos.CENTER);
        hero.getStyleClass().add("hero");
        return hero;
    }

    private Label pilTingkat(String nama, String aktif) {
        if (nama.equalsIgnoreCase(aktif)) {
            return UiComponents.teks(nama, "pil", "pil-aktif");
        }
        return UiComponents.teks(nama, "pil");
    }

    private StackPane lencana(String simbol, String warna, double rotasi) {
        StackPane s = new StackPane(UiComponents.teks(simbol, "lencana-teks"));
        s.getStyleClass().addAll("lencana", warna);
        s.setMinSize(42, 42);
        s.setPrefSize(42, 42);
        s.setMaxSize(42, 42);
        s.setRotate(rotasi);
        return s;
    }

    private StackPane buatVisualHero(Laporan l) {
        String jalan = l == null ? "Belum ada laporan" : l.getNamaJalan();
        String lokasi = l == null ? "Bandar Lampung" : "Kecamatan " + l.getKecamatan() + " • Bandar Lampung";
        String tingkat = l == null ? "" : l.getTingkatKerusakan();

        double isiJalur = hitungPersenJalur(tingkat);
        Region isi = new Region();
        isi.getStyleClass().add("isi-jalur");
        StackPane jalurBar = new StackPane(isi);
        jalurBar.getStyleClass().add("jalur");
        StackPane.setAlignment(isi, Pos.CENTER_LEFT);
        isi.prefWidthProperty().bind(jalurBar.widthProperty().multiply(isiJalur));
        isi.maxWidthProperty().bind(jalurBar.widthProperty().multiply(isiJalur));

        HBox pil = new HBox(8, pilTingkat("Ringan", tingkat), pilTingkat("Sedang", tingkat),
                pilTingkat("Berat", tingkat));
        HBox atas = new HBox(UiComponents.teks("PRIORITAS TERTINGGI SAAT INI", "mini-label"),
                UiComponents.spacer(), UiComponents.teks("•••", "teks-kecil"));

        VBox utama = new VBox(8, atas, UiComponents.teks(jalan, "judul-kartu"),
                UiComponents.teks(lokasi, "teks-sedang"), new Region(),
                UiComponents.teks("Tingkat kerusakan", "mini-label"), pil, jalurBar);
        utama.getStyleClass().add("kartu-hero");
        utama.setMaxWidth(380);
        utama.setMaxHeight(Region.USE_PREF_SIZE);
        utama.setRotate(-2);

        VBox skor = buatKartuSkorHero(l);
        return susunStackHero(utama, skor);
    }

    private double hitungPersenJalur(String tingkat) {
        if (Laporan.TINGKAT_BERAT.equals(tingkat)) {
            return 0.92;
        }
        if (Laporan.TINGKAT_SEDANG.equals(tingkat)) {
            return 0.62;
        }
        return 0.34;
    }

    private VBox buatKartuSkorHero(Laporan l) {
        String skorTeks = l == null ? "-" : String.valueOf(l.hitungSkorPrioritas());
        String statusTeks = l == null ? "/ Menunggu" : "/ " + l.getStatus();
        String kodeTeks = l == null ? "-" : l.getKodeLaporan();
        HBox baris = new HBox(6, UiComponents.teks(skorTeks, "skor-besar"),
                UiComponents.teks(statusTeks, "teks-kecil"));
        baris.setAlignment(Pos.BASELINE_LEFT);
        HBox kode = new HBox(UiComponents.teks("Kode laporan", "teks-kecil"),
                UiComponents.spacer(), UiComponents.teks(kodeTeks, "jalan-judul"));
        kode.setAlignment(Pos.CENTER_LEFT);
        VBox skor = new VBox(8, UiComponents.teks("STATUS & SKOR PRIORITAS", "mini-label"),
                baris, UiComponents.garis(), kode);
        skor.getStyleClass().add("kartu-skor");
        skor.setMaxWidth(240);
        skor.setMaxHeight(Region.USE_PREF_SIZE);
        skor.setRotate(3);
        return skor;
    }

    private StackPane susunStackHero(VBox utama, VBox skor) {
        StackPane s = new StackPane(utama, skor, lencana("✦", "lencana-hijau", -8),
                lencana("≡", "lencana-ungu", 10), lencana("◎", "lencana-pink", -6));
        StackPane.setAlignment(utama, Pos.TOP_LEFT);
        StackPane.setMargin(utama, new Insets(34, 0, 0, 28));
        StackPane.setAlignment(skor, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(skor, new Insets(0, 0, 4, 0));
        StackPane.setAlignment(s.getChildren().get(2), Pos.TOP_LEFT);
        StackPane.setMargin(s.getChildren().get(2), new Insets(10, 0, 0, 10));
        StackPane.setAlignment(s.getChildren().get(3), Pos.TOP_RIGHT);
        StackPane.setMargin(s.getChildren().get(3), new Insets(0, 30, 0, 0));
        StackPane.setAlignment(s.getChildren().get(4), Pos.BOTTOM_LEFT);
        StackPane.setMargin(s.getChildren().get(4), new Insets(0, 0, 36, 0));
        s.setPrefSize(470, 350);
        s.setMinSize(470, 350);
        s.setMaxSize(470, 350);
        return s;
    }

    private Node buatStatStrip() {
        String[][] data = {
            {String.valueOf(controller.ambilTotalLaporan()), "Titik Dilaporkan"},
            {String.valueOf(controller.ambilJumlahByStatus(Laporan.STATUS_DALAM_PENANGANAN)), "Dalam Penanganan"},
            {controller.ambilPersentaseSelesai() + "%", "Tingkat Selesai"},
            {String.valueOf(controller.ambilTotalPelapor()), "Total Akumulasi Pelapor"}
        };
        HBox isi = new HBox();
        isi.setMaxWidth(1140);
        HBox.setHgrow(isi, Priority.ALWAYS);
        for (int i = 0; i < data.length; i++) {
            VBox item = new VBox(4, UiComponents.teks(data[i][0], "stat-nilai"),
                    UiComponents.teks(data[i][1], "stat-label"));
            item.setAlignment(Pos.CENTER);
            item.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(item, Priority.ALWAYS);
            isi.getChildren().add(item);
            if (i < data.length - 1) {
                Region g = new Region();
                g.getStyleClass().add("garis-tegak");
                isi.getChildren().add(g);
            }
        }
        HBox strip = new HBox(isi);
        strip.setAlignment(Pos.CENTER);
        strip.getStyleClass().add("strip-stat");
        return strip;
    }

    private VBox kartuFitur(String simbol, String warna, String judul, String isi) {
        StackPane ikon = new StackPane(UiComponents.teks(simbol, "ikon-" + warna + "-teks"));
        ikon.getStyleClass().addAll("ikon-fitur", "ikon-" + warna);
        ikon.setMinSize(44, 44);
        ikon.setPrefSize(44, 44);
        ikon.setMaxSize(44, 44);
        VBox kartu = new VBox(12);
        kartu.getStyleClass().add("kartu-fitur");
        kartu.setAlignment(Pos.TOP_LEFT);
        kartu.getChildren().addAll(new HBox(ikon), UiComponents.teks(judul, "judul-fitur"),
                UiComponents.teksMengikuti(isi, kartu, 54, "teks-sedang"));
        HBox.setHgrow(kartu, Priority.ALWAYS);
        kartu.setMaxWidth(Double.MAX_VALUE);
        kartu.setPrefWidth(10);
        return kartu;
    }

    private Node buatFitur() {
        VBox kepala = new VBox(10, UiComponents.teks("KENAPA ROADWATCH?", "eyebrow"),
                UiComponents.teksBungkus("Keunggulan sistem yang bekerja untuk jalan lebih baik.", 640, "judul-seksi"),
                UiComponents.teksBungkus("Dari laporan warga hingga penjadwalan tindak lanjut dinas, "
                        + "setiap tahap diproses terstruktur dan transparan.", 640, "deskripsi"));
        kepala.setAlignment(Pos.CENTER);
        for (Node n : kepala.getChildren()) {
            ((Label) n).setAlignment(Pos.CENTER);
            ((Label) n).setTextAlignment(TextAlignment.CENTER);
        }

        HBox kartu = new HBox(24,
                kartuFitur("◆", "ungu", "Deteksi Laporan Ganda",
                        "Otomatis menggabungkan laporan pada nama jalan dan kecamatan yang sama "
                        + "untuk menaikkan jumlah pelapor serta skor prioritas."),
                kartuFitur("◎", "biru", "Pelacakan Kode RW-XXXX",
                        "Cek status verifikasi hingga riwayat tindak lanjut perbaikan secara langsung "
                        + "menggunakan kode unik laporan Anda."),
                kartuFitur("≡", "pink", "Pemeringkatan Otomatis",
                        "Mengurutkan urgensi perbaikan berdasarkan bobot tingkat kerusakan dan "
                        + "jumlah pelapor (Skor = Bobot x 10 + Pelapor)."));

        VBox bagian = new VBox(36, kepala, kartu);
        bagian.setAlignment(Pos.TOP_CENTER);
        bagian.setMaxWidth(1140);
        bagian.setPadding(new Insets(64, 24, 40, 24));
        return bagian;
    }

    private Node buatCta() {
        Button b = UiComponents.tombol("Lapor Sekarang  ↗", "btn-putih");
        b.setOnAction(e -> navigasiHalaman.accept(1));
        Label judul = UiComponents.teksBungkus("Jalan yang lebih baik dimulai dari kepedulian kita.",
                620, "judul-seksi");
        judul.setTextAlignment(TextAlignment.CENTER);
        Label isi = UiComponents.teksBungkus("Temukan kerusakan jalan di sekitar Anda? Sampaikan lokasinya agar "
                + "informasi tersebut tercatat jelas dan diprioritaskan.", 540, "cta-teks");
        isi.setTextAlignment(TextAlignment.CENTER);
        VBox cta = new VBox(12, UiComponents.teks("MULAI DARI SATU LAPORAN", "eyebrow-terang"), judul, isi, b);
        cta.setAlignment(Pos.CENTER);
        cta.getStyleClass().add("cta");
        cta.setMaxWidth(1092);
        VBox luar = new VBox(cta);
        luar.setAlignment(Pos.TOP_CENTER);
        luar.setPadding(new Insets(20, 24, 56, 24));
        return luar;
    }

    private Node buatHalamanLapor() {
        StackPane lencanaAman = new StackPane(UiComponents.teks("✓", "ikon-aman-teks"));
        lencanaAman.getStyleClass().add("ikon-aman");
        lencanaAman.setMinSize(36, 36);
        lencanaAman.setPrefSize(36, 36);
        lencanaAman.setMaxSize(36, 36);
        HBox catatan = new HBox(14, lencanaAman, UiComponents.teksBungkus(
                "Jika titik jalan dan kecamatan sudah pernah dilaporkan warga lain, sistem otomatis "
                + "menggabungkan laporan agar prioritas penanganannya naik.", 340, "teks-sedang"));
        catatan.getStyleClass().add("catatan-info");
        catatan.setAlignment(Pos.TOP_LEFT);

        VBox kiri = new VBox(14, UiComponents.teks("BUAT LAPORAN", "eyebrow"),
                UiComponents.teksBungkus("Satu laporan, langkah nyata menuju jalan yang lebih aman.",
                        440, "judul-seksi"),
                UiComponents.teksBungkus("Isi nama jalan, kecamatan, tingkat kerusakan, dan nama file foto kondisi "
                        + "jalan di Bandar Lampung. Simpan kode RW-XXXX yang muncul setelah pengiriman.",
                        440, "deskripsi"),
                catatan);
        kiri.setPrefWidth(460);
        kiri.setMinWidth(400);
        kiri.setMaxWidth(460);

        VBox form = buatFormLapor();
        HBox isi = new HBox(50, kiri, form);
        isi.setAlignment(Pos.TOP_CENTER);
        isi.setMaxWidth(1140);
        isi.setPadding(new Insets(0, 24, 0, 24));
        HBox bagian = new HBox(isi);
        bagian.setAlignment(Pos.TOP_CENTER);
        bagian.getStyleClass().add("bagian-lapor");
        VBox v = new VBox(bagian);
        v.setFillWidth(true);
        return v;
    }

    private VBox buatFormLapor() {
        TextField jalan = new TextField();
        jalan.setPromptText("Contoh: Jl. ZA Pagar Alam");
        ComboBox<String> kec = new ComboBox<>();
        kec.getItems().addAll(UiComponents.KECAMATAN);
        kec.setPromptText("Pilih kecamatan");
        kec.setMaxWidth(Double.MAX_VALUE);
        ComboBox<String> tingkat = new ComboBox<>();
        tingkat.getItems().addAll("Ringan (Bobot 1)", "Sedang (Bobot 2)", "Berat (Bobot 3)");
        tingkat.setPromptText("Pilih tingkat");
        tingkat.setMaxWidth(Double.MAX_VALUE);
        TextField foto = new TextField();
        foto.setPromptText("contoh: lubang1.jpg");
        HBox.setHgrow(foto, Priority.ALWAYS);
        HBox barisFoto = new HBox(10, foto, UiComponents.tombolPilihFoto(foto, stage));
        barisFoto.setAlignment(Pos.CENTER);

        Button kirim = UiComponents.tombol("Kirim Laporan  →", "btn-gelap", "btn-penuh");
        kirim.setOnAction(e -> {
            try {
                String pesan = controller.kirimLaporan(
                        jalan.getText(), kec.getValue(), tingkat.getValue(), foto.getText());
                UiComponents.tampilAlert(stage, Alert.AlertType.INFORMATION, "Laporan terkirim", pesan);
                jalan.clear();
                kec.getSelectionModel().clearSelection();
                tingkat.getSelectionModel().clearSelection();
                foto.clear();
            } catch (IllegalArgumentException ex) {
                UiComponents.tampilAlert(stage, Alert.AlertType.WARNING, "Input tidak valid", ex.getMessage());
            }
        });

        HBox barisDua = new HBox(14, UiComponents.field("Kecamatan", true, kec),
                UiComponents.field("Tingkat kerusakan", true, tingkat));
        VBox form = new VBox(16, UiComponents.field("Nama jalan", true, jalan), barisDua,
                UiComponents.field("Foto bukti kerusakan", true, barisFoto),
                UiComponents.teks("* Semua kolom wajib diisi dengan lokasi yang valid di Bandar Lampung.", "petunjuk"),
                kirim);
        form.getStyleClass().add("kartu");
        form.setPrefWidth(540);
        form.setMaxWidth(560);
        form.setMaxHeight(Region.USE_PREF_SIZE);
        return form;
    }

    private Node buatHalamanPrioritas() {
        ComboBox<String> cStatus = UiComponents.combo(UiComponents.STATUS_FILTER, fStatus);
        String[] daftarKec = new String[UiComponents.KECAMATAN.length + 1];
        daftarKec[0] = "Semua Kecamatan";
        System.arraycopy(UiComponents.KECAMATAN, 0, daftarKec, 1, UiComponents.KECAMATAN.length);

        ComboBox<String> cKec = UiComponents.combo(daftarKec, fKecamatan);
        ComboBox<String> cTingkat = UiComponents.combo(TINGKAT_FILTER, fTingkat);
        ComboBox<String> cUrut = UiComponents.combo(URUTAN, fUrut);

        VBox wadah = new VBox();
        wadah.getStyleClass().add("kartu-tabel");
        UiComponents.bulatkan(wadah, 24);

        cStatus.setOnAction(e -> { fStatus = cStatus.getValue(); isiPrioritas(wadah); });
        cKec.setOnAction(e -> { fKecamatan = cKec.getValue(); isiPrioritas(wadah); });
        cTingkat.setOnAction(e -> { fTingkat = cTingkat.getValue(); isiPrioritas(wadah); });
        cUrut.setOnAction(e -> { fUrut = cUrut.getValue(); isiPrioritas(wadah); });

        HBox filter = new HBox(14,
                UiComponents.field("Status", false, cStatus),
                UiComponents.field("Kecamatan", false, cKec),
                UiComponents.field("Tingkat", false, cTingkat),
                UiComponents.field("Urutkan", false, cUrut));
        filter.getStyleClass().add("bar-filter");

        isiPrioritas(wadah);

        VBox kolomIsi = new VBox(20, UiComponents.teks("PRIORITAS YANG JELAS", "eyebrow"),
                UiComponents.teksBungkus("Peringkat prioritas & antrean penanganan jalan.", 760, "judul-seksi"),
                UiComponents.teksBungkus("Urutan dihitung otomatis berdasarkan tingkat kerusakan dan akumulasi laporan warga.",
                        760, "deskripsi"),
                filter, wadah);
        kolomIsi.setMaxWidth(1140);
        kolomIsi.setPadding(new Insets(48, 24, 64, 24));
        VBox v = new VBox(kolomIsi);
        v.setAlignment(Pos.TOP_CENTER);
        return v;
    }

    private void isiPrioritas(VBox wadah) {
        ArrayList<Laporan> data = controller.ambilDaftarPrioritas(fStatus, fKecamatan, fTingkat, fUrut);
        ArrayList<Node[]> baris = new ArrayList<>();
        for (int i = 0; i < data.size(); i++) {
            Laporan l = data.get(i);
            VBox lokasi = new VBox(2, UiComponents.teks(l.getNamaJalan(), "jalan-judul"),
                    UiComponents.teks(l.getKecamatan() + " • " + UiComponents.tanggalTeks(l), "teks-kecil"));
            Button detail = new Button("Detail");
            detail.getStyleClass().add("btn-aksi");
            final String kode = l.getKodeLaporan();
            detail.setOnAction(e -> {
                kodeCekPublik = kode;
                navigasiHalaman.accept(3);
            });
            baris.add(new Node[]{
                UiComponents.teks(String.format("%02d", i + 1), "rank"),
                UiComponents.chip(kode),
                lokasi,
                UiComponents.badgeTingkat(l.getTingkatKerusakan()),
                UiComponents.teks(l.getJumlahPelapor() + " orang"),
                UiComponents.teks(String.valueOf(l.hitungSkorPrioritas()), "skor"),
                UiComponents.badgeStatus(l.getStatus()),
                detail
            });
        }
        wadah.getChildren().setAll(UiComponents.buatTabel(
                new String[]{"Rank", "Kode", "Lokasi Jalan & Kecamatan", "Tingkat", "Pelapor", "Skor", "Status", "Aksi"},
                new double[]{6, 11, 27, 11, 11, 8, 17, 9}, baris, -1, null));
    }

    private Node buatHalamanCekPublik() {
        TextField kode = new TextField(kodeCekPublik);
        kode.setPromptText("Contoh: RW-0001");
        HBox.setHgrow(kode, Priority.ALWAYS);
        Button cek = UiComponents.tombol("Cek Kode  →", "btn-gelap");
        HBox baris = new HBox(12, kode, cek);
        baris.setAlignment(Pos.CENTER);
        VBox hasil = new VBox(14);

        cek.setOnAction(e -> tampilHasilCek(kode.getText(), hasil));
        kode.setOnAction(e -> tampilHasilCek(kode.getText(), hasil));

        VBox kartu = new VBox(14, UiComponents.teks("Masukkan kode laporan", "form-label"), baris, hasil);
        kartu.getStyleClass().add("kartu-lacak");
        kartu.setMaxWidth(700);

        VBox kepala = new VBox(10, UiComponents.teks("CEK LAPORAN", "eyebrow"),
                UiComponents.teksBungkus("Simpan kode laporan Anda.", 640, "judul-seksi"),
                UiComponents.teksBungkus("Masukkan kode laporan (format RW-XXXX) untuk memeriksa status terkini serta "
                        + "catatan tindak lanjut petugas.", 600, "deskripsi"));
        kepala.setAlignment(Pos.CENTER);
        for (Node n : kepala.getChildren()) {
            ((Label) n).setTextAlignment(TextAlignment.CENTER);
        }

        VBox bagian = new VBox(32, kepala, kartu);
        bagian.setAlignment(Pos.TOP_CENTER);
        bagian.getStyleClass().add("bagian-lacak");
        bagian.setMinHeight(560);

        if (!kodeCekPublik.isEmpty()) {
            String awal = kodeCekPublik;
            kodeCekPublik = "";
            tampilHasilCek(awal, hasil);
        }
        return bagian;
    }

    private void tampilHasilCek(String input, VBox hasil) {
        try {
            Laporan l = controller.cariLaporanPublik(input);
            hasil.getChildren().setAll(UiComponents.garis(), UiComponents.buatIsiDetail(l));
        } catch (IllegalArgumentException ex) {
            hasil.getChildren().clear();
            UiComponents.tampilAlert(stage, Alert.AlertType.WARNING, "Pencarian Laporan", ex.getMessage());
        }
    }
}
