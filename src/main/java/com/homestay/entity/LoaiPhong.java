package com.homestay.entity;

public class LoaiPhong {
    private Integer idLoaiPhong;
    private String tenLoai;
    private Double gia;
    private Integer sucChua;
    private String moTa;

    public LoaiPhong() {
    }

    public LoaiPhong(Integer idLoaiPhong, String tenLoai, Double gia, Integer sucChua, String moTa) {
        this.idLoaiPhong = idLoaiPhong;
        this.tenLoai = tenLoai;
        this.gia = gia;
        this.sucChua = sucChua;
        this.moTa = moTa;
    }

    public Integer getIdLoaiPhong() { return idLoaiPhong; }
    public void setIdLoaiPhong(Integer idLoaiPhong) { this.idLoaiPhong = idLoaiPhong; }
    public String getTenLoai() { return tenLoai; }
    public void setTenLoai(String tenLoai) { this.tenLoai = tenLoai; }
    public Double getGia() { return gia; }
    public void setGia(Double gia) { this.gia = gia; }
    public Integer getSucChua() { return sucChua; }
    public void setSucChua(Integer sucChua) { this.sucChua = sucChua; }
    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public static LoaiPhongBuilder builder() { return new LoaiPhongBuilder(); }

    public static class LoaiPhongBuilder {
        private Integer idLoaiPhong;
        private String tenLoai;
        private Double gia;
        private Integer sucChua;
        private String moTa;

        public LoaiPhongBuilder idLoaiPhong(Integer value) { idLoaiPhong = value; return this; }
        public LoaiPhongBuilder tenLoai(String value) { tenLoai = value; return this; }
        public LoaiPhongBuilder gia(Double value) { gia = value; return this; }
        public LoaiPhongBuilder sucChua(Integer value) { sucChua = value; return this; }
        public LoaiPhongBuilder moTa(String value) { moTa = value; return this; }

        public LoaiPhong build() {
            return new LoaiPhong(idLoaiPhong, tenLoai, gia, sucChua, moTa);
        }
    }
}
