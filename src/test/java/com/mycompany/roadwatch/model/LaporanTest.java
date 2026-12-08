package com.mycompany.roadwatch.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

/**
 * Unit test untuk kelas {@link Laporan} dengan pola Arrange-Act-Assert (AAA).
 */
public class LaporanTest {

    @Test
    void testHitungSkorPrioritasNormal() {
        // Arrange
        Laporan ringan = new Laporan("RW-0001", "Jl. Mawar", "Kedaton", "ringan", "a.jpg");
        Laporan berat = new Laporan("RW-0002", "Jl. Melati", "Rajabasa", "berat", "b.png");
        berat.tambahPelapor();
        berat.tambahPelapor();

        // Act
        int skorRingan = ringan.hitungSkorPrioritas();
        int skorBerat = berat.hitungSkorPrioritas();

        // Assert
        assertEquals(11, skorRingan);
        assertEquals(33, skorBerat);
    }

    @Test
    void testCocokDenganLokasiCaseInsensitiveDanSpasi() {
        // Arrange
        Laporan laporan = new Laporan("RW-0001", "Jl. ZA Pagar Alam", "Kedaton", "sedang", "foto.jpg");

        // Act
        boolean cocok = laporan.cocokDenganLokasi("  jl. za pagar alam ", " KEDATON ");
        boolean tidakCocok = laporan.cocokDenganLokasi("Jl. Kartini", "Kedaton");

        // Assert
        assertTrue(cocok);
        assertFalse(tidakCocok);
    }

    @Test
    void testTingkatKerusakanTidakValidMelemparException() {
        // Arrange & Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            new Laporan("RW-0001", "Jl. Sudirman", "Enggal", "parah", "foto.jpg");
        });
    }

    @Test
    void testFormatFotoTidakValidMelemparException() {
        // Arrange & Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            new Laporan("RW-0001", "Jl. Sudirman", "Enggal", "berat", "dokumen.pdf");
        });
    }

    @Test
    void testStatusTidakValidMelemparException() {
        // Arrange
        Laporan laporan = new Laporan("RW-0001", "Jl. Sudirman", "Enggal", "sedang", "foto.jpeg");

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            laporan.setStatus("Status Ngawur");
        });
    }
}
