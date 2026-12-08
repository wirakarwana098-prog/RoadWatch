package com.mycompany.roadwatch.model;

/**
 * Merepresentasikan pengguna dasar pada sistem RoadWatch Lampung.
 */
public class Pengguna {

    private String idPengguna;
    private String nama;
    private String username;
    private String password;

    /**
     * Membuat objek Pengguna baru dengan validasi data wajib dan panjang password.
     *
     * @param idPengguna ID unik pengguna
     * @param nama       nama lengkap pengguna
     * @param username   username untuk login
     * @param password   password minimal 6 karakter
     * @throws IllegalArgumentException jika ada field kosong atau password kurang dari 6 karakter
     */
    public Pengguna(String idPengguna, String nama, String username, String password) {
        this.idPengguna = ValidasiUtil.wajibIsi(idPengguna, "ID pengguna");
        this.nama = ValidasiUtil.wajibIsi(nama, "Nama pengguna");
        this.username = ValidasiUtil.wajibIsi(username, "Username");
        setPassword(password);
    }

    /**
     * Mengembalikan nama peran pengguna.
     *
     * @return string peran pengguna
     */
    public String getPeran() {
        return "Pengguna";
    }

    /**
     * Mengambil ID pengguna.
     *
     * @return ID pengguna
     */
    public String getIdPengguna() {
        return idPengguna;
    }

    /**
     * Mengambil nama lengkap pengguna.
     *
     * @return nama lengkap
     */
    public String getNama() {
        return nama;
    }

    /**
     * Mengambil username pengguna.
     *
     * @return username login
     */
    public String getUsername() {
        return username;
    }

    /**
     * Mengambil password pengguna.
     *
     * @return password pengguna
     */
    public String getPassword() {
        return password;
    }

    /**
     * Mengubah ID pengguna.
     *
     * @param idPengguna ID pengguna baru
     * @throws IllegalArgumentException jika ID kosong
     */
    public void setIdPengguna(String idPengguna) {
        this.idPengguna = ValidasiUtil.wajibIsi(idPengguna, "ID pengguna");
    }

    /**
     * Mengubah nama lengkap pengguna.
     *
     * @param nama nama lengkap baru
     * @throws IllegalArgumentException jika nama kosong
     */
    public void setNama(String nama) {
        this.nama = ValidasiUtil.wajibIsi(nama, "Nama pengguna");
    }

    /**
     * Mengubah username pengguna.
     *
     * @param username username baru
     * @throws IllegalArgumentException jika username kosong
     */
    public void setUsername(String username) {
        this.username = ValidasiUtil.wajibIsi(username, "Username");
    }

    /**
     * Mengatur password pengguna dengan syarat panjang minimal 6 karakter.
     *
     * @param password password baru
     * @throws IllegalArgumentException jika password null atau kurang dari 6 karakter
     */
    public void setPassword(String password) {
        if (password == null || password.length() < ValidasiUtil.MIN_PANJANG_PASSWORD) {
            throw new IllegalArgumentException(
                    "Password minimal " + ValidasiUtil.MIN_PANJANG_PASSWORD + " karakter.");
        }
        this.password = password;
    }

    /**
     * Memverifikasi kecocokan username dan password untuk login.
     *
     * @param user username yang diinputkan
     * @param pass password yang diinputkan
     * @return {@code true} jika kredensial cocok, {@code false} jika tidak
     */
    public boolean login(String user, String pass) {
        if (user == null || pass == null) {
            return false;
        }
        return this.username.equals(user) && this.password.equals(pass);
    }

    /**
     * Menampilkan daftar menu CLI untuk peran Pengguna.
     */
    public void tampilkanMenu() {
        System.out.println("=== MENU PENGGUNA ===");
        System.out.println("0. Logout");
    }
}
