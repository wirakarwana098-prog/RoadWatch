package com.mycompany.roadwatch.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

/**
 * Unit test untuk kelas {@link Dashboard} dengan pola Arrange-Act-Assert (AAA).
 */
public class DashboardTest {

    @Test
    void testHitungStatistikAwalDashboard() {
        // Arrange
        SistemRoadWatch sistem = new SistemRoadWatch();
        Dashboard dashboard = new Dashboard(sistem);

        // Act
        int totalLaporan = sistem.getDaftarLaporan().size();
        int statusBaru = dashboard.hitungByStatus(Laporan.STATUS_BARU);
        int statusSelesai = dashboard.hitungByStatus(Laporan.STATUS_SELESAI);
        int tingkatBerat = dashboard.hitungByTingkat(Laporan.TINGKAT_BERAT);
        int totalPelapor = dashboard.hitungTotalPelapor();

        // Assert
        assertEquals(7, totalLaporan);
        assertEquals(3, statusBaru);
        assertEquals(1, statusSelesai);
        assertEquals(3, tingkatBerat);
        assertEquals(9, totalPelapor);
    }
}
