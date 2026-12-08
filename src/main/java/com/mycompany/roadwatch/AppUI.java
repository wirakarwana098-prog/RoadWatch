package com.mycompany.roadwatch;

import com.mycompany.roadwatch.controller.PanelController;
import com.mycompany.roadwatch.controller.PublicController;
import com.mycompany.roadwatch.model.Dashboard;
import com.mycompany.roadwatch.model.Pengguna;
import com.mycompany.roadwatch.model.SistemRoadWatch;
import com.mycompany.roadwatch.view.PanelView;
import com.mycompany.roadwatch.view.PublicView;
import com.mycompany.roadwatch.view.UiComponents;
import java.net.URL;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Entry point utama aplikasi GUI JavaFX RoadWatch Lampung.
 * Merakit komponen Model, View, dan Controller sesuai arsitektur MVC.
 */
public class AppUI extends Application {

    private static final int LEBAR_AWAL = 1280;
    private static final int TINGGI_AWAL = 720;
    private static final int LEBAR_MIN = 1000;
    private static final int TINGGI_MIN = 620;

    private final BorderPane root = new BorderPane();
    private String cssUrl;
    private boolean gelap = false;
    private boolean modePanel = false;
    private int halaman = 0;

    private PanelController panelController;
    private PublicView publicView;
    private PanelView panelView;

    /**
     * Memulai siklus hidup aplikasi JavaFX dan menginisialisasi layer MVC.
     *
     * @param stage stage utama aplikasi
     */
    @Override
    public void start(Stage stage) {
        Scene scene = new Scene(root, LEBAR_AWAL, TINGGI_AWAL);
        URL css = getClass().getResource("/style.css");
        if (css != null) {
            cssUrl = css.toExternalForm();
            scene.getStylesheets().add(cssUrl);
        } else {
            System.out.println("style.css tidak ditemukan di src/main/resources");
        }

        SistemRoadWatch sistem = new SistemRoadWatch();
        Dashboard dashboard = new Dashboard(sistem);
        PublicController publicController = new PublicController(sistem, dashboard);
        panelController = new PanelController(sistem, dashboard);

        publicView = new PublicView(publicController, stage, tujuan -> {
            halaman = tujuan;
            tampilkan();
        });
        panelView = new PanelView(panelController, stage, tujuan -> {
            halaman = tujuan;
            tampilkan();
        }, this::tampilkan, () -> gelap, cssUrl);

        tampilkan();
        stage.setTitle("RoadWatch Lampung");
        stage.setMinWidth(LEBAR_MIN);
        stage.setMinHeight(TINGGI_MIN);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    /**
     * Meluncurkan aplikasi GUI JavaFX RoadWatch Lampung.
     *
     * @param args argumen baris perintah
     */
    public static void main(String[] args) {
        launch(args);
    }

    private void tampilkan() {
        root.getStyleClass().remove("gelap");
        if (gelap) {
            root.getStyleClass().add("gelap");
        }
        root.setLeft(null);
        if (!modePanel) {
            root.setTop(buatHeaderPublik());
            root.setCenter(bungkus(publicView.renderHalaman(halaman)));
        } else {
            root.setTop(buatHeaderPanel());
            if (panelController.getPenggunaAktif() == null) {
                root.setCenter(panelView.buatHalamanLogin());
            } else {
                root.setLeft(panelView.buatSidebar(halaman));
                root.setCenter(bungkus(panelView.renderHalaman(halaman)));
            }
        }
    }

    private ScrollPane bungkus(Node isi) {
        ScrollPane sp = new ScrollPane(isi);
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return sp;
    }

    private HBox buatBrand(String nama) {
        StackPane ikon = new StackPane(UiComponents.teks("◆", "brand-ikon-teks"));
        ikon.getStyleClass().add("brand-ikon");
        ikon.setMinSize(34, 34);
        ikon.setPrefSize(34, 34);
        ikon.setMaxSize(34, 34);
        HBox namaBox = new HBox(UiComponents.teks(nama, "brand-teks"), UiComponents.teks(".", "brand-titik"));
        namaBox.setAlignment(Pos.CENTER_LEFT);
        HBox brand = new HBox(10, ikon, namaBox);
        brand.setAlignment(Pos.CENTER_LEFT);
        brand.getStyleClass().add("brand");
        brand.setOnMouseClicked(e -> {
            modePanel = false;
            halaman = 0;
            tampilkan();
        });
        return brand;
    }

    private Button navTombol(String isi, int tujuan) {
        Button b = new Button(isi);
        b.getStyleClass().add("nav-tombol");
        if (halaman == tujuan) {
            b.getStyleClass().add("nav-tombol-aktif");
        }
        b.setOnAction(e -> {
            halaman = tujuan;
            tampilkan();
        });
        return b;
    }

    private Button tombolTema() {
        Button b = UiComponents.tombol(gelap ? "Mode Terang" : "Mode Gelap", "btn-ghost", "btn-sm");
        b.setOnAction(e -> {
            gelap = !gelap;
            tampilkan();
        });
        return b;
    }

    private HBox buatHeaderPublik() {
        HBox nav = new HBox(6, navTombol("Buat Laporan", 1), navTombol("Daftar Prioritas", 2),
                navTombol("Cek Laporan", 3));
        nav.setAlignment(Pos.CENTER);

        Button akses = UiComponents.tombol("Akses Petugas  ↗", "btn-gelap", "btn-sm");
        akses.setOnAction(e -> {
            modePanel = true;
            halaman = 0;
            tampilkan();
        });
        HBox kanan = new HBox(10, tombolTema(), akses);
        kanan.setAlignment(Pos.CENTER_RIGHT);

        HBox h = new HBox(buatBrand("RoadWatch"), UiComponents.spacer(), nav, UiComponents.spacer(), kanan);
        h.setAlignment(Pos.CENTER);
        h.getStyleClass().add("header");
        h.setMinHeight(72);
        h.setPrefHeight(72);
        return h;
    }

    private HBox buatHeaderPanel() {
        HBox kanan = new HBox(10);
        kanan.setAlignment(Pos.CENTER_RIGHT);
        Pengguna aktif = panelController.getPenggunaAktif();
        if (aktif != null) {
            kanan.getChildren().add(UiComponents.teks(
                    aktif.getNama() + " (" + aktif.getPeran() + ")", "identitas"));
        }
        kanan.getChildren().add(tombolTema());

        Button publik = UiComponents.tombol("Halaman Publik", "btn-ghost", "btn-sm");
        publik.setOnAction(e -> {
            modePanel = false;
            halaman = 0;
            tampilkan();
        });
        kanan.getChildren().add(publik);

        if (aktif != null) {
            Button logout = UiComponents.tombol("Logout", "btn-bahaya", "btn-sm");
            logout.setOnAction(e -> {
                panelController.logout();
                panelView.resetSeleksi();
                halaman = 0;
                tampilkan();
            });
            kanan.getChildren().add(logout);
        }

        HBox h = new HBox(buatBrand("RoadWatch Lampung"), UiComponents.spacer(), kanan);
        h.setAlignment(Pos.CENTER);
        h.getStyleClass().add("header");
        h.setMinHeight(68);
        h.setPrefHeight(68);
        return h;
    }
}
