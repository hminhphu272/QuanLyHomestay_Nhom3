package com.homestay.util;

import java.security.SecureRandom;
import java.util.Properties;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

/**
 * Tiện ích tạo mật khẩu ngẫu nhiên và gửi Email qua Gmail SMTP (Lab 5 - Bài 3).
 *
 * Cấu hình Gmail App Password qua biến môi trường HOMESTAY_MAIL_USER / HOMESTAY_MAIL_PASS
 * hoặc thay trực tiếp 2 hằng số mặc định bên dưới khi chạy demo trên máy cá nhân.
 */
public final class MailUtil {
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";

    private static final String MAIL_USER = System.getenv("HOMESTAY_MAIL_USER") != null
            ? System.getenv("HOMESTAY_MAIL_USER")
            : "YOUR_GMAIL@gmail.com";

    private static final String MAIL_PASS = System.getenv("HOMESTAY_MAIL_PASS") != null
            ? System.getenv("HOMESTAY_MAIL_PASS")
            : "YOUR_APP_PASSWORD";

    // Bỏ qua các ký tự dễ nhìn nhầm: 0, O, 1, l, I
    private static final String PASSWORD_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private MailUtil() {
    }

    /** Kiểm tra đã điền Gmail và App Password hợp lệ hay chưa */
    public static boolean isConfigured() {
        return MAIL_USER != null && !MAIL_USER.isBlank() && !MAIL_USER.startsWith("YOUR_")
                && MAIL_PASS != null && !MAIL_PASS.isBlank() && !MAIL_PASS.startsWith("YOUR_");
    }

    /** Sinh mật khẩu ngẫu nhiên gồm chữ và số */
    public static String generateRandomPassword(int length) {
        int size = Math.max(6, length);
        StringBuilder sb = new StringBuilder(size);
        for (int i = 0; i < size; i++) {
            sb.append(PASSWORD_CHARS.charAt(RANDOM.nextInt(PASSWORD_CHARS.length())));
        }
        return sb.toString();
    }

    /** Gửi Email thông báo mật khẩu mới cho nhân viên / người dùng */
    public static void sendResetPasswordEmail(String toEmail, String username, String newPassword)
            throws MessagingException {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.port", SMTP_PORT);

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(MAIL_USER, MAIL_PASS);
            }
        });

        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(MAIL_USER));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
        message.setSubject("[LUNA Homestay] Cấp lại mật khẩu đăng nhập", "UTF-8");

        String html = "<div style=\"font-family: Arial, sans-serif; background:#F7F2E8; padding:24px;\">"
                + "<div style=\"max-width:520px; margin:0 auto; background:#FFFDF9; border:1px solid #D8CEBC; border-radius:12px; padding:24px; color:#1D1C1A;\">"
                + "<h2 style=\"margin:0 0 12px; color:#111517;\">LUNA Homestay</h2>"
                + "<p>Xin chào <strong>" + escapeHtml(username) + "</strong>,</p>"
                + "<p>Quản trị viên đã thực hiện cấp lại mật khẩu cho tài khoản của bạn:</p>"
                + "<div style=\"background:#FBF0E9; border:1px solid #EBC1AE; border-radius:8px; padding:12px 16px; margin:16px 0; font-size:18px; font-weight:bold; color:#964624; letter-spacing:1px;\">"
                + escapeHtml(newPassword)
                + "</div>"
                + "<p style=\"color:#5A554E; font-size:14px;\">Vui lòng dùng mật khẩu này để đăng nhập vào hệ thống và đổi lại mật khẩu mới để đảm bảo an toàn.</p>"
                + "</div></div>";

        message.setContent(html, "text/html; charset=UTF-8");
        Transport.send(message);
    }

    private static String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
