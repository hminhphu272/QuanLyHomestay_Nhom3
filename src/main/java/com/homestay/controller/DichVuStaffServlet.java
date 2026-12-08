package com.homestay.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.homestay.dao.ChiTietDichVuDAO;
import com.homestay.dao.DatPhongDAO;
import com.homestay.dao.DichVuDAO;
import com.homestay.dao.KhachHangDAO;
import com.homestay.dao.PhongDAO;
import com.homestay.entity.ChiTietDichVu;
import com.homestay.entity.DatPhong;
import com.homestay.entity.DichVu;
import com.homestay.entity.KhachHang;
import com.homestay.entity.Phong;
import com.homestay.util.ParamUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Tiếp nhận dịch vụ phát sinh (Nhân viên + Admin). AuthFilter đã chặn /staff/*.
 *
 *  GET  /staff/dich-vu                    : danh sách phòng đang có khách (đơn "Đã nhận phòng")
 *  GET  /staff/dich-vu?idDatPhong=4       : chọn 1 phòng -> thêm dịch vụ + xem/sửa dịch vụ đã dùng
 *  POST /staff/dich-vu  (action=add)      : thêm dịch vụ (idDatPhong, idDichVu, soLuong)
 *  POST /staff/dich-vu  (action=update)   : sửa số lượng / trạng thái (idChiTietDV, soLuong, trangThai)
 *
 * Sau mỗi thay đổi, tiền hóa đơn của đơn đặt phòng (nếu đã có hóa đơn) được tự cập nhật.
 */
@WebServlet("/staff/dich-vu")
public class DichVuStaffServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/views/staff/dich-vu.jsp";

    private static final String TT_NHAN_PHONG = "Đã nhận phòng";
    private static final String TT_CHO = "Chờ xử lý";
    private static final String TT_XONG = "Đã xử lý";
    private static final String TT_HUY = "Đã hủy";
    private static final List<String> ALL_STATUS = List.of(TT_CHO, TT_XONG, TT_HUY);
    private static final int MAX_SO_LUONG = 999;

    private final DatPhongDAO datPhongDAO = new DatPhongDAO();
    private final PhongDAO phongDAO = new PhongDAO();
    private final KhachHangDAO khachHangDAO = new KhachHangDAO();
    private final DichVuDAO dichVuDAO = new DichVuDAO();
    private final ChiTietDichVuDAO chiTietDAO = new ChiTietDichVuDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Thông báo từ lần redirect trước (Post/Redirect/Get)
        Object flash = req.getSession().getAttribute("flash");
        if (flash != null) {
            req.setAttribute("message", flash);
            req.getSession().removeAttribute("flash");
        }
        show(req, resp, ParamUtil.getInteger(req, "idDatPhong"));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer idDatPhong = ParamUtil.getInteger(req, "idDatPhong");
        DatPhong booking = (idDatPhong != null) ? datPhongDAO.findById(idDatPhong) : null;

        // Chỉ thao tác trên đơn đang có khách ở
        if (booking == null || !TT_NHAN_PHONG.equals(booking.getTrangThai())) {
            fail(req, resp, "Chỉ thêm/sửa dịch vụ cho phòng đang có khách ở (đơn Đã nhận phòng)!", null);
            return;
        }

        String action = ParamUtil.getString(req, "action", "");
        switch (action) {
            case "add" -> add(req, resp, idDatPhong);
            case "update" -> update(req, resp, idDatPhong);
            default -> resp.sendRedirect(req.getContextPath() + "/staff/dich-vu?idDatPhong=" + idDatPhong);
        }
    }

    // ===================== THÊM DỊCH VỤ =====================

    private void add(HttpServletRequest req, HttpServletResponse resp, Integer idDatPhong)
            throws ServletException, IOException {
        Integer idDichVu = ParamUtil.getInteger(req, "idDichVu");
        String rawSoLuong = req.getParameter("soLuong");
        int soLuong = ParamUtil.getInt(req, "soLuong", 0);

        DichVu dv = (idDichVu != null) ? dichVuDAO.findById(idDichVu) : null;
        if (dv == null) {
            req.setAttribute("addDichVu", idDichVu);
            req.setAttribute("addSoLuong", rawSoLuong);
            fail(req, resp, "Vui lòng chọn dịch vụ hợp lệ!", idDatPhong);
            return;
        }
        if (soLuong < 1 || soLuong > MAX_SO_LUONG) {
            req.setAttribute("addDichVu", idDichVu);
            req.setAttribute("addSoLuong", rawSoLuong);
            fail(req, resp, "Số lượng phải là số nguyên từ 1 đến " + MAX_SO_LUONG + "!", idDatPhong);
            return;
        }
        try {
            if (chiTietDAO.addService(idDatPhong, idDichVu, soLuong) > 0) {
                success(req, resp, idDatPhong, "Đã thêm " + soLuong + " × " + dv.getTenDichVu() + "."
                        + invoiceNote(chiTietDAO.refreshInvoice(idDatPhong)));
            } else {
                req.setAttribute("addDichVu", idDichVu);
                req.setAttribute("addSoLuong", rawSoLuong);
                fail(req, resp, "Thêm dịch vụ thất bại!", idDatPhong);
            }
        } catch (SQLException e) {
            req.setAttribute("addDichVu", idDichVu);
            req.setAttribute("addSoLuong", rawSoLuong);
            fail(req, resp, sqlMessage(e, "Thêm dịch vụ thất bại!"), idDatPhong);
        }
    }

    // ===================== SỬA SỐ LƯỢNG / TRẠNG THÁI =====================

    private void update(HttpServletRequest req, HttpServletResponse resp, Integer idDatPhong)
            throws ServletException, IOException {
        Integer idCT = ParamUtil.getInteger(req, "idChiTietDV");
        ChiTietDichVu ct = (idCT != null) ? chiTietDAO.findById(idCT) : null;
        if (ct == null || !idDatPhong.equals(ct.getIdDatPhong())) {
            fail(req, resp, "Không tìm thấy dịch vụ của đơn này!", idDatPhong);
            return;
        }
        if (TT_HUY.equals(ct.getTrangThai())) {
            fail(req, resp, "Dịch vụ đã hủy, không thể chỉnh sửa!", idDatPhong);
            return;
        }

        int soLuong = ParamUtil.getInt(req, "soLuong", 0);
        String trangThai = ParamUtil.getString(req, "trangThai", "");
        if (soLuong < 1 || soLuong > MAX_SO_LUONG) {
            fail(req, resp, "Số lượng phải là số nguyên từ 1 đến " + MAX_SO_LUONG + "!", idDatPhong);
            return;
        }
        if (!ALL_STATUS.contains(trangThai)) {
            fail(req, resp, "Trạng thái không hợp lệ!", idDatPhong);
            return;
        }

        boolean changedQty = soLuong != ct.getSoLuong();
        boolean changedStatus = !trangThai.equals(ct.getTrangThai());
        if (!changedQty && !changedStatus) {
            success(req, resp, idDatPhong, "Không có thay đổi nào để lưu.");
            return;
        }
        try {
            if (changedQty) {
                chiTietDAO.updateSoLuong(idCT, soLuong);
            }
            if (changedStatus) {
                chiTietDAO.updateTrangThai(idCT, trangThai);
            }
            success(req, resp, idDatPhong, "Đã cập nhật dịch vụ #" + idCT + "."
                    + invoiceNote(chiTietDAO.refreshInvoice(idDatPhong)));
        } catch (SQLException e) {
            fail(req, resp, sqlMessage(e, "Cập nhật dịch vụ thất bại!"), idDatPhong);
        }
    }

    // ===================== HÀM HỖ TRỢ =====================

    private String invoiceNote(int updatedInvoices) {
        return updatedInvoices > 0 ? " Tiền hóa đơn của đơn này đã được cập nhật." : "";
    }

    /** Dịch mã lỗi SQL Server sang thông báo tiếng Việt */
    private String sqlMessage(SQLException e, String fallback) {
        int code = e.getErrorCode();
        if (code == 50008) {
            return "Chỉ thêm dịch vụ cho đơn đang ở!";
        }
        if (code == 547) {
            return "Không thực hiện được: dữ liệu liên kết không hợp lệ!";
        }
        e.printStackTrace();
        return fallback;
    }

    /** Thành công -> redirect về đúng phòng đang chọn (tránh gửi lại form khi F5) */
    private void success(HttpServletRequest req, HttpServletResponse resp, Integer idDatPhong, String message)
            throws IOException {
        req.getSession().setAttribute("flash", message);
        resp.sendRedirect(req.getContextPath() + "/staff/dich-vu?idDatPhong=" + idDatPhong);
    }

    /** Thất bại -> hiện lỗi ngay trên trang, giữ nguyên phòng đang chọn */
    private void fail(HttpServletRequest req, HttpServletResponse resp, String error, Integer idDatPhong)
            throws ServletException, IOException {
        req.setAttribute("error", error);
        show(req, resp, idDatPhong);
    }

    /** Nạp dữ liệu (dùng Map thay DTO) rồi forward sang JSP */
    private void show(HttpServletRequest req, HttpServletResponse resp, Integer idDatPhong)
            throws ServletException, IOException {
        // Các đơn đang có khách ở
        List<DatPhong> staying = datPhongDAO.findAll().stream()
                .filter(d -> TT_NHAN_PHONG.equals(d.getTrangThai()))
                .toList();

        Map<Integer, Phong> mapPhong = new LinkedHashMap<>();
        for (Phong p : phongDAO.findAll()) {
            mapPhong.put(p.getIdPhong(), p);
        }
        Map<Integer, KhachHang> mapKhach = new LinkedHashMap<>();
        for (KhachHang k : khachHangDAO.findAll()) {
            mapKhach.put(k.getIdKhachHang(), k);
        }
        Map<Integer, DichVu> mapDichVu = new LinkedHashMap<>();
        List<DichVu> dichVuList = dichVuDAO.findAll();
        for (DichVu dv : dichVuList) {
            mapDichVu.put(dv.getIdDichVu(), dv);
        }

        // Đơn đang được chọn (phải thuộc danh sách đang ở)
        DatPhong selected = null;
        if (idDatPhong != null) {
            for (DatPhong d : staying) {
                if (idDatPhong.equals(d.getIdDatPhong())) {
                    selected = d;
                    break;
                }
            }
            if (selected == null && req.getAttribute("error") == null) {
                req.setAttribute("error", "Đơn đặt phòng không tồn tại hoặc khách đã trả phòng!");
            }
        }

        List<ChiTietDichVu> chiTietList = List.of();
        double tongDichVu = 0;
        if (selected != null) {
            chiTietList = chiTietDAO.findByDatPhongId(selected.getIdDatPhong());
            for (ChiTietDichVu ct : chiTietList) {
                if (!TT_HUY.equals(ct.getTrangThai())) {
                    tongDichVu += ct.getThanhTien();
                }
            }
        }

        req.setAttribute("staying", staying);
        req.setAttribute("mapPhong", mapPhong);
        req.setAttribute("mapKhach", mapKhach);
        req.setAttribute("mapDichVu", mapDichVu);
        req.setAttribute("dichVuList", dichVuList);
        req.setAttribute("selected", selected);
        req.setAttribute("chiTietList", chiTietList);
        req.setAttribute("tongDichVu", tongDichVu);
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }
}