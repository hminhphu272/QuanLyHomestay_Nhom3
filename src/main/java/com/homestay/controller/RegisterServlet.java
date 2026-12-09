package com.homestay.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import com.homestay.dao.TaiKhoanDAO;
import com.homestay.util.AuthUtil;
import com.homestay.util.ParamUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/views/auth/register.jsp";
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9._-]{3,50}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^0[0-9]{9,10}$");
    private static final Pattern CCCD_PATTERN = Pattern.compile("^[0-9]{9,12}$");

    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (AuthUtil.isAuthenticated(req)) {
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }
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
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (AuthUtil.isAuthenticated(req)) {
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }

        String rawUsername = ParamUtil.getString(req, "username", "").trim();
        String email = ParamUtil.getString(req, "email", "").trim().toLowerCase();
        String password = ParamUtil.getString(req, "password", "");
        String confirmPassword = ParamUtil.getString(req, "confirmPassword", "");
        String hoTen = ParamUtil.getString(req, "hoTen", "").trim();
        String sdt = ParamUtil.getString(req, "sdt", "").trim();
        String cccd = ParamUtil.getString(req, "cccd", "").trim();
        String diaChi = ParamUtil.getString(req, "diaChi", "").trim();

        String username = normalizeUsername(rawUsername);

        String error = validate(username, email, password, confirmPassword, hoTen, sdt, cccd, diaChi);
        if (error == null && taiKhoanDAO.findByUsername(username) != null) {
            error = "Tên đăng nhập đã tồn tại, vui lòng chọn tên khác!";
        }
        if (error == null && taiKhoanDAO.findByEmail(email) != null) {
            error = "Email đã được đăng ký cho tài khoản khác!";
        }

        if (error != null) {
            keepForm(req, rawUsername, email, hoTen, sdt, cccd, diaChi);
            req.setAttribute("error", error);
            req.getRequestDispatcher(VIEW).forward(req, resp);
            return;
        }

        int created = taiKhoanDAO.registerCustomer(
                username,
                password,
                email,
                hoTen,
                sdt,
                cccd.isEmpty() ? null : cccd,
                diaChi.isEmpty() ? null : diaChi
        );

        if (created > 0) {
            String msg = URLEncoder.encode(
                    "Đăng ký tài khoản thành công! Vui lòng đăng nhập.",
                    StandardCharsets.UTF_8);
            resp.sendRedirect(req.getContextPath() + "/login?message=" + msg);
            return;
        }

        keepForm(req, rawUsername, email, hoTen, sdt, cccd, diaChi);
        req.setAttribute("error", "Đăng ký tài khoản thất bại, vui lòng thử lại!");
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    private String normalizeUsername(String input) {
        if (input == null || input.isEmpty()) return "";
        int atIndex = input.indexOf('@');
        String base = atIndex > 0 ? input.substring(0, atIndex) : input;
        return base.replaceAll("[^A-Za-z0-9._-]", "");
    }

    private String validate(String username, String email, String password, String confirmPassword,
            String hoTen, String sdt, String cccd, String diaChi) {
        if (username.isEmpty()) return "Tên đăng nhập không được để trống!";
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            return "Tên đăng nhập từ 3–50 ký tự, chỉ gồm chữ không dấu, số và ký tự . _ -";
        }
        if (email.isEmpty()) return "Email không được để trống!";
        if (email.length() > 100 || !EMAIL_PATTERN.matcher(email).matches()) {
            return "Email không đúng định dạng hoặc vượt quá 100 ký tự!";
        }
        if (password.isEmpty()) return "Mật khẩu không được để trống!";
        if (password.length() < 6 || password.length() > 100) {
            return "Mật khẩu phải từ 6 đến 100 ký tự!";
        }
        if (!password.equals(confirmPassword)) {
            return "Mật khẩu xác nhận không khớp!";
        }
        if (hoTen.isEmpty()) return "Họ và tên không được để trống!";
        if (hoTen.length() > 100) return "Họ và tên tối đa 100 ký tự!";
        if (sdt.isEmpty()) return "Số điện thoại không được để trống!";
        if (sdt.length() > 15 || !PHONE_PATTERN.matcher(sdt).matches()) {
            return "Số điện thoại phải bắt đầu bằng số 0 và gồm 10–11 chữ số!";
        }
        if (!cccd.isEmpty() && (cccd.length() > 20 || !CCCD_PATTERN.matcher(cccd).matches())) {
            return "Số CCCD/CMND phải gồm 9–12 chữ số!";
        }
        if (diaChi.length() > 200) return "Địa chỉ tối đa 200 ký tự!";
        return null;
    }

    private void keepForm(HttpServletRequest req, String username, String email,
            String hoTen, String sdt, String cccd, String diaChi) {
        req.setAttribute("username", username);
        req.setAttribute("email", email);
        req.setAttribute("hoTen", hoTen);
        req.setAttribute("sdt", sdt);
        req.setAttribute("cccd", cccd);
        req.setAttribute("diaChi", diaChi);
    }
}