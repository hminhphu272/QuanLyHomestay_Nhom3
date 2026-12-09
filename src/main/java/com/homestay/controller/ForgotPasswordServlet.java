package com.homestay.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import com.homestay.dao.TaiKhoanDAO;
import com.homestay.entity.TaiKhoan;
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
 * Khách hàng & người dùng tự yêu cầu cấp lại mật khẩu qua Email (/forgot-password).
 */
@WebServlet("/forgot-password")
public class ForgotPasswordServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String VIEW = "/WEB-INF/views/auth/forgot-password.jsp";

    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (AuthUtil.isAuthenticated(req)) {
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (AuthUtil.isAuthenticated(req)) {
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }

        String login = ParamUtil.getString(req, "login", "").trim();
        req.setAttribute("login", login);

        if (login.isEmpty()) {
            forwardError(req, resp, "Vui lòng nhập Email hoặc tên đăng nhập!");
            return;
        }

        TaiKhoan tk = taiKhoanDAO.findByEmailOrUsername(login);
        if (tk == null) {
            forwardError(req, resp, "Không tìm thấy tài khoản phù hợp với thông tin đã nhập!");
            return;
        }
        if (!"Hoạt động".equalsIgnoreCase(tk.getTrangThai())) {
            forwardError(req, resp, "Tài khoản này hiện đang bị khóa, vui lòng liên hệ lễ tân để được hỗ trợ.");
            return;
        }
        if (tk.getEmail() == null || !tk.getEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            forwardError(req, resp, "Tài khoản này chưa có Email hợp lệ để nhận mật khẩu mới.");
            return;
        }
        if (!MailUtil.isConfigured()) {
            forwardError(req, resp, "Hệ thống chưa cấu hình dịch vụ gửi Email, vui lòng thử lại sau.");
            return;
        }

        String newPassword = MailUtil.generateRandomPassword(8);
        try {
            MailUtil.sendResetPasswordEmail(tk.getEmail(), tk.getUsername(), newPassword);
            if (taiKhoanDAO.updatePassword(tk.getIdTaiKhoan(), newPassword) > 0) {
                String msg = URLEncoder.encode(
                        "Đã gửi mật khẩu mới tới " + maskEmail(tk.getEmail()) + ". Vui lòng kiểm tra hộp thư!",
                        StandardCharsets.UTF_8);
                resp.sendRedirect(req.getContextPath() + "/login?message=" + msg);
                return;
            }
            forwardError(req, resp, "Đã gửi Email nhưng chưa lưu được mật khẩu mới, vui lòng thử lại!");
        } catch (MessagingException e) {
            e.printStackTrace();
            forwardError(req, resp, "Không thể gửi Email lúc này (" + e.getMessage() + "). Mật khẩu cũ vẫn được giữ nguyên.");
        }
    }

    private void forwardError(HttpServletRequest req, HttpServletResponse resp, String error)
            throws ServletException, IOException {
        req.setAttribute("error", error);
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    private String maskEmail(String email) {
        int at = email.indexOf('@');
        if (at <= 1) {
            return email;
        }
        String local = email.substring(0, at);
        String prefix = local.substring(0, Math.min(2, local.length()));
        return prefix + "***" + email.substring(at);
    }
}
