package com.homestay.util;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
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
 * Tiện ích tạo mật khẩu ngẫu nhiên và gửi Email qua Gmail SMTP (Lab 5 - Bài 3 & luồng khách hàng).
 *
 * Thứ tự ưu tiên đọc cấu hình:
 *   1. Biến môi trường HOMESTAY_MAIL_USER / HOMESTAY_MAIL_PASS
 *   2. File /com/homestay/resources/oauth.properties (MAIL_USER / MAIL_PASS - được .gitignore)
 *   3. Giá trị giữ chỗ YOUR_GMAIL@gmail.com / YOUR_APP_PASSWORD
 */
public final class MailUtil {
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";
    private static final String PROPS_RESOURCE = "/com/homestay/resources/oauth.properties";
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Bỏ qua các ký tự dễ nhìn nhầm: 0, O, 1, l, I
    private static final String PASSWORD_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private MailUtil() {
    }

    private static Properties loadResourceProps() {
        Properties props = new Properties();
        try (InputStream is = MailUtil.class.getResourceAsStream(PROPS_RESOURCE)) {
            if (is != null) {
                props.load(new InputStreamReader(is, StandardCharsets.UTF_8));
            }
        } catch (Exception ignored) {
        }
        return props;
    }

    private static String resolveConfig(String propKey, String envKey, String fallback) {
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isBlank()) {
            return envVal.trim();
        }
        String fileVal = loadResourceProps().getProperty(propKey);
        if (fileVal != null && !fileVal.isBlank()) {
            return fileVal.trim();
        }
        return fallback;
    }

    private static String getMailUser() {
        return resolveConfig("MAIL_USER", "HOMESTAY_MAIL_USER", "YOUR_GMAIL@gmail.com");
    }

    private static String getMailPass() {
        return resolveConfig("MAIL_PASS", "HOMESTAY_MAIL_PASS", "YOUR_APP_PASSWORD");
    }

    /** Kiểm tra đã điền Gmail và App Password hợp lệ hay chưa */
    public static boolean isConfigured() {
        String user = getMailUser();
        String pass = getMailPass();
        return user != null && !user.isBlank() && !user.startsWith("YOUR_")
                && pass != null && !pass.isBlank() && !pass.startsWith("YOUR_");
    }

    private static boolean isValidEmail(String email) {
        return email != null && email.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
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

    /** Gửi Email HTML đồng bộ qua Gmail SMTP */
    public static void sendHtmlEmail(String toEmail, String subject, String htmlBody) throws MessagingException {
        String user = getMailUser();
        String pass = getMailPass();

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.port", SMTP_PORT);
        props.put("mail.smtp.connectiontimeout", "10000");
        props.put("mail.smtp.timeout", "10000");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(user, pass);
            }
        });

        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(user));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail.trim()));
        message.setSubject(subject, "UTF-8");
        message.setContent(htmlBody, "text/html; charset=UTF-8");
        Transport.send(message);
    }

    /** Gửi Email HTML bất đồng bộ trên luồng nền để không làm chậm thao tác người dùng */
    public static void sendHtmlEmailAsync(String toEmail, String subject, String htmlBody) {
        if (!isConfigured() || !isValidEmail(toEmail)) {
            return;
        }
        String recipient = toEmail.trim();
        Thread t = new Thread(() -> {
            try {
                sendHtmlEmail(recipient, subject, htmlBody);
            } catch (Throwable e) {
                e.printStackTrace();
            }
        }, "luna-mail-sender");
        t.setDaemon(true);
        t.start();
    }

    /** 1. Gửi Email cấp lại mật khẩu (Admin Reset hoặc Quên mật khẩu) */
    public static void sendResetPasswordEmail(String toEmail, String username, String newPassword)
            throws MessagingException {
        String inner = "<p style=\"margin:0 0 12px;\">Xin chào <strong>" + escapeHtml(username) + "</strong>,</p>"
                + "<p style=\"margin:0 0 16px;\">Hệ thống <span translate=\"no\">LUNA Homestay</span> đã cấp lại mật khẩu mới cho tài khoản của bạn:</p>"
                + "<div style=\"background:#FBF0E9; border:1px solid #EBC1AE; border-radius:10px; padding:14px 18px; margin:0 0 16px; text-align:center; font-size:20px; font-weight:700; color:#964624; letter-spacing:2px;\">"
                + escapeHtml(newPassword)
                + "</div>"
                + "<p style=\"margin:0; color:#5A554E; font-size:14px;\">Vui lòng dùng mật khẩu này để đăng nhập và đổi lại mật khẩu mới trong mục <strong>Tài khoản cá nhân</strong> để đảm bảo an toàn.</p>";

        sendHtmlEmail(toEmail, "[LUNA Homestay] Cấp lại mật khẩu đăng nhập",
                wrapLunaEmail("BẢO MẬT TÀI KHOẢN", "Cấp lại mật khẩu đăng nhập", inner));
    }

    /** 2. Gửi Email chào mừng khi khách hàng đăng ký tài khoản mới */
    public static void sendWelcomeEmailAsync(String toEmail, String hoTen, String username) {
        String displayName = (hoTen != null && !hoTen.isBlank()) ? hoTen : username;
        String rows = detailRow("Họ và tên", escapeHtml(displayName))
                + detailRow("Tên đăng nhập", "<strong>" + escapeHtml(username) + "</strong>")
                + detailRow("Email liên hệ", escapeHtml(toEmail));
        String inner = "<p style=\"margin:0 0 12px;\">Xin chào <strong>" + escapeHtml(displayName) + "</strong>,</p>"
                + "<p style=\"margin:0 0 14px;\">Cảm ơn bạn đã đăng ký tài khoản tại <strong>LUNA Homestay Đà Lạt</strong>. Bạn đã có thể tìm phòng trống, đặt phòng trực tuyến, thanh toán bằng mã QR và quản lý lịch sử lưu trú của mình.</p>"
                + detailTable(rows)
                + "<p style=\"margin:14px 0 0; color:#5A554E; font-size:13px;\">Hẹn sớm được đón bạn giữa đồi thông Đà Lạt!</p>";

        sendHtmlEmailAsync(toEmail, "[LUNA Homestay] Chào mừng bạn đến với LUNA Homestay",
                wrapLunaEmail("CHÀO MỪNG THÀNH VIÊN MỚI", "Tài khoản của bạn đã sẵn sàng", inner));
    }

    /** 3. Gửi Email xác nhận đặt phòng trực tuyến cho khách hàng */
    public static void sendBookingConfirmationAsync(String toEmail, String hoTen, int idDatPhong,
            String soPhong, String tenLoai, LocalDate checkIn, LocalDate checkOut, double tienPhong) {
        String displayName = (hoTen != null && !hoTen.isBlank()) ? hoTen : "Quý khách";
        long nights = (checkIn != null && checkOut != null)
                ? Math.max(1L, ChronoUnit.DAYS.between(checkIn, checkOut))
                : 1L;
        String roomDisplay = (tenLoai != null && !tenLoai.isBlank())
                ? escapeHtml(soPhong) + " &middot; " + escapeHtml(tenLoai)
                : escapeHtml(soPhong);
        String rows = detailRow("Mã đơn đặt phòng", "<strong>#" + idDatPhong + "</strong>")
                + detailRow("Phòng nghỉ", roomDisplay)
                + detailRow("Nhận phòng", (checkIn != null ? DATE_FMT.format(checkIn) : "—") + " (từ 14:00)")
                + detailRow("Trả phòng", (checkOut != null ? DATE_FMT.format(checkOut) : "—") + " (trước 12:00)")
                + detailRow("Thời gian lưu trú", nights + " đêm")
                + detailRow("Tiền phòng dự kiến", "<strong style=\"color:#964624;\">" + escapeHtml(formatVnd(tienPhong)) + "</strong>")
                + detailRow("Trạng thái đơn", "<strong>Đã đặt</strong>");

        String inner = "<p style=\"margin:0 0 12px;\">Xin chào <strong>" + escapeHtml(displayName) + "</strong>,</p>"
                + "<p style=\"margin:0 0 14px;\">Yêu cầu đặt phòng trực tuyến của bạn tại <strong>LUNA Homestay</strong> đã được ghi nhận thành công với thông tin sau:</p>"
                + detailTable(rows)
                + "<p style=\"margin:14px 0 0; color:#5A554E; font-size:13px;\">Bạn có thể xem chi tiết, thanh toán trực tuyến hoặc hủy đơn (khi chưa nhận phòng) tại mục <strong>Lịch sử đặt phòng</strong> trên website.</p>";

        sendHtmlEmailAsync(toEmail, "[LUNA Homestay] Xác nhận đặt phòng #" + idDatPhong,
                wrapLunaEmail("XÁC NHẬN ĐẶT PHÒNG", "Đơn #" + idDatPhong + " đã được tiếp nhận", inner));
    }

    /** 4. Gửi Email thông báo hủy đơn đặt phòng */
    public static void sendBookingCancellationAsync(String toEmail, String hoTen, int idDatPhong) {
        String displayName = (hoTen != null && !hoTen.isBlank()) ? hoTen : "Quý khách";
        String rows = detailRow("Mã đơn đặt phòng", "<strong>#" + idDatPhong + "</strong>")
                + detailRow("Trạng thái mới", "<strong style=\"color:#B4372B;\">Đã hủy</strong>");

        String inner = "<p style=\"margin:0 0 12px;\">Xin chào <strong>" + escapeHtml(displayName) + "</strong>,</p>"
                + "<p style=\"margin:0 0 14px;\">Đơn đặt phòng <strong>#" + idDatPhong + "</strong> của bạn tại LUNA Homestay đã được hủy theo yêu cầu.</p>"
                + detailTable(rows)
                + "<p style=\"margin:14px 0 0; color:#5A554E; font-size:13px;\">Nếu bạn thay đổi lịch trình hoặc cần hỗ trợ đặt phòng mới, vui lòng truy cập website hoặc gọi lễ tân <strong>0902 845 758</strong>.</p>";

        sendHtmlEmailAsync(toEmail, "[LUNA Homestay] Xác nhận hủy đơn đặt phòng #" + idDatPhong,
                wrapLunaEmail("HỦY ĐẶT PHÒNG", "Đơn #" + idDatPhong + " đã được hủy", inner));
    }

    /** 5. Gửi Email biên lai điện tử sau khi khách thanh toán trực tuyến */
    public static void sendPaymentReceiptAsync(String toEmail, String hoTen, int idHoaDon, int idDatPhong,
            String soPhong, double soTienVuaTra, String phuongThuc, double tongHoaDon,
            double tongDaTra, double conLai, String trangThaiHD) {
        String displayName = (hoTen != null && !hoTen.isBlank()) ? hoTen : "Quý khách";
        String rows = detailRow("Mã hóa đơn", "<strong>#" + idHoaDon + "</strong> (Đơn #" + idDatPhong + ")")
                + detailRow("Phòng", escapeHtml(soPhong))
                + detailRow("Phương thức", escapeHtml(phuongThuc))
                + detailRow("Vừa thanh toán", "<strong style=\"color:#2B4C41;\">" + escapeHtml(formatVnd(soTienVuaTra)) + "</strong>")
                + detailRow("Tổng hóa đơn", escapeHtml(formatVnd(tongHoaDon)))
                + detailRow("Đã thanh toán", escapeHtml(formatVnd(tongDaTra)))
                + detailRow("Còn lại cần trả", "<strong style=\"color:#964624;\">" + escapeHtml(formatVnd(conLai)) + "</strong>")
                + detailRow("Trạng thái hóa đơn", "<strong>" + escapeHtml(trangThaiHD) + "</strong>");

        String inner = "<p style=\"margin:0 0 12px;\">Xin chào <strong>" + escapeHtml(displayName) + "</strong>,</p>"
                + "<p style=\"margin:0 0 14px;\">LUNA Homestay xác nhận đã nhận khoản thanh toán trực tuyến của bạn. Dưới đây là thông tin biên lai điện tử:</p>"
                + detailTable(rows)
                + "<p style=\"margin:14px 0 0; color:#5A554E; font-size:13px;\">Bạn có thể xem lại lịch sử giao dịch hoặc in biên lai bất cứ lúc nào tại mục <strong>Thanh toán &amp; Biên lai</strong>.</p>";

        sendHtmlEmailAsync(toEmail, "[LUNA Homestay] Biên lai thanh toán Hóa đơn #" + idHoaDon,
                wrapLunaEmail("BIÊN LAI ĐIỆN TỬ", "Thanh toán thành công Hóa đơn #" + idHoaDon, inner));
    }

    private static String wrapLunaEmail(String badgeText, String title, String innerHtml) {
        return "<div style=\"font-family:'Segoe UI',Arial,sans-serif; background:#F7F2E8; padding:24px 12px; color:#1D1C1A;\">"
                + "<div style=\"max-width:560px; margin:0 auto; background:#FFFDF9; border:1px solid #D8CEBC; border-radius:14px; overflow:hidden;\">"
                + "  <div style=\"background:#111517; padding:20px 24px; border-bottom:2px solid #E2BE7D;\">"
                + "    <div style=\"color:#E2BE7D; font-size:18px; font-weight:700; letter-spacing:2px;\">LUNA HOMESTAY</div>"
                + "    <div style=\"color:#E7DFCF; font-size:12px; margin-top:4px;\">Đà Lạt &middot; Không gian nghỉ dưỡng gỗ thông</div>"
                + "  </div>"
                + "  <div style=\"padding:24px; line-height:1.6; font-size:14px;\">"
                + "    <span style=\"display:inline-block; background:#FBF0E9; border:1px solid #EBC1AE; color:#964624; font-size:11px; font-weight:700; padding:3px 10px; border-radius:999px; letter-spacing:0.5px;\">"
                + escapeHtml(badgeText) + "</span>"
                + "    <h2 style=\"margin:12px 0 14px; font-size:20px; color:#111517;\">" + escapeHtml(title) + "</h2>"
                + innerHtml
                + "  </div>"
                + "  <div style=\"background:#FBF8F1; border-top:1px solid #E7DFCF; padding:14px 24px; font-size:12px; color:#5A554E; line-height:1.5;\">"
                + "    <strong>LUNA Homestay</strong> &middot; Khu đồi thông ngoại ô, TP. Đà Lạt, Lâm Đồng<br>"
                + "    Hotline: 0902 845 758 &middot; Email: phuhmts02625@gmail.com"
                + "  </div>"
                + "</div>"
                + "</div>";
    }

    private static String detailTable(String rowsHtml) {
        return "<table style=\"width:100%; border-collapse:collapse; background:#FBF8F1; border:1px solid #E7DFCF; border-radius:10px;\">"
                + rowsHtml
                + "</table>";
    }

    private static String detailRow(String label, String valueHtml) {
        return "<tr>"
                + "<td style=\"padding:8px 12px; border-bottom:1px solid #E7DFCF; color:#5A554E; font-size:13px; width:40%;\">"
                + escapeHtml(label) + "</td>"
                + "<td style=\"padding:8px 12px; border-bottom:1px solid #E7DFCF; color:#1D1C1A; font-size:13px; text-align:right;\">"
                + valueHtml + "</td>"
                + "</tr>";
    }

    private static String formatVnd(double amount) {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.forLanguageTag("vi-VN"));
        DecimalFormat df = new DecimalFormat("#,##0", symbols);
        return df.format(Math.round(amount)) + " đ";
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
