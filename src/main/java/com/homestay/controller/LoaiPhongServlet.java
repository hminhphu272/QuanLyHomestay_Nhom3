package com.homestay.controller;

import java.io.IOException;

import com.homestay.dao.LoaiPhongDAO;
import com.homestay.entity.LoaiPhong;
import com.homestay.util.ParamUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Quản lý danh mục loại phòng - CRUD (Lab4 - Bài 4). Chỉ Admin (AuthFilter chặn /manager/*).
 *
 *  GET  /manager/loai-phong              : danh sách + form trống
 *  GET  /manager/loai-phong/edit?id=1    : đổ dữ liệu lên form
 *  POST /manager/loai-phong/create       : thêm mới
 *  POST /manager/loai-phong/update       : cập nhật
 *  POST /manager/loai-phong/delete       : xóa
 */
@WebServlet("/manager/loai-phong/*")
public class LoaiPhongServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/views/manager/loai-phong.jsp";
    private final LoaiPhongDAO dao = new LoaiPhongDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        LoaiPhong form = new LoaiPhong();
        if ("/edit".equals(req.getPathInfo())) {
            Integer id = ParamUtil.getInteger(req, "id");
            LoaiPhong found = (id != null) ? dao.findById(id) : null;
            if (found != null) {
                form = found;
            } else {
                req.setAttribute("error", "Không tìm thấy loại phòng cần sửa!");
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
        LoaiPhong form = readForm(req);

        switch (action) {
            case "/create" -> {
                String error = validate(req, form);
                if (error != null) {
                    req.setAttribute("error", error);
                    show(req, resp, form);
                    return;
                }
                form.setIdLoaiPhong(null);
                redirect(req, resp, dao.create(form) > 0 ? "Thêm loại phòng thành công!" : null,
                        "Thêm loại phòng thất bại!", form);
            }
            case "/update" -> {
                String error = (form.getIdLoaiPhong() == null) ? "Vui lòng chọn loại phòng cần cập nhật!" : validate(req, form);
                if (error != null) {
                    req.setAttribute("error", error);
                    show(req, resp, form);
                    return;
                }
                redirect(req, resp, dao.update(form) > 0 ? "Cập nhật loại phòng thành công!" : null,
                        "Cập nhật thất bại!", form);
            }
            case "/delete" -> {
                if (form.getIdLoaiPhong() == null) {
                    req.setAttribute("error", "Vui lòng chọn loại phòng cần xóa!");
                    show(req, resp, form);
                    return;
                }
                redirect(req, resp, dao.delete(form.getIdLoaiPhong()) > 0 ? "Xóa loại phòng thành công!" : null,
                        "Không thể xóa: vẫn còn phòng thuộc loại này!", form);
            }
            default -> resp.sendRedirect(req.getContextPath() + "/manager/loai-phong");
        }
    }

    /** Thành công -> redirect (tránh submit lại khi F5); thất bại -> hiện lỗi, giữ dữ liệu form */
    private void redirect(HttpServletRequest req, HttpServletResponse resp, String success, String fail,
            LoaiPhong form) throws ServletException, IOException {
        if (success != null) {
            req.getSession().setAttribute("flash", success);
            resp.sendRedirect(req.getContextPath() + "/manager/loai-phong");
        } else {
            req.setAttribute("error", fail);
            show(req, resp, form);
        }
    }

    private LoaiPhong readForm(HttpServletRequest req) {
        double gia = ParamUtil.getDouble(req, "gia", -1);
        int sucChua = ParamUtil.getInt(req, "sucChua", 0);
        return LoaiPhong.builder()
                .idLoaiPhong(ParamUtil.getInteger(req, "idLoaiPhong"))
                .tenLoai(ParamUtil.getString(req, "tenLoai", ""))
                .gia(gia < 0 ? null : gia)
                .sucChua(sucChua <= 0 ? null : sucChua)
                .moTa(ParamUtil.getString(req, "moTa", ""))
                .build();
    }

    private String validate(HttpServletRequest req, LoaiPhong f) {
        if (f.getTenLoai().isEmpty()) return "Tên loại phòng không được để trống!";
        if (f.getTenLoai().length() > 100) return "Tên loại phòng tối đa 100 ký tự!";
        if (f.getGia() == null) return "Giá phải là số và không được âm!";
        if (f.getGia() != Math.floor(f.getGia())) return "Đơn giá phải là số nguyên (đơn vị đồng)!";
        if (f.getGia() > 100_000_000d) return "Đơn giá tối đa 100.000.000₫!";
        if (f.getSucChua() == null) return "Sức chứa phải là số nguyên lớn hơn 0!";
        if (f.getMoTa().length() > 500) return "Mô tả tối đa 500 ký tự!";
        for (LoaiPhong lp : dao.findAll()) {
            boolean sameName = lp.getTenLoai().equalsIgnoreCase(f.getTenLoai());
            boolean sameRecord = f.getIdLoaiPhong() != null && f.getIdLoaiPhong().equals(lp.getIdLoaiPhong());
            if (sameName && !sameRecord) {
                return "Tên loại phòng \"" + f.getTenLoai() + "\" đã tồn tại!";
            }
        }
        return null;
    }

    private void show(HttpServletRequest req, HttpServletResponse resp, LoaiPhong form)
            throws ServletException, IOException {
        req.setAttribute("form", form);
        req.setAttribute("items", dao.findAll());
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }
}
