package com.homestay.controller;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.homestay.dao.DanhGiaDAO;
import com.homestay.dao.DatPhongDAO;
import com.homestay.dao.DichVuDAO;
import com.homestay.dao.HoaDonDAO;
import com.homestay.dao.KhachHangDAO;
import com.homestay.dao.LoaiPhongDAO;
import com.homestay.dao.NhanVienDAO;
import com.homestay.dao.PhongDAO;
import com.homestay.dao.TaiKhoanDAO;
import com.homestay.dao.ThanhToanDAO;
import com.homestay.entity.DanhGia;
import com.homestay.entity.DatPhong;
import com.homestay.entity.HoaDon;
import com.homestay.entity.KhachHang;
import com.homestay.entity.LoaiPhong;
import com.homestay.entity.Phong;
import com.homestay.entity.TaiKhoan;
import com.homestay.entity.ThanhToan;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Trang tổng quan hệ thống dành cho Admin (/manager/dashboard).
 */
@WebServlet("/manager/dashboard")
public class DashboardServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/views/manager/dashboard.jsp";

    private final PhongDAO phongDAO = new PhongDAO();
    private final LoaiPhongDAO loaiPhongDAO = new LoaiPhongDAO();
    private final DatPhongDAO datPhongDAO = new DatPhongDAO();
    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();
    private final ThanhToanDAO thanhToanDAO = new ThanhToanDAO();
    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
    private final NhanVienDAO nhanVienDAO = new NhanVienDAO();
    private final KhachHangDAO khachHangDAO = new KhachHangDAO();
    private final DichVuDAO dichVuDAO = new DichVuDAO();
    private final DanhGiaDAO danhGiaDAO = new DanhGiaDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 1. Thống kê phòng & hạng phòng
        List<Phong> listPhong = phongDAO.findAll();
        List<LoaiPhong> listLoaiPhong = loaiPhongDAO.findAll();
        int phongTrong = 0;
        int phongDangO = 0;
        int phongBaoTri = 0;
        Map<Integer, Phong> mapPhong = new LinkedHashMap<>();
        for (Phong p : listPhong) {
            mapPhong.put(p.getIdPhong(), p);
            if ("Đang ở".equalsIgnoreCase(p.getTrangThai())) {
                phongDangO++;
            } else if ("Bảo trì".equalsIgnoreCase(p.getTrangThai())) {
                phongBaoTri++;
            } else {
                phongTrong++;
            }
        }

        Map<Integer, LoaiPhong> mapLoaiPhong = new LinkedHashMap<>();
        for (LoaiPhong lp : listLoaiPhong) {
            mapLoaiPhong.put(lp.getIdLoaiPhong(), lp);
        }

        int totalPhong = listPhong.size();
        int tyLeLapDay = totalPhong > 0 ? Math.round((phongDangO * 100f) / totalPhong) : 0;

        // 2. Thống kê đơn đặt phòng
        List<DatPhong> listDatPhong = datPhongDAO.findAll();
        int donDaDat = 0;
        int donDangO = 0;
        int donDaTra = 0;
        int donDaHuy = 0;
        for (DatPhong dp : listDatPhong) {
            if ("Đã đặt".equalsIgnoreCase(dp.getTrangThai())) {
                donDaDat++;
            } else if ("Đã nhận phòng".equalsIgnoreCase(dp.getTrangThai())) {
                donDangO++;
            } else if ("Đã trả phòng".equalsIgnoreCase(dp.getTrangThai())) {
                donDaTra++;
            } else if ("Đã hủy".equalsIgnoreCase(dp.getTrangThai())) {
                donDaHuy++;
            }
        }
        int recentLimit = Math.min(6, listDatPhong.size());
        List<DatPhong> recentBookings = listDatPhong.subList(0, recentLimit);

        // 3. Thống kê hóa đơn & tổng doanh thu đã thu (bỏ hóa đơn đã hủy)
        List<HoaDon> listHoaDon = hoaDonDAO.findAll();
        Map<Integer, HoaDon> mapHoaDon = new LinkedHashMap<>();
        int hoaDonChuaDu = 0;
        for (HoaDon hd : listHoaDon) {
            mapHoaDon.put(hd.getIdHoaDon(), hd);
            if (!"Đã thanh toán".equalsIgnoreCase(hd.getTrangThai())
                    && !"Đã hủy".equalsIgnoreCase(hd.getTrangThai())) {
                hoaDonChuaDu++;
            }
        }

        double tongDoanhThu = 0;
        for (ThanhToan tt : thanhToanDAO.findAll()) {
            HoaDon hd = mapHoaDon.get(tt.getIdHoaDon());
            if (hd != null && !"Đã hủy".equalsIgnoreCase(hd.getTrangThai())) {
                tongDoanhThu += tt.getSoTien() != null ? tt.getSoTien() : 0;
            }
        }

        // 4. Thống kê tài khoản, nhân sự, khách hàng & đánh giá
        List<TaiKhoan> listTaiKhoan = taiKhoanDAO.findAll();
        int taiKhoanHoatDong = 0;
        int taiKhoanBiKhoa = 0;
        for (TaiKhoan tk : listTaiKhoan) {
            if ("Hoạt động".equalsIgnoreCase(tk.getTrangThai())) {
                taiKhoanHoatDong++;
            } else {
                taiKhoanBiKhoa++;
            }
        }

        List<KhachHang> listKhachHang = khachHangDAO.findAll();
        Map<Integer, KhachHang> mapKhachHang = new LinkedHashMap<>();
        for (KhachHang kh : listKhachHang) {
            mapKhachHang.put(kh.getIdKhachHang(), kh);
        }

        List<DanhGia> listDanhGia = danhGiaDAO.findAll();
        double tongSao = 0;
        for (DanhGia dg : listDanhGia) {
            tongSao += dg.getSoSaoPhong() != null ? dg.getSoSaoPhong() : 0;
        }
        double diemTrungBinh = listDanhGia.isEmpty() ? 0 : (tongSao / listDanhGia.size());

        req.setAttribute("totalPhong", totalPhong);
        req.setAttribute("phongTrong", phongTrong);
        req.setAttribute("phongDangO", phongDangO);
        req.setAttribute("phongBaoTri", phongBaoTri);
        req.setAttribute("tyLeLapDay", tyLeLapDay);
        req.setAttribute("totalLoaiPhong", listLoaiPhong.size());

        req.setAttribute("totalDatPhong", listDatPhong.size());
        req.setAttribute("donDaDat", donDaDat);
        req.setAttribute("donDangO", donDangO);
        req.setAttribute("donDaTra", donDaTra);
        req.setAttribute("donDaHuy", donDaHuy);
        req.setAttribute("recentBookings", recentBookings);

        req.setAttribute("totalHoaDon", listHoaDon.size());
        req.setAttribute("hoaDonChuaDu", hoaDonChuaDu);
        req.setAttribute("tongDoanhThu", tongDoanhThu);

        req.setAttribute("totalTaiKhoan", listTaiKhoan.size());
        req.setAttribute("taiKhoanHoatDong", taiKhoanHoatDong);
        req.setAttribute("taiKhoanBiKhoa", taiKhoanBiKhoa);
        req.setAttribute("totalNhanVien", nhanVienDAO.findAll().size());
        req.setAttribute("totalKhachHang", listKhachHang.size());
        req.setAttribute("totalDichVu", dichVuDAO.findAll().size());
        req.setAttribute("totalDanhGia", listDanhGia.size());
        req.setAttribute("diemTrungBinh", diemTrungBinh);

        req.setAttribute("mapPhong", mapPhong);
        req.setAttribute("mapLoaiPhong", mapLoaiPhong);
        req.setAttribute("mapKhachHang", mapKhachHang);

        req.getRequestDispatcher(VIEW).forward(req, resp);
    }
}
