package com.homestay.test;

import static org.junit.jupiter.api.Assertions.*;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import com.homestay.util.ParamUtil;
import com.homestay.util.PasswordUtil;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Proxy;
import java.util.Map;

/**
 * Kiểm thử tầng lõi (Util & SQL Server Functions) bằng JUnit 6.0.3.
 */
@TestMethodOrder(OrderAnnotation.class)
public class CoreUtilAndDaoTest {

    private static final String GROUP = "KIỂM THỬ TẦNG LÕI (UTIL & CSDL)";

    @AfterAll
    static void exportResults() {
        TestResultRecorder.exportDefaultJson();
    }

    @Test
    @Order(1)
    void test01_PasswordHashMatchesSqlServer() {
        TestResultRecorder.record(
                GROUP,
                "Bảo mật mật khẩu (PasswordUtil)",
                "Băm SHA-256 trong Java khớp với dbo.fn_HashPassword trong SQL Server",
                "1. Gọi PasswordUtil.hash(\"123\")\n2. Truy vấn SELECT dbo.fn_HashPassword('123') từ SQL Server\n3. So sánh 2 chuỗi kết quả",
                "Mật khẩu gốc: \"123\"",
                "Chuỗi hex 64 ký tự viết thường trùng khớp 100% giữa Java và SQL Server",
                "Kiểm tra đồng bộ thuật toán SHA-256",
                () -> {
                    String javaHash = PasswordUtil.hash("123");
                    String sqlHash = DbTestHelper.queryString("SELECT dbo.fn_HashPassword('123')");
                    assertNotNull(javaHash);
                    assertEquals(64, javaHash.length(), "Chuỗi SHA-256 phải dài 64 ký tự");
                    assertEquals(sqlHash, javaHash, "Hash Java và SQL Server phải giống nhau");
                    return "Java SHA-256 (" + javaHash.substring(0, 12) + "...) khớp 100% với SQL Server ("
                            + javaHash.length() + " ký tự)";
                });
    }

    @Test
    @Order(2)
    void test02_PasswordVerifyAndEnsureHashed() {
        TestResultRecorder.record(
                GROUP,
                "Bảo mật mật khẩu (PasswordUtil)",
                "Kiểm tra PasswordUtil.verify và ensureHashed không băm lặp 2 lần",
                "1. Băm mật khẩu \"Luna@2026\"\n2. Gọi verify với mật khẩu đúng, mật khẩu sai và null\n3. Gọi ensureHashed trên chuỗi đã băm",
                "raw=\"Luna@2026\", sai=\"wrong\", null",
                "verify đúng trả về true, sai/null trả về false; ensureHashed giữ nguyên chuỗi đã băm",
                "Đảm bảo an toàn khi lưu/cập nhật mật khẩu",
                () -> {
                    String hashed = PasswordUtil.hash("Luna@2026");
                    assertTrue(PasswordUtil.verify("Luna@2026", hashed));
                    assertFalse(PasswordUtil.verify("wrong", hashed));
                    assertFalse(PasswordUtil.verify(null, hashed));
                    assertTrue(PasswordUtil.isHashed(hashed));
                    assertEquals(hashed, PasswordUtil.ensureHashed(hashed.toUpperCase()));
                    return "verify() phân biệt đúng/sai/null chính xác; ensureHashed() giữ nguyên chuỗi 64 ký tự đã băm";
                });
    }

    @Test
    @Order(3)
    void test03_ParamUtilNumericSanitization() {
        TestResultRecorder.record(
                GROUP,
                "Đọc tham số an toàn (ParamUtil)",
                "Đọc số nguyên/số thực và chặn NaN, Infinity, chuỗi chữ cái",
                "1. Truyền các tham số hợp lệ và NaN/Infinity/abc vào ParamUtil.getDouble và getInt\n2. Kiểm tra giá trị trả về",
                "gia=\"450000\", nan=\"NaN\", inf=\"Infinity\", chu=\"abc\"",
                "Trả về 450000.0 cho số hợp lệ; trả về giá trị mặc định (-1) cho NaN, Infinity và chữ",
                "Ngăn lỗi số học/SQL từ tham số người dùng",
                () -> {
                    HttpServletRequest req = mockRequest(Map.of(
                            "gia", " 450000 ",
                            "nan", "NaN",
                            "inf", "Infinity",
                            "chu", "abc",
                            "so", "12"));
                    assertEquals(450000.0, ParamUtil.getDouble(req, "gia", -1));
                    assertEquals(-1.0, ParamUtil.getDouble(req, "nan", -1));
                    assertEquals(-1.0, ParamUtil.getDouble(req, "inf", -1));
                    assertEquals(-1.0, ParamUtil.getDouble(req, "chu", -1));
                    assertEquals(12, ParamUtil.getInt(req, "so", 0));
                    assertEquals(0, ParamUtil.getInt(req, "chu", 0));
                    return "ParamUtil parse đúng 450000.0 & 12; chặn thành công NaN, Infinity và chuỗi không hợp lệ";
                });
    }

    @Test
    @Order(4)
    void test04_ParamUtilStrictDateParsing() {
        TestResultRecorder.record(
                GROUP,
                "Đọc tham số ngày (ParamUtil)",
                "Parse ngày chuẩn dd/MM/yyyy và từ chối ngày không tồn tại",
                "1. Gọi ParamUtil.getDate với \"20/12/2026\"\n2. Gọi ParamUtil.getDate với \"31/02/2026\" (lenient=false)",
                "valid=\"20/12/2026\", invalid=\"31/02/2026\"",
                "Ngày hợp lệ parse thành công; ngày 31/02 trả về null",
                "Kiểm tra cờ setLenient(false)",
                () -> {
                    HttpServletRequest req = mockRequest(Map.of(
                            "valid", "20/12/2026",
                            "invalid", "31/02/2026"));
                    Date ok = ParamUtil.getDate(req, "valid", "dd/MM/yyyy");
                    Date bad = ParamUtil.getDate(req, "invalid", "dd/MM/yyyy");
                    assertNotNull(ok);
                    assertEquals("2026-12-20", new SimpleDateFormat("yyyy-MM-dd").format(ok));
                    assertNull(bad, "Ngày 31/02/2026 phải trả về null");
                    return "Parse \"20/12/2026\" thành công; ngày không hợp lệ \"31/02/2026\" bị từ chối (null)";
                });
    }

    @Test
    @Order(5)
    void test05_SqlCheckRoomAvailabilityFunction() {
        TestResultRecorder.record(
                GROUP,
                "Hàm SQL kiểm tra phòng trống",
                "fn_KiemTraPhongTrong trả đúng trạng thái trống, bảo trì và trùng lịch",
                "1. Kiểm tra phòng S02 (id=12) khoảng ngày 2027-05-01 đến 2027-05-03\n2. Kiểm tra phòng P104 (id=6, Bảo trì)\n3. Kiểm tra phòng P102 (id=2) trùng đơn 2026-12-12 đến 2026-12-14",
                "idPhong: 12 (S02), 6 (P104), 2 (P102)",
                "Phòng S02 trả về 1 (trống); phòng P104 và P102 trùng lịch trả về 0",
                "Phòng chống đặt trùng lịch (overbooking)",
                () -> {
                    boolean s02Free = DbTestHelper.queryBoolean(
                            "SELECT dbo.fn_KiemTraPhongTrong(12, '2027-05-01', '2027-05-03')");
                    boolean p104Maint = DbTestHelper.queryBoolean(
                            "SELECT dbo.fn_KiemTraPhongTrong(6, '2027-05-01', '2027-05-03')");
                    boolean p102Overlap = DbTestHelper.queryBoolean(
                            "SELECT dbo.fn_KiemTraPhongTrong(2, '2026-12-12', '2026-12-14')");
                    assertTrue(s02Free, "Phòng S02 phải trống");
                    assertFalse(p104Maint, "Phòng P104 đang Bảo trì phải trả về 0/false");
                    assertFalse(p102Overlap, "Phòng P102 trùng đơn Đã đặt phải trả về 0/false");
                    return "fn_KiemTraPhongTrong trả về S02=1 (trống), P104=0 (bảo trì), P102=0 (trùng lịch)";
                });
    }

    @Test
    @Order(6)
    void test06_SqlCalculateTotalInvoiceFunction() {
        TestResultRecorder.record(
                GROUP,
                "Hàm SQL tính tiền phòng & hóa đơn",
                "fn_TinhTienPhong và fn_TinhTongTien khớp dữ liệu hóa đơn mẫu #1",
                "1. Truy vấn fn_TinhTienPhong(1) và fn_TinhTongTien(1) trong HomestayDB\n2. So sánh với tổng tiền HoaDon #1",
                "idDatPhong = 1 (3 đêm x 750.000 + dịch vụ 255.000)",
                "Tiền phòng = 2.250.000đ, Tổng tiền = 2.505.000đ, khớp bảng HoaDon",
                "Kiểm chứng công thức tính tiền phía SQL Server",
                () -> {
                    double tienPhong = DbTestHelper.queryDouble("SELECT dbo.fn_TinhTienPhong(1)");
                    double tongTien = DbTestHelper.queryDouble("SELECT dbo.fn_TinhTongTien(1)");
                    double hdTong = DbTestHelper.queryDouble("SELECT tongTien FROM HoaDon WHERE idDatPhong = 1");
                    assertEquals(2250000.0, tienPhong, 0.01);
                    assertEquals(2505000.0, tongTien, 0.01);
                    assertEquals(hdTong, tongTien, 0.01);
                    return String.format("Tiền phòng=%.0fđ, Tổng tiền=%.0fđ, khớp 100%% với HoaDon #1",
                            tienPhong, tongTien);
                });
    }

    @Test
    @Order(7)
    void test07_DatabaseAccountsAreHashed() {
        TestResultRecorder.record(
                GROUP,
                "Toàn vẹn bảo mật CSDL",
                "Tất cả tài khoản trong bảng TaiKhoan đều lưu mật khẩu dạng SHA-256",
                "1. Truy vấn số tài khoản có mật khẩu không khớp định dạng SHA-256 (64 ký tự hex)\n2. Kiểm tra số lượng tài khoản mẫu",
                "Bảng TaiKhoan trong HomestayDB",
                "0 tài khoản lưu mật khẩu thô; toàn bộ tài khoản mẫu đều hợp lệ",
                "Xác minh bảo mật dữ liệu mật khẩu",
                () -> {
                    int total = DbTestHelper.queryInt("SELECT COUNT(*) FROM TaiKhoan");
                    int unhashed = DbTestHelper.queryInt(
                            "SELECT COUNT(*) FROM TaiKhoan WHERE LEN(password) <> 64 OR password LIKE '%[^0-9a-fA-F]%'");
                    assertTrue(total >= 9, "Phải có ít nhất 9 tài khoản mẫu");
                    assertEquals(0, unhashed, "Không được có tài khoản nào lưu mật khẩu chưa băm SHA-256");
                    return "Kiểm tra " + total + " tài khoản trong DB: 100% đã băm SHA-256 (0 tài khoản mật khẩu thô)";
                });
    }

    @Test
    @Order(8)
    void test08_DatabaseSeedIntegrity() {
        TestResultRecorder.record(
                GROUP,
                "Toàn vẹn dữ liệu nền HomestayDB",
                "Kiểm tra dữ liệu danh mục phòng, hạng phòng, dịch vụ và vai trò đã khởi tạo đủ",
                "1. Đếm số bản ghi VaiTro, LoaiPhong, Phong, DichVu trong HomestayDB\n2. Xác nhận kết nối JdbcUtil ổn định",
                "CSDL HomestayDB trên localhost:1433",
                "Có đủ 3 vai trò, >= 5 hạng phòng, >= 12 phòng, >= 8 dịch vụ",
                "Đảm bảo môi trường dữ liệu sẵn sàng cho kiểm thử Web",
                () -> {
                    int roles = DbTestHelper.queryInt("SELECT COUNT(*) FROM VaiTro");
                    int types = DbTestHelper.queryInt("SELECT COUNT(*) FROM LoaiPhong");
                    int rooms = DbTestHelper.queryInt("SELECT COUNT(*) FROM Phong");
                    int services = DbTestHelper.queryInt("SELECT COUNT(*) FROM DichVu");
                    assertEquals(3, roles);
                    assertTrue(types >= 5);
                    assertTrue(rooms >= 12);
                    assertTrue(services >= 8);
                    return String.format("Kết nối HomestayDB OK: %d vai trò, %d hạng phòng, %d phòng, %d dịch vụ",
                            roles, types, rooms, services);
                });
    }

    private static HttpServletRequest mockRequest(Map<String, String> params) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[] { HttpServletRequest.class },
                (proxy, method, args) -> {
                    if ("getParameter".equals(method.getName()) && args != null && args.length == 1) {
                        return params.get(String.valueOf(args[0]));
                    }
                    return null;
                });
    }
}
