# LUNA Homestay — Website Quản Lý Homestay & Đặt Phòng Trực Tuyến

> Đồ án môn **JAV102** • **FPT Polytechnic** • **Nhóm 3 (Lớp SD21306)**  
> **GVHD:** Nguyễn Lý Minh Thy

---

## 1. Công nghệ & Kiến trúc

- **Ngôn ngữ & Server:** Java 17, Jakarta Servlet 6.0, JSP + JSTL 3.0 (Apache Tomcat 10.1 / 11)
- **Cơ sở dữ liệu:** Microsoft SQL Server (`mssql-jdbc 12.8.1`)
- **Giao diện:** Bootstrap 5.3.2, Bootstrap Icons, Google Fonts (`Lora` + `Be Vietnam Pro`), hệ giao diện **LUNA Homestay** (`style.css`)
- **Tiện ích khác:** Lombok `1.18.48`, Jakarta Mail `2.1.3` (cấp lại mật khẩu qua Email), băm mật khẩu SHA-256 (`PasswordUtil` + `dbo.fn_HashPassword`)
- **Kiến trúc thống nhất:** **MVC thuần** (`Servlet + JSP + DAO + Entity`) — **không dùng DTO, không viết REST API**.

---

## 2. Cấu trúc dự án

```text
QuanLyHomestay_Nhom3/
├── HomestayDB.sql                          # Script tạo CSDL, hàm, thủ tục & dữ liệu mẫu
├── pom.xml                                 # Khai báo thư viện Maven
└── src/main/
    ├── java/com/homestay/
    │   ├── controller/                     # Servlet điều hướng (/home, /login, /manager/...)
    │   ├── dao/                            # DAO thao tác SQL Server
    │   ├── entity/                         # 12 Entity ánh xạ bảng CSDL
    │   ├── filter/                         # Utf8Filter & AuthFilter (phân quyền + lưu vết Session)
    │   └── util/                           # JdbcUtil, AuthUtil, ParamUtil, FileUtil, PasswordUtil
    └── webapp/
        ├── css/style.css                   # Bộ style dùng chung LUNA Homestay
        ├── images/                         # logo.jpg, no-image.svg
        └── WEB-INF/views/
            ├── layout/                     # header.jsp, footer.jsp
            ├── auth/                       # login.jsp
            ├── manager/                    # loai-phong.jsp (mẫu CRUD)
            └── home.jsp                    # Trang chủ LUNA Homestay
```

---

## 3. Hướng dẫn cài đặt & chạy nhanh

1. **Tải code & tạo nhánh riêng (chỉ làm 1 lần):**
   ```bash
   git clone https://github.com/hminhphu272/QuanLyHomestay_Nhom3.git
   cd QuanLyHomestay_Nhom3
   git checkout -b feat/ten-nhanh-cua-ban

   # Bắt buộc chạy lệnh này trước khi điền mật khẩu SQL máy cá nhân
   git update-index --skip-worktree src/main/java/com/homestay/util/JdbcUtil.java
   ```

2. **Khởi tạo cơ sở dữ liệu:**
   - Mở `HomestayDB.sql` trong **SQL Server Management Studio (SSMS)** và nhấn **Execute** để tạo database `HomestayDB` cùng dữ liệu mẫu (5 hạng phòng, 12 phòng, 8 dịch vụ, 10 đơn đặt, 6 hóa đơn, 6 đánh giá).

3. **Cấu hình Eclipse & kết nối SQL:**
   - Mở `src/main/java/com/homestay/util/JdbcUtil.java`, thay `"YOUR_SQL_PASSWORD"` bằng mật khẩu `sa` trên máy bạn (hoặc đặt biến môi trường `HOMESTAY_DB_PASS`).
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

## 5. Phân công nhóm & Nhánh Git

| Thành viên | MSSV | Nhánh Git | Đường dẫn phụ trách (`@WebServlet`) |
| :--- | :--- | :--- | :--- |
| Dương Tấn Khang | `TS02586` | `feat/khang-datphong` | `/phong`, `/account/dat-phong`, `/staff/tinh-trang-phong`, `/staff/dat-phong` |
| Lê Hoàng Gia Khiêm *(Nhóm trưởng)* | `TS03347` | `feat/khiem-hoadon` | `/account/thanh-toan`, `/staff/hoa-don`, `/manager/thong-ke` |
| Hoàng Minh Phú *(Quản lý chung)* | `TS02625` | `main`, `feat/phu-core` | `/home`, `/login`, `/logout`, `/manager/loai-phong`, `/manager/tai-khoan`, `/manager/dashboard` |
| Wendling P. N. Hùng | `TS03200` | `feat/hung-phong` | `/manager/phong` |
| Nguyễn Ngọc Sương | `TS02975` | `feat/suong-dichvu` | `/manager/dich-vu`, `/staff/dich-vu` |
| Nguyễn Trung Kiên | `TS02856` | `feat/kien-khachhang` | `/register`, `/account/ho-so`, `/account/danh-gia` |

---

## 6. Quy tắc làm việc Git nhóm

- **Không push thẳng lên `main`:** Luôn code trên nhánh `feat/...` của mình và tạo **Pull Request** để kiểm tra trước khi merge vào `main`.
- **Không sửa file nền dùng chung:** `HomestayDB.sql`, `pom.xml`, `filter/*`, `util/*`, `header.jsp`, `footer.jsp`, `style.css` và 4 DAO dùng chung (`TaiKhoanDAO`, `KhachHangDAO`, `NhanVienDAO`, `PhongDAO`).
- **Kéo `main` mỗi ngày trước khi code:**
  ```bash
  git checkout main && git pull origin main
  git checkout feat/ten-nhanh-cua-ban && git merge main
  ```
