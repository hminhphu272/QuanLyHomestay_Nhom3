package com.homestay.controller;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.homestay.dao.ChiTietDichVuDAO;
import com.homestay.dao.DichVuDAO;
import com.homestay.entity.ChiTietDichVu;
import com.homestay.entity.DichVu;
import com.homestay.util.ParamUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Quản lý danh mục dịch vụ - CRUD (Admin). AuthFilter đã chặn /manager/* chỉ cho Admin.
 *
 *  GET  /manager/dich-vu              : danh sách + form trống
 *  GET  /manager/dich-vu/edit?id=1    : đổ dữ liệu lên form
 *  POST /manager/dich-vu/create       : thêm mới
 *  POST /manager/dich-vu/update       : cập nhật
 *  POST /manager/dich-vu/delete       : xóa (cấm nếu dịch vụ đã được khách sử dụng)
 */
@WebServlet("/manager/dich-vu/*")
public class DichVuManagerServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/views/manager/dich-vu.jsp";
    private static final double MAX_GIA = 100_000_000d;

    private final DichVuDAO dao = new DichVuDAO();
    private final ChiTietDichVuDAO chiTietDAO = new ChiTietDichVuDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        DichVu form = new DichVu();
        if ("/edit".equals(req.getPathInfo())) {
            Integer id = ParamUtil.getInteger(req, "id");
            DichVu found = (id != null) ? dao.findById(id) : null;
            if (found != null) {
                form = found;
            } else {
                req.setAttribute("error", "Không tìm thấy dịch vụ cần sửa!");
            }
        }
        // Thông báo từ lần redirect trước (Post/Redirect/Get)
        Object flash = req.getSession().getAttribute("flash");
        if (flash != null) {
            req.setAttribute("message", flash);
            req.getSession().removeAttribute("flash");
        }
        show(req, resp, form);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getPathInfo() == null ? "" : req.getPathInfo();
        DichVu form = readForm(req);

        switch (action) {
            case "/create" -> {
                form.setIdDichVu(null);
                String error = validate(form);
                if (error != null) {
                    req.setAttribute("error", error);
                    show(req, resp, form);
                    return;
                }
                redirect(req, resp, dao.create(form) > 0 ? "Thêm dịch vụ thành công!" : null,
                        "Thêm dịch vụ thất bại!", form);
            }
            case "/update" -> {
                if (form.getIdDichVu() == null) {
                    req.setAttribute("error", "Vui lòng chọn dịch vụ cần cập nhật!");
                    show(req, resp, form);
                    return;
                }
                if (dao.findById(form.getIdDichVu()) == null) {
                    req.setAttribute("error", "Dịch vụ không còn tồn tại!");
                    show(req, resp, new DichVu());
                    return;
                }
                String error = validate(form);
                if (error != null) {
                    req.setAttribute("error", error);
                    show(req, resp, form);
                    return;
                }
                redirect(req, resp, dao.update(form) > 0 ? "Cập nhật dịch vụ thành công!" : null,
                        "Cập nhật thất bại!", form);
            }
            case "/delete" -> {
                if (form.getIdDichVu() == null) {
                    req.setAttribute("error", "Vui lòng chọn dịch vụ cần xóa!");
                    show(req, resp, form);
                    return;
                }
                if (dao.findById(form.getIdDichVu()) == null) {
                    req.setAttribute("error", "Dịch vụ không còn tồn tại!");
                    show(req, resp, new DichVu());
                    return;
                }
                // Xóa an toàn: dịch vụ đã có khách sử dụng thì giữ lại để không mất lịch sử hóa đơn
                int used = countUsage().getOrDefault(form.getIdDichVu(), 0);
                if (used > 0) {
                    req.setAttribute("error", "Không thể xóa: dịch vụ này đã được sử dụng " + used
                            + " lượt trong các đơn đặt phòng!");
                    show(req, resp, dao.findById(form.getIdDichVu()));
                    return;
                }
                redirect(req, resp, dao.delete(form.getIdDichVu()) > 0 ? "Xóa dịch vụ thành công!" : null,
                        "Xóa dịch vụ thất bại!", form);
            }
            default -> resp.sendRedirect(req.getContextPath() + "/manager/dich-vu");
        }
    }

    /** Thành công -> redirect (tránh submit lại khi F5); thất bại -> hiện lỗi, giữ dữ liệu form */
    private void redirect(HttpServletRequest req, HttpServletResponse resp, String success, String fail,
            DichVu form) throws ServletException, IOException {
        if (success != null) {
            req.getSession().setAttribute("flash", success);
            resp.sendRedirect(req.getContextPath() + "/manager/dich-vu");
        } else {
            req.setAttribute("error", fail);
            show(req, resp, form);
        }
    }

    private DichVu readForm(HttpServletRequest req) {
        double gia = ParamUtil.getDouble(req, "donGia", -1);
        return DichVu.builder()
                .idDichVu(ParamUtil.getInteger(req, "idDichVu"))
                .tenDichVu(ParamUtil.getString(req, "tenDichVu", ""))
                .donGia(gia < 0 ? null : gia)
                .build();
    }

    private String validate(DichVu f) {
        if (f.getTenDichVu().isEmpty()) {
            return "Tên dịch vụ không được để trống!";
        }
        if (f.getTenDichVu().length() > 100) {
            return "Tên dịch vụ tối đa 100 ký tự!";
        }
        if (f.getDonGia() == null) {
            return "Đơn giá phải là số và không được âm!";
        }
        if (f.getDonGia() != Math.floor(f.getDonGia())) {
            return "Đơn giá phải là số nguyên (đơn vị đồng)!";
        }
        if (f.getDonGia() > MAX_GIA) {
            return "Đơn giá quá lớn (tối đa 100.000.000₫)!";
        }
        for (DichVu dv : dao.findAll()) {
            boolean sameName = dv.getTenDichVu().equalsIgnoreCase(f.getTenDichVu());
            boolean sameRecord = f.getIdDichVu() != null && f.getIdDichVu().equals(dv.getIdDichVu());
            if (sameName && !sameRecord) {
                return "Tên dịch vụ \"" + f.getTenDichVu() + "\" đã tồn tại!";
            }
        }
        return null;
    }

    /** Map idDichVu -> số lượt đã được dùng (không dùng DTO) */
    private Map<Integer, Integer> countUsage() {
        Map<Integer, Integer> usage = new HashMap<>();
        for (ChiTietDichVu ct : chiTietDAO.findAll()) {
            usage.merge(ct.getIdDichVu(), 1, Integer::sum);
        }
        return usage;
    }

    private void show(HttpServletRequest req, HttpServletResponse resp, DichVu form)
            throws ServletException, IOException {
        Map<Integer, Integer> usage = countUsage();
        req.setAttribute("form", form);
        req.setAttribute("formUsage", form.getIdDichVu() == null ? 0 : usage.getOrDefault(form.getIdDichVu(), 0));
        req.setAttribute("items", dao.findAll());
        req.setAttribute("usageMap", usage);
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }
}