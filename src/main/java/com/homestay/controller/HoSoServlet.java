package com.homestay.controller;

import java.io.IOException;
import java.util.regex.Pattern;

import com.homestay.dao.KhachHangDAO;
import com.homestay.dao.NhanVienDAO;
import com.homestay.dao.TaiKhoanDAO;
import com.homestay.entity.KhachHang;
import com.homestay.entity.NhanVien;
import com.homestay.entity.TaiKhoan;
import com.homestay.util.AuthUtil;
import com.homestay.util.ParamUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/account/ho-so")
public class HoSoServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/views/account/ho-so.jsp";
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^0[0-9]{9,10}$");
    private static final Pattern CCCD_PATTERN = Pattern.compile("^[0-9]{9,12}$");

    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
    private final KhachHangDAO khachHangDAO = new KhachHangDAO();
    private final NhanVienDAO nhanVienDAO = new NhanVienDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        TaiKhoan current = loadFreshUser(req);
        if (current == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        Object flash = req.getSession().getAttribute("flash");
        if (flash != null) {
            req.setAttribute("message", flash);
            req.getSession().removeAttribute("flash");
        }

        showView(req, resp, current, null, null, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        TaiKhoan current = loadFreshUser(req);
        if (current == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String action = ParamUtil.getString(req, "action", "profile");
        if ("password".equals(action)) {
            handleChangePassword(req, resp, current);
        } else {
            handleUpdateProfile(req, resp, current);
        }
    }

    private void handleUpdateProfile(HttpServletRequest req, HttpServletResponse resp, TaiKhoan current)
            throws ServletException, IOException {
        String email = ParamUtil.getString(req, "email", "").trim().toLowerCase();
        String hoTen = ParamUtil.getString(req, "hoTen", "").trim();
        String sdt = ParamUtil.getString(req, "sdt", "").trim();
        String cccd = ParamUtil.getString(req, "cccd", "").trim();
        String diaChi = ParamUtil.getString(req, "diaChi", "").trim();

        boolean isStaffAccount = current.getIdVaiTro() == AuthUtil.ROLE_ADMIN
                || current.getIdVaiTro() == AuthUtil.ROLE_EMPLOYEE;

        NhanVien nv = isStaffAccount ? nhanVienDAO.findByTaiKhoan(current.getIdTaiKhoan()) : null;
        KhachHang kh = isStaffAccount ? null : khachHangDAO.findByTaiKhoan(current.getIdTaiKhoan());

        String error = validateProfile(email, hoTen, sdt, cccd, diaChi, !isStaffAccount);
        if (error == null) {
            TaiKhoan emailOwner = taiKhoanDAO.findByEmail(email);
            if (emailOwner != null && !emailOwner.getIdTaiKhoan().equals(current.getIdTaiKhoan())) {
                error = "Email này đã được sử dụng cho tài khoản khác!";
            }
        }

        if (error != null) {
            if (isStaffAccount && nv != null) {
                nv.setHoTen(hoTen);
                nv.setSdt(sdt);
            } else if (!isStaffAccount) {
                if (kh == null) {
                    kh = KhachHang.builder().idTaiKhoan(current.getIdTaiKhoan()).build();
                }
                kh.setHoTen(hoTen);
                kh.setSdt(sdt);
                kh.setCccd(cccd);
                kh.setDiaChi(diaChi);
            }
            req.setAttribute("error", error);
            showView(req, resp, current, email, kh, nv);
            return;
        }

        String oldEmail = current.getEmail() == null ? "" : current.getEmail().trim().toLowerCase();
        if (!email.equals(oldEmail)) {
            current.setEmail(email);
            if (taiKhoanDAO.update(current) <= 0) {
                req.setAttribute("error", "Cập nhật email thất bại, vui lòng thử lại!");
                showView(req, resp, current, email, kh, nv);
                return;
            }
        }

        int profileResult;
        if (isStaffAccount) {
            if (nv == null) {
                req.setAttribute("error", "Không tìm thấy hồ sơ nhân viên tương ứng!");
                showView(req, resp, current, email, null, null);
                return;
            }
            nv.setHoTen(hoTen);
            nv.setSdt(sdt.isEmpty() ? null : sdt);
            profileResult = nhanVienDAO.update(nv);
        } else {
            if (kh == null) {
                kh = KhachHang.builder()
                        .hoTen(hoTen)
                        .sdt(sdt.isEmpty() ? null : sdt)
                        .cccd(cccd.isEmpty() ? null : cccd)
                        .diaChi(diaChi.isEmpty() ? null : diaChi)
                        .idTaiKhoan(current.getIdTaiKhoan())
                        .build();
                profileResult = khachHangDAO.create(kh);
            } else {
                kh.setHoTen(hoTen);
                kh.setSdt(sdt.isEmpty() ? null : sdt);
                kh.setCccd(cccd.isEmpty() ? null : cccd);
                kh.setDiaChi(diaChi.isEmpty() ? null : diaChi);
                profileResult = khachHangDAO.update(kh);
            }
        }

        if (profileResult > 0) {
            TaiKhoan refreshed = taiKhoanDAO.findById(current.getIdTaiKhoan());
            if (refreshed != null) {
                AuthUtil.setUser(req, refreshed);
            }
            req.getSession().setAttribute("flash", "Cập nhật thông tin cá nhân thành công!");
            resp.sendRedirect(req.getContextPath() + "/account/ho-so");
            return;
        }

        req.setAttribute("error", "Cập nhật hồ sơ thất bại, vui lòng thử lại!");
        showView(req, resp, current, email, kh, nv);
    }

    private void handleChangePassword(HttpServletRequest req, HttpServletResponse resp, TaiKhoan current)
            throws ServletException, IOException {
        String matKhauCu = ParamUtil.getString(req, "matKhauCu", "");
        String matKhauMoi = ParamUtil.getString(req, "matKhauMoi", "");
        String xacNhanMatKhau = ParamUtil.getString(req, "xacNhanMatKhau", "");

        String error = null;
        if (matKhauCu.isEmpty()) {
            error = "Vui lòng nhập mật khẩu hiện tại!";
        } else if (matKhauMoi.length() < 6 || matKhauMoi.length() > 100) {
            error = "Mật khẩu mới phải từ 6 đến 100 ký tự!";
        } else if (!matKhauMoi.equals(xacNhanMatKhau)) {
            error = "Xác nhận mật khẩu mới không khớp!";
        } else if (matKhauCu.equals(matKhauMoi)) {
            error = "Mật khẩu mới phải khác mật khẩu hiện tại!";
        }

        if (error != null) {
            req.setAttribute("passwordError", error);
            showView(req, resp, current, null, null, null);
            return;
        }

        try {
            int updated = taiKhoanDAO.changePassword(current.getIdTaiKhoan(), matKhauCu, matKhauMoi);
            if (updated > 0) {
                TaiKhoan refreshed = taiKhoanDAO.findById(current.getIdTaiKhoan());
                if (refreshed != null) {
                    AuthUtil.setUser(req, refreshed);
                }
                req.getSession().setAttribute("flash", "Đổi mật khẩu thành công!");
                resp.sendRedirect(req.getContextPath() + "/account/ho-so");
                return;
            }
            req.setAttribute("passwordError", "Mật khẩu hiện tại không đúng!");
        } catch (Exception e) {
            req.setAttribute("passwordError", "Mật khẩu hiện tại không đúng hoặc không thể đổi mật khẩu!");
        }

        showView(req, resp, current, null, null, null);
    }

    private String validateProfile(String email, String hoTen, String sdt, String cccd, String diaChi,
            boolean isCustomer) {
        if (email.isEmpty()) return "Email không được để trống!";
        if (email.length() > 100 || !EMAIL_PATTERN.matcher(email).matches()) {
            return "Email không đúng định dạng hoặc vượt quá 100 ký tự!";
        }
        if (hoTen.isEmpty()) return "Họ và tên không được để trống!";
        if (hoTen.length() > 100) return "Họ và tên tối đa 100 ký tự!";
        if (!sdt.isEmpty() && (sdt.length() > 15 || !PHONE_PATTERN.matcher(sdt).matches())) {
            return "Số điện thoại phải bắt đầu bằng số 0 và gồm 10–11 chữ số!";
        }
        if (isCustomer) {
            if (!cccd.isEmpty() && (cccd.length() > 20 || !CCCD_PATTERN.matcher(cccd).matches())) {
                return "Số CCCD/CMND phải gồm 9–12 chữ số!";
            }
            if (diaChi.length() > 200) return "Địa chỉ tối đa 200 ký tự!";
        }
        return null;
    }

    private TaiKhoan loadFreshUser(HttpServletRequest req) {
        TaiKhoan sessionUser = AuthUtil.getUser(req);
        if (sessionUser == null || sessionUser.getIdTaiKhoan() == null) {
            return null;
        }
        TaiKhoan fresh = taiKhoanDAO.findById(sessionUser.getIdTaiKhoan());
        if (fresh != null) {
            AuthUtil.setUser(req, fresh);
            return fresh;
        }
        return sessionUser;
    }

    private void showView(HttpServletRequest req, HttpServletResponse resp, TaiKhoan account,
            String emailOverride, KhachHang khOverride, NhanVien nvOverride)
            throws ServletException, IOException {
        boolean isStaffAccount = account.getIdVaiTro() == AuthUtil.ROLE_ADMIN
                || account.getIdVaiTro() == AuthUtil.ROLE_EMPLOYEE;

        NhanVien nhanVien = nvOverride != null ? nvOverride
                : (isStaffAccount ? nhanVienDAO.findByTaiKhoan(account.getIdTaiKhoan()) : null);
        KhachHang khachHang = khOverride != null ? khOverride
                : (!isStaffAccount ? khachHangDAO.findByTaiKhoan(account.getIdTaiKhoan()) : null);

        req.setAttribute("account", account);
        req.setAttribute("emailValue", emailOverride != null ? emailOverride : account.getEmail());
        req.setAttribute("isStaffAccount", isStaffAccount);
        req.setAttribute("nhanVien", nhanVien);
        req.setAttribute("khachHang", khachHang);
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }
}