package com.homestay.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.homestay.dao.KhachHangDAO;
import com.homestay.dao.NhanVienDAO;
import com.homestay.dao.TaiKhoanDAO;
import com.homestay.dao.VaiTroDAO;
import com.homestay.entity.KhachHang;
import com.homestay.entity.NhanVien;
import com.homestay.entity.TaiKhoan;
import com.homestay.entity.VaiTro;
import com.homestay.util.AuthUtil;
import com.homestay.util.MailUtil;
import com.homestay.util.ParamUtil;

import jakarta.mail.MessagingException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Quản lý tài khoản & nhân viên (Lab 5 - Bài 2, Bài 3 + ASM2). Chỉ Admin (/manager/*).
 *
 *  GET  /manager/tai-khoan                : tìm kiếm + danh sách chia 10 dòng/trang
 *  GET  /manager/tai-khoan/edit?id=1      : đổ thông tin tài khoản lên form để sửa/phân quyền
 *  POST /manager/tai-khoan/create         : tạo tài khoản mới (Admin / Nhân viên / Khách)
 *  POST /manager/tai-khoan/update         : cập nhật thông tin & phân quyền nhân viên
 *  POST /manager/tai-khoan/toggle-status  : khóa / mở khóa tài khoản
 *  POST /manager/tai-khoan/reset-password : tạo mật khẩu ngẫu nhiên, lưu DB & gửi Email
 */
@WebServlet("/manager/tai-khoan/*")
public class TaiKhoanServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/views/manager/tai-khoan.jsp";
    private static final int PAGE_SIZE = 10;

    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
    private final VaiTroDAO vaiTroDAO = new VaiTroDAO();
    private final NhanVienDAO nhanVienDAO = new NhanVienDAO();
    private final KhachHangDAO khachHangDAO = new KhachHangDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        TaiKhoan form = new TaiKhoan();
        String hoTenForm = "";
        String sdtForm = "";
        String chucVuForm = "";

        if ("/edit".equals(req.getPathInfo())) {
            Integer id = ParamUtil.getInteger(req, "id");
            TaiKhoan found = (id != null) ? taiKhoanDAO.findById(id) : null;
            if (found != null) {
                form = found;
                NhanVien nv = nhanVienDAO.findByTaiKhoan(found.getIdTaiKhoan());
                if (nv != null) {
                    hoTenForm = nv.getHoTen();
                    sdtForm = nv.getSdt() != null ? nv.getSdt() : "";
                    chucVuForm = nv.getChucVu() != null ? nv.getChucVu() : "";
                } else {
                    KhachHang kh = khachHangDAO.findByTaiKhoan(found.getIdTaiKhoan());
                    if (kh != null) {
                        hoTenForm = kh.getHoTen();
                        sdtForm = kh.getSdt() != null ? kh.getSdt() : "";
                    }
                }
            } else {
                req.setAttribute("error", "Không tìm thấy tài khoản cần chỉnh sửa!");
            }
        }

        // Đọc thông báo sau khi redirect (Post/Redirect/Get)
        Object flash = req.getSession().getAttribute("flash");
        if (flash != null) {
            req.setAttribute("message", flash);
            req.getSession().removeAttribute("flash");
        }
        Object flashError = req.getSession().getAttribute("flashError");
        if (flashError != null) {
            req.setAttribute("error", flashError);
            req.getSession().removeAttribute("flashError");
        }

        show(req, resp, form, hoTenForm, sdtForm, chucVuForm);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getPathInfo() == null ? "" : req.getPathInfo();
        switch (action) {
            case "/create" -> handleCreate(req, resp);
            case "/update" -> handleUpdate(req, resp);
            case "/toggle-status" -> handleToggleStatus(req, resp);
            case "/reset-password" -> handleResetPassword(req, resp);
            default -> resp.sendRedirect(req.getContextPath() + "/manager/tai-khoan");
        }
    }

    private void handleCreate(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = ParamUtil.getString(req, "username", "");
        String password = ParamUtil.getString(req, "password", "");
        String email = ParamUtil.getString(req, "email", "");
        Integer idVaiTro = ParamUtil.getInteger(req, "idVaiTro");
        String hoTen = ParamUtil.getString(req, "hoTen", "");
        String sdt = ParamUtil.getString(req, "sdt", "");
        String chucVu = ParamUtil.getString(req, "chucVu", "");

        TaiKhoan form = TaiKhoan.builder()
                .username(username)
                .email(email)
                .idVaiTro(idVaiTro)
                .trangThai("Hoạt động")
                .build();

        String error = validateCreate(username, password, email, idVaiTro, hoTen, sdt, chucVu);
        if (error != null) {
            req.setAttribute("error", error);
            show(req, resp, form, hoTen, sdt, chucVu);
            return;
        }

        form.setPassword(password);
        int newTaiKhoanId = taiKhoanDAO.createAndReturnId(form);
        if (newTaiKhoanId <= 0) {
            req.setAttribute("error", "Không thể tạo tài khoản mới. Vui lòng thử lại!");
            show(req, resp, form, hoTen, sdt, chucVu);
            return;
        }

        // Tạo hồ sơ nhân viên hoặc khách hàng tương ứng với vai trò được chọn
        if (idVaiTro == AuthUtil.ROLE_ADMIN || idVaiTro == AuthUtil.ROLE_EMPLOYEE) {
            String finalChucVu = chucVu.isEmpty()
                    ? (idVaiTro == AuthUtil.ROLE_ADMIN ? "Admin" : "Lễ tân")
                    : chucVu;
            nhanVienDAO.create(NhanVien.builder()
                    .hoTen(hoTen)
                    .sdt(sdt.isEmpty() ? null : sdt)
                    .chucVu(finalChucVu)
                    .idTaiKhoan(newTaiKhoanId)
                    .build());
        } else {
            khachHangDAO.create(KhachHang.builder()
                    .hoTen(hoTen)
                    .sdt(sdt.isEmpty() ? null : sdt)
                    .idTaiKhoan(newTaiKhoanId)
                    .build());
        }

        req.getSession().setAttribute("flash", "Tạo tài khoản \"" + username + "\" thành công!");
        resp.sendRedirect(buildListRedirectUrl(req));
    }

    private void handleUpdate(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer idTaiKhoan = ParamUtil.getInteger(req, "idTaiKhoan");
        String email = ParamUtil.getString(req, "email", "");
        Integer idVaiTro = ParamUtil.getInteger(req, "idVaiTro");
        String hoTen = ParamUtil.getString(req, "hoTen", "");
        String sdt = ParamUtil.getString(req, "sdt", "");
        String chucVu = ParamUtil.getString(req, "chucVu", "");

        TaiKhoan existing = (idTaiKhoan != null) ? taiKhoanDAO.findById(idTaiKhoan) : null;
        if (existing == null) {
            req.getSession().setAttribute("flashError", "Vui lòng chọn tài khoản hợp lệ cần cập nhật!");
            resp.sendRedirect(buildListRedirectUrl(req));
            return;
        }

        TaiKhoan form = TaiKhoan.builder()
                .idTaiKhoan(existing.getIdTaiKhoan())
                .username(existing.getUsername())
                .email(email)
                .trangThai(existing.getTrangThai())
                .idVaiTro(idVaiTro)
                .build();

        String error = validateUpdate(req, existing, email, idVaiTro, hoTen, sdt, chucVu);
        if (error != null) {
            req.setAttribute("error", error);
            show(req, resp, form, hoTen, sdt, chucVu);
            return;
        }

        int updated = taiKhoanDAO.updateEmailAndRole(existing.getIdTaiKhoan(), email, idVaiTro);
        if (updated <= 0) {
            req.setAttribute("error", "Cập nhật thông tin tài khoản thất bại!");
            show(req, resp, form, hoTen, sdt, chucVu);
            return;
        }

        // Đồng bộ hồ sơ nhân viên / khách hàng khi cập nhật hoặc phân quyền
        NhanVien nv = nhanVienDAO.findByTaiKhoan(existing.getIdTaiKhoan());
        if (idVaiTro == AuthUtil.ROLE_ADMIN || idVaiTro == AuthUtil.ROLE_EMPLOYEE) {
            String finalChucVu = chucVu.isEmpty()
                    ? (idVaiTro == AuthUtil.ROLE_ADMIN ? "Admin" : "Lễ tân")
                    : chucVu;
            if (nv != null) {
                nv.setHoTen(hoTen);
                nv.setSdt(sdt.isEmpty() ? null : sdt);
                nv.setChucVu(finalChucVu);
                nhanVienDAO.update(nv);
                nhanVienDAO.phanQuyen(nv.getIdNhanVien(), idVaiTro, finalChucVu);
            } else {
                nhanVienDAO.create(NhanVien.builder()
                        .hoTen(hoTen)
                        .sdt(sdt.isEmpty() ? null : sdt)
                        .chucVu(finalChucVu)
                        .idTaiKhoan(existing.getIdTaiKhoan())
                        .build());
            }
        } else {
            KhachHang kh = khachHangDAO.findByTaiKhoan(existing.getIdTaiKhoan());
            if (kh != null && !hoTen.isEmpty()) {
                kh.setHoTen(hoTen);
                kh.setSdt(sdt.isEmpty() ? null : sdt);
                khachHangDAO.update(kh);
            } else if (kh == null) {
                khachHangDAO.create(KhachHang.builder()
                        .hoTen(hoTen.isEmpty() ? existing.getUsername() : hoTen)
                        .sdt(sdt.isEmpty() ? null : sdt)
                        .idTaiKhoan(existing.getIdTaiKhoan())
                        .build());
            }
        }

        req.getSession().setAttribute("flash", "Cập nhật & phân quyền tài khoản \"" + existing.getUsername() + "\" thành công!");
        resp.sendRedirect(buildListRedirectUrl(req));
    }

    private void handleToggleStatus(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Integer idTaiKhoan = ParamUtil.getInteger(req, "idTaiKhoan");
        TaiKhoan target = (idTaiKhoan != null) ? taiKhoanDAO.findById(idTaiKhoan) : null;
        TaiKhoan currentUser = AuthUtil.getUser(req);

        if (target == null) {
            req.getSession().setAttribute("flashError", "Không tìm thấy tài khoản cần thay đổi trạng thái!");
        } else if (currentUser != null && target.getIdTaiKhoan().equals(currentUser.getIdTaiKhoan())) {
            req.getSession().setAttribute("flashError", "Không thể tự khóa tài khoản đang đăng nhập!");
        } else {
            String nextStatus = "Hoạt động".equalsIgnoreCase(target.getTrangThai()) ? "Bị khóa" : "Hoạt động";
            if (taiKhoanDAO.updateTrangThai(target.getIdTaiKhoan(), nextStatus) > 0) {
                String actionText = "Bị khóa".equals(nextStatus) ? "Đã khóa" : "Đã mở khóa";
                req.getSession().setAttribute("flash", actionText + " tài khoản \"" + target.getUsername() + "\".");
            } else {
                req.getSession().setAttribute("flashError", "Không thể cập nhật trạng thái tài khoản!");
            }
        }
        resp.sendRedirect(buildListRedirectUrl(req));
    }

    private void handleResetPassword(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Integer idTaiKhoan = ParamUtil.getInteger(req, "idTaiKhoan");
        TaiKhoan target = (idTaiKhoan != null) ? taiKhoanDAO.findById(idTaiKhoan) : null;

        if (target == null) {
            req.getSession().setAttribute("flashError", "Không tìm thấy tài khoản cần cấp lại mật khẩu!");
            resp.sendRedirect(buildListRedirectUrl(req));
            return;
        }
        if (target.getEmail() == null || !target.getEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            req.getSession().setAttribute("flashError",
                    "Tài khoản \"" + target.getUsername() + "\" chưa có Email hợp lệ để gửi mật khẩu!");
            resp.sendRedirect(buildListRedirectUrl(req));
            return;
        }
        if (!MailUtil.isConfigured()) {
            req.getSession().setAttribute("flashError",
                    "Chưa cấu hình Gmail gửi thư trong MailUtil.java (hãy điền Gmail và App Password rồi thử lại)!");
            resp.sendRedirect(buildListRedirectUrl(req));
            return;
        }

        String newPassword = MailUtil.generateRandomPassword(8);
        try {
            MailUtil.sendResetPasswordEmail(target.getEmail(), target.getUsername(), newPassword);
            if (taiKhoanDAO.updatePassword(target.getIdTaiKhoan(), newPassword) > 0) {
                req.getSession().setAttribute("flash",
                        "Đã cấp lại mật khẩu ngẫu nhiên cho \"" + target.getUsername()
                                + "\" và gửi tới " + target.getEmail() + "!");
            } else {
                req.getSession().setAttribute("flashError",
                        "Đã gửi Email nhưng không lưu được mật khẩu mới vào cơ sở dữ liệu!");
            }
        } catch (MessagingException e) {
            e.printStackTrace();
            req.getSession().setAttribute("flashError",
                    "Gửi Email thất bại (" + e.getMessage() + "). Mật khẩu cũ vẫn được giữ nguyên.");
        }
        resp.sendRedirect(buildListRedirectUrl(req));
    }

    private String validateCreate(String username, String password, String email, Integer idVaiTro,
            String hoTen, String sdt, String chucVu) {
        if (!username.matches("^[a-zA-Z0-9._-]{3,50}$")) {
            return "Tên đăng nhập dài 3–50 ký tự, chỉ gồm chữ cái, số hoặc dấu . _ - (không khoảng trắng)!";
        }
        if (taiKhoanDAO.findByUsername(username) != null) {
            return "Tên đăng nhập \"" + username + "\" đã tồn tại!";
        }
        if (password.length() < 3 || password.length() > 50) {
            return "Mật khẩu phải từ 3 đến 50 ký tự!";
        }
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") || email.length() > 100) {
            return "Vui lòng nhập địa chỉ Email hợp lệ!";
        }
        if (taiKhoanDAO.findByEmail(email) != null) {
            return "Email \"" + email + "\" đã được sử dụng cho tài khoản khác!";
        }
        if (idVaiTro == null || (idVaiTro != 1 && idVaiTro != 2 && idVaiTro != 3)) {
            return "Vui lòng chọn vai trò hợp lệ!";
        }
        if (hoTen.isEmpty() || hoTen.length() > 100) {
            return "Họ và tên không được để trống (tối đa 100 ký tự)!";
        }
        if (!sdt.isEmpty() && !sdt.matches("^[0-9+\\-\\s]{8,15}$")) {
            return "Số điện thoại phải từ 8 đến 15 chữ số!";
        }
        if (chucVu.length() > 50) {
            return "Chức vụ tối đa 50 ký tự!";
        }
        return null;
    }

    private String validateUpdate(HttpServletRequest req, TaiKhoan existing, String email, Integer idVaiTro,
            String hoTen, String sdt, String chucVu) {
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") || email.length() > 100) {
            return "Vui lòng nhập địa chỉ Email hợp lệ!";
        }
        TaiKhoan byEmail = taiKhoanDAO.findByEmail(email);
        if (byEmail != null && !byEmail.getIdTaiKhoan().equals(existing.getIdTaiKhoan())) {
            return "Email \"" + email + "\" đã thuộc về tài khoản khác!";
        }
        if (idVaiTro == null || (idVaiTro != 1 && idVaiTro != 2 && idVaiTro != 3)) {
            return "Vui lòng chọn vai trò hợp lệ!";
        }
        TaiKhoan currentUser = AuthUtil.getUser(req);
        if (currentUser != null && existing.getIdTaiKhoan().equals(currentUser.getIdTaiKhoan())
                && idVaiTro != AuthUtil.ROLE_ADMIN) {
            return "Không thể tự hạ quyền tài khoản Admin đang đăng nhập!";
        }
        if ((idVaiTro == AuthUtil.ROLE_ADMIN || idVaiTro == AuthUtil.ROLE_EMPLOYEE) && hoTen.isEmpty()) {
            return "Họ và tên nhân viên không được để trống!";
        }
        if (hoTen.length() > 100) {
            return "Họ và tên tối đa 100 ký tự!";
        }
        if (!sdt.isEmpty() && !sdt.matches("^[0-9+\\-\\s]{8,15}$")) {
            return "Số điện thoại phải từ 8 đến 15 chữ số!";
        }
        if (chucVu.length() > 50) {
            return "Chức vụ tối đa 50 ký tự!";
        }
        return null;
    }

    private void show(HttpServletRequest req, HttpServletResponse resp, TaiKhoan form,
            String hoTenForm, String sdtForm, String chucVuForm) throws ServletException, IOException {
        String keyword = getFilterParam(req, "filterKeyword", "keyword");
        String emailFilter = getFilterParam(req, "filterEmail", "email");
        Integer vaiTroFilter = ParamUtil.getInteger(req, "filterVaiTro");
        if (vaiTroFilter == null && "GET".equalsIgnoreCase(req.getMethod())) {
            vaiTroFilter = ParamUtil.getInteger(req, "vaiTro");
        }
        String trangThaiFilter = getFilterParam(req, "filterTrangThai", "trangThai");
        int page = Math.max(1, ParamUtil.getInt(req, "page", 1));

        int totalItems = taiKhoanDAO.countSearch(keyword, emailFilter, vaiTroFilter, trangThaiFilter);
        int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / PAGE_SIZE));
        if (page > totalPages) {
            page = totalPages;
        }
        List<TaiKhoan> items = taiKhoanDAO.search(keyword, emailFilter, vaiTroFilter, trangThaiFilter, page, PAGE_SIZE);

        List<VaiTro> listVaiTro = vaiTroDAO.findAll();
        Map<Integer, VaiTro> mapVaiTro = new LinkedHashMap<>();
        for (VaiTro vt : listVaiTro) {
            mapVaiTro.put(vt.getIdVaiTro(), vt);
        }

        Map<Integer, NhanVien> mapNhanVien = new LinkedHashMap<>();
        for (NhanVien nv : nhanVienDAO.findAll()) {
            mapNhanVien.put(nv.getIdTaiKhoan(), nv);
        }

        Map<Integer, KhachHang> mapKhachHang = new LinkedHashMap<>();
        for (KhachHang kh : khachHangDAO.findAll()) {
            if (kh.getIdTaiKhoan() != null) {
                mapKhachHang.put(kh.getIdTaiKhoan(), kh);
            }
        }

        req.setAttribute("form", form);
        req.setAttribute("hoTenForm", hoTenForm);
        req.setAttribute("sdtForm", sdtForm);
        req.setAttribute("chucVuForm", chucVuForm);

        req.setAttribute("items", items);
        req.setAttribute("listVaiTro", listVaiTro);
        req.setAttribute("mapVaiTro", mapVaiTro);
        req.setAttribute("mapNhanVien", mapNhanVien);
        req.setAttribute("mapKhachHang", mapKhachHang);

        req.setAttribute("keyword", keyword);
        req.setAttribute("emailFilter", emailFilter);
        req.setAttribute("vaiTroFilter", vaiTroFilter);
        req.setAttribute("trangThaiFilter", trangThaiFilter);
        req.setAttribute("currentPage", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("totalItems", totalItems);
        req.setAttribute("mailConfigured", MailUtil.isConfigured());

        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    private String getFilterParam(HttpServletRequest req, String postName, String getName) {
        String val = ParamUtil.getString(req, postName);
        if (val != null) {
            return val;
        }
        if ("GET".equalsIgnoreCase(req.getMethod())) {
            return ParamUtil.getString(req, getName, "");
        }
        return "";
    }

    private String buildListRedirectUrl(HttpServletRequest req) {
        StringBuilder url = new StringBuilder(req.getContextPath()).append("/manager/tai-khoan");
        String keyword = ParamUtil.getString(req, "filterKeyword");
        String email = ParamUtil.getString(req, "filterEmail");
        Integer vaiTro = ParamUtil.getInteger(req, "filterVaiTro");
        String trangThai = ParamUtil.getString(req, "filterTrangThai");
        int page = ParamUtil.getInt(req, "page", 1);

        String sep = "?";
        if (keyword != null) {
            url.append(sep).append("keyword=").append(encode(keyword));
            sep = "&";
        }
        if (email != null) {
            url.append(sep).append("email=").append(encode(email));
            sep = "&";
        }
        if (vaiTro != null) {
            url.append(sep).append("vaiTro=").append(vaiTro);
            sep = "&";
        }
        if (trangThai != null) {
            url.append(sep).append("trangThai=").append(encode(trangThai));
            sep = "&";
        }
        if (page > 1) {
            url.append(sep).append("page=").append(page);
        }
        return url.toString();
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
