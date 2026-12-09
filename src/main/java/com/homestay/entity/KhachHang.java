package com.homestay.entity;

public class KhachHang {
    private Integer idKhachHang;
    private String hoTen;
    private String sdt;
    private String cccd;
    private String diaChi;
    private Integer idTaiKhoan;

    public KhachHang() {
    }

    public KhachHang(Integer idKhachHang, String hoTen, String sdt, String cccd,
            String diaChi, Integer idTaiKhoan) {
        this.idKhachHang = idKhachHang;
        this.hoTen = hoTen;
        this.sdt = sdt;
        this.cccd = cccd;
        this.diaChi = diaChi;
        this.idTaiKhoan = idTaiKhoan;
    }

    public Integer getIdKhachHang() {
        return idKhachHang;
    }

    public void setIdKhachHang(Integer idKhachHang) {
        this.idKhachHang = idKhachHang;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public String getSdt() {
        return sdt;
    }

    public void setSdt(String sdt) {
        this.sdt = sdt;
    }

    public String getCccd() {
        return cccd;
    }

    public void setCccd(String cccd) {
        this.cccd = cccd;
    }

    public String getDiaChi() {
        return diaChi;
    }

    public void setDiaChi(String diaChi) {
        this.diaChi = diaChi;
    }

    public Integer getIdTaiKhoan() {
        return idTaiKhoan;
    }

    public void setIdTaiKhoan(Integer idTaiKhoan) {
        this.idTaiKhoan = idTaiKhoan;
    }
}
