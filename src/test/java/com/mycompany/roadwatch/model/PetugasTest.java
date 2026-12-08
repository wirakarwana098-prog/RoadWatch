package com.mycompany.roadwatch.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

/**
 * Unit test untuk alur kerja {@link Petugas} dan {@link TindakLanjut} dengan pola AAA.
 */
public class PetugasTest {

    @Test
    void testVerifikasiDanTransisiStatusHinggaSelesai() {
        // Arrange
        Petugas petugas = new Petugas("P001", "Wira", "wira", "wira123");
        Laporan laporan = new Laporan("RW-0001", "Jl. Ryacudu", "Sukarame", "berat", "awal.jpg");
        TindakLanjut tindak = new TindakLanjut("Tambal aspal", "Tim A", "20-12-2026");

        // Act
        petugas.verifikasiLaporan(laporan, true);
        petugas.catatTindakLanjut(laporan, tindak);
        petugas.ubahStatus(laporan, Laporan.STATUS_DALAM_PENANGANAN);
        tindak.tandaiSelesai("22-12-2026", "sesudah.png");
        petugas.ubahStatus(laporan, Laporan.STATUS_SELESAI);

        // Assert
        assertEquals(Laporan.STATUS_SELESAI, laporan.getStatus());
        assertEquals("22-12-2026", tindak.getTanggalSelesai());
        assertEquals("sesudah.png", tindak.getFotoSesudah());
    }

    @Test
    void testVerifikasiLaporanNonBaruMelemparException() {
        // Arrange
        Petugas petugas = new Petugas("P001", "Wira", "wira", "wira123");
        Laporan laporan = new Laporan("RW-0001", "Jl. Ryacudu", "Sukarame", "berat", "awal.jpg");
        petugas.verifikasiLaporan(laporan, false);

        // Act & Assert
        assertEquals(Laporan.STATUS_DITOLAK, laporan.getStatus());
        assertThrows(IllegalStateException.class, () -> {
            petugas.verifikasiLaporan(laporan, true);
        });
    }

    @Test
    void testTransisiStatusTidakSahMelemparException() {
        // Arrange
        Petugas petugas = new Petugas("P001", "Wira", "wira", "wira123");
        Laporan laporan = new Laporan("RW-0001", "Jl. Ryacudu", "Sukarame", "sedang", "awal.jpg");

        // Act & Assert (tidak bisa langsung dari Baru ke Selesai)
        assertThrows(IllegalStateException.class, () -> {
            petugas.ubahStatus(laporan, Laporan.STATUS_SELESAI);
        });
    }

    @Test
    void testTindakLanjutFotoTidakValidMelemparException() {
        // Arrange
        TindakLanjut tindak = new TindakLanjut("Perbaikan drainase", "Tim B", "21-12-2026");

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            tindak.tandaiSelesai("23-12-2026", "bukti.txt");
        });
    }
}
