package com.homestay.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

import com.homestay.dao.KhachHangDAO;
import com.homestay.dao.PhongClientDAO;
import com.homestay.entity.KhachHang;
import com.homestay.entity.TaiKhoan;
import com.homestay.util.AuthUtil;
import com.homestay.util.ParamUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/phong")
public class PhongClientServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final PhongClientDAO phongDAO = new PhongClientDAO();
    private final KhachHangDAO khachHangDAO = new KhachHangDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String roomIdValue = ParamUtil.getString(req, "id", "");
        if (!roomIdValue.isEmpty()) {
            showRoomDetail(req, resp, roomIdValue);
            return;
        }
        showRoomList(req, resp);
    }

    private void showRoomList(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String typeValue = ParamUtil.getString(req, "loai", "");
        String checkInValue = ParamUtil.getString(req, "ngayCheckin", "");
        String checkOutValue = ParamUtil.getString(req, "ngayCheckout", "");
        String sucChuaValue = ParamUtil.getString(req, "sucChua", "");
        String giaToiDaValue = ParamUtil.getString(req, "giaToiDa", "");
        Integer roomTypeId = parsePositiveInt(typeValue);
        Integer sucChua = parsePositiveInt(sucChuaValue);
        BigDecimal giaToiDa = parseNonNegativeMoney(giaToiDaValue);
        Date checkIn = null;
        Date checkOut = null;
        String errorMessage = null;
        boolean datesValid = false;

        if (!typeValue.isEmpty() && roomTypeId == null) {
            errorMessage = "Loại phòng được chọn không hợp lệ.";
        } else if (!sucChuaValue.isEmpty() && sucChua == null) {
            errorMessage = "Sức chứa phải là số nguyên dương.";
        } else if (!giaToiDaValue.isEmpty() && giaToiDa == null) {
            errorMessage = "Giá tối đa phải là số không âm hợp lệ.";
        } else if (!checkInValue.isEmpty() || !checkOutValue.isEmpty()) {
            if (checkInValue.isEmpty() || checkOutValue.isEmpty()) {
                errorMessage = "Vui lòng chọn cả ngày nhận phòng và ngày trả phòng.";
            } else {
                try {
                    LocalDate checkInDate = LocalDate.parse(checkInValue);
                    LocalDate checkOutDate = LocalDate.parse(checkOutValue);
                    if (checkInDate.isBefore(LocalDate.now())) {
                        errorMessage = "Ngày nhận phòng không được ở trong quá khứ.";
                    } else if (!checkOutDate.isAfter(checkInDate)) {
                        errorMessage = "Ngày trả phòng phải sau ngày nhận phòng.";
                    } else {
                        checkIn = Date.valueOf(checkInDate);
                        checkOut = Date.valueOf(checkOutDate);
                        datesValid = true;
                    }
                } catch (DateTimeParseException e) {
                    errorMessage = "Ngày nhận phòng hoặc ngày trả phòng không hợp lệ.";
                }
            }
        }

        try {
            List<Map<String, Object>> roomTypes = phongDAO.findRoomTypes();
            List<Map<String, Object>> rooms = phongDAO.searchRooms(checkIn, checkOut, roomTypeId, sucChua, giaToiDa);
            req.setAttribute("roomTypes", roomTypes);
            req.setAttribute("rooms", rooms);
        } catch (SQLException e) {
            throw new ServletException("Không thể tải danh sách phòng.", e);
        }

        req.setAttribute("selectedLoai", roomTypeId);
        req.setAttribute("ngayCheckin", checkInValue);
        req.setAttribute("ngayCheckout", checkOutValue);
        req.setAttribute("sucChua", sucChua != null ? sucChua : sucChuaValue);
        req.setAttribute("giaToiDa", giaToiDaValue);
        req.setAttribute("errorMessage", errorMessage);
        req.setAttribute("datesValid", datesValid);
        req.setAttribute("today", LocalDate.now().toString());
        req.getRequestDispatcher("/WEB-INF/views/phong/list.jsp").forward(req, resp);
    }

    private void showRoomDetail(HttpServletRequest req, HttpServletResponse resp, String roomIdValue)
            throws ServletException, IOException {
        Integer roomId = parsePositiveInt(roomIdValue);
        if (roomId == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            Map<String, Object> room = phongDAO.findRoomById(roomId);
            if (room == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            req.setAttribute("room", room);
            req.setAttribute("reviews", phongDAO.findReviews(roomId));
            req.setAttribute("formError", ParamUtil.getString(req, "formError", ""));
            TaiKhoan currentUser = AuthUtil.getUser(req);
            if (currentUser != null) {
                req.setAttribute("currentCustomer", khachHangDAO.findByTaiKhoan(currentUser.getIdTaiKhoan()));
            }

            String checkInValue = ParamUtil.getString(req, "ngayCheckin", "");
            String checkOutValue = ParamUtil.getString(req, "ngayCheckout", "");
            boolean availabilityChecked = !checkInValue.isEmpty() && !checkOutValue.isEmpty();
            boolean availableForDates = false;
            String dateMessage = null;
            if (availabilityChecked) {
                try {
                    LocalDate checkInDate = LocalDate.parse(checkInValue);
                    LocalDate checkOutDate = LocalDate.parse(checkOutValue);
                    if (checkInDate.isBefore(LocalDate.now())) {
                        dateMessage = "Ngày nhận phòng không được ở trong quá khứ.";
                    } else if (!checkOutDate.isAfter(checkInDate)) {
                        dateMessage = "Ngày trả phòng phải sau ngày nhận phòng.";
                    } else {
                        Date checkIn = Date.valueOf(checkInDate);
                        Date checkOut = Date.valueOf(checkOutDate);
                        availableForDates = !"Bảo trì".equals(room.get("trangThai"))
                                && phongDAO.searchRooms(checkIn, checkOut,
                                (Integer) room.get("idLoaiPhong")).stream()
                                .anyMatch(candidate -> roomId.equals(candidate.get("idPhong")));
                    }
                } catch (DateTimeParseException e) {
                    dateMessage = "Ngày nhận phòng hoặc ngày trả phòng không hợp lệ.";
                }
            } else if (!checkInValue.isEmpty() || !checkOutValue.isEmpty()) {
                dateMessage = "Vui lòng chọn cả ngày nhận phòng và ngày trả phòng.";
            }
            req.setAttribute("availabilityChecked", availabilityChecked && dateMessage == null);
            req.setAttribute("availableForDates", availableForDates);
            req.setAttribute("dateMessage", dateMessage);
        } catch (SQLException e) {
            throw new ServletException("Không thể tải chi tiết phòng.", e);
        }

        req.setAttribute("ngayCheckin", ParamUtil.getString(req, "ngayCheckin", ""));
        req.setAttribute("ngayCheckout", ParamUtil.getString(req, "ngayCheckout", ""));
        req.setAttribute("today", LocalDate.now().toString());
        req.getRequestDispatcher("/WEB-INF/views/phong/detail.jsp").forward(req, resp);
    }

    private Integer parsePositiveInt(String value) {
        try {
            int parsed = Integer.parseInt(value);
            return parsed > 0 ? parsed : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private BigDecimal parseNonNegativeMoney(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            BigDecimal parsed = new BigDecimal(value.trim());
            return parsed.compareTo(BigDecimal.ZERO) >= 0 ? parsed : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
