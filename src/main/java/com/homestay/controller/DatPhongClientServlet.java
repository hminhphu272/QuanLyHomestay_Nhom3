package com.homestay.controller;

import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import com.homestay.dao.DatPhongDAO;
import com.homestay.dao.KhachHangDAO;
import com.homestay.dao.PhongClientDAO;
import com.homestay.entity.KhachHang;
import com.homestay.entity.TaiKhoan;
import com.homestay.util.AuthUtil;
import com.homestay.util.MailUtil;
import com.homestay.util.ParamUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/account/dat-phong")
public class DatPhongClientServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String VIEW = "/WEB-INF/views/account/dat-phong.jsp";

    private final DatPhongDAO datPhongDAO = new DatPhongDAO();
    private final KhachHangDAO khachHangDAO = new KhachHangDAO();
    private final PhongClientDAO phongDAO = new PhongClientDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        showHistory(req, resp, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = ParamUtil.getString(req, "action", "");
        KhachHang khachHang = currentCustomer(req);
        if (khachHang == null) {
            showHistory(req, resp, "Tài khoản chưa có hồ sơ khách hàng để đặt phòng.");
            return;
        }

        if ("cancel".equals(action)) {
            Integer idDatPhong = ParamUtil.getInteger(req, "idDatPhong");
            if (idDatPhong == null || datPhongDAO.cancelBookingForCustomer(idDatPhong, khachHang.getIdKhachHang()) == 0) {
                showHistory(req, resp, "Không thể hủy đơn: đơn không thuộc tài khoản của bạn hoặc đã được xử lý.");
                return;
            }
            TaiKhoan user = AuthUtil.getUser(req);
            MailUtil.sendBookingCancellationAsync(
                    user != null ? user.getEmail() : null,
                    khachHang.getHoTen(),
                    idDatPhong);
            req.getSession().setAttribute("flash", "Hủy đặt phòng thành công.");
            resp.sendRedirect(req.getContextPath() + "/account/dat-phong");
            return;
        }

        if ("book".equals(action)) {
            Integer idPhong = ParamUtil.getInteger(req, "idPhong");
            LocalDate checkIn = parseDate(req, "ngayCheckin");
            LocalDate checkOut = parseDate(req, "ngayCheckout");
            String hoTen = ParamUtil.getString(req, "hoTen", "").trim();
            String sdt = ParamUtil.getString(req, "sdt", "").trim();
            String rawCheckIn = ParamUtil.getString(req, "ngayCheckin", "");
            String rawCheckOut = ParamUtil.getString(req, "ngayCheckout", "");
            String error = validateBooking(idPhong, checkIn, checkOut, hoTen, sdt);
            if (error != null) {
                if (idPhong == null) {
                    showHistory(req, resp, error);
                    return;
                }
                resp.sendRedirect(req.getContextPath() + "/phong?id=" + idPhong
                        + "&ngayCheckin=" + URLEncoder.encode(rawCheckIn, StandardCharsets.UTF_8)
                        + "&ngayCheckout=" + URLEncoder.encode(rawCheckOut, StandardCharsets.UTF_8)
                        + "&formError=" + URLEncoder.encode(error, StandardCharsets.UTF_8));
                return;
            }

            try {
                Map<String, Object> matchedRoom = phongDAO.searchRooms(Date.valueOf(checkIn), Date.valueOf(checkOut), null)
                        .stream()
                        .filter(room -> idPhong.equals(room.get("idPhong"))
                                && !"Bảo trì".equals(room.get("trangThai")))
                        .findFirst()
                        .orElse(null);
                if (matchedRoom == null) {
                    showHistory(req, resp, "Phòng không còn trống trong khoảng ngày đã chọn.");
                    return;
                }
                int idDatPhong = datPhongDAO.createOnline(khachHang.getIdKhachHang(), idPhong,
                        Date.valueOf(checkIn), Date.valueOf(checkOut));
                if (idDatPhong == 0) {
                    showHistory(req, resp, "Đặt phòng thất bại. Vui lòng thử lại.");
                    return;
                }
                TaiKhoan user = AuthUtil.getUser(req);
                long nights = Math.max(1L, ChronoUnit.DAYS.between(checkIn, checkOut));
                Object giaObj = matchedRoom.get("gia");
                double gia = (giaObj instanceof Number) ? ((Number) giaObj).doubleValue() : 0.0;
                MailUtil.sendBookingConfirmationAsync(
                        user != null ? user.getEmail() : null,
                        khachHang.getHoTen(),
                        idDatPhong,
                        String.valueOf(matchedRoom.get("soPhong")),
                        matchedRoom.get("tenLoai") != null ? String.valueOf(matchedRoom.get("tenLoai")) : "",
                        checkIn,
                        checkOut,
                        nights * gia);
                req.getSession().setAttribute("flash", "Đặt phòng thành công. Mã đơn: #" + idDatPhong + ".");
                resp.sendRedirect(req.getContextPath() + "/account/dat-phong");
            } catch (Exception e) {
                showHistory(req, resp, "Không thể đặt phòng: khoảng thời gian có thể vừa được khách khác chọn.");
            }
            return;
        }

        showHistory(req, resp, "Thao tác không hợp lệ.");
    }

    private void showHistory(HttpServletRequest req, HttpServletResponse resp, String error)
            throws ServletException, IOException {
        KhachHang khachHang = currentCustomer(req);
        if (khachHang == null) {
            req.setAttribute("error", error != null ? error : "Không tìm thấy hồ sơ khách hàng.");
            req.setAttribute("history", List.of());
        } else {
            req.setAttribute("history", datPhongDAO.findHistoryByCustomer(khachHang.getIdKhachHang()));
            if (error != null) {
                req.setAttribute("error", error);
            }
        }
        Object flash = req.getSession().getAttribute("flash");
        if (flash != null) {
            req.setAttribute("message", flash);
            req.getSession().removeAttribute("flash");
        }
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    private KhachHang currentCustomer(HttpServletRequest req) {
        TaiKhoan user = AuthUtil.getUser(req);
        return user == null ? null : khachHangDAO.findByTaiKhoan(user.getIdTaiKhoan());
    }

    private LocalDate parseDate(HttpServletRequest req, String name) {
        String value = ParamUtil.getString(req, name, "");
        try {
            return value.isBlank() ? null : LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private String validateBooking(Integer idPhong, LocalDate checkIn, LocalDate checkOut,
            String hoTen, String sdt) {
        // Hỗ trợ cả đặt nhanh từ danh sách phòng (không gửi hoTen/sdt) và form chi tiết
        if ((!hoTen.isBlank() && hoTen.length() > 100)
                || (!sdt.isBlank() && !sdt.matches("[0-9+(). -]{9,15}"))) {
            return "Họ tên hoặc số điện thoại chưa hợp lệ.";
        }
        if (idPhong == null || checkIn == null || checkOut == null) {
            return "Vui lòng chọn phòng và đầy đủ ngày nhận, ngày trả phòng.";
        }
        if (checkIn.isBefore(LocalDate.now())) {
            return "Ngày nhận phòng không được ở trong quá khứ.";
        }
        if (!checkOut.isAfter(checkIn)) {
            return "Ngày trả phòng phải sau ngày nhận phòng.";
        }
        return null;
    }
}
