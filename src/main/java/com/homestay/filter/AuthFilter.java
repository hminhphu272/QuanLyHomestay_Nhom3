package com.homestay.filter;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import com.homestay.util.AuthUtil;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Kiểm soát truy cập & Lưu vết Session - Đăng nhập mức 2 (Lab4 - Bài 2).
 *  - Chưa đăng nhập                -> lưu vết URL vào session (securityUri) rồi chuyển về /login
 *  - /manager/* : chỉ Admin       (quản lý lõi: loại phòng, phòng, dịch vụ, tài khoản, báo cáo)
 *  - /staff/*   : Employee + Admin (vận hành: check-in/out, dịch vụ, thanh toán)
 *  - /account/* : mọi user đã đăng nhập (đổi mật khẩu, lịch sử đặt phòng...)
 */
@WebFilter(filterName = "AuthFilter", urlPatterns = { "/manager/*", "/staff/*", "/account/*" })
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getServletPath();

        // Lưu lại đường dẫn người dùng đang muốn truy cập (tính từ gốc ứng dụng)
        String uri = req.getRequestURI().substring(req.getContextPath().length());
        if (req.getQueryString() != null) {
            uri += "?" + req.getQueryString();
        }

        // 1. Chưa đăng nhập -> Lưu vết vào Session (Mức 2) và chuyển về trang login
        if (!AuthUtil.isAuthenticated(req)) {
            AuthUtil.setSecurityUri(req, uri);
            String msg = URLEncoder.encode("Vui lòng đăng nhập để tiếp tục truy cập!", StandardCharsets.UTF_8);
            resp.sendRedirect(req.getContextPath() + "/login?message=" + msg);
            return;
        }

        // 2. Đã đăng nhập nhưng kiểm tra phân quyền vai trò
        boolean allowed = true;
        if (path.startsWith("/manager")) {
            allowed = AuthUtil.isManager(req);
        } else if (path.startsWith("/staff")) {
            allowed = AuthUtil.isStaff(req);
        }

        // Nếu không đủ quyền -> Lưu vết & yêu cầu đăng nhập tài khoản phù hợp
        if (!allowed) {
            AuthUtil.setSecurityUri(req, uri);
            String roleRequired = path.startsWith("/manager") ? "Quản trị viên (Admin)" : "Nhân viên hoặc Quản trị viên";
            String msg = URLEncoder.encode(
                    "Tài khoản hiện tại không đủ quyền hạn. Vui lòng đăng nhập bằng tài khoản " + roleRequired + "!",
                    StandardCharsets.UTF_8);
            resp.sendRedirect(req.getContextPath() + "/login?message=" + msg);
            return;
        }

        chain.doFilter(request, response);
    }
}
