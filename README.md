# LUNA Homestay — Website Quản Lý Homestay & Đặt Phòng Trực Tuyến

> Đồ án môn **JAV102** • **FPT Polytechnic** • **Nhóm 3 (Lớp SD21306)**  
> **GVHD:** Nguyễn Lý Minh Thy

---

## 1. Công nghệ & Kiến trúc

- **Ngôn ngữ & Server:** Java 17, Jakarta Servlet 6.0, JSP + JSTL 3.0 (Apache Tomcat 10.1 / 11)
- **Cơ sở dữ liệu:** Microsoft SQL Server (`mssql-jdbc 12.8.1`)
- **Giao diện:** Bootstrap 5.3.2, Bootstrap Icons, Chart.js (biểu đồ doanh thu), Google Fonts (`Lora` + `Be Vietnam Pro`), hệ giao diện **LUNA Homestay** (`style.css`)
- **Tiện ích khác:** Lombok `1.18.48`, Jakarta Mail `2.1.3` (cấp lại mật khẩu & thông báo qua Email), băm mật khẩu SHA-256 (`PasswordUtil` + `dbo.fn_HashPassword`)
- **Kiểm thử tự động:** JUnit `6.1.3` (Jupiter) + Selenium WebDriver `4.27.0` (66/66 test case Pass)
- **Kiến trúc thống nhất:** **MVC thuần** (`Servlet + JSP + DAO + Entity`) — **không dùng DTO, không viết REST API**.

---

## 2. Cấu trúc dự án

```text
QuanLyHomestay_Nhom3/
├── HomestayDB.sql                          # Script tạo CSDL, Function, View, Stored Procedure & dữ liệu mẫu
├── pom.xml                                 # Khai báo thư viện Maven (Java 17, Tomcat 10.1+, JUnit 6, Selenium)
├── src/main/
│   ├── java/com/homestay/
│   │   ├── controller/                     # 20 Servlet điều hướng MVC (/home, /phong, /account/*, /staff/*, /manager/*)
│   │   ├── dao/                            # 15 DAO thao tác SQL Server qua JdbcUtil
│   │   ├── entity/                         # 12 Entity ánh xạ 12 bảng CSDL
│   │   ├── filter/                         # 2 Filter: Utf8Filter & AuthFilter (phân quyền + lưu vết Session)
│   │   └── util/                           # 6 Util: JdbcUtil, AuthUtil, ParamUtil, FileUtil, PasswordUtil, MailUtil
│   └── webapp/
│       ├── css/                            # Bộ style LUNA Homestay (style.css và CSS từng phân hệ)
│       ├── images/                         # Hình ảnh phòng, logo và QR minh họa
│       └── WEB-INF/views/                  # 22 trang JSP
│           ├── layout/                     # header.jsp, footer.jsp
│           ├── auth/                       # login.jsp, register.jsp, forgot-password.jsp
│           ├── phong/                      # list.jsp, detail.jsp
│           ├── account/                    # ho-so.jsp, dat-phong.jsp, thanh-toan.jsp, danh-gia.jsp
│           ├── staff/                      # tinh-trang-phong.jsp, dat-phong.jsp, dich-vu.jsp, hoa-don.jsp
│           ├── manager/                    # dashboard.jsp, loai-phong.jsp, phong.jsp, dich-vu.jsp, tai-khoan.jsp, thong-ke.jsp
│           └── home.jsp                    # Trang chủ LUNA Homestay
└── src/test/java/com/homestay/test/        # 5 lớp kiểm thử tự động JUnit 6 & Selenium (66 test case)
```

---

## 3. Hướng dẫn cài đặt & chạy nhanh

1. **Tải mã nguồn từ GitHub (nhánh `main`):**
   ```bash
   git clone https://github.com/hminhphu272/QuanLyHomestay_Nhom3.git
   cd QuanLyHomestay_Nhom3
   ```

2. **Khởi tạo cơ sở dữ liệu:**
   - Mở `HomestayDB.sql` trong **SQL Server Management Studio (SSMS)** và nhấn **Execute** để tạo database `HomestayDB` cùng dữ liệu mẫu (5 hạng phòng, 12 phòng, 8 dịch vụ, 10 đơn đặt, 6 hóa đơn, 6 đánh giá).

3. **Cấu hình Eclipse & kết nối SQL:**
   - Mở `src/main/java/com/homestay/util/JdbcUtil.java`, điền mật khẩu `sa` trên máy bạn vào biến `password` (hoặc đặt biến môi trường `HOMESTAY_DB_PASS`). *(Nếu chỉnh sửa cục bộ, có thể chạy `git update-index --skip-worktree src/main/java/com/homestay/util/JdbcUtil.java` để không bị đẩy nhầm mật khẩu lên Git).*
   - Trong Eclipse: chuột phải dự án → **Maven → Update Project (`Alt + F5`)**.
   - Nếu Eclipse báo gạch đỏ `get...()` / `builder()`: chạy đúp `lombok-1.18.48.jar` trong `~/.m2/repository/org/projectlombok/lombok/1.18.48/`, chọn `eclipse.exe` → **Install / Update** → khởi động lại Eclipse.
   - Chuột phải `JdbcUtil.java` → **Run As → Java Application** để kiểm tra kết nối DB.

4. **Chạy Web trên Tomcat:**
   - Thêm project vào **Apache Tomcat 10.1 / 11** → **Start** server.
   - Truy cập: `http://localhost:8080/QuanLyHomestay_Nhom3/home`

---

## 4. Tài khoản test có sẵn

| Username | Email | Mật khẩu | Vai trò | Phạm vi truy cập |
| :--- | :--- | :--- | :--- | :--- |
| `admin` | `admin@lunahomestay.vn` | `123` | Admin | Toàn hệ thống (`/manager/*`, `/staff/*`, `/account/*`) |
| `nv01`, `nv02` | `nv01@lunahomestay.vn` | `123` | Employee | Lễ tân & vận hành (`/staff/*`, `/account/*`) |
| `khach01`..`khach06` | `khach01@gmail.com` | `123` | User | Khách hàng (`/account/*`) |

---

## 5. Kiểm thử tự động (JUnit 6 + Selenium)

- **Điều kiện trước khi chạy:** Bật **SQL Server** (`HomestayDB`) và khởi động ứng dụng trên **Tomcat** tại `http://localhost:8080/QuanLyHomestay_Nhom3`.
- **Cách chạy:** Trong Eclipse chuột phải vào `src/test/java` (hoặc từng lớp `CoreUtilAndDaoTest`, `HomestayE2ESeleniumTest`) → **Run As → JUnit Test**, hoặc chạy lệnh `mvn test` tại thư mục gốc dự án.
- **Trình duyệt hỗ trợ:** `DriverFactory.java` tự động nhận diện **Brave**, **Google Chrome** hoặc **Microsoft Edge** đang cài sẵn trên máy và dọn dẹp dữ liệu test sau khi chạy xong.

---

## 6. Phân công nhóm

| Thành viên | MSSV | Nhánh Git | Đường dẫn phụ trách (`@WebServlet`) |
| :--- | :--- | :--- | :--- |
| Dương Tấn Khang | `TS02586` | `feat/khang-datphong` | `/phong`, `/account/dat-phong`, `/staff/tinh-trang-phong`, `/staff/dat-phong` |
| Lê Hoàng Gia Khiêm *(Nhóm trưởng)* | `TS03347` | `feat/khiem-hoadon` | `/account/thanh-toan`, `/staff/hoa-don`, `/manager/thong-ke` |
| Hoàng Minh Phú *(Quản lý chung)* | `TS02625` | `main`, `feat/phu-core` | `/home`, `/login`, `/logout`, `/manager/loai-phong`, `/manager/tai-khoan`, `/manager/dashboard` |
| Wendling P. N. Hùng | `TS03200` | `feat/hung-phong` | `/manager/phong` |
| Nguyễn Ngọc Sương | `TS02975` | `feat/suong-dichvu` | `/manager/dich-vu`, `/staff/dich-vu` |
| Nguyễn Trung Kiên | `TS02856` | `feat/kien-khachhang` | `/register`, `/account/ho-so`, `/account/danh-gia` |
