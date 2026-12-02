package com.homestay.controller;

import java.io.IOException;

import com.homestay.dao.TaiKhoanDAO;
import com.homestay.entity.TaiKhoan;
import com.homestay.util.AuthUtil;
import com.homestay.util.ParamUtil;
import com.homestay.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Đăng nhập / Đăng xuất kết hợp lưu vết đường dẫn trước khi xác thực.
 */
@WebServlet({ "/login", "/logout" })
public class AuthServlet extends HttpServlet {
    private static final String VIEW_LOGIN = "/WEB-INF/views/auth/login.jsp";
    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (req.getServletPath().equals("/logout")) {
            AuthUtil.clear(req);
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }

        String message = ParamUtil.getString(req, "message");
        if (message != null) {
            req.setAttribute("message", message);
        }

        // Nếu đã đăng nhập mà không phải bị chuyển hướng do thiếu quyền thì về trang chủ
        if (AuthUtil.isAuthenticated(req) && AuthUtil.getSecurityUri(req) == null && message == null) {
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }

        req.getRequestDispatcher(VIEW_LOGIN).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (req.getServletPath().equals("/logout")) {
            doGet(req, resp);
            return;
        }
        String login = ParamUtil.getString(req, "login", "");
        String password = ParamUtil.getString(req, "password", "");

        String error = null;
        TaiKhoan user = null;
        if (login.isEmpty() || password.isEmpty()) {
            error = "Vui lòng nhập email/tên đăng nhập và mật khẩu!";
        } else {
            user = taiKhoanDAO.findByEmailOrUsername(login);
            if (user == null || !PasswordUtil.verify(password, user.getPassword())) {
                error = "Sai email/tên đăng nhập hoặc mật khẩu!";
            } else if (!"Hoạt động".equalsIgnoreCase(user.getTrangThai())) {
                error = "Tài khoản của bạn đã bị khóa. Vui lòng liên hệ quản trị viên!";
            }
        }

        if (error != null) {
            req.setAttribute("error", error);
            req.setAttribute("login", login);
            req.getRequestDispatcher(VIEW_LOGIN).forward(req, resp);
            return;
        }

        // Đọc lại URI đã lưu vết trong session trước khi đổi sessionId
        String securityUri = AuthUtil.getSecurityUri(req);

        // Lưu session (đổi session id để chống session fixation)
        req.getSession(true);
        req.changeSessionId();
        AuthUtil.setUser(req, user);
        AuthUtil.removeSecurityUri(req);

        // Đăng nhập mức 2: nếu trong session có lưu vết trang cần vào trước đó -> nhảy thẳng tới trang đó; mặc định về /home
        if (securityUri != null && !securityUri.isBlank() && securityUri.startsWith("/") && !securityUri.startsWith("//")) {
            resp.sendRedirect(req.getContextPath() + securityUri);
        } else {
            resp.sendRedirect(req.getContextPath() + "/home");
        }
    }
}
