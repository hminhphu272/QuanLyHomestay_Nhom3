package com.homestay.util;

import com.homestay.entity.TaiKhoan;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * Tiện ích xác thực / phân quyền & lưu vết session (Lab4 - Bài 1, 2, 3).
 *
 * Phân quyền theo bảng VaiTro:
 *   1 = Admin    : quản lý lõi (loại phòng, phòng, dịch vụ, tài khoản, báo cáo)  -> /manager/*
 *   2 = Employee : vận hành (check-in/out, ghi nhận dịch vụ, thu tiền)          -> /staff/*
 *   3 = User     : khách hàng
 * Admin kế thừa toàn bộ quyền của nhân viên.
 */
public class AuthUtil {
    public static final String USER_SESSION = "currentUser";
    public static final String SECURITY_URI = "securityUri";

    public static final int ROLE_ADMIN = 1;
    public static final int ROLE_EMPLOYEE = 2;
    public static final int ROLE_USER = 3;

    /** Lưu user đã đăng nhập vào session */
    public static void setUser(HttpServletRequest request, TaiKhoan user) {
        request.getSession().setAttribute(USER_SESSION, user);
    }

    /** Lấy user đang đăng nhập (null nếu chưa đăng nhập) */
    public static TaiKhoan getUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return (session != null) ? (TaiKhoan) session.getAttribute(USER_SESSION) : null;
    }

    /** Đã đăng nhập hay chưa */
    public static boolean isAuthenticated(HttpServletRequest request) {
        return getUser(request) != null;
    }

    /** Có quyền quản lý (Admin) hay không */
    public static boolean isManager(HttpServletRequest request) {
        TaiKhoan user = getUser(request);
        return user != null && user.getIdVaiTro() != null && user.getIdVaiTro() == ROLE_ADMIN;
    }

    /** Là nhân viên vận hành (Employee hoặc Admin) */
    public static boolean isStaff(HttpServletRequest request) {
        TaiKhoan user = getUser(request);
        return user != null && user.getIdVaiTro() != null
                && (user.getIdVaiTro() == ROLE_ADMIN || user.getIdVaiTro() == ROLE_EMPLOYEE);
    }

    /** Lưu vết URI bị chặn vào session (Đăng nhập mức 2) */
    public static void setSecurityUri(HttpServletRequest request, String uri) {
        request.getSession().setAttribute(SECURITY_URI, uri);
    }

    /** Lấy URI đã lưu vết trong session */
    public static String getSecurityUri(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return (session != null) ? (String) session.getAttribute(SECURITY_URI) : null;
    }

    /** Xóa URI đã lưu vết sau khi redirect thành công */
    public static void removeSecurityUri(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(SECURITY_URI);
        }
    }

    /** Xóa thông tin đăng nhập (đăng xuất) */
    public static void clear(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }
}
