package com.mycompany.roadwatch.model;

import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

/**
 * Unit test untuk kelas {@link SistemRoadWatch} dengan pola Arrange-Act-Assert (AAA).
 */
public class SistemRoadWatchTest {

    @Test
    void testTambahLaporanBaruDanGabungLokasiGanda() {
        // Arrange
        SistemRoadWatch sistem = new SistemRoadWatch();
        int jumlahAwal = sistem.getDaftarLaporan().size();

        // Act
        String kodeBaru = sistem.tambahLaporan("Jl. Pramuka", "Rajabasa", "sedang", "pramuka1.jpg");
        String kodeGabung = sistem.tambahLaporan("jl. pramuka", "rajabasa", "berat", "pramuka2.png");

        // Assert
        assertEquals("RW-0008", kodeBaru);
        assertEquals(kodeBaru, kodeGabung);
        assertEquals(jumlahAwal + 1, sistem.getDaftarLaporan().size());
        assertEquals(2, sistem.cariLaporanByKode(kodeBaru).getJumlahPelapor());
    }

    @Test
    void testUrutkanPrioritasDariSkorTertinggi() {
        // Arrange
        SistemRoadWatch sistem = new SistemRoadWatch();

        // Act
        ArrayList<Laporan> urut = sistem.urutkanPrioritas();

        // Assert
        assertFalse(urut.isEmpty());
        assertEquals("RW-0001", urut.get(0).getKodeLaporan());
        assertTrue(urut.get(0).hitungSkorPrioritas() >= urut.get(1).hitungSkorPrioritas());
    }

    @Test
    void testLoginBerhasilDanGagal() {
        // Arrange
        SistemRoadWatch sistem = new SistemRoadWatch();

        // Act
        Pengguna admin = sistem.login("admin", "admin123");
        Pengguna salah = sistem.login("admin", "salah");

        // Assert
        assertNotNull(admin);
        assertEquals("Admin PUPR", admin.getPeran());
        assertNull(salah);
    }

    @Test
    void testHapusPetugasDanProteksiAdmin() {
        // Arrange
        SistemRoadWatch sistem = new SistemRoadWatch();

        // Act
        boolean hapusAdmin = sistem.hapusPetugas("admin");
        boolean hapusPetugas = sistem.hapusPetugas("wira");

        // Assert
        assertFalse(hapusAdmin);
        assertTrue(hapusPetugas);
        assertNull(sistem.cariPenggunaByUsername("wira"));
    }

    @Test
    void testTambahPenggunaUsernameDuplikatMelemparException() {
        // Arrange
        SistemRoadWatch sistem = new SistemRoadWatch();
        Petugas duplikat = new Petugas("P099", "Duplikat", "wira", "rahasia123");

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            sistem.tambahPengguna(duplikat);
        });
    }
}
