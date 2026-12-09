package com.homestay.entity;

public class TaiKhoan {
    private Integer idTaiKhoan;
    private String username;
    private String password;
    private String email;
    private String trangThai;
    private Integer idVaiTro;

    public TaiKhoan() {
    }

    public TaiKhoan(Integer idTaiKhoan, String username, String password, String email,
            String trangThai, Integer idVaiTro) {
        this.idTaiKhoan = idTaiKhoan;
        this.username = username;
        this.password = password;
        this.email = email;
        this.trangThai = trangThai;
        this.idVaiTro = idVaiTro;
    }

    public Integer getIdTaiKhoan() {
        return idTaiKhoan;
    }

    public void setIdTaiKhoan(Integer idTaiKhoan) {
        this.idTaiKhoan = idTaiKhoan;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public Integer getIdVaiTro() {
        return idVaiTro;
    }

    public void setIdVaiTro(Integer idVaiTro) {
        this.idVaiTro = idVaiTro;
    }
}
