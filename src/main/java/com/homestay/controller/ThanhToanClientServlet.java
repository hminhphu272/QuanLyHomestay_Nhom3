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
import com.homestay.dao.PhongDAO;
import com.homestay.dao.ThanhToanDAO;
import com.homestay.entity.ChiTietDichVu;
import com.homestay.entity.DatPhong;
import com.homestay.entity.DichVu;
import com.homestay.entity.HoaDon;
import com.homestay.entity.KhachHang;
import com.homestay.entity.LoaiPhong;
import com.homestay.entity.Phong;
import com.homestay.entity.TaiKhoan;
import com.homestay.entity.ThanhToan;
import com.homestay.util.AuthUtil;
import com.homestay.util.MailUtil;
import com.homestay.util.ParamUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Khách hàng: Thanh toán trên web & Xem biên lai (/account/thanh-toan).
 * AuthFilter tự kiểm tra đăng nhập cho mọi /account/*.
 */
@WebServlet("/account/thanh-toan")
public class ThanhToanClientServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/views/account/thanh-toan.jsp";

    private final KhachHangDAO khachHangDAO = new KhachHangDAO();
    private final DatPhongDAO datPhongDAO = new DatPhongDAO();
    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();
    private final ThanhToanDAO thanhToanDAO = new ThanhToanDAO();
    private final PhongDAO phongDAO = new PhongDAO();
    private final LoaiPhongDAO loaiPhongDAO = new LoaiPhongDAO();
    private final ChiTietDichVuDAO chiTietDichVuDAO = new ChiTietDichVuDAO();
    private final DichVuDAO dichVuDAO = new DichVuDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        moveFlash(req);

        TaiKhoan currentUser = AuthUtil.getUser(req);
        KhachHang kh = khachHangDAO.findByTaiKhoan(currentUser != null ? currentUser.getIdTaiKhoan() : null);
        if (kh == null) {
            req.setAttribute("error", "Tài khoản hiện tại không gắn với hồ sơ khách hàng.");
            req.getRequestDispatcher(VIEW).forward(req, resp);
            return;
        }

        // Map tra cứu nhanh Phong, LoaiPhong, DichVu (không dùng DTO)
        Map<Integer, Phong> mapPhong = new LinkedHashMap<>();
        for (Phong p : phongDAO.findAll()) mapPhong.put(p.getIdPhong(), p);

        Map<Integer, LoaiPhong> mapLoaiPhong = new LinkedHashMap<>();
        for (LoaiPhong lp : loaiPhongDAO.findAll()) mapLoaiPhong.put(lp.getIdLoaiPhong(), lp);

        Map<Integer, DichVu> mapDichVu = new LinkedHashMap<>();
        for (DichVu dv : dichVuDAO.findAll()) mapDichVu.put(dv.getIdDichVu(), dv);

        // Lấy danh sách đơn đặt phòng của khách (trừ Đã hủy)
        List<DatPhong> myBookings = new ArrayList<>();
        Map<Integer, HoaDon> mapHoaDonByDatPhong = new LinkedHashMap<>();
        Map<Integer, Double> mapDaThanhToan = new LinkedHashMap<>();

        for (DatPhong dp : datPhongDAO.findAll()) {
            if (kh.getIdKhachHang().equals(dp.getIdKhachHang()) && !"Đã hủy".equalsIgnoreCase(dp.getTrangThai())) {
                myBookings.add(dp);
                HoaDon hd = hoaDonDAO.findByDatPhongId(dp.getIdDatPhong());
                if (hd != null) {
                    mapHoaDonByDatPhong.put(dp.getIdDatPhong(), hd);
                    mapDaThanhToan.put(hd.getIdHoaDon(), thanhToanDAO.sumPaidByHoaDonId(hd.getIdHoaDon()));
                }
            }
        }

        // Nếu khách chọn xem biên lai / thanh toán 1 đơn cụ thể (?idDatPhong=...)
        Integer selectedDatPhongId = ParamUtil.getInteger(req, "idDatPhong");
        if (selectedDatPhongId != null) {
            DatPhong selectedDP = myBookings.stream()
                    .filter(d -> selectedDatPhongId.equals(d.getIdDatPhong()))
                    .findFirst().orElse(null);

            if (selectedDP != null) {
                HoaDon selectedHD = mapHoaDonByDatPhong.get(selectedDP.getIdDatPhong());
                List<ChiTietDichVu> listDV = chiTietDichVuDAO.findByDatPhongId(selectedDP.getIdDatPhong());
                double tienPhong = hoaDonDAO.getRoomCharge(selectedDP.getIdDatPhong());

                if (selectedHD != null) {
                    List<ThanhToan> listTT = thanhToanDAO.findByHoaDonId(selectedHD.getIdHoaDon());
                    double daTT = mapDaThanhToan.getOrDefault(selectedHD.getIdHoaDon(), 0.0);
                    double conLai = Math.max(0, selectedHD.getTongTien() - daTT);

                    req.setAttribute("selectedDP", selectedDP);
                    req.setAttribute("selectedHD", selectedHD);
                    req.setAttribute("previewTongTien", selectedHD.getTongTien());
                    req.setAttribute("tienPhong", tienPhong);
                    req.setAttribute("daThanhToan", daTT);
                    req.setAttribute("conLai", conLai);
                    req.setAttribute("listDichVu", listDV);
                    req.setAttribute("listThanhToan", listTT);
                } else {
                    // Không tạo/ghi DB trong GET: chỉ tính tạm tổng tiền để hiển thị
                    double tienDichVu = 0;
                    for (ChiTietDichVu ct : listDV) {
                        if (!"Đã hủy".equalsIgnoreCase(ct.getTrangThai())) {
                            tienDichVu += ct.getThanhTien();
                        }
                    }
                    double previewTongTien = tienPhong + tienDichVu;
                    req.setAttribute("selectedDP", selectedDP);
                    req.setAttribute("previewTongTien", previewTongTien);
                    req.setAttribute("tienPhong", tienPhong);
                    req.setAttribute("daThanhToan", 0.0);
                    req.setAttribute("conLai", previewTongTien);
                    req.setAttribute("listDichVu", listDV);
                    req.setAttribute("listThanhToan", List.of());
                }
            } else {
                req.setAttribute("error", "Không tìm thấy đơn đặt phòng thuộc tài khoản của bạn!");
            }
        }

        req.setAttribute("khachHang", kh);
        req.setAttribute("myBookings", myBookings);
        req.setAttribute("mapPhong", mapPhong);
        req.setAttribute("mapLoaiPhong", mapLoaiPhong);
        req.setAttribute("mapDichVu", mapDichVu);
        req.setAttribute("mapHoaDon", mapHoaDonByDatPhong);
        req.setAttribute("mapDaThanhToan", mapDaThanhToan);
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        TaiKhoan currentUser = AuthUtil.getUser(req);
        KhachHang kh = khachHangDAO.findByTaiKhoan(currentUser != null ? currentUser.getIdTaiKhoan() : null);
        Integer idDatPhong = ParamUtil.getInteger(req, "idDatPhong");
        double soTien = ParamUtil.getDouble(req, "soTien", -1);
        String phuongThuc = ParamUtil.getString(req, "phuongThuc", "");

        if (kh == null || idDatPhong == null) {
            setFlash(req, "flashError", "Dữ liệu thanh toán không hợp lệ!");
            resp.sendRedirect(req.getContextPath() + "/account/thanh-toan");
            return;
        }

        // Kiểm tra đúng chủ đơn đặt phòng
        DatPhong dp = datPhongDAO.findById(idDatPhong);
        if (dp == null || !kh.getIdKhachHang().equals(dp.getIdKhachHang()) || "Đã hủy".equalsIgnoreCase(dp.getTrangThai())) {
            setFlash(req, "flashError", "Đơn đặt phòng không hợp lệ hoặc đã bị hủy!");
            resp.sendRedirect(req.getContextPath() + "/account/thanh-toan");
            return;
        }

        HoaDon hd = hoaDonDAO.findByDatPhongId(idDatPhong);
        if (hd == null) {
            hd = hoaDonDAO.createOrUpdateInvoiceByDatPhong(idDatPhong);
        }
        if (hd == null || "Đã hủy".equalsIgnoreCase(hd.getTrangThai()) || "Đã thanh toán".equalsIgnoreCase(hd.getTrangThai())) {
            setFlash(req, "flashError", "Hóa đơn này không thể thanh toán thêm!");
            resp.sendRedirect(req.getContextPath() + "/account/thanh-toan?idDatPhong=" + idDatPhong);
            return;
        }

        // Kiểm tra dữ liệu nhập
        double daTT = thanhToanDAO.sumPaidByHoaDonId(hd.getIdHoaDon());
        double conLai = Math.max(0, hd.getTongTien() - daTT);
        if (Double.isNaN(soTien) || Double.isInfinite(soTien) || soTien <= 0 || soTien > conLai) {
            setFlash(req, "flashError", "Số tiền thanh toán phải lớn hơn 0 và không vượt quá số tiền còn lại!");
            resp.sendRedirect(req.getContextPath() + "/account/thanh-toan?idDatPhong=" + idDatPhong);
            return;
        }
        if (!"Chuyển khoản".equals(phuongThuc)) {
            setFlash(req, "flashError", "Phương thức thanh toán trực tuyến chỉ hỗ trợ Chuyển khoản!");
            resp.sendRedirect(req.getContextPath() + "/account/thanh-toan?idDatPhong=" + idDatPhong);
            return;
        }

        // Khách tự thanh toán online -> idNhanVien = null
        ThanhToan tt = ThanhToan.builder()
                .idHoaDon(hd.getIdHoaDon())
                .soTien(soTien)
                .phuongThuc(phuongThuc)
                .idNhanVien(null)
                .build();

        if (thanhToanDAO.create(tt) > 0) {
            double tongDaTra = daTT + soTien;
            double conLaiMoi = Math.max(0, hd.getTongTien() - tongDaTra);
            String trangThaiMoi = conLaiMoi <= 0 ? "Đã thanh toán" : "Thanh toán một phần";
            Phong phong = phongDAO.findById(dp.getIdPhong());
            String soPhong = phong != null ? phong.getSoPhong() : ("#" + dp.getIdPhong());
            MailUtil.sendPaymentReceiptAsync(
                    currentUser != null ? currentUser.getEmail() : null,
                    kh.getHoTen(),
                    hd.getIdHoaDon(),
                    dp.getIdDatPhong(),
                    soPhong,
                    soTien,
                    phuongThuc,
                    hd.getTongTien(),
                    tongDaTra,
                    conLaiMoi,
                    trangThaiMoi);
            setFlash(req, "flashSuccess", "Thanh toán thành công! Biên lai đã được cập nhật.");
        } else {
            setFlash(req, "flashError", "Thanh toán thất bại, vui lòng thử lại!");
        }
        resp.sendRedirect(req.getContextPath() + "/account/thanh-toan?idDatPhong=" + idDatPhong);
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