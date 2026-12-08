package com.mycompany.roadwatch.view;

import com.mycompany.roadwatch.controller.PanelController;
import com.mycompany.roadwatch.model.Laporan;
import com.mycompany.roadwatch.model.Pengguna;
import com.mycompany.roadwatch.model.ValidasiUtil;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * View untuk panel internal Petugas dan Administrator PUPR
 * (Login, Dashboard, Cek Laporan & Verifikasi, Update Progres, dan Kelola Petugas).
 */
public class PanelView {

    private final PanelController controller;
    private final Stage stage;
    private final Consumer<Integer> navigasiPanel;
    private final Runnable refreshTampilan;
    private final BooleanSupplier statusGelap;
    private final String cssUrl;

    private String kataCek = "";
    private String statusCek = UiComponents.STATUS_FILTER[0];
    private String kodeCek = null;
    private String kodeProgres = null;
    private String usernameTerpilih = null;

    /**
     * Membuat PanelView yang terhubung ke {@link PanelController}.
     *
     * @param controller      controller panel internal
     * @param stage           stage utama aplikasi
     * @param navigasiPanel   callback perpindahan halaman panel
     * @param refreshTampilan callback untuk me-render ulang tampilan utama
     * @param statusGelap     supplier status mode gelap saat ini
     * @param cssUrl          URL file CSS aplikasi
     */
    public PanelView(PanelController controller, Stage stage, Consumer<Integer> navigasiPanel,
            Runnable refreshTampilan, BooleanSupplier statusGelap, String cssUrl) {
        this.controller = controller;
        this.stage = stage;
        this.navigasiPanel = navigasiPanel;
        this.refreshTampilan = refreshTampilan;
        this.statusGelap = statusGelap;
        this.cssUrl = cssUrl;
    }

    /**
     * Mereset seluruh state seleksi sementara saat logout atau login ulang.
     */
    public void resetSeleksi() {
        kodeCek = null;
        kodeProgres = null;
        usernameTerpilih = null;
    }

    /**
     * Membuat sidebar navigasi sesuai peran pengguna aktif.
     *
     * @param halamanAktif indeks halaman panel yang sedang aktif
     * @return {@link VBox} sidebar
     */
    public VBox buatSidebar(int halamanAktif) {
        VBox s = new VBox(6);
        s.getStyleClass().add("sidebar");
        s.setPrefWidth(230);
        s.setMinWidth(230);
        s.getChildren().add(UiComponents.teks("MENU UTAMA", "sidebar-label"));
        s.getChildren().add(tombolSidebar("Dashboard", 0, halamanAktif));
        s.getChildren().add(tombolSidebar("Cek Laporan", 1, halamanAktif));
        s.getChildren().add(tombolSidebar("Update Progres", 2, halamanAktif));
        if (controller.isAdminAktif()) {
            s.getChildren().add(tombolSidebar("Petugas", 3, halamanAktif));
        }
        return s;
    }

    private Button tombolSidebar(String isi, int tujuan, int halamanAktif) {
        Button b = new Button(isi);
        b.getStyleClass().add("sidebar-tombol");
        if (halamanAktif == tujuan) {
            b.getStyleClass().add("sidebar-aktif");
        }
        b.setOnAction(e -> navigasiPanel.accept(tujuan));
        return b;
    }

    /**
     * Merender halaman login petugas dan admin.
     *
     * @return {@link Node} halaman login
     */
    public Node buatHalamanLogin() {
        TextField user = new TextField();
        user.setPromptText("Masukkan username");
        PasswordField pass = new PasswordField();
        pass.setPromptText("Masukkan password");
        Button masuk = UiComponents.tombol("Login  →", "btn-gelap", "btn-penuh");
        masuk.setOnAction(e -> prosesLogin(user.getText(), pass.getText()));
        pass.setOnAction(e -> prosesLogin(user.getText(), pass.getText()));

        VBox kartu = new VBox(14, UiComponents.teks("Masuk ke Sistem", "judul-halaman"),
                UiComponents.teksBungkus(
                        "Silakan login menggunakan akun Administrator atau Petugas PUPR Bandar Lampung.",
                        370, "teks-sedang"),
                UiComponents.field("Username", false, user),
                UiComponents.field("Password", false, pass),
                masuk,
                UiComponents.garis(),
                UiComponents.teks("Username dan password tanyakan ke administrator.", "petunjuk"));
        kartu.getStyleClass().add("kartu");
        kartu.setMaxWidth(440);
        kartu.setMaxHeight(Region.USE_PREF_SIZE);
        StackPane tengah = new StackPane(kartu);
        tengah.setPadding(new Insets(24));
        return tengah;
    }

    private void prosesLogin(String username, String password) {
        try {
            controller.login(username, password);
            resetSeleksi();
            navigasiPanel.accept(0);
            refreshTampilan.run();
        } catch (IllegalArgumentException ex) {
            UiComponents.tampilAlert(stage, Alert.AlertType.ERROR, "Login gagal", ex.getMessage());
        }
    }

    /**
     * Merender konten halaman panel sesuai indeks halaman aktif.
     *
     * @param halaman indeks halaman (0: Dashboard, 1: Cek Laporan, 2: Update Progres, 3: Kelola Petugas)
     * @return {@link Node} halaman panel
     */
    public Node renderHalaman(int halaman) {
        switch (halaman) {
            case 1:
                return buatHalamanCekLaporan();
            case 2:
                return buatHalamanProgres();
            case 3:
                return controller.isAdminAktif() ? buatHalamanPetugas() : buatDashboardPanel();
            default:
                return buatDashboardPanel();
        }
    }

    private VBox halamanPanelDasar() {
        VBox v = new VBox(20);
        v.setPadding(new Insets(26, 32, 40, 32));
        return v;
    }

    private VBox kartuStat(String label, int nilai, String kelasAngka) {
        VBox k = new VBox(4, UiComponents.teks(label, "stat-kecil"),
                UiComponents.teks(String.valueOf(nilai), "stat-angka", kelasAngka));
        k.getStyleClass().add("kartu-stat");
        k.setMaxWidth(Double.MAX_VALUE);
        return k;
    }

    private Node buatDashboardPanel() {
        int[] stat = controller.ambilStatistikDashboard();
        GridPane kartu = new GridPane();
        kartu.setHgap(16);
        kartu.setVgap(16);
        kartu.getColumnConstraints().addAll(
                UiComponents.kolom(33.3), UiComponents.kolom(33.3), UiComponents.kolom(33.4));
        kartu.add(kartuStat("Total Laporan", stat[0], ""), 0, 0);
        kartu.add(kartuStat("Laporan Baru (Belum Verifikasi)", stat[1], "angka-ungu"), 1, 0);
        kartu.add(kartuStat("Terverifikasi", stat[2], "angka-biru"), 2, 0);
        kartu.add(kartuStat("Dalam Penanganan", stat[3], "angka-kuning"), 0, 1);
        kartu.add(kartuStat("Selesai", stat[4], "angka-hijau"), 1, 1);
        kartu.add(kartuStat("Total Akumulasi Pelapor", stat[5], ""), 2, 1);

        ArrayList<Node[]> baris = new ArrayList<>();
        for (Laporan l : controller.ambilTopPrioritasDashboard()) {
            baris.add(new Node[]{
                UiComponents.chip(l.getKodeLaporan()),
                UiComponents.teks(l.getNamaJalan(), "jalan-judul"),
                UiComponents.teks(l.getKecamatan()),
                UiComponents.badgeTingkat(l.getTingkatKerusakan()),
                UiComponents.teks(String.valueOf(l.getJumlahPelapor())),
                UiComponents.teks(String.valueOf(l.hitungSkorPrioritas()), "skor"),
                UiComponents.badgeStatus(l.getStatus())
            });
        }
        VBox tabelKartu = new VBox(12,
                new VBox(2, UiComponents.teks("Daftar Prioritas Tertinggi", "judul-kartu"),
                        UiComponents.teks("Diurutkan otomatis berdasarkan bobot kerusakan dan jumlah pelapor.", "teks-kecil")),
                UiComponents.buatTabel(
                        new String[]{"Kode", "Nama Jalan", "Kecamatan", "Tingkat", "Pelapor", "Skor", "Status"},
                        new double[]{12, 24, 17, 12, 10, 8, 17}, baris, -1, null));
        tabelKartu.getStyleClass().add("kartu-panel");

        VBox v = halamanPanelDasar();
        v.getChildren().addAll(UiComponents.judulBar("Dashboard Pemantauan",
                "Ringkasan kondisi laporan jalan rusak dan prioritas penanganan terkini."), kartu, tabelKartu);
        return v;
    }

    private Node buatHalamanCekLaporan() {
        TextField cari = new TextField(kataCek);
        cari.setPromptText("Cari kode / nama jalan...");
        cari.setPrefWidth(230);
        ComboBox<String> status = UiComponents.combo(UiComponents.STATUS_FILTER, statusCek);
        status.setMaxWidth(190);

        VBox wadahTabel = new VBox();
        wadahTabel.getStyleClass().add("kartu-panel");
        HBox.setHgrow(wadahTabel, Priority.ALWAYS);

        VBox wadahDetail = new VBox(12);
        wadahDetail.getStyleClass().add("kartu-panel");
        wadahDetail.setMinWidth(380);
        wadahDetail.setPrefWidth(380);
        wadahDetail.setMaxWidth(380);
        wadahDetail.setAlignment(Pos.TOP_LEFT);

        cari.textProperty().addListener((o, lama, baru) -> {
            kataCek = baru;
            isiCek(wadahTabel, wadahDetail);
        });
        status.setOnAction(e -> {
            statusCek = status.getValue();
            isiCek(wadahTabel, wadahDetail);
        });

        HBox ruang = new HBox(22, wadahTabel, wadahDetail);
        ruang.setAlignment(Pos.TOP_LEFT);
        isiCek(wadahTabel, wadahDetail);

        VBox v = halamanPanelDasar();
        v.getChildren().addAll(UiComponents.judulBar("Cek Laporan & Verifikasi",
                "Cari laporan berdasarkan kode atau pilih baris laporan untuk verifikasi.", cari, status), ruang);
        return v;
    }

    private void isiCek(VBox wadahTabel, VBox wadahDetail) {
        ArrayList<Laporan> data = controller.cariLaporanPanel(kataCek, statusCek);
        int terpilih = -1;
        ArrayList<Node[]> baris = new ArrayList<>();
        for (int i = 0; i < data.size(); i++) {
            Laporan l = data.get(i);
            if (l.getKodeLaporan().equals(kodeCek)) {
                terpilih = i;
            }
            VBox lokasi = new VBox(2, UiComponents.teks(l.getNamaJalan(), "jalan-judul"),
                    UiComponents.teks(l.getKecamatan(), "teks-kecil"));
            baris.add(new Node[]{
                UiComponents.chip(l.getKodeLaporan()), lokasi,
                UiComponents.badgeTingkat(l.getTingkatKerusakan()),
                UiComponents.teks(String.valueOf(l.hitungSkorPrioritas()), "skor"),
                UiComponents.badgeStatus(l.getStatus())
            });
        }
        wadahTabel.getChildren().setAll(UiComponents.buatTabel(
                new String[]{"Kode", "Jalan & Kecamatan", "Tingkat", "Skor", "Status"},
                new double[]{20, 29, 18, 9, 24}, baris, terpilih, nomor -> {
                    String kode = data.get(nomor).getKodeLaporan();
                    kodeCek = kode.equals(kodeCek) ? null : kode;
                    isiCek(wadahTabel, wadahDetail);
                }));

        tampilkanDetailCek(wadahTabel, wadahDetail);
    }

    private void tampilkanDetailCek(VBox wadahTabel, VBox wadahDetail) {
        Laporan l = kodeCek == null ? null : controller.cariLaporanByKode(kodeCek);
        if (l == null) {
            kodeCek = null;
            wadahDetail.setVisible(false);
            wadahDetail.setManaged(false);
            return;
        }
        wadahDetail.setVisible(true);
        wadahDetail.setManaged(true);
        wadahDetail.getChildren().setAll(UiComponents.buatIsiDetail(l));

        if (Laporan.STATUS_BARU.equals(l.getStatus())) {
            wadahDetail.getChildren().add(buatPanelVerifikasi(l, wadahTabel, wadahDetail));
        }
        Button kembali = UiComponents.tombol("←  Kembali", "btn-ghost", "btn-sm");
        kembali.setOnAction(e -> {
            kodeCek = null;
            isiCek(wadahTabel, wadahDetail);
        });
        wadahDetail.getChildren().addAll(UiComponents.garis(), kembali);
    }

    private VBox buatPanelVerifikasi(Laporan l, VBox wadahTabel, VBox wadahDetail) {
        Button valid = UiComponents.tombol("Verifikasi (Valid)", "btn-gelap", "btn-sm");
        valid.setMinWidth(Region.USE_PREF_SIZE);
        valid.setOnAction(e -> {
            try {
                controller.verifikasiLaporan(l, true);
                UiComponents.tampilAlert(stage, Alert.AlertType.INFORMATION, "Berhasil",
                        l.getKodeLaporan() + " berstatus " + l.getStatus() + ".");
                isiCek(wadahTabel, wadahDetail);
            } catch (RuntimeException ex) {
                UiComponents.tampilAlert(stage, Alert.AlertType.ERROR, "Gagal", ex.getMessage());
            }
        });

        Button tolak = UiComponents.tombol("Tolak Laporan", "btn-bahaya", "btn-sm");
        tolak.setMinWidth(Region.USE_PREF_SIZE);
        tolak.setOnAction(e -> {
            if (UiComponents.konfirmasi(stage, "Tolak laporan", "Tolak laporan " + l.getKodeLaporan() + "?")) {
                try {
                    controller.verifikasiLaporan(l, false);
                    UiComponents.tampilAlert(stage, Alert.AlertType.INFORMATION, "Berhasil",
                            l.getKodeLaporan() + " berstatus " + l.getStatus() + ".");
                    isiCek(wadahTabel, wadahDetail);
                } catch (RuntimeException ex) {
                    UiComponents.tampilAlert(stage, Alert.AlertType.ERROR, "Gagal", ex.getMessage());
                }
            }
        });

        VBox aksi = new VBox(8, UiComponents.teks("Verifikasi Laporan Baru", "jalan-judul"),
                UiComponents.teksMengikuti("Pastikan laporan valid sebelum masuk ke antrean tindak lanjut dinas.",
                        wadahDetail, 70, "teks-kecil"),
                new HBox(10, valid, tolak));
        aksi.getStyleClass().add("kotak-aksi");
        return aksi;
    }

    private Node buatHalamanProgres() {
        VBox wadah = new VBox(14);
        wadah.getStyleClass().add("kartu-panel");
        isiProgres(wadah);
        VBox v = halamanPanelDasar();
        v.getChildren().addAll(UiComponents.judulBar("Update Progres Perbaikan",
                "Klik baris laporan, lalu pilih tindakan di bawah tabel."), wadah);
        return v;
    }

    private void isiProgres(VBox wadah) {
        ArrayList<Laporan> data = controller.ambilLaporanProgres();
        int terpilih = -1;
        ArrayList<Node[]> baris = new ArrayList<>();
        for (int i = 0; i < data.size(); i++) {
            Laporan l = data.get(i);
            if (l.getKodeLaporan().equals(kodeProgres)) {
                terpilih = i;
            }
            baris.add(new Node[]{
                UiComponents.chip(l.getKodeLaporan()),
                UiComponents.teks(l.getNamaJalan(), "jalan-judul"),
                UiComponents.teks(l.getKecamatan()),
                UiComponents.badgeTingkat(l.getTingkatKerusakan()),
                UiComponents.badgeStatus(l.getStatus()),
                UiComponents.teks(String.valueOf(l.hitungSkorPrioritas()), "skor")
            });
        }
        wadah.getChildren().setAll(
                new VBox(2, UiComponents.teks("Laporan siap ditangani", "judul-kartu"),
                        UiComponents.teks("Menampilkan laporan berstatus Terverifikasi & Dalam Penanganan.", "teks-kecil")),
                UiComponents.buatTabel(new String[]{"Kode", "Jalan", "Kecamatan", "Tingkat", "Status", "Skor"},
                        new double[]{13, 26, 18, 13, 20, 10}, baris, terpilih, nomor -> {
                            String kode = data.get(nomor).getKodeLaporan();
                            kodeProgres = kode.equals(kodeProgres) ? null : kode;
                            isiProgres(wadah);
                        }));

        Laporan l = kodeProgres == null ? null : controller.cariLaporanByKode(kodeProgres);
        if (l == null || !(Laporan.STATUS_TERVERIFIKASI.equals(l.getStatus())
                || Laporan.STATUS_DALAM_PENANGANAN.equals(l.getStatus()))) {
            kodeProgres = null;
            return;
        }
        Button catat = UiComponents.tombol("Catat Tindak Lanjut", "btn-gelap", "btn-sm");
        catat.setOnAction(e -> bukaModalTindakLanjut(l, wadah));
        Button selesai = UiComponents.tombol("Tandai Selesai", "btn-ghost", "btn-sm");
        selesai.setOnAction(e -> bukaModalSelesai(l, wadah));
        HBox bar = new HBox(10,
                UiComponents.teks("Terpilih: " + l.getKodeLaporan() + " — " + l.getNamaJalan(), "jalan-judul"),
                UiComponents.spacer(), catat, selesai);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("bar-progres");
        wadah.getChildren().add(bar);
    }

    private void bukaModalTindakLanjut(Laporan l, VBox wadah) {
        Stage m = new Stage();
        VBox k = new VBox();
        UiComponents.siapkanKartuModal(k, m, "Catat Tindak Lanjut", "PROGRES PERBAIKAN");
        TextField catatan = new TextField();
        catatan.setPromptText("Contoh: Penambalan aspal hotmix");
        TextField pj = new TextField();
        pj.setPromptText("Contoh: Tim Lapangan PUPR");
        TextField tgl = new TextField();
        tgl.setPromptText("dd-MM-yyyy, contoh: 25-12-2026");

        Button simpan = UiComponents.tombol("Catat Tindak Lanjut", "btn-gelap", "btn-sm");
        Button batal = UiComponents.tombol("Batal", "btn-ghost", "btn-sm");
        batal.setOnAction(e -> m.close());
        simpan.setOnAction(e -> {
            try {
                controller.catatTindakLanjut(l, catatan.getText(), pj.getText(), tgl.getText());
                m.close();
                Platform.runLater(() -> {
                    isiProgres(wadah);
                    UiComponents.tampilAlert(stage, Alert.AlertType.INFORMATION, "Berhasil",
                            "Tindak lanjut " + l.getKodeLaporan() + " dicatat. Status: " + l.getStatus() + ".");
                });
            } catch (RuntimeException ex) {
                UiComponents.tampilAlert(stage, Alert.AlertType.WARNING, "Input tidak valid", ex.getMessage());
            }
        });

        k.getChildren().addAll(
                UiComponents.teks("Laporan: " + l.getKodeLaporan() + " — " + l.getNamaJalan(), "teks-sedang"),
                UiComponents.field("Catatan tindakan", false, catatan),
                UiComponents.field("Penanggung jawab", false, pj),
                UiComponents.field("Tanggal rencana", false, tgl),
                new HBox(10, simpan, batal));
        UiComponents.bukaModal(stage, m, k, statusGelap.getAsBoolean(), cssUrl);
    }

    private void bukaModalSelesai(Laporan l, VBox wadah) {
        Stage m = new Stage();
        VBox k = new VBox();
        UiComponents.siapkanKartuModal(k, m, "Tandai Selesai", "PENYELESAIAN LAPORAN");
        TextField tgl = new TextField(LocalDate.now().format(ValidasiUtil.FORMAT_TANGGAL));
        TextField foto = new TextField();
        foto.setPromptText("contoh: sesudah1.jpg");
        HBox.setHgrow(foto, Priority.ALWAYS);
        HBox barisFoto = new HBox(10, foto, UiComponents.tombolPilihFoto(foto, stage));
        barisFoto.setAlignment(Pos.CENTER);

        Button simpan = UiComponents.tombol("Tandai Selesai", "btn-gelap", "btn-sm");
        Button batal = UiComponents.tombol("Batal", "btn-ghost", "btn-sm");
        batal.setOnAction(e -> m.close());
        simpan.setOnAction(e -> {
            try {
                controller.tandaiSelesai(l, tgl.getText(), foto.getText());
                kodeProgres = null;
                m.close();
                Platform.runLater(() -> {
                    isiProgres(wadah);
                    UiComponents.tampilAlert(stage, Alert.AlertType.INFORMATION, "Berhasil",
                            "Laporan " + l.getKodeLaporan() + " ditandai Selesai.");
                });
            } catch (RuntimeException ex) {
                UiComponents.tampilAlert(stage, Alert.AlertType.WARNING, "Belum dapat diselesaikan", ex.getMessage());
            }
        });

        k.getChildren().addAll(
                UiComponents.teks("Laporan: " + l.getKodeLaporan() + " — " + l.getNamaJalan(), "teks-sedang"),
                UiComponents.field("Tanggal selesai", false, tgl),
                UiComponents.field("Foto sesudah (.jpg, .jpeg, .png)", false, barisFoto),
                new HBox(10, simpan, batal));
        UiComponents.bukaModal(stage, m, k, statusGelap.getAsBoolean(), cssUrl);
    }

    private Node buatHalamanPetugas() {
        VBox wadah = new VBox(14);
        wadah.getStyleClass().add("kartu-panel");
        Button tambah = UiComponents.tombol("+ Tambah Petugas", "btn-gelap", "btn-sm");
        tambah.setOnAction(e -> bukaModalTambahPetugas(wadah));
        isiPetugas(wadah);
        VBox v = halamanPanelDasar();
        v.getChildren().addAll(UiComponents.judulBar("Kelola Petugas",
                "Manajemen akun petugas lapangan dan administrator PUPR.", tambah), wadah);
        return v;
    }

    private void isiPetugas(VBox wadah) {
        ArrayList<Pengguna> data = controller.ambilDaftarPengguna();
        int terpilih = -1;
        ArrayList<Node[]> baris = new ArrayList<>();
        for (int i = 0; i < data.size(); i++) {
            Pengguna p = data.get(i);
            if (p.getUsername().equals(usernameTerpilih)) {
                terpilih = i;
            }
            baris.add(new Node[]{
                UiComponents.teks(p.getIdPengguna(), "jalan-judul"),
                UiComponents.teks(p.getNama()),
                UiComponents.teks(p.getUsername()),
                UiComponents.teks(p.getPeran())
            });
        }

        Button hapus = UiComponents.tombol("Hapus Petugas Terpilih", "btn-bahaya", "btn-sm");
        hapus.setOnAction(e -> prosesHapusPetugas(wadah));

        Button reset = UiComponents.tombol("Reset Password Terpilih", "btn-ghost", "btn-sm");
        reset.setOnAction(e -> {
            if (usernameTerpilih == null) {
                UiComponents.tampilAlert(stage, Alert.AlertType.WARNING, "Belum memilih",
                        "Klik salah satu baris petugas di tabel terlebih dahulu.");
                return;
            }
            bukaModalReset(controller.cariPengguna(usernameTerpilih));
        });

        HBox aksi = new HBox(10, hapus, reset);
        wadah.getChildren().setAll(UiComponents.buatTabel(
                new String[]{"ID", "Nama Lengkap", "Username", "Jabatan"},
                new double[]{14, 32, 26, 28}, baris, terpilih, nomor -> {
                    String u = data.get(nomor).getUsername();
                    usernameTerpilih = u.equals(usernameTerpilih) ? null : u;
                    isiPetugas(wadah);
                }), UiComponents.garis(), aksi);
    }

    private void prosesHapusPetugas(VBox wadah) {
        if (usernameTerpilih == null) {
            UiComponents.tampilAlert(stage, Alert.AlertType.WARNING, "Belum memilih",
                    "Klik salah satu baris petugas di tabel terlebih dahulu.");
            return;
        }
        if (!UiComponents.konfirmasi(stage, "Hapus petugas", "Hapus akun " + usernameTerpilih + "?")) {
            return;
        }
        try {
            if (controller.hapusPetugas(usernameTerpilih)) {
                usernameTerpilih = null;
                UiComponents.tampilAlert(stage, Alert.AlertType.INFORMATION, "Berhasil", "Petugas berhasil dihapus.");
            } else {
                UiComponents.tampilAlert(stage, Alert.AlertType.ERROR, "Tidak bisa dihapus",
                        "Akun administrator tidak dapat dihapus.");
            }
            isiPetugas(wadah);
        } catch (IllegalStateException ex) {
            UiComponents.tampilAlert(stage, Alert.AlertType.ERROR, "Tidak bisa dihapus", ex.getMessage());
        }
    }

    private void bukaModalTambahPetugas(VBox wadah) {
        Stage m = new Stage();
        VBox k = new VBox();
        UiComponents.siapkanKartuModal(k, m, "Tambah petugas baru", null);
        TextField id = new TextField(controller.buatIdPetugasBaru());
        id.setEditable(false);
        TextField nama = new TextField();
        nama.setPromptText("Nama lengkap petugas");
        TextField user = new TextField();
        user.setPromptText("Username login");
        PasswordField pass = new PasswordField();
        pass.setPromptText("Minimal 6 karakter");

        Button simpan = UiComponents.tombol("Tambah Petugas", "btn-gelap", "btn-sm");
        simpan.setOnAction(e -> {
            try {
                String idBaru = id.getText();
                String namaBaru = nama.getText().trim();
                controller.tambahPetugas(idBaru, namaBaru, user.getText().trim(), pass.getText());
                m.close();
                Platform.runLater(() -> {
                    isiPetugas(wadah);
                    UiComponents.tampilAlert(stage, Alert.AlertType.INFORMATION, "Berhasil",
                            "Petugas " + namaBaru + " (" + idBaru + ") berhasil ditambahkan.");
                });
            } catch (IllegalArgumentException ex) {
                UiComponents.tampilAlert(stage, Alert.AlertType.ERROR, "Gagal menambah petugas", ex.getMessage());
            }
        });

        k.getChildren().addAll(
                UiComponents.field("ID petugas (otomatis)", false, id),
                UiComponents.field("Nama", false, nama),
                UiComponents.field("Username", false, user),
                UiComponents.field("Password", false, pass),
                simpan);
        UiComponents.bukaModal(stage, m, k, statusGelap.getAsBoolean(), cssUrl);
    }

    private void bukaModalReset(Pengguna target) {
        if (target == null) {
            return;
        }
        Stage m = new Stage();
        VBox k = new VBox();
        UiComponents.siapkanKartuModal(k, m, "Reset Password Petugas", null);
        PasswordField baru = new PasswordField();
        baru.setPromptText("Minimal 6 karakter");
        Button simpan = UiComponents.tombol("Simpan Password", "btn-gelap", "btn-sm");
        Button batal = UiComponents.tombol("Batal", "btn-ghost", "btn-sm");
        batal.setOnAction(e -> m.close());
        simpan.setOnAction(e -> {
            try {
                controller.resetPassword(target, baru.getText());
                m.close();
                Platform.runLater(() -> UiComponents.tampilAlert(stage, Alert.AlertType.INFORMATION,
                        "Berhasil", "Password " + target.getUsername() + " berhasil diubah."));
            } catch (IllegalArgumentException ex) {
                UiComponents.tampilAlert(stage, Alert.AlertType.ERROR, "Gagal reset password", ex.getMessage());
            }
        });

        k.getChildren().addAll(
                UiComponents.teks("Masukkan password baru untuk " + target.getNama()
                        + " (" + target.getUsername() + ").", "teks-sedang"),
                UiComponents.field("Password baru (min. 6 karakter)", false, baru),
                new HBox(10, simpan, batal));
        UiComponents.bukaModal(stage, m, k, statusGelap.getAsBoolean(), cssUrl);
    }
}
