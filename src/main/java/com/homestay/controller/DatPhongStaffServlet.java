package com.homestay.controller;

import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

import com.homestay.dao.DatPhongDAO;
import com.homestay.dao.NhanVienDAO;
import com.homestay.dao.PhongDAO;
import com.homestay.entity.DatPhong;
import com.homestay.entity.NhanVien;
import com.homestay.entity.Phong;
import com.homestay.entity.TaiKhoan;
import com.homestay.util.AuthUtil;
import com.homestay.util.ParamUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/staff/dat-phong")
public class DatPhongStaffServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final DatPhongDAO datPhongDAO = new DatPhongDAO();
    private final PhongDAO phongDAO = new PhongDAO();
    private final NhanVienDAO nhanVienDAO = new NhanVienDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Object flash = req.getSession().getAttribute("flash");
        if (flash != null) { req.setAttribute("message", flash); req.getSession().removeAttribute("flash"); }
        req.setAttribute("rooms", phongDAO.findAll());
        req.setAttribute("bookings", datPhongDAO.findStaffBookings());
        req.setAttribute("today", LocalDate.now().toString());
        req.getRequestDispatcher("/WEB-INF/views/staff/dat-phong.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = ParamUtil.getString(req, "action", "create");
        if ("checkIn".equals(action) || "checkOut".equals(action)) {
            Integer bookingId = ParamUtil.getInteger(req, "idDatPhong");
            TaiKhoan staffUser = AuthUtil.getUser(req);
            NhanVien staff = staffUser == null ? null : nhanVienDAO.findByTaiKhoan(staffUser.getIdTaiKhoan());
            if ("checkIn".equals(action) && bookingId != null) {
                DatPhong dp = datPhongDAO.findById(bookingId);
                Phong room = (dp != null) ? phongDAO.findById(dp.getIdPhong()) : null;
                if (room != null && ("Đang ở".equals(room.getTrangThai()) || "Bảo trì".equals(room.getTrangThai()))) {
                    req.getSession().setAttribute("flash",
                            "Không thể Check-in: phòng " + room.getSoPhong() + " hiện đang ở trạng thái " + room.getTrangThai() + ".");
                    resp.sendRedirect(req.getContextPath() + "/staff/dat-phong");
                    return;
                }
            }
            int changed = 0;
            if (bookingId != null && staff != null) {
                changed = "checkIn".equals(action)
                        ? datPhongDAO.checkIn(bookingId, staff.getIdNhanVien())
                        : datPhongDAO.checkOut(bookingId, staff.getIdNhanVien());
            }
            req.getSession().setAttribute("flash", changed > 0
                    ? ("checkIn".equals(action) ? "Check-in thành công." : "Check-out thành công.")
                    : "Không thể cập nhật đơn. Hãy kiểm tra trạng thái hiện tại.");
            resp.sendRedirect(req.getContextPath() + "/staff/dat-phong");
            return;
        }
        String name = ParamUtil.getString(req, "hoTen", "").trim();
        String phone = ParamUtil.getString(req, "sdt", "").trim();
        String cccd = ParamUtil.getString(req, "cccd", "").trim();
        Integer roomId = ParamUtil.getInteger(req, "idPhong");
        Integer employeeId = null;
        TaiKhoan user = AuthUtil.getUser(req);
        NhanVien employee = user == null ? null : nhanVienDAO.findByTaiKhoan(user.getIdTaiKhoan());
        if (employee != null) employeeId = employee.getIdNhanVien();
        LocalDate in = parse(req, "ngayCheckin");
        LocalDate out = parse(req, "ngayCheckout");
        String error = null;
        if (name.isBlank() || phone.isBlank() || cccd.isBlank() || roomId == null || in == null || out == null)
            error = "Vui lòng nhập đủ tên, số điện thoại, CCCD, phòng và ngày ở.";
        else if (in.isBefore(LocalDate.now()) || !out.isAfter(in))
            error = "Ngày nhận phải từ hôm nay trở đi và ngày trả phải sau ngày nhận.";
        else if (!phone.matches("[0-9+(). -]{9,15}") || !cccd.matches("[0-9]{9,20}"))
            error = "Số điện thoại hoặc CCCD chưa hợp lệ.";
        else if (employeeId == null)
            error = "Không tìm thấy hồ sơ nhân viên đăng nhập.";
        else {
            Phong room = phongDAO.findById(roomId);
            if (room == null || "Bảo trì".equals(room.getTrangThai())) error = "Không thể đặt phòng đang Bảo trì.";
        }
        if (error == null) {
            int id = datPhongDAO.createWalkIn(name, phone, cccd, roomId, Date.valueOf(in), Date.valueOf(out), employeeId);
            if (id > 0) {
                req.getSession().setAttribute("flash", "Đặt phòng tại quầy thành công. Mã đơn: #" + id);
                resp.sendRedirect(req.getContextPath() + "/staff/dat-phong");
                return;
            }
            error = "Không thể tạo đơn; vui lòng kiểm tra phòng và ngày hoặc cấu trúc SQL.";
        }
        req.setAttribute("error", error);
        req.setAttribute("form", req.getParameterMap());
        req.setAttribute("rooms", phongDAO.findAll());
        req.setAttribute("today", LocalDate.now().toString());
        req.setAttribute("bookings", datPhongDAO.findStaffBookings());
        req.getRequestDispatcher("/WEB-INF/views/staff/dat-phong.jsp").forward(req, resp);
    }

    private LocalDate parse(HttpServletRequest req, String field) {
        try { return LocalDate.parse(ParamUtil.getString(req, field, "")); }
        catch (Exception e) { return null; }
    }
}
