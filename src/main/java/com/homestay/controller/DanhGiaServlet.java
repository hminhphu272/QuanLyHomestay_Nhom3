package com.homestay.controller;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import com.homestay.dao.DanhGiaDAO;
import com.homestay.dao.KhachHangDAO;
import com.homestay.entity.DanhGia;
import com.homestay.entity.KhachHang;
import com.homestay.entity.TaiKhoan;
import com.homestay.util.AuthUtil;
import com.homestay.util.ParamUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/account/danh-gia")
public class DanhGiaServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/views/account/danh-gia.jsp";

    private final KhachHangDAO khachHangDAO = new KhachHangDAO();
    private final DanhGiaDAO danhGiaDAO = new DanhGiaDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        TaiKhoan current = AuthUtil.getUser(req);
        if (current == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        Object flash = req.getSession().getAttribute("flash");
        if (flash != null) {
            req.setAttribute("message", flash);
            req.getSession().removeAttribute("flash");
        }

        Integer selectedDatPhong = ParamUtil.getInteger(req, "idDatPhong");
        req.setAttribute("selectedDatPhong", selectedDatPhong);
        req.setAttribute("soSaoPhong", 5);
        req.setAttribute("soSaoDichVu", 5);
        req.setAttribute("noiDung", "");

        showView(req, resp, current);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        TaiKhoan current = AuthUtil.getUser(req);
        if (current == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        KhachHang kh = khachHangDAO.findByTaiKhoan(current.getIdTaiKhoan());
        if (kh == null) {
            req.setAttribute("error", "Chỉ tài khoản khách hàng mới có thể gửi đánh giá lưu trú!");
            showView(req, resp, current);
            return;
        }

        Integer idDatPhong = ParamUtil.getInteger(req, "idDatPhong");
        int soSaoPhong = ParamUtil.getInt(req, "soSaoPhong", 0);
        int soSaoDichVu = ParamUtil.getInt(req, "soSaoDichVu", 0);
        String noiDung = ParamUtil.getString(req, "noiDung", "").trim();

        String error = validate(kh.getIdKhachHang(), idDatPhong, soSaoPhong, soSaoDichVu, noiDung);
        if (error != null) {
            keepForm(req, idDatPhong, soSaoPhong, soSaoDichVu, noiDung);
            req.setAttribute("error", error);
            showView(req, resp, current);
            return;
        }

        DanhGia entity = DanhGia.builder()
                .idDatPhong(idDatPhong)
                .soSaoPhong(soSaoPhong)
                .soSaoDichVu(soSaoDichVu)
                .noiDung(noiDung)
                .build();

        if (danhGiaDAO.create(entity) > 0) {
            req.getSession().setAttribute("flash", "Cảm ơn bạn đã gửi đánh giá cho LUNA Homestay!");
            resp.sendRedirect(req.getContextPath() + "/account/danh-gia");
            return;
        }

        keepForm(req, idDatPhong, soSaoPhong, soSaoDichVu, noiDung);
        req.setAttribute("error", "Gửi đánh giá thất bại, vui lòng thử lại!");
        showView(req, resp, current);
    }

    private String validate(Integer idKhachHang, Integer idDatPhong, int soSaoPhong, int soSaoDichVu, String noiDung) {
        if (idDatPhong == null) return "Vui lòng chọn đơn đặt phòng cần đánh giá!";
        if (soSaoPhong < 1 || soSaoPhong > 5) return "Số sao phòng phải từ 1 đến 5!";
        if (soSaoDichVu < 1 || soSaoDichVu > 5) return "Số sao dịch vụ phải từ 1 đến 5!";
        if (noiDung.isEmpty()) return "Vui lòng nhập nội dung nhận xét!";
        if (noiDung.length() > 500) return "Nội dung nhận xét tối đa 500 ký tự!";

        String bookingStatus = danhGiaDAO.getBookingStatusForCustomer(idDatPhong, idKhachHang);
        if (bookingStatus == null) {
            return "Không tìm thấy đơn đặt phòng hợp lệ thuộc tài khoản của bạn!";
        }
        if (!"Đã trả phòng".equals(bookingStatus)) {
            return "Chỉ đánh giá được sau khi đơn đã chuyển sang trạng thái Đã trả phòng!";
        }
        if (danhGiaDAO.existsByDatPhong(idDatPhong)) {
            return "Đơn đặt phòng này đã được đánh giá trước đó!";
        }
        return null;
    }

    private void keepForm(HttpServletRequest req, Integer idDatPhong, int soSaoPhong, int soSaoDichVu, String noiDung) {
        req.setAttribute("selectedDatPhong", idDatPhong);
        req.setAttribute("soSaoPhong", soSaoPhong >= 1 && soSaoPhong <= 5 ? soSaoPhong : 5);
        req.setAttribute("soSaoDichVu", soSaoDichVu >= 1 && soSaoDichVu <= 5 ? soSaoDichVu : 5);
        req.setAttribute("noiDung", noiDung);
    }

    private void showView(HttpServletRequest req, HttpServletResponse resp, TaiKhoan current)
            throws ServletException, IOException {
        KhachHang kh = khachHangDAO.findByTaiKhoan(current.getIdTaiKhoan());
        List<Object[]> eligibleBookings = Collections.emptyList();
        List<Object[]> reviewHistory = Collections.emptyList();

        if (kh != null) {
            eligibleBookings = danhGiaDAO.findEligibleBookingsByKhachHang(kh.getIdKhachHang());
            reviewHistory = danhGiaDAO.findHistoryByKhachHang(kh.getIdKhachHang());
        }

        req.setAttribute("isCustomer", kh != null);
        req.setAttribute("eligibleBookings", eligibleBookings);
        req.setAttribute("reviewHistory", reviewHistory);
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }
}