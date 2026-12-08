package com.mycompany.roadwatch.model;

/**
 * Merepresentasikan Administrator PUPR yang memiliki seluruh wewenang Petugas
 * ditambah pengelolaan akun petugas.
 */
public class Admin extends Petugas {

    /**
     * Membuat akun Administrator PUPR baru.
     *
     * @param idPengguna ID admin (misalnya A001)
     * @param nama       nama lengkap admin
     * @param username   username login
     * @param password   password minimal 6 karakter
     * @throws IllegalArgumentException jika data tidak valid
     */
    public Admin(String idPengguna, String nama, String username, String password) {
        super(idPengguna, nama, username, password);
    }

    /**
     * Mengembalikan peran administrator.
     *
     * @return {@code "Admin PUPR"}
     */
    @Override
    public String getPeran() {
        return "Admin PUPR";
    }

    /**
     * Menampilkan menu CLI khusus Admin PUPR.
     */
    @Override
    public void tampilkanMenu() {
        System.out.println("=== MENU ADMIN PUPR ===");
        tampilkanPilihanPetugas();
        System.out.println("6. Tambah petugas");
        System.out.println("7. Lihat daftar petugas");
        System.out.println("0. Logout");
    }
}
