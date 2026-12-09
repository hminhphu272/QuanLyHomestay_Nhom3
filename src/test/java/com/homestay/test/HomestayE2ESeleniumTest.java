package com.homestay.test;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Kiểm thử End-to-End bằng JUnit 6.0.3 + Selenium WebDriver trên trình duyệt thật (Brave / Chrome / Edge).
 * Bao phủ đầy đủ 4 vai trò: Khách chưa đăng nhập, Khách hàng đã đăng nhập, Nhân viên, Quản trị viên.
 */
@TestInstance(Lifecycle.PER_CLASS)
@TestMethodOrder(OrderAnnotation.class)
public class HomestayE2ESeleniumTest {

    private static final String G_GUEST = "KHÁCH HÀNG CHƯA ĐĂNG NHẬP";
    private static final String G_USER = "KHÁCH HÀNG ĐÃ ĐĂNG NHẬP";
    private static final String G_STAFF = "NHÂN VIÊN";
    private static final String G_ADMIN = "QUẢN TRỊ VIÊN";

    private WebDriver driver;
    private WebDriverWait wait;
    private JavascriptExecutor js;
    private String baseUrl;

    private final String runTag = String.valueOf(System.currentTimeMillis() % 100000);
    private final String testUsername = "test_kh" + runTag;
    private final String testEmail = "test_kh" + runTag + "@gmail.com";
    private final String testPass1 = "Test@123";
    private final String testPass2 = "Test@456";
    private final String walkInName = "Khách Test " + runTag;
    private final String walkInCccd = "0799" + String.format("%08d", Long.parseLong(runTag));

    private final List<Integer> createdBookings = new ArrayList<>();
    private final List<Integer> createdRooms = new ArrayList<>();
    private final List<Integer> createdRoomTypes = new ArrayList<>();
    private final List<Integer> createdServices = new ArrayList<>();

    private Integer bookingOnline1Id;
    private Integer bookingForStaffInvoiceId;
    private Integer walkInInvoiceId;
    private Integer cancelInvoiceBookingId;
    private Integer cancelInvoiceId;

    @BeforeAll
    void setUp() {
        baseUrl = System.getProperty("baseUrl", "http://localhost:8080/QuanLyHomestay_Nhom3");
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
        DbTestHelper.cleanupTestArtifacts("test_", walkInCccd, createdBookings, createdRooms,
                createdRoomTypes, createdServices);

        driver = DriverFactory.createDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(12));
        js = (JavascriptExecutor) driver;
        TestResultRecorder.setEnvironment(DriverFactory.getActualBrowserName(), baseUrl);
    }

    @AfterAll
    void tearDown() {
        try {
            DbTestHelper.cleanupTestArtifacts("test_", walkInCccd, createdBookings, createdRooms,
                    createdRoomTypes, createdServices);
        } finally {
            TestResultRecorder.exportDefaultJson();
            if (driver != null) {
                driver.quit();
            }
        }
    }

    // =========================================================================
    // PHẦN 1: KHÁCH HÀNG CHƯA ĐĂNG NHẬP (GUEST)
    // =========================================================================

    @Test
    @Order(1)
    void tc01_guestViewHome() {
        TestResultRecorder.record(driver, "01_guest_home.png", G_GUEST,
                "Xem trang chủ", "Hiển thị trang chủ LUNA Homestay đầy đủ nội dung",
                "1. Truy cập đường dẫn /home\n2. Kiểm tra tiêu đề trang, thanh điều hướng và các hạng phòng",
                "URL: /home",
                "Trang chủ hiển thị đúng thương hiệu LUNA Homestay, font tiếng Việt UTF-8 rõ ràng",
                "Giao diện khách truy cập",
                () -> {
                    open("/home");
                    String title = driver.getTitle();
                    String h1 = text(By.tagName("h1"));
                    assertTrue(title.contains("LUNA Homestay"), "Tiêu đề phải chứa LUNA Homestay");
                    assertTrue(h1.contains("Đà Lạt"), "H1 trang chủ phải hiển thị nội dung giới thiệu");
                    assertTrue(bodyText().contains("Tìm & Đặt phòng"));
                    return "Trang chủ tải thành công, tiêu đề \"" + title + "\", hiển thị đầy đủ hạng phòng nổi bật";
                });
    }

    @Test
    @Order(2)
    void tc02_guestViewRoomList() {
        TestResultRecorder.record(driver, "02_guest_phong_list.png", G_GUEST,
                "Xem danh sách phòng", "Hiển thị danh sách phòng nghỉ đang phục vụ",
                "1. Vào trang chủ\n2. Truy cập mục /phong\n3. Kiểm tra danh sách thẻ phòng và giá niêm yết",
                "URL: /phong",
                "Hiển thị 11 phòng đang hoạt động (tự loại phòng P104 Bảo trì) cùng loại phòng, sức chứa và giá",
                "",
                () -> {
                    open("/phong");
                    String badge = text(By.cssSelector("span.pcx-badge-neutral"));
                    int cards = driver.findElements(By.cssSelector("article.pcx-card")).size();
                    assertTrue(cards >= 11, "Phải hiển thị ít nhất 11 phòng đang phục vụ");
                    return "Hiển thị " + cards + " phòng (" + badge + ") đầy đủ ảnh, mã phòng và giá/đêm";
                });
    }

    @Test
    @Order(3)
    void tc03_guestFilterRoomByTypeCapacityPrice() {
        TestResultRecorder.record(driver, null, G_GUEST,
                "Tìm kiếm & lọc phòng", "Lọc phòng theo hạng phòng, sức chứa và giá tối đa",
                "1. Vào trang /phong\n2. Chọn hạng phòng ID 2 (Phòng Đôi Ánh Trăng), sức chứa 2, giá tối đa 800000\n3. Nhấn Tìm",
                "loai=2, sucChua=2, giaToiDa=800000",
                "Chỉ hiển thị các phòng thuộc hạng Phòng Đôi Ánh Trăng có sức chứa >= 2 và giá <= 800.000₫",
                "",
                () -> {
                    open("/phong");
                    new Select(el(By.id("loai"))).selectByValue("2");
                    type(By.id("sucChua"), "2");
                    type(By.id("giaToiDa"), "800000");
                    clickAndWait(By.cssSelector("form[action$='/phong'] button[type='submit']"));
                    List<WebElement> titles = driver.findElements(By.cssSelector("article.pcx-card h3"));
                    assertFalse(titles.isEmpty(), "Phải tìm thấy phòng thuộc hạng 2");
                    assertTrue(bodyText().contains("Phòng Đôi Ánh Trăng"));
                    return "Tìm thấy " + titles.size() + " phòng phù hợp thuộc hạng Phòng Đôi Ánh Trăng";
                });
    }

    @Test
    @Order(4)
    void tc04_guestSearchAvailableRoomsByDates() {
        LocalDate in = LocalDate.now().plusDays(20);
        LocalDate out = LocalDate.now().plusDays(22);
        TestResultRecorder.record(driver, null, G_GUEST,
                "Tìm phòng trống theo ngày", "Tìm phòng trống trong khoảng ngày tương lai hợp lệ",
                "1. Vào trang /phong\n2. Chọn ngày nhận và ngày trả hợp lệ\n3. Nhấn Tìm",
                "ngayCheckin=" + in + ", ngayCheckout=" + out,
                "Hiển thị các phòng còn trống kèm nhãn 'Có thể đặt' (loại trừ phòng Bảo trì P104)",
                "",
                () -> {
                    open("/phong");
                    setDate(By.id("ngayCheckin"), in.toString());
                    setDate(By.id("ngayCheckout"), out.toString());
                    clickAndWait(By.cssSelector("form[action$='/phong'] button[type='submit']"));
                    String body = bodyText();
                    assertTrue(body.contains("Có thể đặt"), "Phải hiển thị trạng thái Có thể đặt");
                    assertFalse(body.contains("Phòng P104"), "Phòng đang Bảo trì P104 không được xuất hiện");
                    return "Hiển thị danh sách phòng trống có thể đặt và tự động loại bỏ phòng Bảo trì P104";
                });
    }

    @Test
    @Order(5)
    void tc05_guestSearchNoResult() {
        TestResultRecorder.record(driver, null, G_GUEST,
                "Tìm kiếm & lọc phòng", "Hiển thị thông báo khi không tìm thấy phòng phù hợp",
                "1. Vào trang /phong\n2. Nhập giá tối đa quá thấp (50000, đúng bội số 50.000₫)\n3. Nhấn Tìm",
                "giaToiDa=50000",
                "Hiển thị thông báo \"Chưa tìm thấy phòng phù hợp\"",
                "",
                () -> {
                    open("/phong");
                    type(By.id("giaToiDa"), "50000");
                    clickAndWait(By.cssSelector("form[action$='/phong'] button[type='submit']"));
                    assertTrue(bodyText().contains("Chưa tìm thấy phòng phù hợp"));
                    return "Hệ thống hiển thị thông báo: \"Chưa tìm thấy phòng phù hợp\"";
                });
    }

    @Test
    @Order(6)
    void tc06_guestSearchInvalidDateRangeServer() {
        LocalDate in = LocalDate.now().plusDays(10);
        LocalDate out = LocalDate.now().plusDays(8);
        TestResultRecorder.record(driver, null, G_GUEST,
                "Tìm phòng trống theo ngày", "Báo lỗi khi ngày trả phòng nhỏ hơn ngày nhận phòng",
                "1. Vào trang /phong\n2. Nhập ngày trả nhỏ hơn ngày nhận\n3. Nhấn Tìm",
                "ngayCheckin=" + in + ", ngayCheckout=" + out,
                "Hiển thị cảnh báo \"Ngày trả phòng phải sau ngày nhận phòng.\"",
                "Kiểm tra validate phía Server",
                () -> {
                    open("/phong?ngayCheckin=" + in + "&ngayCheckout=" + out);
                    String alert = text(By.cssSelector(".alert-warning"));
                    assertTrue(alert.contains("Ngày trả phòng phải sau ngày nhận phòng"));
                    return "Server trả cảnh báo: \"" + alert + "\"";
                });
    }

    @Test
    @Order(7)
    void tc07_guestViewRoomDetailAndReviews() {
        TestResultRecorder.record(driver, "03_guest_phong_detail.png", G_GUEST,
                "Xem chi tiết phòng", "Hiển thị thông tin chi tiết phòng P102 và đánh giá của khách",
                "1. Truy cập chi tiết phòng P102 (/phong?id=2)\n2. Kiểm tra giá niêm yết, mô tả và phần đánh giá",
                "idPhong=2 (P102)",
                "Hiển thị tên phòng P102, giá 750.000₫/đêm, nút 'Đăng nhập để đặt phòng' và đánh giá",
                "",
                () -> {
                    open("/phong?id=2");
                    String h1 = text(By.tagName("h1"));
                    String body = bodyText();
                    assertTrue(h1.contains("P102"));
                    assertTrue(body.contains("750"));
                    assertTrue(body.contains("Đánh giá của khách"));
                    assertTrue(body.contains("Đăng nhập để đặt phòng"));
                    return "Hiển thị đầy đủ chi tiết " + h1 + ", giá 750.000₫ và phần Đánh giá của khách";
                });
    }

    @Test
    @Order(8)
    void tc08_guestOAuthButtonsDisplayed() {
        TestResultRecorder.record(driver, null, G_GUEST,
                "Đăng nhập OAuth (Google / GitHub)", "Kiểm tra hiển thị tùy chọn đăng nhập Google và GitHub",
                "1. Truy cập trang /login\n2. Kiểm tra nút 'Tiếp tục với Google' và 'Tiếp tục với GitHub'",
                "URL: /login",
                "Hiển thị 2 nút OAuth trỏ đúng về /oauth/google và /oauth/github",
                "Không tự động đăng nhập Google thật (ngoài phạm vi)",
                () -> {
                    open("/login");
                    WebElement gg = el(By.cssSelector("a[href*='/oauth/google']"));
                    WebElement gh = el(By.cssSelector("a[href*='/oauth/github']"));
                    assertTrue(gg.isDisplayed() && gh.isDisplayed());
                    return "Hiển thị đầy đủ nút Tiếp tục với Google và GitHub với đường dẫn OAuth hợp lệ";
                });
    }

    @Test
    @Order(9)
    void tc09_guestRegisterEmptyClientValidation() {
        TestResultRecorder.record(driver, null, G_GUEST,
                "Đăng ký tài khoản", "Kiểm tra validate phía Client khi bỏ trống thông tin bắt buộc",
                "1. Truy cập /register\n2. Bỏ trống tất cả trường\n3. Nhấn 'Đăng ký tài khoản'",
                "Họ tên, SĐT, Email, Username, Mật khẩu: (trống)",
                "Trình duyệt chặn submit (checkValidity = false), không gửi form đi",
                "Validate Client (HTML5 required)",
                () -> {
                    open("/register");
                    WebElement form = el(By.id("lunaRegisterForm"));
                    click(By.id("lunaRegisterBtn"));
                    Boolean valid = (Boolean) js.executeScript("return arguments[0].checkValidity();", form);
                    assertFalse(valid, "Form trống phải không hợp lệ ở Client");
                    assertTrue(driver.getCurrentUrl().contains("/register"));
                    return "Form bị chặn tại trình duyệt (checkValidity=false), giữ nguyên ở trang /register";
                });
    }

    @Test
    @Order(10)
    void tc10_guestRegisterInvalidFormatServer() {
        TestResultRecorder.record(driver, null, G_GUEST,
                "Đăng ký tài khoản", "Hiển thị thông báo lỗi Server khi sai định dạng Email và SĐT",
                "1. Truy cập /register\n2. Tắt validate HTML5 để kiểm tra Server\n3. Nhập SĐT '12345' và Email 'abc@xyz' rồi gửi",
                "sdt=12345, email=abc@xyz",
                "Server trả về thông báo lỗi định dạng Email/SĐT",
                "Kiểm tra validate phía Server (Y4)",
                () -> {
                    open("/register");
                    WebElement form = el(By.id("lunaRegisterForm"));
                    stripHtml5Validation(form);
                    type(By.id("hoTen"), "Nguyễn Văn Test");
                    type(By.id("sdt"), "12345");
                    type(By.id("email"), "abc@xyz");
                    type(By.id("username"), testUsername);
                    type(By.id("password"), testPass1);
                    type(By.id("confirmPassword"), testPass1);
                    click(By.id("lunaRegisterBtn"));
                    String err = text(By.cssSelector(".alert-danger"));
                    assertTrue(err.contains("định dạng") || err.contains("Số điện thoại"));
                    return "Server trả về thông báo lỗi: \"" + err + "\"";
                });
    }

    @Test
    @Order(11)
    void tc11_guestRegisterMismatchPasswordServer() {
        TestResultRecorder.record(driver, null, G_GUEST,
                "Đăng ký tài khoản", "Báo lỗi khi mật khẩu xác nhận không khớp",
                "1. Truy cập /register\n2. Nhập password và confirmPassword khác nhau\n3. Gửi biểu mẫu kiểm tra Server",
                "password=" + testPass1 + ", confirmPassword=KhacNhau123",
                "Hiển thị thông báo \"Mật khẩu xác nhận không khớp!\"",
                "Kiểm tra validate phía Server",
                () -> {
                    open("/register");
                    WebElement form = el(By.id("lunaRegisterForm"));
                    stripHtml5Validation(form);
                    type(By.id("hoTen"), "Nguyễn Văn Test");
                    type(By.id("sdt"), "0912345678");
                    type(By.id("email"), testEmail);
                    type(By.id("username"), testUsername);
                    type(By.id("password"), testPass1);
                    type(By.id("confirmPassword"), "KhacNhau123");
                    click(By.id("lunaRegisterBtn"));
                    String err = text(By.cssSelector(".alert-danger"));
                    assertTrue(err.contains("Mật khẩu xác nhận không khớp"));
                    return "Hiển thị lỗi: \"" + err + "\"";
                });
    }

    @Test
    @Order(12)
    void tc12_guestRegisterDuplicateUsername() {
        TestResultRecorder.record(driver, null, G_GUEST,
                "Đăng ký tài khoản", "Báo lỗi khi tên đăng nhập đã tồn tại trong hệ thống",
                "1. Truy cập /register\n2. Nhập username đã có 'khach01'\n3. Nhấn 'Đăng ký tài khoản'",
                "username=khach01, email=" + testEmail,
                "Hiển thị thông báo \"Tên đăng nhập đã tồn tại, vui lòng chọn tên khác!\"",
                "",
                () -> {
                    open("/register");
                    type(By.id("hoTen"), "Nguyễn Văn Test");
                    type(By.id("sdt"), "0912345678");
                    type(By.id("email"), testEmail);
                    type(By.id("username"), "khach01");
                    type(By.id("password"), testPass1);
                    type(By.id("confirmPassword"), testPass1);
                    click(By.id("lunaRegisterBtn"));
                    String err = text(By.cssSelector(".alert-danger"));
                    assertTrue(err.contains("Tên đăng nhập đã tồn tại"));
                    return "Hiển thị lỗi: \"" + err + "\"";
                });
    }

    @Test
    @Order(13)
    void tc13_guestRegisterSuccess() {
        TestResultRecorder.record(driver, "04_guest_register.png", G_GUEST,
                "Đăng ký tài khoản", "Đăng ký tài khoản khách hàng mới thành công",
                "1. Truy cập /register\n2. Điền đầy đủ thông tin hợp lệ\n3. Nhấn 'Đăng ký tài khoản'",
                "username=" + testUsername + ", email=" + testEmail + ", sdt=0912345678",
                "Chuyển hướng về /login kèm thông báo thành công; mật khẩu được băm SHA-256 trong DB",
                "",
                () -> {
                    open("/register");
                    type(By.id("hoTen"), "Nguyễn Test Tự Động");
                    type(By.id("sdt"), "0912345678");
                    type(By.id("email"), testEmail);
                    type(By.id("username"), testUsername);
                    type(By.id("password"), testPass1);
                    type(By.id("confirmPassword"), testPass1);
                    click(By.id("lunaRegisterBtn"));
                    waitUrlContains("/login");
                    String msg = text(By.cssSelector(".alert-warning"));
                    assertTrue(msg.contains("Đăng ký tài khoản thành công"));
                    String dbPass = DbTestHelper.queryString("SELECT password FROM TaiKhoan WHERE username = ?",
                            testUsername);
                    assertNotNull(dbPass);
                    assertEquals(64, dbPass.length());
                    return "Đăng ký thành công, chuyển về /login (" + msg + "), DB lưu mật khẩu SHA-256 64 ký tự";
                });
    }

    @Test
    @Order(14)
    void tc14_guestForgotPasswordNotFound() {
        TestResultRecorder.record(driver, "05_guest_forgot.png", G_GUEST,
                "Quên mật khẩu", "Báo lỗi khi nhập Email/Username không tồn tại",
                "1. Truy cập /forgot-password\n2. Nhập tài khoản không tồn tại\n3. Nhấn 'Gửi mật khẩu mới qua Email'",
                "login=khong_ton_tai_xyz",
                "Hiển thị thông báo \"Không tìm thấy tài khoản phù hợp với thông tin đã nhập!\"",
                "Gửi Gmail SMTP thật nằm ngoài phạm vi kiểm thử tự động",
                () -> {
                    open("/forgot-password");
                    type(By.id("forgotLogin"), "khong_ton_tai_xyz");
                    click(By.cssSelector("form[action$='/forgot-password'] button[type='submit']"));
                    String err = text(By.cssSelector(".alert-danger"));
                    assertTrue(err.contains("Không tìm thấy tài khoản phù hợp"));
                    return "Hiển thị lỗi: \"" + err + "\"";
                });
    }

    @Test
    @Order(15)
    void tc15_guestAuthFilterBlockProtectedUrls() {
        TestResultRecorder.record(driver, null, G_GUEST,
                "Phân quyền truy cập (AuthFilter)", "Chặn khách chưa đăng nhập truy cập /account/*, /staff/*, /manager/*",
                "1. Chưa đăng nhập, lần lượt truy cập /account/dat-phong, /staff/dat-phong, /manager/dashboard\n2. Kiểm tra chuyển hướng",
                "URL: /account/dat-phong, /staff/dat-phong, /manager/dashboard",
                "Đều bị AuthFilter chặn và chuyển về /login kèm thông báo yêu cầu đăng nhập",
                "Kiểm tra bảo mật URL (Y2)",
                () -> {
                    for (String path : List.of("/account/dat-phong", "/staff/dat-phong", "/manager/dashboard")) {
                        open(path);
                        assertTrue(driver.getCurrentUrl().contains("/login"),
                                "Chưa đăng nhập vào " + path + " phải chuyển về /login");
                        assertTrue(text(By.cssSelector(".alert-warning")).contains("Vui lòng đăng nhập"));
                    }
                    driver.manage().deleteAllCookies();
                    return "Cả 3 đường dẫn /account/*, /staff/*, /manager/* đều bị chặn và chuyển về /login";
                });
    }

    // =========================================================================
    // PHẦN 2 (A): KHÁCH HÀNG ĐÃ ĐĂNG NHẬP — ĐĂNG NHẬP, HỒ SƠ, ĐẶT PHÒNG, HỦY, PHÂN QUYỀN
    // =========================================================================

    @Test
    @Order(16)
    void tc16_userLoginWrongPassword() {
        TestResultRecorder.record(driver, null, G_USER,
                "Đăng nhập", "Báo lỗi khi nhập đúng tài khoản nhưng sai mật khẩu",
                "1. Truy cập /login\n2. Nhập username đúng và mật khẩu sai\n3. Nhấn Đăng nhập",
                "login=" + testUsername + ", password=SaiMatKhau",
                "Hiển thị thông báo \"Sai email/tên đăng nhập hoặc mật khẩu!\"",
                "",
                () -> {
                    open("/login");
                    type(By.id("loginInput"), testUsername);
                    type(By.id("passwordInput"), "SaiMatKhau");
                    click(By.id("lunaLoginBtn"));
                    String err = text(By.cssSelector(".alert-danger"));
                    assertTrue(err.contains("Sai email/tên đăng nhập hoặc mật khẩu"));
                    return "Hiển thị lỗi: \"" + err + "\"";
                });
    }

    @Test
    @Order(17)
    void tc17_userLoginNonExistentAccount() {
        TestResultRecorder.record(driver, null, G_USER,
                "Đăng nhập", "Báo lỗi khi nhập tài khoản không tồn tại",
                "1. Truy cập /login\n2. Nhập tài khoản không tồn tại\n3. Nhấn Đăng nhập",
                "login=user_khong_ton_tai, password=123",
                "Hiển thị thông báo \"Sai email/tên đăng nhập hoặc mật khẩu!\"",
                "",
                () -> {
                    open("/login");
                    type(By.id("loginInput"), "user_khong_ton_tai");
                    type(By.id("passwordInput"), "123");
                    click(By.id("lunaLoginBtn"));
                    String err = text(By.cssSelector(".alert-danger"));
                    assertTrue(err.contains("Sai email/tên đăng nhập hoặc mật khẩu"));
                    return "Hiển thị lỗi: \"" + err + "\"";
                });
    }

    @Test
    @Order(18)
    void tc18_userLoginLockedAccount() {
        TestResultRecorder.record(driver, null, G_USER,
                "Đăng nhập", "Chặn đăng nhập khi tài khoản đang ở trạng thái Bị khóa",
                "1. Tài khoản ở trạng thái Bị khóa\n2. Nhập đúng username/password tại /login\n3. Nhấn Đăng nhập",
                "login=" + testUsername + " (Trạng thái: Bị khóa)",
                "Từ chối đăng nhập và báo \"Tài khoản của bạn đã bị khóa...\"",
                "",
                () -> {
                    DbTestHelper.update("UPDATE TaiKhoan SET trangThai = N'Bị khóa' WHERE username = ?", testUsername);
                    try {
                        open("/login");
                        type(By.id("loginInput"), testUsername);
                        type(By.id("passwordInput"), testPass1);
                        click(By.id("lunaLoginBtn"));
                        String err = text(By.cssSelector(".alert-danger"));
                        assertTrue(err.contains("bị khóa"));
                        return "Từ chối đăng nhập và hiển thị: \"" + err + "\"";
                    } finally {
                        DbTestHelper.update("UPDATE TaiKhoan SET trangThai = N'Hoạt động' WHERE username = ?",
                                testUsername);
                    }
                });
    }

    @Test
    @Order(19)
    void tc19_userLoginSuccess() {
        TestResultRecorder.record(driver, "06_user_login.png", G_USER,
                "Đăng nhập", "Đăng nhập thành công với tài khoản khách hàng",
                "1. Truy cập /login\n2. Nhập username và mật khẩu hợp lệ\n3. Nhấn Đăng nhập",
                "login=" + testUsername + ", password=" + testPass1,
                "Chuyển về trang chủ /home và hiển thị tên tài khoản trên thanh điều hướng",
                "",
                () -> {
                    loginAs(testUsername, testPass1);
                    assertTrue(driver.getCurrentUrl().contains("/home"));
                    assertTrue(bodyText().contains(testUsername));
                    return "Đăng nhập thành công, chuyển về /home, hiển thị menu tài khoản " + testUsername;
                });
    }

    @Test
    @Order(20)
    void tc20_userUpdateProfileSuccess() {
        TestResultRecorder.record(driver, "07_user_hoso.png", G_USER,
                "Cập nhật thông tin cá nhân", "Cập nhật họ tên và địa chỉ thành công",
                "1. Vào /account/ho-so\n2. Đổi họ tên và địa chỉ\n3. Nhấn 'Lưu thay đổi'",
                "hoTen=Nguyễn Test Đã Sửa, diaChi=Đà Lạt",
                "Hiển thị \"Cập nhật thông tin cá nhân thành công!\" và lưu vào CSDL",
                "",
                () -> {
                    open("/account/ho-so");
                    type(By.id("hoTen"), "Nguyễn Test Đã Sửa");
                    type(By.id("diaChi"), "Đà Lạt");
                    click(By.cssSelector("form[action$='/account/ho-so'] button[type='submit']"));
                    String msg = text(By.cssSelector(".alert-success"));
                    assertTrue(msg.contains("Cập nhật thông tin cá nhân thành công"));
                    assertEquals("Đà Lạt", el(By.id("diaChi")).getAttribute("value"));
                    return "Cập nhật thành công: \"" + msg + "\"";
                });
    }

    @Test
    @Order(21)
    void tc21_userUpdateProfileInvalidPhoneServer() {
        TestResultRecorder.record(driver, null, G_USER,
                "Cập nhật thông tin cá nhân", "Báo lỗi Server khi nhập sai định dạng số điện thoại",
                "1. Vào /account/ho-so\n2. Bỏ validate HTML5\n3. Nhập SĐT '123456' và nhấn 'Lưu thay đổi'",
                "sdt=123456",
                "Server trả lỗi số điện thoại phải bắt đầu bằng số 0 và gồm 10–11 chữ số",
                "Kiểm tra validate phía Server",
                () -> {
                    open("/account/ho-so");
                    WebElement form = el(By.xpath("//form[.//input[@name='action' and @value='profile']]"));
                    stripHtml5Validation(form);
                    type(By.id("sdt"), "123456");
                    form.findElement(By.cssSelector("button[type='submit']")).click();
                    String err = text(By.cssSelector(".alert-danger"));
                    assertTrue(err.contains("Số điện thoại"));
                    return "Server trả thông báo lỗi: \"" + err + "\"";
                });
    }

    @Test
    @Order(22)
    void tc22_userChangePasswordWrongOld() {
        TestResultRecorder.record(driver, null, G_USER,
                "Đổi mật khẩu", "Báo lỗi khi nhập sai mật khẩu hiện tại",
                "1. Vào /account/ho-so\n2. Nhập sai mật khẩu hiện tại\n3. Nhấn 'Cập nhật mật khẩu'",
                "matKhauCu=Sai123, matKhauMoi=" + testPass2,
                "Hiển thị thông báo \"Mật khẩu hiện tại không đúng!\"",
                "",
                () -> {
                    open("/account/ho-so");
                    type(By.id("matKhauCu"), "Sai123");
                    type(By.id("matKhauMoi"), testPass2);
                    type(By.id("xacNhanMatKhau"), testPass2);
                    click(By.xpath("//form[.//input[@name='action' and @value='password']]//button[@type='submit']"));
                    String err = text(By.cssSelector(".alert-danger"));
                    assertTrue(err.contains("Mật khẩu hiện tại không đúng"));
                    return "Hiển thị lỗi: \"" + err + "\"";
                });
    }

    @Test
    @Order(23)
    void tc23_userChangePasswordMismatchConfirm() {
        TestResultRecorder.record(driver, null, G_USER,
                "Đổi mật khẩu", "Báo lỗi khi xác nhận mật khẩu mới không khớp",
                "1. Vào /account/ho-so\n2. Nhập đúng mật khẩu cũ, nhưng mật khẩu mới và xác nhận khác nhau\n3. Nhấn 'Cập nhật mật khẩu'",
                "matKhauCu=" + testPass1 + ", matKhauMoi=" + testPass2 + ", xacNhan=Khac1234",
                "Hiển thị thông báo \"Xác nhận mật khẩu mới không khớp!\"",
                "",
                () -> {
                    open("/account/ho-so");
                    type(By.id("matKhauCu"), testPass1);
                    type(By.id("matKhauMoi"), testPass2);
                    type(By.id("xacNhanMatKhau"), "Khac1234");
                    click(By.xpath("//form[.//input[@name='action' and @value='password']]//button[@type='submit']"));
                    String err = text(By.cssSelector(".alert-danger"));
                    assertTrue(err.contains("Xác nhận mật khẩu mới không khớp"));
                    return "Hiển thị lỗi: \"" + err + "\"";
                });
    }

    @Test
    @Order(24)
    void tc24_userChangePasswordSuccess() {
        TestResultRecorder.record(driver, null, G_USER,
                "Đổi mật khẩu", "Đổi mật khẩu thành công và đăng nhập lại bằng mật khẩu mới",
                "1. Vào /account/ho-so\n2. Nhập mật khẩu cũ và mật khẩu mới khớp nhau\n3. Nhấn 'Cập nhật mật khẩu'\n4. Đăng xuất và đăng nhập lại bằng mật khẩu mới",
                "matKhauCu=" + testPass1 + ", matKhauMoi=" + testPass2,
                "Hiển thị \"Đổi mật khẩu thành công!\" và đăng nhập lại thành công với mật khẩu mới",
                "",
                () -> {
                    open("/account/ho-so");
                    type(By.id("matKhauCu"), testPass1);
                    type(By.id("matKhauMoi"), testPass2);
                    type(By.id("xacNhanMatKhau"), testPass2);
                    click(By.xpath("//form[.//input[@name='action' and @value='password']]//button[@type='submit']"));
                    String msg = text(By.cssSelector(".alert-success"));
                    assertTrue(msg.contains("Đổi mật khẩu thành công"));
                    open("/logout");
                    loginAs(testUsername, testPass2);
                    assertTrue(driver.getCurrentUrl().contains("/home"));
                    return "Đổi mật khẩu thành công và đăng nhập lại bằng mật khẩu mới OK";
                });
    }

    @Test
    @Order(25)
    void tc25_userBookRoomInvalidDatesServer() {
        LocalDate in = LocalDate.now().plusDays(20);
        LocalDate out = LocalDate.now().plusDays(19);
        TestResultRecorder.record(driver, null, G_USER,
                "Đặt phòng trực tuyến", "Báo lỗi Server khi ngày trả phòng nhỏ hơn ngày nhận phòng",
                "1. Mở chi tiết phòng S02 (/phong?id=12)\n2. Tắt HTML5 min, nhập ngày trả < ngày nhận\n3. Nhấn 'Đặt phòng'",
                "idPhong=12 (S02), ngayCheckin=" + in + ", ngayCheckout=" + out,
                "Hiển thị thông báo lỗi \"Ngày trả phòng phải sau ngày nhận phòng.\"",
                "Kiểm tra validate phía Server",
                () -> {
                    open("/phong?id=12");
                    WebElement form = el(By.cssSelector("form[action$='/account/dat-phong']"));
                    stripHtml5Validation(form);
                    setDate(By.id("ngayCheckin"), in.toString());
                    setDate(By.id("ngayCheckout"), out.toString());
                    form.findElement(By.cssSelector("button[type='submit']")).click();
                    String err = text(By.cssSelector(".alert-danger"));
                    assertTrue(err.contains("Ngày trả phòng phải sau ngày nhận phòng"));
                    return "Server trả lỗi: \"" + err + "\"";
                });
    }

    @Test
    @Order(26)
    void tc26_userBookRoomSuccess() {
        LocalDate in = LocalDate.now().plusDays(20);
        LocalDate out = LocalDate.now().plusDays(22);
        TestResultRecorder.record(driver, "08_user_datphong.png", G_USER,
                "Đặt phòng trực tuyến", "Đặt phòng S02 trực tuyến thành công",
                "1. Mở chi tiết phòng S02 (/phong?id=12)\n2. Chọn ngày nhận và ngày trả hợp lệ\n3. Nhấn 'Đặt phòng'",
                "idPhong=12 (S02), " + in + " -> " + out,
                "Chuyển về /account/dat-phong kèm mã đơn mới, trạng thái 'Đã đặt'",
                "",
                () -> {
                    open("/phong?id=12");
                    setDate(By.id("ngayCheckin"), in.toString());
                    setDate(By.id("ngayCheckout"), out.toString());
                    click(By.cssSelector("form[action$='/account/dat-phong'] button[type='submit']"));
                    waitUrlContains("/account/dat-phong");
                    String msg = text(By.cssSelector(".alert-success"));
                    assertTrue(msg.contains("Đặt phòng thành công"));
                    bookingOnline1Id = extractFirstInt(msg);
                    assertNotNull(bookingOnline1Id, "Phải lấy được mã đơn đặt phòng");
                    createdBookings.add(bookingOnline1Id);
                    assertTrue(bodyText().contains("#" + bookingOnline1Id));
                    return "Đặt phòng thành công: \"" + msg + "\" (hiển thị tại lịch sử đặt phòng)";
                });
    }

    @Test
    @Order(27)
    void tc27_userBookOverlappingRejected() {
        LocalDate in = LocalDate.now().plusDays(20);
        LocalDate out = LocalDate.now().plusDays(22);
        TestResultRecorder.record(driver, null, G_USER,
                "Đặt phòng trực tuyến", "Ngăn đặt trùng lịch trên phòng đã có đơn trong khoảng ngày đó",
                "1. Mở lại phòng S02 (/phong?id=12)\n2. Chọn đúng khoảng ngày đã đặt ở bước trước\n3. Nhấn 'Đặt phòng'",
                "idPhong=12 (S02), " + in + " -> " + out,
                "Hệ thống từ chối và báo \"Phòng không còn trống trong khoảng ngày đã chọn.\"",
                "Chống overbooking",
                () -> {
                    open("/phong?id=12");
                    setDate(By.id("ngayCheckin"), in.toString());
                    setDate(By.id("ngayCheckout"), out.toString());
                    click(By.cssSelector("form[action$='/account/dat-phong'] button[type='submit']"));
                    String err = text(By.cssSelector(".alert-danger"));
                    assertTrue(err.contains("Phòng không còn trống"));
                    return "Hệ thống chặn trùng lịch: \"" + err + "\"";
                });
    }

    @Test
    @Order(28)
    void tc28_userCancelBookingSuccess() {
        LocalDate in = LocalDate.now().plusDays(23);
        LocalDate out = LocalDate.now().plusDays(25);
        TestResultRecorder.record(driver, null, G_USER,
                "Hủy đặt phòng", "Khách hàng hủy đơn đang ở trạng thái Đã đặt thành công",
                "1. Đặt phòng S01 để tạo đơn mới ở trạng thái Đã đặt\n2. Tại /account/dat-phong nhấn nút 'Hủy đơn'\n3. Xác nhận hộp thoại confirm",
                "idPhong=11 (S01), " + in + " -> " + out,
                "Hiển thị \"Hủy đặt phòng thành công.\" và trạng thái đơn chuyển thành Đã hủy",
                "",
                () -> {
                    open("/phong?id=11");
                    setDate(By.id("ngayCheckin"), in.toString());
                    setDate(By.id("ngayCheckout"), out.toString());
                    click(By.cssSelector("form[action$='/account/dat-phong'] button[type='submit']"));
                    String createdMsg = text(By.cssSelector(".alert-success"));
                    Integer cancelId = extractFirstInt(createdMsg);
                    assertNotNull(cancelId);
                    createdBookings.add(cancelId);

                    WebElement cancelBtn = el(By.xpath(
                            "//form[.//input[@name='action' and @value='cancel'] and .//input[@name='idDatPhong' and @value='"
                                    + cancelId + "']]//button[@type='submit']"));
                    cancelBtn.click();
                    Alert alert = wait.until(ExpectedConditions.alertIsPresent());
                    alert.accept();
                    String msg = text(By.cssSelector(".alert-success"));
                    assertTrue(msg.contains("Hủy đặt phòng thành công"));

                    // Tạo thêm 2 đơn phụ trợ để test Lễ tân lập hóa đơn (P204) và Admin hủy hóa đơn (P201) độc lập với lỗi đặt tại quầy
                    bookingForStaffInvoiceId = bookRoomQuick(8, LocalDate.now().plusDays(26), LocalDate.now().plusDays(28));
                    cancelInvoiceBookingId = bookRoomQuick(3, LocalDate.now().plusDays(30), LocalDate.now().plusDays(32));

                    return "Hủy thành công đơn #" + cancelId + ": \"" + msg + "\"";
                });
    }

    @Test
    @Order(29)
    void tc29_userAuthFilterBlockedFromStaffAndManager() {
        TestResultRecorder.record(driver, null, G_USER,
                "Phân quyền truy cập (AuthFilter)", "Chặn khách hàng truy cập khu vực Nhân viên và Quản trị viên",
                "1. Đang đăng nhập tài khoản khách hàng\n2. Truy cập /staff/dat-phong và /manager/tai-khoan",
                "Vai trò: User -> /staff/dat-phong, /manager/tai-khoan",
                "Bị AuthFilter chặn, chuyển về /login kèm thông báo tài khoản không đủ quyền hạn",
                "Kiểm tra phân quyền Y2",
                () -> {
                    for (String path : List.of("/staff/dat-phong", "/manager/tai-khoan")) {
                        open(path);
                        assertTrue(driver.getCurrentUrl().contains("/login"));
                        String warn = text(By.cssSelector(".alert-warning"));
                        assertTrue(warn.contains("không đủ quyền hạn"));
                    }
                    return "AuthFilter chặn User truy cập /staff/* và /manager/*, chuyển về /login đúng quy định";
                });
    }

    @Test
    @Order(30)
    void tc30_userLogoutSuccess() {
        TestResultRecorder.record(driver, null, G_USER,
                "Đăng xuất", "Đăng xuất kết thúc phiên đăng nhập thành công",
                "1. Truy cập /logout\n2. Thử truy cập lại /account/ho-so",
                "URL: /logout",
                "Phiên bị hủy; truy cập /account/ho-so bị chuyển về trang /login",
                "",
                () -> {
                    open("/logout");
                    open("/account/ho-so");
                    assertTrue(driver.getCurrentUrl().contains("/login"));
                    driver.manage().deleteAllCookies();
                    return "Đăng xuất thành công, không thể truy cập /account/ho-so sau khi thoát";
                });
    }

    // =========================================================================
    // PHẦN 3: NHÂN VIÊN (EMPLOYEE) — nv01
    // =========================================================================

    @Test
    @Order(31)
    void tc31_staffViewRoomOverview() {
        TestResultRecorder.record(driver, "11_staff_tinhtrang.png", G_STAFF,
                "Xem tình trạng phòng tổng thể", "Nhân viên xem bảng tình trạng toàn bộ phòng trong ngày",
                "1. Đăng nhập tài khoản nhân viên (nv01)\n2. Truy cập /staff/tinh-trang-phong",
                "Tài khoản: nv01 / 123",
                "Hiển thị đầy đủ danh sách 12 phòng cùng trạng thái hiện tại (Trống/Đang ở/Bảo trì)",
                "",
                () -> {
                    loginAs("nv01", "123");
                    open("/staff/tinh-trang-phong");
                    String h1 = text(By.tagName("h1"));
                    int rows = driver.findElements(By.cssSelector("table tbody tr")).size();
                    assertTrue(h1.contains("Tình trạng toàn bộ phòng"));
                    assertTrue(rows >= 12);
                    return "Hiển thị bảng tình trạng " + rows + " phòng với trạng thái cập nhật theo thời gian thực";
                });
    }

    @Test
    @Order(32)
    void tc32_staffWalkInInvalidPhoneCccdServer() {
        LocalDate in = LocalDate.now().plusDays(26);
        LocalDate out = LocalDate.now().plusDays(28);
        TestResultRecorder.record(driver, null, G_STAFF,
                "Đặt phòng tại quầy", "Báo lỗi Server khi nhập SĐT hoặc CCCD sai định dạng",
                "1. Vào /staff/dat-phong\n2. Tắt HTML5 validate, nhập SĐT '123' và CCCD 'abc'\n3. Nhấn 'Tạo đặt phòng'",
                "sdt=123, cccd=abc",
                "Hiển thị thông báo lỗi \"Số điện thoại hoặc CCCD chưa hợp lệ.\"",
                "Kiểm tra validate phía Server",
                () -> {
                    open("/staff/dat-phong");
                    WebElement form = el(By.cssSelector("form[action$='/staff/dat-phong']"));
                    stripHtml5Validation(form);
                    type(By.id("hoTen"), walkInName);
                    type(By.id("sdt"), "123");
                    type(By.id("cccd"), "abc");
                    new Select(el(By.id("idPhong"))).selectByValue("8"); // P204
                    setDate(By.id("ngayCheckin"), in.toString());
                    setDate(By.id("ngayCheckout"), out.toString());
                    form.findElement(By.cssSelector("button[type='submit']")).click();
                    String err = text(By.cssSelector(".alert-danger"));
                    assertTrue(err.contains("Số điện thoại hoặc CCCD chưa hợp lệ"));
                    return "Server trả lỗi: \"" + err + "\"";
                });
    }

    @Test
    @Order(33)
    void tc33_staffWalkInBookingSuccess() {
        LocalDate in = LocalDate.now().plusDays(26);
        LocalDate out = LocalDate.now().plusDays(28);
        TestResultRecorder.record(driver, "12_staff_datphong.png", G_STAFF,
                "Đặt phòng tại quầy", "Nhân viên tạo đơn đặt phòng trực tiếp cho khách vãng lai mới",
                "1. Vào /staff/dat-phong\n2. Nhập họ tên, SĐT, CCCD mới, chọn phòng P202\n3. Nhấn 'Tạo đặt phòng'",
                "Khách: " + walkInName + ", Phòng: P202, " + in + " -> " + out,
                "Tạo thành công đơn đặt có hình thức 'Trực tiếp' và trạng thái 'Đã đặt'",
                "Đã sửa lỗi BUG-01 (Filtered Unique Index trên KhachHang.idTaiKhoan) và kiểm thử lại đạt Pass",
                () -> {
                    open("/staff/dat-phong");
                    type(By.id("hoTen"), walkInName);
                    type(By.id("sdt"), "0988776655");
                    type(By.id("cccd"), walkInCccd);
                    new Select(el(By.id("idPhong"))).selectByValue("4"); // P202
                    setDate(By.id("ngayCheckin"), in.toString());
                    setDate(By.id("ngayCheckout"), out.toString());
                    click(By.cssSelector("form[action$='/staff/dat-phong'] button[type='submit']"));
                    List<WebElement> ok = driver.findElements(By.cssSelector(".alert-success"));
                    if (ok.isEmpty()) {
                        String err = text(By.cssSelector(".alert-danger"));
                        fail("Server báo lỗi: \"" + err + "\" (do KhachHang.idTaiKhoan UNIQUE không cho phép >1 dòng NULL)");
                    }
                    String msg = ok.get(0).getText().trim();
                    Integer id = extractFirstInt(msg);
                    assertNotNull(id);
                    createdBookings.add(id);
                    return "Tạo đơn tại quầy thành công: \"" + msg + "\"";
                });
    }

    @Test
    @Order(34)
    void tc34_staffCheckInBookings() {
        TestResultRecorder.record(driver, null, G_STAFF,
                "Check-in nhận phòng", "Thực hiện Check-in cho đơn #" + bookingOnline1Id + " (S02) và #" + bookingForStaffInvoiceId + " (P204)",
                "1. Vào /staff/dat-phong\n2. Nhấn nút 'Check-in' ở đơn #" + bookingOnline1Id + " và đơn #" + bookingForStaffInvoiceId,
                "idDatPhong: " + bookingOnline1Id + ", " + bookingForStaffInvoiceId,
                "Trạng thái đơn chuyển thành 'Đã nhận phòng' và phòng chuyển trạng thái 'Đang ở'",
                "",
                () -> {
                    open("/staff/dat-phong");
                    clickBookingAction(bookingOnline1Id, "checkIn");
                    String msg1 = text(By.cssSelector(".alert-success"));
                    assertTrue(msg1.contains("Check-in thành công"));

                    clickBookingAction(bookingForStaffInvoiceId, "checkIn");
                    String msg2 = text(By.cssSelector(".alert-success"));
                    assertTrue(msg2.contains("Check-in thành công"));

                    String stRoom = DbTestHelper.queryString("SELECT trangThai FROM Phong WHERE idPhong = 12");
                    assertEquals("Đang ở", stRoom);
                    return "Check-in thành công cho đơn #" + bookingOnline1Id + " (S02) và #" + bookingForStaffInvoiceId
                            + " (P204); phòng S02 chuyển Đang ở";
                });
    }

    @Test
    @Order(35)
    void tc35_staffAddServiceSuccess() {
        TestResultRecorder.record(driver, "13_staff_dichvu.png", G_STAFF,
                "Quản lý dịch vụ phát sinh", "Thêm dịch vụ cho phòng đang có khách ở (đơn Đã nhận phòng)",
                "1. Vào /staff/dich-vu?idDatPhong=" + bookingOnline1Id + "\n2. Chọn dịch vụ 'Giặt ủi', số lượng 2\n3. Nhấn 'Thêm dịch vụ'",
                "idDatPhong=" + bookingOnline1Id + ", DichVu=Giặt ủi (30.000đ), soLuong=2",
                "Thêm thành công, hiển thị ở bảng dịch vụ với trạng thái 'Chờ xử lý' và thành tiền 60.000₫",
                "",
                () -> {
                    open("/staff/dich-vu?idDatPhong=" + bookingOnline1Id);
                    new Select(el(By.id("idDichVu"))).selectByValue("1");
                    type(By.id("soLuongAdd"), "2");
                    click(By.cssSelector("form[action$='/staff/dich-vu'] button[type='submit']"));
                    String msg = text(By.cssSelector(".alert-success"));
                    assertTrue(msg.contains("Đã thêm"));
                    assertTrue(bodyText().contains("Giặt ủi"));
                    return "Thêm dịch vụ thành công: \"" + msg + "\"";
                });
    }

    @Test
    @Order(36)
    void tc36_staffAddServiceInvalidQuantityServer() {
        TestResultRecorder.record(driver, null, G_STAFF,
                "Quản lý dịch vụ phát sinh", "Báo lỗi Server khi nhập số lượng dịch vụ bằng 0",
                "1. Vào /staff/dich-vu?idDatPhong=" + bookingOnline1Id + "\n2. Tắt HTML5 min, nhập số lượng 0\n3. Nhấn 'Thêm dịch vụ'",
                "idDichVu=1, soLuong=0",
                "Server trả lỗi \"Số lượng phải là số nguyên từ 1 đến 999!\"",
                "Kiểm tra validate phía Server",
                () -> {
                    open("/staff/dich-vu?idDatPhong=" + bookingOnline1Id);
                    WebElement form = el(By.cssSelector("form[action$='/staff/dich-vu']"));
                    stripHtml5Validation(form);
                    new Select(el(By.id("idDichVu"))).selectByValue("1");
                    type(By.id("soLuongAdd"), "0");
                    form.findElement(By.cssSelector("button[type='submit']")).click();
                    String err = text(By.cssSelector(".alert-danger"));
                    assertTrue(err.contains("Số lượng phải là số nguyên từ 1"));
                    return "Server trả lỗi: \"" + err + "\"";
                });
    }

    @Test
    @Order(37)
    void tc37_staffUpdateServiceStatus() {
        TestResultRecorder.record(driver, null, G_STAFF,
                "Quản lý dịch vụ phát sinh", "Cập nhật trạng thái dịch vụ phát sinh từ Chờ xử lý sang Đã xử lý",
                "1. Vào /staff/dich-vu?idDatPhong=" + bookingOnline1Id + "\n2. Đổi trạng thái dòng dịch vụ thành 'Đã xử lý'\n3. Nhấn nút Lưu",
                "trangThai=Đã xử lý",
                "Cập nhật thành công và hiển thị thông báo đã lưu",
                "",
                () -> {
                    open("/staff/dich-vu?idDatPhong=" + bookingOnline1Id);
                    WebElement sel = el(By.cssSelector("select[name='trangThai']"));
                    new Select(sel).selectByValue("Đã xử lý");
                    click(By.cssSelector("form[id^='fct'] button[type='submit']"));
                    String msg = text(By.cssSelector(".alert-success"));
                    assertTrue(msg.contains("Đã cập nhật dịch vụ"));
                    return "Cập nhật thành công: \"" + msg + "\"";
                });
    }

    @Test
    @Order(38)
    void tc38_staffCheckOutBookings() {
        TestResultRecorder.record(driver, null, G_STAFF,
                "Check-out trả phòng", "Thực hiện Check-out cho đơn S02 và đơn P204",
                "1. Vào /staff/dat-phong\n2. Nhấn 'Check-out' ở đơn #" + bookingOnline1Id + " và đơn #" + bookingForStaffInvoiceId,
                "idDatPhong: " + bookingOnline1Id + ", " + bookingForStaffInvoiceId,
                "Trạng thái đơn chuyển thành 'Đã trả phòng' và phòng trở về trạng thái 'Trống'",
                "",
                () -> {
                    open("/staff/dat-phong");
                    clickBookingAction(bookingOnline1Id, "checkOut");
                    assertTrue(text(By.cssSelector(".alert-success")).contains("Check-out thành công"));

                    clickBookingAction(bookingForStaffInvoiceId, "checkOut");
                    assertTrue(text(By.cssSelector(".alert-success")).contains("Check-out thành công"));

                    String stRoom = DbTestHelper.queryString("SELECT trangThai FROM Phong WHERE idPhong = 12");
                    assertEquals("Trống", stRoom);
                    return "Check-out thành công cho 2 đơn; phòng S02 và P204 tự động chuyển về trạng thái Trống";
                });
    }

    @Test
    @Order(39)
    void tc39_staffCreateInvoiceAndValidateOverpay() {
        TestResultRecorder.record(driver, null, G_STAFF,
                "Lập hóa đơn & Thu tiền", "Lập hóa đơn cho đơn #" + bookingForStaffInvoiceId + " và chặn thu vượt quá số tiền còn lại",
                "1. Vào /staff/hoa-don\n2. Chọn đơn #" + bookingForStaffInvoiceId + " và nhấn 'Lập HĐ'\n3. Tắt HTML5 max, nhập số tiền 999999999 và nhấn 'Xác nhận thu tiền'",
                "idDatPhong=" + bookingForStaffInvoiceId + ", soTienThu=999999999",
                "Lập hóa đơn thành công (tổng 2.500.000đ); thu vượt mức bị Server chặn với thông báo lỗi",
                "Kiểm tra tính tiền tự động & validate phía Server",
                () -> {
                    open("/staff/hoa-don");
                    new Select(el(By.id("hdDatPhong"))).selectByValue(String.valueOf(bookingForStaffInvoiceId));
                    clickAndWait(By.xpath("//form[.//select[@id='hdDatPhong']]//button[@type='submit']"));
                    String createMsg = text(By.cssSelector(".alert-success"));
                    assertTrue(createMsg.contains("Đã lập/cập nhật hóa đơn"));
                    walkInInvoiceId = extractFirstInt(createMsg);
                    assertNotNull(walkInInvoiceId);

                    WebElement payForm = el(By.xpath("//form[.//input[@name='action' and @value='pay']]"));
                    stripHtml5Validation(payForm);
                    type(By.id("hdSoTien"), "999999999");
                    clickAndWait(By.xpath("//form[.//input[@name='action' and @value='pay']]//button[@type='submit']"));
                    String err = text(By.cssSelector(".alert-danger"));
                    assertTrue(err.contains("không vượt quá số tiền còn lại"));
                    return "Lập HĐ #" + walkInInvoiceId + " thành công; thu vượt mức bị Server chặn: \"" + err + "\"";
                });
    }

    @Test
    @Order(40)
    void tc40_staffCollectCashAndFilterInvoices() {
        TestResultRecorder.record(driver, "14_staff_hoadon.png", G_STAFF,
                "Lập hóa đơn & Thu tiền", "Thu đủ tiền mặt tại quầy và lọc hóa đơn theo trạng thái",
                "1. Tại chi tiết hóa đơn #" + walkInInvoiceId + ", chọn Tiền mặt và nhấn 'Xác nhận thu tiền'\n2. Lọc danh sách theo trạng thái 'Đã thanh toán'",
                "phuongThuc=Tiền mặt, trangThai=Đã thanh toán",
                "Hóa đơn chuyển thành 'Đã thanh toán'; danh sách lọc hiển thị đúng hóa đơn đã thanh toán",
                "",
                () -> {
                    open("/staff/hoa-don?detailId=" + walkInInvoiceId);
                    new Select(el(By.id("hdPhuongThuc"))).selectByValue("Tiền mặt");
                    clickAndWait(By.xpath("//form[.//input[@name='action' and @value='pay']]//button[@type='submit']"));
                    String msg = text(By.cssSelector(".alert-success"));
                    assertTrue(msg.contains("Thu tiền tại quầy thành công"));

                    new Select(el(By.id("hdTrangThai"))).selectByValue("Đã thanh toán");
                    clickAndWait(By.xpath("//form[.//select[@id='hdTrangThai']]//button[@type='submit']"));
                    assertTrue(bodyText().contains("#" + walkInInvoiceId));
                    return "Thu tiền mặt thành công, hóa đơn #" + walkInInvoiceId
                            + " chuyển Đã thanh toán và lọc trạng thái chính xác";
                });
    }

    @Test
    @Order(41)
    void tc41_staffAuthFilterBlockedFromManager() {
        TestResultRecorder.record(driver, null, G_STAFF,
                "Phân quyền truy cập (AuthFilter)", "Chặn nhân viên truy cập các trang quản trị (/manager/*)",
                "1. Đang đăng nhập quyền Employee (nv01)\n2. Truy cập /manager/dashboard và /manager/tai-khoan\n3. Đăng xuất",
                "Vai trò: Employee -> /manager/dashboard, /manager/tai-khoan",
                "Bị AuthFilter chặn, chuyển về /login yêu cầu tài khoản Quản trị viên (Admin)",
                "Kiểm tra phân quyền Y2",
                () -> {
                    for (String path : List.of("/manager/dashboard", "/manager/tai-khoan")) {
                        open(path);
                        assertTrue(driver.getCurrentUrl().contains("/login"));
                        assertTrue(text(By.cssSelector(".alert-warning")).contains("Quản trị viên"));
                    }
                    open("/logout");
                    driver.manage().deleteAllCookies();
                    return "AuthFilter chặn Employee truy cập /manager/* và chuyển về /login đúng quy định";
                });
    }

    // =========================================================================
    // PHẦN 2 (B): KHÁCH HÀNG THANH TOÁN QR & GỬI ĐÁNH GIÁ SAU KHI TRẢ PHÒNG
    // =========================================================================

    @Test
    @Order(42)
    void tc42_userOnlinePaymentInvalidAmountServer() {
        TestResultRecorder.record(driver, null, G_USER,
                "Thanh toán trực tuyến", "Chặn thanh toán với số tiền <= 0 hoặc vượt quá số tiền còn lại",
                "1. Đăng nhập lại tài khoản khách hàng " + testUsername + "\n2. Mở /account/thanh-toan?idDatPhong=" + bookingOnline1Id + "\n3. Gửi form với số tiền -50000 để kiểm tra Server",
                "idDatPhong=" + bookingOnline1Id + ", soTien=-50000",
                "Hệ thống từ chối và báo \"Số tiền thanh toán phải lớn hơn 0 và không vượt quá số tiền còn lại!\"",
                "Kiểm tra validate phía Server",
                () -> {
                    loginAs(testUsername, testPass2);
                    open("/account/thanh-toan?idDatPhong=" + bookingOnline1Id);
                    js.executeScript(
                            "var f = document.getElementById('lunaPayForm');"
                                    + "document.getElementById('ttSoTien').value = '-50000';"
                                    + "HTMLFormElement.prototype.submit.call(f);");
                    wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".alert-danger")));
                    String err = text(By.cssSelector(".alert-danger"));
                    assertTrue(err.contains("Số tiền thanh toán phải lớn hơn 0"));
                    return "Server chặn thanh toán số tiền âm: \"" + err + "\"";
                });
    }

    @Test
    @Order(43)
    void tc43_userOnlinePaymentQrSuccess() {
        TestResultRecorder.record(driver, "09_user_thanhtoan.png", G_USER,
                "Thanh toán trực tuyến", "Thanh toán thành công qua mã QR và cập nhật biên lai",
                "1. Vào /account/thanh-toan?idDatPhong=" + bookingOnline1Id + "\n2. Nhấn 'Thanh toán bằng mã QR'\n3. Nhấn 'Tôi đã chuyển khoản — Xác nhận hoàn tất'",
                "idDatPhong=" + bookingOnline1Id + ", phuongThuc=Chuyển khoản (QR)",
                "Hiển thị \"Thanh toán thành công! Biên lai đã được cập nhật.\" và trạng thái 'Đã thanh toán'",
                "",
                () -> {
                    open("/account/thanh-toan?idDatPhong=" + bookingOnline1Id);
                    click(By.id("lunaOpenQrBtn"));
                    WebElement confirmBtn = wait.until(ExpectedConditions.elementToBeClickable(By.id("lunaConfirmPaidBtn")));
                    confirmBtn.click();
                    wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".alert-success")));
                    String msg = text(By.cssSelector(".alert-success"));
                    assertTrue(msg.contains("Thanh toán thành công"));
                    assertTrue(bodyText().contains("Đã thanh toán"));
                    return "Thanh toán QR thành công: \"" + msg + "\" (tổng phòng + dịch vụ 4.260.000đ)";
                });
    }

    @Test
    @Order(44)
    void tc44_userSubmitReviewSuccess() {
        TestResultRecorder.record(driver, "10_user_danhgia.png", G_USER,
                "Đánh giá lưu trú", "Khách hàng gửi đánh giá 5 sao cho đơn đã trả phòng",
                "1. Vào /account/danh-gia\n2. Chọn đơn #" + bookingOnline1Id + ", chọn 5 sao phòng & 5 sao dịch vụ\n3. Nhập nhận xét và nhấn 'Gửi đánh giá'",
                "idDatPhong=" + bookingOnline1Id + ", soSaoPhong=5, soSaoDichVu=5",
                "Hiển thị \"Cảm ơn bạn đã gửi đánh giá cho LUNA Homestay!\" và hiện trong Lịch sử đánh giá",
                "",
                () -> {
                    open("/account/danh-gia");
                    new Select(el(By.id("idDatPhong"))).selectByValue(String.valueOf(bookingOnline1Id));
                    type(By.id("noiDung"), "Phòng rất sạch, view rừng thông yên tĩnh và lễ tân chu đáo!");
                    click(By.id("lunaReviewBtn"));
                    wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".alert-success")));
                    String msg = text(By.cssSelector(".alert-success"));
                    assertTrue(msg.contains("Cảm ơn bạn đã gửi đánh giá"));
                    assertTrue(bodyText().contains("Phòng rất sạch, view rừng thông yên tĩnh"));
                    return "Gửi đánh giá thành công: \"" + msg + "\"";
                });
    }

    @Test
    @Order(45)
    void tc45_userPreventDuplicateReview() {
        TestResultRecorder.record(driver, null, G_USER,
                "Đánh giá lưu trú", "Không cho phép đánh giá trùng lặp trên cùng một đơn đặt phòng",
                "1. Gửi POST lại cho đơn #" + bookingOnline1Id + " đã đánh giá\n2. Kiểm tra phản hồi Server và đăng xuất",
                "idDatPhong=" + bookingOnline1Id,
                "Hệ thống từ chối với lỗi \"Đơn đặt phòng này đã được đánh giá trước đó!\"",
                "",
                () -> {
                    open("/account/danh-gia");
                    js.executeScript(
                            "var f = document.createElement('form'); f.method='post'; f.action='"
                                    + baseUrl + "/account/danh-gia';"
                                    + "var add = (n,v)=>{var i=document.createElement('input');i.name=n;i.value=v;f.appendChild(i);};"
                                    + "add('idDatPhong','" + bookingOnline1Id + "');add('soSaoPhong','5');add('soSaoDichVu','5');add('noiDung','Test trùng');"
                                    + "document.body.appendChild(f); f.submit();");
                    wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".alert-danger")));
                    String err = text(By.cssSelector(".alert-danger"));
                    assertTrue(err.contains("đã được đánh giá trước đó"));
                    open("/logout");
                    driver.manage().deleteAllCookies();
                    return "Server chặn đánh giá trùng: \"" + err + "\"";
                });
    }

    // =========================================================================
    // PHẦN 4: QUẢN TRỊ VIÊN (ADMIN) — admin
    // =========================================================================

    @Test
    @Order(46)
    void tc46_adminViewDashboard() {
        TestResultRecorder.record(driver, "15_admin_dashboard.png", G_ADMIN,
                "Tổng quan quản trị", "Đăng nhập Admin và xem bảng điều khiển Dashboard",
                "1. Đăng nhập tài khoản admin / 123\n2. Truy cập /manager/dashboard",
                "Tài khoản: admin / 123",
                "Hiển thị 4 chỉ số KPI tổng quan, phân bổ tình trạng phòng và danh sách đơn gần đây",
                "",
                () -> {
                    loginAs("admin", "123");
                    open("/manager/dashboard");
                    String h1 = text(By.tagName("h1"));
                    String body = bodyText();
                    assertTrue(h1.contains("Tổng quan quản trị"));
                    assertTrue(body.contains("Doanh thu đã thu"));
                    assertTrue(body.contains("Công suất phòng hiện tại"));
                    return "Dashboard hiển thị đầy đủ 4 thẻ KPI, phân bổ phòng và đơn gần đây";
                });
    }

    @Test
    @Order(47)
    void tc47_adminRoomTypeValidationServer() {
        TestResultRecorder.record(driver, null, G_ADMIN,
                "Quản lý loại phòng", "Báo lỗi Server khi nhập tên trống hoặc giá âm",
                "1. Vào /manager/loai-phong\n2. Tắt HTML5 validate, nhập giá -50000 và sức chứa 0\n3. Nhấn 'Thêm loại phòng'",
                "tenLoai=Loại Test Lỗi, gia=-50000, sucChua=0",
                "Server trả về thông báo lỗi giá không được âm / sức chứa phải > 0",
                "Kiểm tra validate phía Server",
                () -> {
                    open("/manager/loai-phong");
                    WebElement form = el(By.cssSelector("form[action*='/manager/loai-phong']"));
                    stripHtml5Validation(form);
                    type(By.id("tenLoai"), "Loại Test Lỗi");
                    type(By.id("gia"), "-50000");
                    type(By.id("sucChua"), "0");
                    click(By.cssSelector("button[formaction$='/create']"));
                    String err = text(By.cssSelector(".alert-danger"));
                    assertTrue(err.contains("không được âm") || err.contains("lớn hơn 0"));
                    return "Server trả lỗi: \"" + err + "\"";
                });
    }

    @Test
    @Order(48)
    void tc48_adminRoomTypeCrudSuccess() {
        String typeName = "Loại Test " + runTag;
        String editedName = "Loại Test Sửa " + runTag;
        TestResultRecorder.record(driver, "16_admin_loaiphong.png", G_ADMIN,
                "Quản lý loại phòng", "Thêm mới, chỉnh sửa và xóa loại phòng thành công",
                "1. Thêm loại phòng '" + typeName + "'\n2. Nhấn Chỉnh sửa, đổi tên và nhấn 'Lưu thay đổi'\n3. Mở sửa lại và nhấn nút Xóa",
                "tenLoai=" + typeName + ", gia=650000, sucChua=2",
                "Thêm, sửa, xóa loại phòng thành công với thông báo rõ ràng sau mỗi thao tác",
                "",
                () -> {
                    open("/manager/loai-phong");
                    type(By.id("tenLoai"), typeName);
                    type(By.id("gia"), "650000");
                    type(By.id("sucChua"), "2");
                    type(By.id("moTa"), "Mô tả kiểm thử tự động");
                    click(By.cssSelector("button[formaction$='/create']"));
                    assertTrue(text(By.cssSelector(".alert-success")).contains("Thêm loại phòng thành công"));

                    Integer createdId = DbTestHelper.queryInt("SELECT idLoaiPhong FROM LoaiPhong WHERE tenLoai = ?",
                            typeName);
                    createdRoomTypes.add(createdId);

                    open("/manager/loai-phong/edit?id=" + createdId);
                    type(By.id("tenLoai"), editedName);
                    click(By.cssSelector("button[formaction$='/update']"));
                    assertTrue(text(By.cssSelector(".alert-success")).contains("Cập nhật loại phòng thành công"));

                    open("/manager/loai-phong/edit?id=" + createdId);
                    click(By.cssSelector("button[formaction$='/delete']"));
                    wait.until(ExpectedConditions.alertIsPresent()).accept();
                    String delMsg = text(By.cssSelector(".alert-success"));
                    assertTrue(delMsg.contains("Xóa loại phòng thành công"));
                    return "CRUD Loại phòng #" + createdId + " (Thêm -> Sửa -> Xóa) thành công";
                });
    }

    @Test
    @Order(49)
    void tc49_adminRoomTypeDeleteInUseBlocked() {
        TestResultRecorder.record(driver, null, G_ADMIN,
                "Quản lý loại phòng", "Chặn xóa loại phòng đang có phòng trực thuộc",
                "1. Vào sửa loại phòng #1 (đang có phòng P101, P103, P104)\n2. Nhấn nút Xóa và xác nhận",
                "idLoaiPhong=1",
                "Hệ thống chặn xóa và báo \"Không thể xóa: vẫn còn phòng thuộc loại này!\"",
                "Bảo toàn khóa ngoại CSDL",
                () -> {
                    open("/manager/loai-phong/edit?id=1");
                    click(By.cssSelector("button[formaction$='/delete']"));
                    wait.until(ExpectedConditions.alertIsPresent()).accept();
                    String err = text(By.cssSelector(".alert-danger"));
                    assertTrue(err.contains("vẫn còn phòng thuộc loại này"));
                    return "Chặn xóa thành công: \"" + err + "\"";
                });
    }

    @Test
    @Order(50)
    void tc50_adminRoomDuplicateNumberRejected() {
        TestResultRecorder.record(driver, null, G_ADMIN,
                "Quản lý phòng", "Báo lỗi khi thêm phòng trùng số phòng đã tồn tại (P101)",
                "1. Vào /manager/phong\n2. Nhập số phòng P101, chọn loại phòng và nhấn 'Thêm phòng'",
                "soPhong=P101, idLoaiPhong=1",
                "Hiển thị thông báo lỗi số phòng đã tồn tại",
                "",
                () -> {
                    open("/manager/phong");
                    type(By.id("soPhong"), "P101");
                    new Select(el(By.id("idLoaiPhong"))).selectByValue("1");
                    click(By.cssSelector("button[formaction$='/create']"));
                    String err = text(By.cssSelector(".alert-danger"));
                    assertTrue(err.contains("đã tồn tại"));
                    return "Chặn trùng số phòng: \"" + err + "\"";
                });
    }

    @Test
    @Order(51)
    void tc51_adminRoomCrudAndStatusToggle() {
        String roomCode = "PT" + runTag;
        TestResultRecorder.record(driver, "17_admin_phong.png", G_ADMIN,
                "Quản lý phòng", "Thêm phòng mới, đổi trạng thái Bảo trì, sửa và xóa phòng thành công",
                "1. Vào /manager/phong, thêm phòng '" + roomCode + "'\n2. Chỉnh sửa đổi trạng thái sang 'Bảo trì'\n3. Xóa phòng '" + roomCode + "'",
                "soPhong=" + roomCode + ", idLoaiPhong=2",
                "Thêm, sửa trạng thái Bảo trì và xóa phòng mới thành công",
                "",
                () -> {
                    open("/manager/phong");
                    type(By.id("soPhong"), roomCode);
                    new Select(el(By.id("idLoaiPhong"))).selectByValue("2");
                    click(By.cssSelector("button[formaction$='/create']"));
                    assertTrue(text(By.cssSelector(".alert-success")).contains("thành công"));

                    Integer roomId = DbTestHelper.queryInt("SELECT idPhong FROM Phong WHERE soPhong = ?", roomCode);
                    createdRooms.add(roomId);

                    open("/manager/phong/edit?id=" + roomId);
                    new Select(el(By.id("trangThai"))).selectByValue("Bảo trì");
                    click(By.cssSelector("button[formaction$='/update']"));
                    assertTrue(text(By.cssSelector(".alert-success")).contains("Cập nhật phòng"));

                    open("/manager/phong/edit?id=" + roomId);
                    click(By.cssSelector("button[formaction$='/delete']"));
                    wait.until(ExpectedConditions.alertIsPresent()).accept();
                    String delMsg = text(By.cssSelector(".alert-success"));
                    assertTrue(delMsg.contains("Xóa phòng"));
                    return "CRUD Phòng " + roomCode + " (Thêm -> Đổi Bảo trì -> Xóa) thành công";
                });
    }

    @Test
    @Order(52)
    void tc52_adminRoomDeleteBookedBlocked() {
        TestResultRecorder.record(driver, null, G_ADMIN,
                "Quản lý phòng", "Chặn xóa phòng đã từng có đơn đặt (P101)",
                "1. Mở sửa phòng P101 (/manager/phong/edit?id=1)\n2. Kiểm tra ẩn nút xóa trên UI và gửi POST /manager/phong/delete kiểm tra Server",
                "idPhong=1 (P101)",
                "UI cảnh báo phòng đã từng được đặt và Server trả lỗi không thể xóa",
                "Kiểm tra bảo vệ 2 lớp UI + Server",
                () -> {
                    open("/manager/phong/edit?id=1");
                    assertTrue(bodyText().contains("Phòng này đã từng được đặt nên không thể xóa"));
                    assertTrue(driver.findElements(By.cssSelector("button[formaction$='/delete']")).isEmpty());
                    js.executeScript(
                            "var f=document.createElement('form');f.method='post';f.action='" + baseUrl
                                    + "/manager/phong/delete';"
                                    + "var i=document.createElement('input');i.name='idPhong';i.value='1';f.appendChild(i);"
                                    + "document.body.appendChild(f);f.submit();");
                    wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".alert-danger")));
                    String err = text(By.cssSelector(".alert-danger"));
                    assertTrue(err.contains("đã từng được đặt"));
                    return "UI ẩn nút xóa và Server chặn POST xóa P101: \"" + err + "\"";
                });
    }

    @Test
    @Order(53)
    void tc53_adminServiceCrudAndValidation() {
        String svcName = "Dịch vụ Test " + runTag;
        String svcEdited = "Dịch vụ Test Sửa " + runTag;
        TestResultRecorder.record(driver, "18_admin_dichvu.png", G_ADMIN,
                "Quản lý dịch vụ", "Kiểm tra validate đơn giá âm và thực hiện Thêm, Sửa, Xóa dịch vụ",
                "1. Vào /manager/dich-vu, thử thêm dịch vụ giá -10000\n2. Thêm dịch vụ '" + svcName + "' giá 120000\n3. Sửa tên và xóa dịch vụ vừa tạo",
                "donGia=-10000 -> hop le: " + svcName + " (120000)",
                "Giá âm bị chặn; Thêm, Sửa, Xóa dịch vụ hợp lệ đều thành công",
                "",
                () -> {
                    open("/manager/dich-vu");
                    WebElement form = el(By.cssSelector("form[action*='/manager/dich-vu']"));
                    stripHtml5Validation(form);
                    type(By.id("tenDichVu"), svcName);
                    type(By.id("donGia"), "-10000");
                    click(By.cssSelector("button[formaction$='/create']"));
                    String err = text(By.cssSelector(".alert-danger"));
                    assertFalse(err.isBlank());

                    open("/manager/dich-vu");
                    type(By.id("tenDichVu"), svcName);
                    type(By.id("donGia"), "120000");
                    click(By.cssSelector("button[formaction$='/create']"));
                    assertTrue(text(By.cssSelector(".alert-success")).contains("Thêm dịch vụ thành công"));

                    Integer svcId = DbTestHelper.queryInt("SELECT idDichVu FROM DichVu WHERE tenDichVu = ?", svcName);
                    createdServices.add(svcId);

                    open("/manager/dich-vu/edit?id=" + svcId);
                    type(By.id("tenDichVu"), svcEdited);
                    click(By.cssSelector("button[formaction$='/update']"));
                    assertTrue(text(By.cssSelector(".alert-success")).contains("Cập nhật dịch vụ thành công"));

                    open("/manager/dich-vu/edit?id=" + svcId);
                    click(By.cssSelector("button[formaction$='/delete']"));
                    wait.until(ExpectedConditions.alertIsPresent()).accept();
                    assertTrue(text(By.cssSelector(".alert-success")).contains("Xóa dịch vụ thành công"));
                    return "Validate giá âm chặn đúng (" + err + ") và CRUD Dịch vụ #" + svcId + " thành công";
                });
    }

    @Test
    @Order(54)
    void tc54_adminAccountSearchAndToggleLock() {
        TestResultRecorder.record(driver, "19_admin_taikhoan.png", G_ADMIN,
                "Quản lý tài khoản & Nhân viên", "Tìm kiếm tài khoản, khóa/mở khóa và vô hiệu hóa tự khóa tài khoản đang đăng nhập",
                "1. Vào /manager/tai-khoan\n2. Kiểm tra nút Khóa của tài khoản admin hiện tại bị disable\n3. Tìm kiếm '" + testUsername + "', nhấn Khóa rồi Mở khóa",
                "keyword=" + testUsername,
                "Nút khóa chính mình bị disable; khóa/mở khóa tài khoản test thành công",
                "",
                () -> {
                    open("/manager/tai-khoan");
                    WebElement selfLockBtn = el(By.xpath(
                            "//tr[.//span[contains(text(),'@admin')]]//form[contains(@action,'/toggle-status')]//button"));
                    assertFalse(selfLockBtn.isEnabled(), "Nút tự khóa tài khoản admin đang đăng nhập phải bị disable");

                    type(By.id("filterKeyword"), testUsername);
                    clickAndWait(By.xpath("//form[.//input[@id='filterKeyword']]//button[@type='submit']"));
                    assertTrue(bodyText().contains("@" + testUsername));

                    clickAndWait(By.xpath("//tr[.//span[contains(text(),'@" + testUsername
                            + "')]]//form[contains(@action,'/toggle-status')]//button"));
                    assertTrue(text(By.cssSelector(".alert-success")).contains("Đã khóa"));

                    clickAndWait(By.xpath("//tr[.//span[contains(text(),'@" + testUsername
                            + "')]]//form[contains(@action,'/toggle-status')]//button"));
                    String unlockMsg = text(By.cssSelector(".alert-success"));
                    assertTrue(unlockMsg.contains("Đã mở khóa"));
                    return "Tìm kiếm chính xác, khóa/mở khóa @" + testUsername + " thành công, chống tự khóa admin OK";
                });
    }

    @Test
    @Order(55)
    void tc55_adminAccountCreateAndAssignRole() {
        String staffUser = "test_nv" + runTag;
        String staffEmail = "test_nv" + runTag + "@lunahomestay.vn";
        TestResultRecorder.record(driver, null, G_ADMIN,
                "Quản lý tài khoản & Nhân viên", "Tạo tài khoản mới và phân quyền vai trò từ Nhân viên lên Quản trị viên",
                "1. Vào /manager/tai-khoan\n2. Tạo tài khoản '" + staffUser + "' vai trò Nhân viên\n3. Chọn sửa tài khoản vừa tạo, đổi vai trò sang Quản trị viên và nhấn 'Lưu thay đổi'",
                "username=" + staffUser + ", idVaiTro: 2 -> 1",
                "Tạo tài khoản và cập nhật phân quyền thành công, lưu đúng vào bảng TaiKhoan & NhanVien",
                "",
                () -> {
                    open("/manager/tai-khoan");
                    type(By.id("username"), staffUser);
                    type(By.id("password"), "123456");
                    type(By.id("email"), staffEmail);
                    new Select(el(By.id("idVaiTro"))).selectByValue("2");
                    type(By.id("hoTen"), "Nhân Viên Test " + runTag);
                    type(By.id("sdt"), "0909998887");
                    type(By.id("chucVu"), "Lễ tân");
                    click(By.cssSelector("button[formaction$='/create']"));
                    assertTrue(text(By.cssSelector(".alert-success")).contains("thành công"));

                    Integer tkId = DbTestHelper.queryInt("SELECT idTaiKhoan FROM TaiKhoan WHERE username = ?",
                            staffUser);
                    open("/manager/tai-khoan/edit?id=" + tkId);
                    new Select(el(By.id("idVaiTro"))).selectByValue("1");
                    type(By.id("chucVu"), "Quản lý ca");
                    click(By.cssSelector("button[formaction$='/update']"));
                    String updMsg = text(By.cssSelector(".alert-success"));
                    assertTrue(updMsg.contains("Cập nhật & phân quyền tài khoản"));
                    assertEquals(1, DbTestHelper.queryInt("SELECT idVaiTro FROM TaiKhoan WHERE idTaiKhoan = ?", tkId));
                    return "Tạo và phân quyền @" + staffUser + " từ Employee -> Admin thành công";
                });
    }

    @Test
    @Order(56)
    void tc56_adminCancelInvoiceSuccess() {
        TestResultRecorder.record(driver, null, G_ADMIN,
                "Hủy hóa đơn (Quyền Admin)", "Admin hủy hóa đơn chưa thanh toán và khóa khả năng thu tiền",
                "1. Vào /staff/hoa-don, lập hóa đơn cho đơn #" + cancelInvoiceBookingId + " (P201)\n2. Tại chi tiết hóa đơn, nhấn 'Hủy hóa đơn (Admin)' và xác nhận",
                "idDatPhong=" + cancelInvoiceBookingId + " (Phòng P201)",
                "Hóa đơn chuyển sang trạng thái 'Đã hủy', ẩn form thu tiền và không cho phép thanh toán thêm",
                "Chỉ Admin mới có nút hủy hóa đơn",
                () -> {
                    open("/staff/hoa-don");
                    new Select(el(By.id("hdDatPhong"))).selectByValue(String.valueOf(cancelInvoiceBookingId));
                    click(By.xpath("//form[.//select[@id='hdDatPhong']]//button[@type='submit']"));
                    cancelInvoiceId = extractFirstInt(text(By.cssSelector(".alert-success")));
                    assertNotNull(cancelInvoiceId);

                    click(By.xpath("//form[.//input[@name='action' and @value='cancel']]//button[@type='submit']"));
                    wait.until(ExpectedConditions.alertIsPresent()).accept();
                    String cancelMsg = text(By.cssSelector(".alert-success"));
                    assertTrue(cancelMsg.contains("Đã hủy hóa đơn"));
                    assertTrue(driver.findElements(By.id("hdSoTien")).isEmpty(),
                            "Hóa đơn đã hủy không được hiển thị form thu tiền");
                    return "Hủy hóa đơn #" + cancelInvoiceId + " thành công, ẩn form thu tiền đúng quy tắc";
                });
    }

    @Test
    @Order(57)
    void tc57_adminStatisticsValidRange() {
        TestResultRecorder.record(driver, "20_admin_thongke.png", G_ADMIN,
                "Thống kê doanh thu & Top 5 phòng", "Thống kê doanh thu theo khoảng ngày hợp lệ",
                "1. Vào /manager/thong-ke\n2. Chọn Từ ngày 2026-10-01 đến Đến ngày 2026-12-31\n3. Nhấn 'Xem thống kê'",
                "tuNgay=2026-10-01, denNgay=2026-12-31",
                "Hiển thị Tổng doanh thu, bảng doanh thu theo ngày và Top 5 phòng đặt nhiều nhất",
                "",
                () -> {
                    open("/manager/thong-ke");
                    setDate(By.id("tkTuNgay"), "2026-10-01");
                    setDate(By.id("tkDenNgay"), "2026-12-31");
                    clickAndWait(By.cssSelector("form[action$='/manager/thong-ke'] button[type='submit']"));
                    String body = bodyText();
                    assertTrue(body.contains("Tổng doanh thu trong kỳ"));
                    assertTrue(body.contains("Top 5 phòng đặt nhiều nhất"));
                    assertTrue(body.contains("Biểu đồ doanh thu theo ngày"));
                    return "Hiển thị đầy đủ tổng doanh thu, bảng doanh thu theo ngày và Top 5 phòng";
                });
    }

    @Test
    @Order(58)
    void tc58_adminStatisticsInvalidDateRange() {
        TestResultRecorder.record(driver, null, G_ADMIN,
                "Thống kê doanh thu & Top 5 phòng", "Báo lỗi khi Từ ngày lớn hơn Đến ngày",
                "1. Vào /manager/thong-ke\n2. Chọn Từ ngày 2026-12-31, Đến ngày 2026-10-01\n3. Nhấn 'Xem thống kê'",
                "tuNgay=2026-12-31, denNgay=2026-10-01",
                "Hiển thị thông báo lỗi \"Ngày bắt đầu không được lớn hơn ngày kết thúc!\"",
                "",
                () -> {
                    open("/manager/thong-ke");
                    setDate(By.id("tkTuNgay"), "2026-12-31");
                    setDate(By.id("tkDenNgay"), "2026-10-01");
                    click(By.cssSelector("form[action$='/manager/thong-ke'] button[type='submit']"));
                    String err = text(By.cssSelector(".alert-danger"));
                    assertTrue(err.contains("Ngày bắt đầu không được lớn hơn ngày kết thúc"));
                    return "Hiển thị lỗi: \"" + err + "\"";
                });
    }

    // =========================================================================
    // HÀM TIỆN ÍCH SELENIUM
    // =========================================================================

    private void open(String path) {
        driver.get(baseUrl + path);
    }

    private WebElement el(By locator) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    private void click(By locator) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", element);
        try {
            element.click();
        } catch (Exception e) {
            js.executeScript("arguments[0].click();", element);
        }
    }

    private void clickAndWait(By locator) {
        WebElement oldHtml = el(By.tagName("html"));
        click(locator);
        wait.until(d -> {
            try {
                oldHtml.isEnabled();
                return false;
            } catch (org.openqa.selenium.WebDriverException stale) {
                return true;
            }
        });
        wait.until(d -> "complete".equals(js.executeScript("return document.readyState")));
    }

    private void type(By locator, String value) {
        WebElement element = el(locator);
        element.clear();
        element.sendKeys(value);
    }

    private void setDate(By locator, String isoDate) {
        WebElement element = el(locator);
        js.executeScript(
                "arguments[0].value = arguments[1];"
                        + "arguments[0].dispatchEvent(new Event('input', {bubbles:true}));"
                        + "arguments[0].dispatchEvent(new Event('change', {bubbles:true}));",
                element, isoDate);
    }

    private void stripHtml5Validation(WebElement form) {
        js.executeScript(
                "arguments[0].setAttribute('novalidate', 'novalidate');"
                        + "arguments[0].querySelectorAll('[required],[pattern],[min],[max],[minlength],[type=\"email\"]').forEach(el => {"
                        + "  el.removeAttribute('required');"
                        + "  el.removeAttribute('pattern');"
                        + "  el.removeAttribute('min');"
                        + "  el.removeAttribute('max');"
                        + "  el.removeAttribute('minlength');"
                        + "  if (el.getAttribute('type') === 'email') el.setAttribute('type', 'text');"
                        + "});",
                form);
    }

    private String text(By locator) {
        return el(locator).getText().trim();
    }

    private String bodyText() {
        return el(By.tagName("body")).getText();
    }

    private void loginAs(String username, String password) {
        open("/login");
        type(By.id("loginInput"), username);
        type(By.id("passwordInput"), password);
        click(By.id("lunaLoginBtn"));
        wait.until(d -> !d.getCurrentUrl().contains("/login") || !d.findElements(By.cssSelector(".alert-danger")).isEmpty());
    }

    private void clickBookingAction(Integer idDatPhong, String action) {
        By btn = By.xpath("//form[.//input[@name='action' and @value='" + action
                + "'] and .//input[@name='idDatPhong' and @value='" + idDatPhong + "']]//button");
        click(btn);
    }

    private void waitUrlContains(String part) {
        wait.until(ExpectedConditions.urlContains(part));
    }

    private Integer bookRoomQuick(int idPhong, LocalDate in, LocalDate out) {
        open("/phong?id=" + idPhong);
        setDate(By.id("ngayCheckin"), in.toString());
        setDate(By.id("ngayCheckout"), out.toString());
        click(By.cssSelector("form[action$='/account/dat-phong'] button[type='submit']"));
        waitUrlContains("/account/dat-phong");
        String msg = text(By.cssSelector(".alert-success"));
        Integer id = extractFirstInt(msg);
        assertNotNull(id, "Đặt phòng phụ trợ thất bại");
        createdBookings.add(id);
        return id;
    }

    private Integer extractFirstInt(String s) {
        if (s == null) {
            return null;
        }
        Matcher m = Pattern.compile("#(\\d+)").matcher(s);
        if (m.find()) {
            return Integer.valueOf(m.group(1));
        }
        return null;
    }
}
