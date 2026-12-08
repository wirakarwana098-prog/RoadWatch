# RoadWatch Lampung

Aplikasi pelaporan dan pemantauan kerusakan jalan di Kota Bandar Lampung berbasis Java 11 dan JavaFX dengan arsitektur **Model-View-Controller (MVC)**.

## Fitur Utama

- **Portal Publik**:
  - Mengirim laporan kerusakan jalan beserta tingkat kerusakan (`Ringan`, `Sedang`, `Berat`) dan nama file foto bukti.
  - Deteksi laporan ganda otomatis berdasarkan nama jalan dan kecamatan untuk menaikkan jumlah pelapor dan skor prioritas.
  - Melihat daftar peringkat prioritas (`Skor = Bobot Kerusakan x 10 + Jumlah Pelapor`) dengan filter status, kecamatan, tingkat, dan opsi pengurutan.
  - Melacak status dan riwayat tindak lanjut laporan menggunakan kode unik `RW-XXXX`.
- **Panel Petugas & Admin PUPR**:
  - Dashboard pemantauan statistik laporan dan top 5 prioritas tertinggi.
  - Verifikasi laporan baru (`Terverifikasi` atau `Ditolak`).
  - Pembaruan progres perbaikan (`Catat Tindak Lanjut` → `Dalam Penanganan` → `Tandai Selesai`).
  - Manajemen akun petugas (khusus `Admin`: tambah petugas, hapus petugas, dan reset password).
- **Mode Tampilan**: Mendukung **Mode Terang** dan **Mode Gelap** serta antarmuka CLI (`AppTerminal`).

## Struktur Arsitektur MVC

```text
src/
├── main/
│   ├── java/com/mycompany/roadwatch/
│   │   ├── AppUI.java                  # Entry point JavaFX & perakit MVC
│   │   ├── AppTerminal.java            # Antarmuka alternatif berbasis terminal (CLI)
│   │   ├── model/                      # Data & logika bisnis
│   │   │   ├── Pengguna.java
│   │   │   ├── Petugas.java
│   │   │   ├── Admin.java
│   │   │   ├── Laporan.java
│   │   │   ├── TindakLanjut.java
│   │   │   ├── SistemRoadWatch.java
│   │   │   ├── Dashboard.java
│   │   │   └── ValidasiUtil.java
│   │   ├── view/                       # Komponen & halaman GUI JavaFX
│   │   │   ├── UiComponents.java
│   │   │   ├── PublicView.java
│   │   │   └── PanelView.java
│   │   └── controller/                 # Penghubung event View & Model
│   │       ├── PublicController.java
│   │       └── PanelController.java
│   └── resources/
│       └── style.css                   # Stylesheet tema terang & gelap
└── test/
    └── java/com/mycompany/roadwatch/model/
        ├── LaporanTest.java
        ├── SistemRoadWatchTest.java
        ├── PetugasTest.java
        └── DashboardTest.java
```

## Prasyarat

- **JDK 11** atau lebih baru
- **Apache Maven 3.8+** (atau gunakan IDE seperti NetBeans, IntelliJ IDEA, atau VS Code dengan Java Extension Pack)

## Cara Menjalankan Aplikasi

### 1. Menjalankan GUI JavaFX (Utama)
```bash
mvn clean javafx:run
```

### 2. Menjalankan Mode Terminal (CLI)
Jalankan class `com.mycompany.roadwatch.AppTerminal` melalui IDE atau:
```bash
mvn clean compile exec:java -Dexec.mainClass="com.mycompany.roadwatch.AppTerminal"
```

### Akun Default (Testing)
- **Admin PUPR**: `admin` / `admin123`
- **Petugas PUPR**: `wira` / `wira123`

## Cara Menjalankan Pengujian (Unit Test)

Proyek menggunakan **JUnit 5** dengan pola *Arrange-Act-Assert (AAA)*:
```bash
mvn test
```
