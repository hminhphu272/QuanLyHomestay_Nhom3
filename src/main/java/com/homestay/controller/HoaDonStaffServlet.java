package com.homestay.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.homestay.dao.ChiTietDichVuDAO;
import com.homestay.dao.DatPhongDAO;
import com.homestay.dao.DichVuDAO;
import com.homestay.dao.HoaDonDAO;
import com.homestay.dao.KhachHangDAO;
import com.homestay.dao.LoaiPhongDAO;
import com.homestay.dao.NhanVienDAO;
import com.homestay.dao.PhongDAO;
import com.homestay.dao.ThanhToanDAO;
import com.homestay.entity.ChiTietDichVu;
import com.homestay.entity.DatPhong;
import com.homestay.entity.DichVu;
import com.homestay.entity.HoaDon;
import com.homestay.entity.KhachHang;
import com.homestay.entity.LoaiPhong;
import com.homestay.entity.NhanVien;
import com.homestay.entity.Phong;
import com.homestay.entity.TaiKhoan;
import com.homestay.entity.ThanhToan;
import com.homestay.util.AuthUtil;
import com.homestay.util.ParamUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Hóa đơn (Nhân viên & Admin): phân trang 10 dòng/trang, xem chi tiết, thu tiền tại quầy, Admin hủy hóa đơn.
 * AuthFilter tự chặn /staff/* chỉ cho Employee + Admin.
 */
@WebServlet("/staff/hoa-don")
public class HoaDonStaffServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/views/staff/hoa-don.jsp";
    private static final int PAGE_SIZE = 10;

    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();
    private final ThanhToanDAO thanhToanDAO = new ThanhToanDAO();
    private final DatPhongDAO datPhongDAO = new DatPhongDAO();
    private final KhachHangDAO khachHangDAO = new KhachHangDAO();
    private final NhanVienDAO nhanVienDAO = new NhanVienDAO();
    private final PhongDAO phongDAO = new PhongDAO();
    private final LoaiPhongDAO loaiPhongDAO = new LoaiPhongDAO();
    private final ChiTietDichVuDAO chiTietDichVuDAO = new ChiTietDichVuDAO();
    private final DichVuDAO dichVuDAO = new DichVuDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        moveFlash(req);

        String trangThai = ParamUtil.getString(req, "trangThai", "");
        String keyword = ParamUtil.getString(req, "keyword", "");
        int page = Math.max(1, ParamUtil.getInt(req, "page", 1));

        int totalItems = hoaDonDAO.countFiltered(trangThai, keyword);
        int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / PAGE_SIZE));
        if (page > totalPages) page = totalPages;

        List<Object[]> invoices = hoaDonDAO.findFilteredPage(trangThai, keyword, page, PAGE_SIZE);

        // Danh sách đơn đặt phòng chưa có hóa đơn (trừ Đã hủy) để NV lập nhanh hóa đơn
        List<DatPhong> unbilledBookings = new ArrayList<>();
        Map<Integer, KhachHang> mapKhachHang = new LinkedHashMap<>();
        for (KhachHang kh : khachHangDAO.findAll()) mapKhachHang.put(kh.getIdKhachHang(), kh);

        Map<Integer, Phong> mapPhong = new LinkedHashMap<>();
        for (Phong p : phongDAO.findAll()) mapPhong.put(p.getIdPhong(), p);

        for (DatPhong dp : datPhongDAO.findAll()) {
            if (!"Đã hủy".equalsIgnoreCase(dp.getTrangThai()) && hoaDonDAO.findByDatPhongId(dp.getIdDatPhong()) == null) {
                unbilledBookings.add(dp);
            }
        }

        // Xem chi tiết 1 hóa đơn (?detailId=...)
        Integer detailId = ParamUtil.getInteger(req, "detailId");
        if (detailId != null) {
            HoaDon hd = hoaDonDAO.findById(detailId);
            if (hd != null) {
                DatPhong dp = datPhongDAO.findById(hd.getIdDatPhong());
                KhachHang kh = (dp != null) ? mapKhachHang.get(dp.getIdKhachHang()) : null;
                Phong phong = (dp != null) ? mapPhong.get(dp.getIdPhong()) : null;
                LoaiPhong loaiPhong = (phong != null) ? loaiPhongDAO.findById(phong.getIdLoaiPhong()) : null;

                Map<Integer, NhanVien> mapNhanVien = new LinkedHashMap<>();
                for (NhanVien nv : nhanVienDAO.findAll()) mapNhanVien.put(nv.getIdNhanVien(), nv);

                Map<Integer, DichVu> mapDichVu = new LinkedHashMap<>();
                for (DichVu dv : dichVuDAO.findAll()) mapDichVu.put(dv.getIdDichVu(), dv);

                List<ChiTietDichVu> listDV = (dp != null) ? chiTietDichVuDAO.findByDatPhongId(dp.getIdDatPhong()) : List.of();
                List<ThanhToan> listTT = thanhToanDAO.findByHoaDonId(hd.getIdHoaDon());
                double tienPhong = (dp != null) ? hoaDonDAO.getRoomCharge(dp.getIdDatPhong()) : 0;
                double daThanhToan = thanhToanDAO.sumPaidByHoaDonId(hd.getIdHoaDon());
                double conLai = Math.max(0, hd.getTongTien() - daThanhToan);

                req.setAttribute("detailHD", hd);
                req.setAttribute("detailDP", dp);
                req.setAttribute("detailKH", kh);
                req.setAttribute("detailPhong", phong);
                req.setAttribute("detailLoaiPhong", loaiPhong);
                req.setAttribute("detailNV", (dp != null && dp.getIdNhanVien() != null) ? mapNhanVien.get(dp.getIdNhanVien()) : null);
                req.setAttribute("mapNhanVien", mapNhanVien);
                req.setAttribute("mapDichVu", mapDichVu);
                req.setAttribute("listDichVu", listDV);
                req.setAttribute("listThanhToan", listTT);
                req.setAttribute("tienPhong", tienPhong);
                req.setAttribute("daThanhToan", daThanhToan);
                req.setAttribute("conLai", conLai);
            } else {
                req.setAttribute("error", "Không tìm thấy hóa đơn mã #" + detailId);
            }
        }

        req.setAttribute("invoices", invoices);
        req.setAttribute("unbilledBookings", unbilledBookings);
        req.setAttribute("mapKhachHang", mapKhachHang);
        req.setAttribute("mapPhong", mapPhong);
        req.setAttribute("selectedTrangThai", trangThai);
        req.setAttribute("keyword", keyword);
        req.setAttribute("currentPage", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("totalItems", totalItems);
        req.setAttribute("isAdmin", AuthUtil.isManager(req));
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = ParamUtil.getString(req, "action", "");
        String baseRedirect = req.getContextPath() + "/staff/hoa-don";

        switch (action) {
            case "create" -> {
                Integer idDatPhong = ParamUtil.getInteger(req, "idDatPhong");
                DatPhong dp = (idDatPhong != null) ? datPhongDAO.findById(idDatPhong) : null;
                if (dp == null || "Đã hủy".equalsIgnoreCase(dp.getTrangThai())) {
                    setFlash(req, "flashError", "Đơn đặt phòng không hợp lệ hoặc đã bị hủy!");
                    resp.sendRedirect(baseRedirect);
                    return;
                }
                HoaDon existing = hoaDonDAO.findByDatPhongId(idDatPhong);
                if (existing != null && ("Đã hủy".equalsIgnoreCase(existing.getTrangThai())
                        || "Đã thanh toán".equalsIgnoreCase(existing.getTrangThai()))) {
                    setFlash(req, "flashError", "Hóa đơn #" + existing.getIdHoaDon() + " ở trạng thái \""
                            + existing.getTrangThai() + "\", không thể lập hoặc tính lại!");
                    resp.sendRedirect(baseRedirect + "?detailId=" + existing.getIdHoaDon());
                    return;
                }
                HoaDon hd = hoaDonDAO.createOrUpdateInvoiceByDatPhong(idDatPhong);
                if (hd != null) {
                    setFlash(req, "flashSuccess", "Đã lập/cập nhật hóa đơn #" + hd.getIdHoaDon() + " thành công!");
                    resp.sendRedirect(baseRedirect + "?detailId=" + hd.getIdHoaDon());
                } else {
                    setFlash(req, "flashError", "Không thể lập hóa đơn cho đơn đặt phòng này!");
                    resp.sendRedirect(baseRedirect);
                }
            }
            case "pay" -> {
                Integer idHoaDon = ParamUtil.getInteger(req, "idHoaDon");
                double soTien = ParamUtil.getDouble(req, "soTien", -1);
                String phuongThuc = ParamUtil.getString(req, "phuongThuc", "");

                HoaDon hd = (idHoaDon != null) ? hoaDonDAO.findById(idHoaDon) : null;
                if (hd == null) {
                    setFlash(req, "flashError", "Không tìm thấy hóa đơn cần thu tiền!");
                    resp.sendRedirect(baseRedirect);
                    return;
                }
                if ("Đã thanh toán".equalsIgnoreCase(hd.getTrangThai()) || "Đã hủy".equalsIgnoreCase(hd.getTrangThai())) {
                    setFlash(req, "flashError", "Hóa đơn ở trạng thái \"" + hd.getTrangThai() + "\" không thể thu thêm tiền!");
                    resp.sendRedirect(baseRedirect + "?detailId=" + idHoaDon);
                    return;
                }

                double daTT = thanhToanDAO.sumPaidByHoaDonId(idHoaDon);
                double conLai = Math.max(0, hd.getTongTien() - daTT);
                if (Double.isNaN(soTien) || Double.isInfinite(soTien) || soTien <= 0 || soTien > conLai) {
                    setFlash(req, "flashError", "Số tiền thu phải lớn hơn 0 và không vượt quá số tiền còn lại!");
                    resp.sendRedirect(baseRedirect + "?detailId=" + idHoaDon);
                    return;
                }
                if (!"Tiền mặt".equals(phuongThuc) && !"Chuyển khoản".equals(phuongThuc)) {
                    setFlash(req, "flashError", "Phương thức thanh toán tại quầy phải là Tiền mặt hoặc Chuyển khoản!");
                    resp.sendRedirect(baseRedirect + "?detailId=" + idHoaDon);
                    return;
                }

                TaiKhoan currentUser = AuthUtil.getUser(req);
                NhanVien nv = nhanVienDAO.findByTaiKhoan(currentUser != null ? currentUser.getIdTaiKhoan() : null);
                if (nv == null) {
                    setFlash(req, "flashError", "Tài khoản chưa gắn hồ sơ nhân viên, không thể thu tiền tại quầy!");
                    resp.sendRedirect(baseRedirect + "?detailId=" + idHoaDon);
                    return;
                }

                ThanhToan tt = ThanhToan.builder()
                        .idHoaDon(idHoaDon)
                        .soTien(soTien)
                        .phuongThuc(phuongThuc)
                        .idNhanVien(nv.getIdNhanVien())
                        .build();

                if (thanhToanDAO.create(tt) > 0) {
                    setFlash(req, "flashSuccess", "Thu tiền tại quầy thành công cho hóa đơn #" + idHoaDon + "!");
                } else {
                    setFlash(req, "flashError", "Thu tiền thất bại, vui lòng kiểm tra lại!");
                }
                resp.sendRedirect(baseRedirect + "?detailId=" + idHoaDon);
            }
            case "cancel" -> {
                // Chỉ Admin mới được phép hủy hóa đơn
                if (!AuthUtil.isManager(req)) {
                    setFlash(req, "flashError", "Chỉ Quản trị viên (Admin) mới có quyền hủy hóa đơn!");
                    resp.sendRedirect(baseRedirect);
                    return;
                }
                Integer idHoaDon = ParamUtil.getInteger(req, "idHoaDon");
                if (idHoaDon == null) {
                    setFlash(req, "flashError", "Thiếu mã hóa đơn cần hủy!");
                    resp.sendRedirect(baseRedirect);
                    return;
                }
                if (hoaDonDAO.cancelInvoice(idHoaDon) > 0) {
                    setFlash(req, "flashSuccess", "Đã hủy hóa đơn #" + idHoaDon + "!");
                } else {
                    setFlash(req, "flashError", "Không thể hủy hóa đơn đã thanh toán đủ hoặc đã hủy trước đó!");
                }
                resp.sendRedirect(baseRedirect + "?detailId=" + idHoaDon);
            }
            default -> resp.sendRedirect(baseRedirect);
        }
    }

    private void setFlash(HttpServletRequest req, String key, String msg) {
        req.getSession().setAttribute(key, msg);
    }

    private void moveFlash(HttpServletRequest req) {
        Object ok = req.getSession().getAttribute("flashSuccess");
        if (ok != null) {
            req.setAttribute("message", ok);
            req.getSession().removeAttribute("flashSuccess");
        }
        Object err = req.getSession().getAttribute("flashError");
        if (err != null) {
            req.setAttribute("error", err);
            req.getSession().removeAttribute("flashError");
        }
    }
}