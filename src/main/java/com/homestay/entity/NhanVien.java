package com.homestay.entity;

public class NhanVien {
    private Integer idNhanVien;
    private String hoTen;
    private String sdt;
    private String chucVu;
    private Integer idTaiKhoan;

    public Integer getIdNhanVien() { return idNhanVien; }
    public void setIdNhanVien(Integer idNhanVien) { this.idNhanVien = idNhanVien; }
    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public String getSdt() { return sdt; }
    public void setSdt(String sdt) { this.sdt = sdt; }
    public String getChucVu() { return chucVu; }
    public void setChucVu(String chucVu) { this.chucVu = chucVu; }
    public Integer getIdTaiKhoan() { return idTaiKhoan; }
    public void setIdTaiKhoan(Integer idTaiKhoan) { this.idTaiKhoan = idTaiKhoan; }
    public NhanVien() { }
    public NhanVien(Integer idNhanVien, String hoTen, String sdt, String chucVu, Integer idTaiKhoan) {
        this.idNhanVien = idNhanVien; this.hoTen = hoTen; this.sdt = sdt;
        this.chucVu = chucVu; this.idTaiKhoan = idTaiKhoan;
    }
}
