package com.homestay.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tiện ích băm và kiểm tra mật khẩu SHA-256 (khớp 1-1 với dbo.fn_HashPassword trong SQL Server).
 */
public final class PasswordUtil {
    private static final String SHA256_HEX_REGEX = "^[0-9a-fA-F]{64}$";

    private PasswordUtil() {
    }

    /** Băm chuỗi mật khẩu gốc thành chuỗi hex SHA-256 64 ký tự viết thường */
    public static String hash(String plain) {
        if (plain == null) {
            return null;
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(plain.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Thuật toán SHA-256 không khả dụng", e);
        }
    }

    /** Kiểm tra chuỗi có phải định dạng SHA-256 hex 64 ký tự hay chưa */
    public static boolean isHashed(String value) {
        return value != null && value.matches(SHA256_HEX_REGEX);
    }

    /** Đảm bảo mật khẩu đã ở dạng băm SHA-256 (không băm lặp lại nếu đã băm sẵn) */
    public static String ensureHashed(String value) {
        if (value == null) {
            return null;
        }
        return isHashed(value) ? value.toLowerCase() : hash(value);
    }

    /** So sánh mật khẩu người dùng nhập với mật khẩu đã băm trong CSDL */
    public static boolean verify(String rawPassword, String storedHash) {
        if (rawPassword == null || storedHash == null) {
            return false;
        }
        String candidate = hash(rawPassword);
        String expected = storedHash.trim().toLowerCase();
        return MessageDigest.isEqual(
                candidate.getBytes(StandardCharsets.UTF_8),
                expected.getBytes(StandardCharsets.UTF_8));
    }
}
