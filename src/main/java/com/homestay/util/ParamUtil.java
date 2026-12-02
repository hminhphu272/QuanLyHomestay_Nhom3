package com.homestay.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import jakarta.servlet.http.HttpServletRequest;

/** Tiện ích đọc tham số request (Lab4 - Bài 1) */
public class ParamUtil {

    public static String getString(HttpServletRequest req, String name, String defaultValue) {
        String value = req.getParameter(name);
        return (value != null && !value.trim().isEmpty()) ? value.trim() : defaultValue;
    }

    public static String getString(HttpServletRequest req, String name) {
        return getString(req, name, null);
    }

    public static int getInt(HttpServletRequest req, String name, int defaultValue) {
        try {
            return Integer.parseInt(req.getParameter(name).trim());
        } catch (Exception e) {
            return defaultValue;
        }
    }

    /** Trả về null nếu tham số rỗng/không hợp lệ (dùng cho khóa chính, khóa ngoại) */
    public static Integer getInteger(HttpServletRequest req, String name) {
        try {
            return Integer.valueOf(req.getParameter(name).trim());
        } catch (Exception e) {
            return null;
        }
    }

    public static double getDouble(HttpServletRequest req, String name, double defaultValue) {
        try {
            double val = Double.parseDouble(req.getParameter(name).trim());
            return Double.isFinite(val) ? val : defaultValue;
        } catch (Exception e) {
            return defaultValue;
        }
    }

    /**
     * Đọc tham số boolean. Hiểu được: true/false, on (checkbox), 1/0, yes/no.
     * Checkbox không được tick sẽ không gửi lên -> trả về defaultValue.
     */
    public static boolean getBoolean(HttpServletRequest req, String name, boolean defaultValue) {
        String value = req.getParameter(name);
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        value = value.trim().toLowerCase();
        return value.equals("true") || value.equals("on") || value.equals("1") || value.equals("yes");
    }

    public static Date getDate(HttpServletRequest req, String name, String pattern) {
        try {
            String value = req.getParameter(name);
            if (value != null && !value.trim().isEmpty()) {
                SimpleDateFormat sdf = new SimpleDateFormat(pattern);
                sdf.setLenient(false);
                return sdf.parse(value.trim());
            }
        } catch (Exception e) {
            return null;
        }
        return null;
    }
}
