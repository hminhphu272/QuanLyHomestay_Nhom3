package com.homestay.entity;

public class Phong {
    private Integer idPhong;
    private String soPhong;
    private String trangThai;
    private String hinhAnh;
    private Integer idLoaiPhong;

    public Phong() {
    }

    public Phong(Integer idPhong, String soPhong, String trangThai, String hinhAnh, Integer idLoaiPhong) {
        this.idPhong = idPhong;
        this.soPhong = soPhong;
        this.trangThai = trangThai;
        this.hinhAnh = hinhAnh;
        this.idLoaiPhong = idLoaiPhong;
    }

    public Integer getIdPhong() { return idPhong; }
    public void setIdPhong(Integer idPhong) { this.idPhong = idPhong; }
    public String getSoPhong() { return soPhong; }
    public void setSoPhong(String soPhong) { this.soPhong = soPhong; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public String getHinhAnh() { return hinhAnh; }
    public void setHinhAnh(String hinhAnh) { this.hinhAnh = hinhAnh; }
    public Integer getIdLoaiPhong() { return idLoaiPhong; }
    public void setIdLoaiPhong(Integer idLoaiPhong) { this.idLoaiPhong = idLoaiPhong; }

    /** Builder tương thích với PhongDAO dùng chung của dự án. */
    public static PhongBuilder builder() { return new PhongBuilder(); }

    public static class PhongBuilder {
        private Integer idPhong;
        private String soPhong;
        private String trangThai;
        private String hinhAnh;
        private Integer idLoaiPhong;

        public PhongBuilder idPhong(Integer value) { idPhong = value; return this; }
        public PhongBuilder soPhong(String value) { soPhong = value; return this; }
        public PhongBuilder trangThai(String value) { trangThai = value; return this; }
        public PhongBuilder hinhAnh(String value) { hinhAnh = value; return this; }
        public PhongBuilder idLoaiPhong(Integer value) { idLoaiPhong = value; return this; }

        public Phong build() {
            return new Phong(idPhong, soPhong, trangThai, hinhAnh, idLoaiPhong);
        }
    }
}
