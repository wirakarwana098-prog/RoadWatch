package com.mycompany.roadwatch.view;

import com.mycompany.roadwatch.model.Laporan;
import com.mycompany.roadwatch.model.TindakLanjut;
import com.mycompany.roadwatch.model.ValidasiUtil;
import java.io.File;
import java.util.ArrayList;
import java.util.Optional;
import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * Kumpulan komponen antarmuka JavaFX yang dapat digunakan ulang (reusable)
 * oleh {@link PublicView}, {@link PanelView}, dan {@link com.mycompany.roadwatch.AppUI}.
 */
public final class UiComponents {

    /** Daftar kecamatan resmi di Kota Bandar Lampung. */
    public static final String[] KECAMATAN = {
        "Bumi Waras", "Enggal", "Kedamaian", "Kedaton", "Kemiling", "Labuhan Ratu",
        "Langkapura", "Panjang", "Rajabasa", "Sukabumi", "Sukarame",
        "Tanjung Karang Barat", "Tanjung Karang Pusat", "Tanjung Karang Timur",
        "Tanjung Senang", "Teluk Betung Barat", "Teluk Betung Selatan",
        "Teluk Betung Timur", "Teluk Betung Utara", "Way Halim"
    };

    /** Opsi filter status laporan. */
    public static final String[] STATUS_FILTER = {
        "Semua Status", Laporan.STATUS_BARU, Laporan.STATUS_TERVERIFIKASI,
        Laporan.STATUS_DALAM_PENANGANAN, Laporan.STATUS_SELESAI, Laporan.STATUS_DITOLAK
    };

    private UiComponents() {
        // Kelas utilitas UI
    }

    /**
     * Membuat label dengan kelas CSS opsional.
     *
     * @param isi   teks label
     * @param kelas daftar nama kelas CSS
     * @return objek {@link Label}
     */
    public static Label teks(String isi, String... kelas) {
        Label l = new Label(isi);
        for (String k : kelas) {
            if (k != null && !k.isEmpty()) {
                l.getStyleClass().add(k);
            }
        }
        return l;
    }

    /**
     * Membuat label dengan pembungkus teks otomatis dan lebar maksimum tetap.
     *
     * @param isi   teks label
     * @param lebar lebar maksimum dalam piksel
     * @param kelas daftar nama kelas CSS
     * @return objek {@link Label}
     */
    public static Label teksBungkus(String isi, double lebar, String... kelas) {
        Label l = teks(isi, kelas);
        l.setWrapText(true);
        l.setMaxWidth(lebar);
        l.setMinHeight(Region.USE_PREF_SIZE);
        return l;
    }

    /**
     * Membuat label dengan lebar maksimum mengikuti lebar kontainer induk.
     *
     * @param isi    teks label
     * @param induk  kontainer induk
     * @param kurang selisih padding dalam piksel
     * @param kelas  daftar nama kelas CSS
     * @return objek {@link Label}
     */
    public static Label teksMengikuti(String isi, Region induk, double kurang, String... kelas) {
        Label l = teks(isi, kelas);
        l.setWrapText(true);
        l.setMinHeight(Region.USE_PREF_SIZE);
        l.maxWidthProperty().bind(induk.widthProperty().subtract(kurang));
        return l;
    }

    /**
     * Membuat tombol dengan gaya dasar {@code tombol} dan kelas tambahan.
     *
     * @param isi   teks tombol
     * @param kelas kelas CSS tambahan
     * @return objek {@link Button}
     */
    public static Button tombol(String isi, String... kelas) {
        Button b = new Button(isi);
        b.getStyleClass().add("tombol");
        for (String k : kelas) {
            b.getStyleClass().add(k);
        }
        return b;
    }

    /**
     * Membuat spacer horizontal fleksibel untuk {@link HBox}.
     *
     * @return {@link Region} dengan HGrow ALWAYS
     */
    public static Region spacer() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    /**
     * Membuat garis pemisah horizontal.
     *
     * @return {@link Region} dengan kelas CSS {@code garis}
     */
    public static Region garis() {
        Region r = new Region();
        r.getStyleClass().add("garis");
        return r;
    }

    /**
     * Membuat chip kode laporan.
     *
     * @param kode kode laporan
     * @return {@link Label} chip
     */
    public static Label chip(String kode) {
        return teks(kode, "chip-kode");
    }

    /**
     * Membuat badge berwarna untuk tingkat kerusakan.
     *
     * @param tingkat tingkat kerusakan
     * @return {@link Label} badge tingkat
     */
    public static Label badgeTingkat(String tingkat) {
        String kelas;
        if (Laporan.TINGKAT_BERAT.equalsIgnoreCase(tingkat)) {
            kelas = "badge-berat";
        } else if (Laporan.TINGKAT_SEDANG.equalsIgnoreCase(tingkat)) {
            kelas = "badge-sedang";
        } else {
            kelas = "badge-ringan";
        }
        return teks(tingkat, "badge", kelas);
    }

    /**
     * Membuat badge berwarna untuk status laporan.
     *
     * @param status status laporan
     * @return {@link Label} badge status
     */
    public static Label badgeStatus(String status) {
        String kelas;
        switch (status) {
            case Laporan.STATUS_BARU:
                kelas = "badge-baru";
                break;
            case Laporan.STATUS_TERVERIFIKASI:
                kelas = "badge-terverifikasi";
                break;
            case Laporan.STATUS_DALAM_PENANGANAN:
                kelas = "badge-penanganan";
                break;
            case Laporan.STATUS_SELESAI:
                kelas = "badge-selesai";
                break;
            default:
                kelas = "badge-ditolak";
        }
        return teks(status, "badge", kelas);
    }

    /**
     * Membungkus komponen input dengan label judul dan penanda wajib opsional.
     *
     * @param judul label field
     * @param wajib {@code true} untuk menampilkan tanda bintang merah
     * @param input node input
     * @return {@link VBox} field formulir
     */
    public static VBox field(String judul, boolean wajib, Node input) {
        HBox atas = new HBox(teks(judul, "form-label"));
        if (wajib) {
            atas.getChildren().add(teks(" *", "wajib"));
        }
        VBox v = new VBox(6, atas, input);
        HBox.setHgrow(v, Priority.ALWAYS);
        return v;
    }

    /**
     * Membuat ComboBox berisi daftar item dengan nilai awal terpilih.
     *
     * @param item daftar pilihan
     * @param awal nilai awal yang dipilih
     * @return {@link ComboBox}
     */
    public static ComboBox<String> combo(String[] item, String awal) {
        ComboBox<String> c = new ComboBox<>();
        c.getItems().addAll(item);
        c.setValue(awal);
        c.setMaxWidth(Double.MAX_VALUE);
        return c;
    }

    /**
     * Membuat tombol pemilih file gambar (.jpg/.jpeg/.png) yang mengisi target {@link TextField}.
     *
     * @param target TextField tujuan
     * @param stage  Stage pemilik dialog
     * @return {@link Button} pemilih foto
     */
    public static Button tombolPilihFoto(TextField target, Stage stage) {
        Button b = tombol("Pilih...", "btn-ghost", "btn-sm");
        b.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Gambar", "*.jpg", "*.jpeg", "*.png"));
            File f = fc.showOpenDialog(stage);
            if (f != null) {
                target.setText(f.getName());
            }
        });
        return b;
    }

    /**
     * Mencari window yang sedang aktif untuk menjadi pemilik dialog alert.
     *
     * @param fallbackStage stage utama sebagai cadangan
     * @return {@link Window} pemilik dialog
     */
    public static Window pemilikDialog(Stage fallbackStage) {
        Window hasil = fallbackStage;
        for (Window w : Window.getWindows()) {
            if (w.isShowing() && w.isFocused()) {
                hasil = w;
            }
        }
        return hasil;
    }

    /**
     * Menampilkan dialog peringatan atau informasi.
     *
     * @param stage stage utama aplikasi
     * @param tipe  tipe alert
     * @param judul judul dialog
     * @param pesan isi pesan dialog
     */
    public static void tampilAlert(Stage stage, Alert.AlertType tipe, String judul, String pesan) {
        Alert a = new Alert(tipe);
        a.initOwner(pemilikDialog(stage));
        a.setTitle(judul);
        a.setHeaderText(null);
        a.setContentText(pesan);
        a.showAndWait();
    }

    /**
     * Menampilkan dialog konfirmasi OK/Batal.
     *
     * @param stage stage utama aplikasi
     * @param judul judul dialog
     * @param pesan pesan konfirmasi
     * @return {@code true} jika pengguna menekan OK
     */
    public static boolean konfirmasi(Stage stage, String judul, String pesan) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.initOwner(pemilikDialog(stage));
        a.setTitle(judul);
        a.setHeaderText(null);
        a.setContentText(pesan);
        Optional<ButtonType> hasil = a.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    /**
     * Membuat konstrain kolom berdasarkan persentase lebar.
     *
     * @param persen persentase lebar kolom (0 - 100)
     * @return {@link ColumnConstraints}
     */
    public static ColumnConstraints kolom(double persen) {
        ColumnConstraints c = new ColumnConstraints();
        c.setPercentWidth(persen);
        return c;
    }

    /**
     * Membuat tabel berbasis GridPane dengan header, baris data, dan aksi klik opsional.
     *
     * @param judul    array judul kolom
     * @param lebar    array persentase lebar kolom
     * @param baris    daftar array Node untuk setiap baris
     * @param terpilih indeks baris yang sedang dipilih (-1 jika tidak ada)
     * @param klik     callback saat baris diklik (boleh null)
     * @return {@link VBox} tabel
     */
    public static VBox buatTabel(String[] judul, double[] lebar, ArrayList<Node[]> baris,
            int terpilih, Consumer<Integer> klik) {
        VBox tabel = new VBox();
        GridPane kepala = new GridPane();
        kepala.getStyleClass().add("tabel-kepala");
        for (int i = 0; i < judul.length; i++) {
            kepala.getColumnConstraints().add(kolom(lebar[i]));
            kepala.add(teks(judul[i].toUpperCase(), "tabel-judul"), i, 0);
        }
        tabel.getChildren().add(kepala);

        if (baris.isEmpty()) {
            HBox kosong = new HBox(teks("Tidak ada data untuk ditampilkan.", "tabel-kosong"));
            kosong.setAlignment(Pos.CENTER);
            tabel.getChildren().add(kosong);
            return tabel;
        }

        for (int i = 0; i < baris.size(); i++) {
            final int nomor = i;
            GridPane g = new GridPane();
            g.getStyleClass().add("baris-tabel");
            for (int c = 0; c < judul.length; c++) {
                g.getColumnConstraints().add(kolom(lebar[c]));
                HBox sel = new HBox(baris.get(i)[c]);
                sel.setAlignment(Pos.CENTER_LEFT);
                g.add(sel, c, 0);
            }
            if (i == terpilih) {
                g.getStyleClass().add("baris-terpilih");
            }
            if (klik != null) {
                g.getStyleClass().add("baris-klik");
                g.setOnMouseClicked(e -> klik.accept(nomor));
            }
            tabel.getChildren().add(g);
        }
        return tabel;
    }

    /**
     * Membulatkan sudut sebuah Region menggunakan klip Rectangle.
     *
     * @param r      region target
     * @param radius radius sudut dalam piksel
     */
    public static void bulatkan(Region r, double radius) {
        Rectangle klip = new Rectangle();
        klip.setArcWidth(radius * 2);
        klip.setArcHeight(radius * 2);
        klip.widthProperty().bind(r.widthProperty());
        klip.heightProperty().bind(r.heightProperty());
        r.setClip(klip);
    }

    /**
     * Membuat header bar untuk halaman panel internal.
     *
     * @param judul judul halaman
     * @param sub   subjudul deskriptif
     * @param kanan komponen aksi di sebelah kanan
     * @return {@link HBox} header halaman
     */
    public static HBox judulBar(String judul, String sub, Node... kanan) {
        VBox kiri = new VBox(2, teks(judul, "judul-halaman"), teks(sub, "teks-kecil"));
        HBox kananBox = new HBox(10, kanan);
        kananBox.setAlignment(Pos.CENTER_RIGHT);
        HBox bar = new HBox(16, kiri, spacer(), kananBox);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    /**
     * Memformat tanggal laporan menjadi string dd-MM-yyyy.
     *
     * @param l objek laporan
     * @return teks tanggal terformat
     */
    public static String tanggalTeks(Laporan l) {
        return l.getTanggalLaporan().format(ValidasiUtil.FORMAT_TANGGAL);
    }

    /**
     * Membuat tampilan detail lengkap sebuah laporan beserta riwayat tindak lanjutnya.
     *
     * @param l objek laporan
     * @return {@link VBox} detail laporan
     */
    public static VBox buatIsiDetail(Laporan l) {
        VBox b = new VBox(12);
        HBox atas = new HBox(10, chip(l.getKodeLaporan()), spacer(), badgeStatus(l.getStatus()));
        atas.setAlignment(Pos.CENTER_LEFT);

        GridPane g = new GridPane();
        g.setHgap(12);
        g.setVgap(12);
        g.getColumnConstraints().addAll(kolom(50), kolom(50));
        g.add(kotakDetail("Tingkat kerusakan", l.getTingkatKerusakan()), 0, 0);
        g.add(kotakDetail("Jumlah pelapor", l.getJumlahPelapor() + " orang"), 1, 0);
        g.add(kotakDetail("Skor prioritas", String.valueOf(l.hitungSkorPrioritas())), 0, 1);
        g.add(kotakDetail("Tanggal lapor", tanggalTeks(l)), 1, 1);

        VBox riwayat = new VBox(8);
        if (l.getDaftarTindakLanjut().isEmpty()) {
            riwayat.getChildren().add(teks("Belum ada riwayat tindak lanjut.", "teks-kecil"));
        } else {
            for (TindakLanjut t : l.getDaftarTindakLanjut()) {
                VBox item = new VBox(3);
                item.getStyleClass().add("timeline-item");
                item.getChildren().addAll(
                        teksMengikuti("Penanggung jawab: " + t.getPenanggungJawab(), b, 40, "jalan-judul"),
                        teksMengikuti("Catatan: " + t.getCatatan(), b, 40),
                        teksMengikuti("Rencana: " + t.getTanggalRencana() + "  •  Selesai: "
                                + t.getTanggalSelesai() + "  •  Foto sesudah: " + t.getFotoSesudah(),
                                b, 40, "teks-kecil"));
                riwayat.getChildren().add(item);
            }
        }
        b.getChildren().addAll(atas, teks(l.getNamaJalan(), "judul-kartu"),
                teks("Kecamatan " + l.getKecamatan(), "teks-sedang"), g,
                teks("Riwayat Tindak Lanjut", "jalan-judul"), riwayat);
        return b;
    }

    private static VBox kotakDetail(String judul, String isi) {
        VBox b = new VBox(2, teks(judul, "mini-label"), teks(isi, "detail-nilai"));
        b.getStyleClass().add("kotak-detail");
        return b;
    }

    /**
     * Menyiapkan header dan gaya dasar kartu modal.
     *
     * @param kartu   kontainer VBox modal
     * @param m       stage modal
     * @param judul   judul modal
     * @param eyebrow teks eyebrow opsional
     */
    public static void siapkanKartuModal(VBox kartu, Stage m, String judul, String eyebrow) {
        kartu.getStyleClass().add("modal");
        kartu.setSpacing(14);
        kartu.setPrefWidth(470);
        Button tutup = new Button("✕");
        tutup.getStyleClass().add("modal-tutup");
        tutup.setOnAction(e -> m.close());
        VBox t = new VBox(2);
        if (eyebrow != null) {
            t.getChildren().add(teks(eyebrow, "eyebrow"));
        }
        t.getChildren().add(teks(judul, "judul-halaman"));
        HBox atas = new HBox(t, spacer(), tutup);
        atas.setAlignment(Pos.TOP_LEFT);
        kartu.getChildren().add(atas);
    }

    /**
     * Menampilkan stage modal secara blocking dengan dukungan tema gelap dan CSS.
     *
     * @param owner  stage pemilik utama
     * @param m      stage modal
     * @param kartu  kontainer isi modal
     * @param gelap  apakah mode gelap aktif
     * @param cssUrl URL file CSS aplikasi
     */
    public static void bukaModal(Stage owner, Stage m, VBox kartu, boolean gelap, String cssUrl) {
        if (gelap) {
            kartu.getStyleClass().add("gelap");
        }
        Scene sc = new Scene(kartu);
        if (cssUrl != null) {
            sc.getStylesheets().add(cssUrl);
        }
        m.initOwner(owner);
        m.initModality(Modality.APPLICATION_MODAL);
        m.setTitle("RoadWatch Lampung");
        m.setScene(sc);
        m.setResizable(false);
        m.showAndWait();
    }
}
