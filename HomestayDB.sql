/* =====================================================
   HE THONG QUAN LY HOMESTAY - SQL Server
   ===================================================== */

USE master;
GO

IF DB_ID('HomestayDB') IS NOT NULL
BEGIN
    ALTER DATABASE HomestayDB SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE HomestayDB;
END
GO

CREATE DATABASE HomestayDB;
GO

USE HomestayDB;
GO

/* ================= 1. BANG ================= */
CREATE TABLE VaiTro (
    idVaiTro  INT IDENTITY(1,1) PRIMARY KEY,
    tenVaiTro NVARCHAR(50) NOT NULL UNIQUE,
    moTa      NVARCHAR(200)
);

CREATE TABLE TaiKhoan (
    idTaiKhoan INT IDENTITY(1,1) PRIMARY KEY,
    username   VARCHAR(50)  NOT NULL UNIQUE,
    password   VARCHAR(100) NOT NULL,
    email      VARCHAR(100),
    trangThai  NVARCHAR(30) NOT NULL DEFAULT N'Hoạt động',
    idVaiTro   INT NOT NULL REFERENCES VaiTro(idVaiTro)
);

CREATE TABLE KhachHang (
    idKhachHang INT IDENTITY(1,1) PRIMARY KEY,
    hoTen       NVARCHAR(100) NOT NULL,
    sdt         VARCHAR(15),
    cccd        VARCHAR(20),
    diaChi      NVARCHAR(200),
    idTaiKhoan  INT NULL UNIQUE REFERENCES TaiKhoan(idTaiKhoan)  -- khach tai quay co the chua co tai khoan
);

-- Admin la nhan vien co chucVu = 'Admin' (quan he ke thua trong Class Diagram)
CREATE TABLE NhanVien (
    idNhanVien INT IDENTITY(1,1) PRIMARY KEY,
    hoTen      NVARCHAR(100) NOT NULL,
    sdt        VARCHAR(15),
    chucVu     NVARCHAR(50) NOT NULL,
    idTaiKhoan INT NOT NULL UNIQUE REFERENCES TaiKhoan(idTaiKhoan)
);

CREATE TABLE LoaiPhong (
    idLoaiPhong INT IDENTITY(1,1) PRIMARY KEY,
    tenLoai     NVARCHAR(100) NOT NULL,
    gia         DECIMAL(18,0) NOT NULL CHECK (gia >= 0),
    sucChua     INT NOT NULL CHECK (sucChua > 0),
    moTa        NVARCHAR(500)
);

CREATE TABLE Phong (
    idPhong     INT IDENTITY(1,1) PRIMARY KEY,
    soPhong     VARCHAR(20) NOT NULL UNIQUE,
    trangThai   NVARCHAR(30) NOT NULL DEFAULT N'Trống',  -- Trống / Đang ở / Bảo trì
    hinhAnh     VARCHAR(300),
    idLoaiPhong INT NOT NULL REFERENCES LoaiPhong(idLoaiPhong)
);

CREATE TABLE DatPhong (
    idDatPhong   INT IDENTITY(1,1) PRIMARY KEY,
    ngayDat      DATETIME NOT NULL DEFAULT GETDATE(),
    ngayCheckin  DATE NOT NULL,
    ngayCheckout DATE NOT NULL,
    hinhThuc     NVARCHAR(30) NOT NULL DEFAULT N'Online',   -- Online / Trực tiếp
    trangThai    NVARCHAR(30) NOT NULL DEFAULT N'Đã đặt',   -- Đã đặt / Đã nhận phòng / Đã trả phòng / Đã hủy
    giaPhong     DECIMAL(18,0) NOT NULL,                    -- gia 1 dem tai thoi diem dat
    idKhachHang  INT NOT NULL REFERENCES KhachHang(idKhachHang),
    idPhong      INT NOT NULL REFERENCES Phong(idPhong),
    idNhanVien   INT NULL REFERENCES NhanVien(idNhanVien),  -- nhan vien xu ly
    CHECK (ngayCheckout > ngayCheckin)
);

CREATE TABLE DanhGia (
    idDanhGia     INT IDENTITY(1,1) PRIMARY KEY,
    soSaoPhong    INT CHECK (soSaoPhong BETWEEN 1 AND 5),
    soSaoDichVu   INT CHECK (soSaoDichVu BETWEEN 1 AND 5),
    noiDung       NVARCHAR(500),
    ngayDanhGia   DATETIME NOT NULL DEFAULT GETDATE(),
    idDatPhong    INT NOT NULL UNIQUE REFERENCES DatPhong(idDatPhong)
);

CREATE TABLE DichVu (
    idDichVu  INT IDENTITY(1,1) PRIMARY KEY,
    tenDichVu NVARCHAR(100) NOT NULL,
    donGia    DECIMAL(18,0) NOT NULL CHECK (donGia >= 0)
);

CREATE TABLE ChiTietDichVu (
    idChiTietDV INT IDENTITY(1,1) PRIMARY KEY,
    soLuong     INT NOT NULL CHECK (soLuong > 0),
    donGia      DECIMAL(18,0) NOT NULL,
    thanhTien   AS (soLuong * donGia),                       -- cot tu tinh, khong can code Java
    trangThai   NVARCHAR(30) NOT NULL DEFAULT N'Chờ xử lý',  -- Chờ xử lý / Đã xử lý / Đã hủy
    idDatPhong  INT NOT NULL REFERENCES DatPhong(idDatPhong),
    idDichVu    INT NOT NULL REFERENCES DichVu(idDichVu)
);

CREATE TABLE HoaDon (
    idHoaDon   INT IDENTITY(1,1) PRIMARY KEY,
    ngayLap    DATETIME NOT NULL DEFAULT GETDATE(),
    tongTien   DECIMAL(18,0) NOT NULL DEFAULT 0,
    trangThai  NVARCHAR(30) NOT NULL DEFAULT N'Chưa thanh toán',
    idDatPhong INT NOT NULL UNIQUE REFERENCES DatPhong(idDatPhong)
);

CREATE TABLE ThanhToan (
    idThanhToan   INT IDENTITY(1,1) PRIMARY KEY,
    soTien        DECIMAL(18,0) NOT NULL CHECK (soTien > 0),
    phuongThuc    NVARCHAR(30) NOT NULL,                     -- Tiền mặt / Chuyển khoản
    ngayThanhToan DATETIME NOT NULL DEFAULT GETDATE(),
    idHoaDon      INT NOT NULL REFERENCES HoaDon(idHoaDon),
    idNhanVien    INT NULL REFERENCES NhanVien(idNhanVien)   -- NULL = khach tu thanh toan online
);
GO

-- Bam mat khau SHA-256 hex 64 ky tu (khop 1-1 voi PasswordUtil.hash trong Java)
CREATE FUNCTION fn_HashPassword (@plain VARCHAR(100))
RETURNS VARCHAR(64)
AS
BEGIN
    IF @plain IS NULL RETURN NULL;
    -- Neu da la chuoi SHA-256 hex 64 ky tu thi giu nguyen (tranh bam 2 lan)
    IF LEN(@plain) = 64 AND @plain NOT LIKE '%[^0-9a-fA-F]%'
        RETURN LOWER(@plain);
    RETURN LOWER(CONVERT(VARCHAR(64), HASHBYTES('SHA2_256', @plain), 2));
END
GO

/* ================= 2. DU LIEU MAU ================= */
INSERT INTO VaiTro(tenVaiTro, moTa) VALUES
 (N'Admin', N'Quản trị viên'),
 (N'Employee', N'Nhân viên'),
 (N'User', N'Khách hàng');

INSERT INTO TaiKhoan(username, password, email, idVaiTro) VALUES
 ('admin',  dbo.fn_HashPassword('123'), 'admin@lunahomestay.vn', 1),
 ('nv01',   dbo.fn_HashPassword('123'), 'nv01@lunahomestay.vn',  2),
 ('khach01',dbo.fn_HashPassword('123'), 'khach01@gmail.com',  3);

INSERT INTO NhanVien(hoTen, sdt, chucVu, idTaiKhoan) VALUES
 (N'Nguyễn Quản Trị', '0902845758', N'Admin', 1),
 (N'Trần Lễ Tân',     '0902845759', N'Lễ tân', 2);

INSERT INTO KhachHang(hoTen, sdt, cccd, diaChi, idTaiKhoan) VALUES
 (N'Lê Văn Minh', '0911111111', '079012345678', N'TP.HCM', 3);

INSERT INTO LoaiPhong(tenLoai, gia, sucChua, moTa) VALUES
 (N'Phòng Đơn Rừng Thông',       450000, 1, N'1 giường đơn gỗ thông, cửa kính đón nắng sớm, bàn đọc sách, wifi tốc độ cao'),
 (N'Phòng Đôi Ánh Trăng',        750000, 2, N'1 giường Queen, ban công hướng thung lũng, nước nóng, trà chiều miễn phí'),
 (N'Phòng Gia Đình Đồi Mây',    1250000, 4, N'2 giường Queen rộng rãi, góc sinh hoạt chung, cửa kính toàn cảnh rừng thông'),
 (N'Bungalow Gỗ Riêng Tư',      1450000, 2, N'Nhà gỗ tách biệt có giếng trời ngắm sao, sân hiên riêng, không gian yên tĩnh'),
 (N'Suite Toàn Cảnh Thung Lũng',2100000, 4, N'Phòng VIP diện tích lớn, bồn tắm ngâm hướng đồi thông, khu tiếp khách và bếp nhỏ');

INSERT INTO Phong(soPhong, hinhAnh, idLoaiPhong) VALUES
 ('P101', 'no-image.svg', 1), ('P102', 'no-image.svg', 2),
 ('P201', 'no-image.svg', 2), ('P202', 'no-image.svg', 3);

INSERT INTO DichVu(tenDichVu, donGia) VALUES
 (N'Giặt ủi', 30000),
 (N'Ăn sáng đặc sản Đà Lạt', 65000),
 (N'Thuê xe máy theo ngày', 150000),
 (N'Set BBQ sân vườn buổi tối', 350000),
 (N'Đốt lửa trại & khoai nướng', 180000),
 (N'Trà thảo mộc & bánh ngọt tại phòng', 90000),
 (N'Trang trí phòng kỷ niệm', 250000),
 (N'Đưa đón sân bay Liên Khương', 300000);
GO

/* ================= 3. FUNCTION ================= */

-- Phong co trong trong khoang ngay khong? (1 = trong)
CREATE FUNCTION fn_KiemTraPhongTrong (@idPhong INT, @in DATE, @out DATE)
RETURNS BIT
AS
BEGIN
    IF EXISTS (SELECT 1 FROM Phong WHERE idPhong = @idPhong AND trangThai = N'Bảo trì')
        RETURN 0;
    IF EXISTS (SELECT 1 FROM DatPhong
               WHERE idPhong = @idPhong
                 AND trangThai IN (N'Đã đặt', N'Đã nhận phòng')
                 AND ngayCheckin < @out AND ngayCheckout > @in)
        RETURN 0;
    RETURN 1;
END
GO

-- Tien phong = so dem * gia (toi thieu 1 dem)
CREATE FUNCTION fn_TinhTienPhong (@idDatPhong INT)
RETURNS DECIMAL(18,0)
AS
BEGIN
    DECLARE @tien DECIMAL(18,0);
    SELECT @tien = CASE WHEN DATEDIFF(DAY, ngayCheckin, ngayCheckout) < 1 THEN 1
                        ELSE DATEDIFF(DAY, ngayCheckin, ngayCheckout) END * giaPhong
    FROM DatPhong WHERE idDatPhong = @idDatPhong;
    RETURN ISNULL(@tien, 0);
END
GO

-- Tong tien = tien phong + dich vu (bo dich vu da huy)
CREATE FUNCTION fn_TinhTongTien (@idDatPhong INT)
RETURNS DECIMAL(18,0)
AS
BEGIN
    RETURN dbo.fn_TinhTienPhong(@idDatPhong)
         + ISNULL((SELECT SUM(thanhTien) FROM ChiTietDichVu
                   WHERE idDatPhong = @idDatPhong AND trangThai <> N'Đã hủy'), 0);
END
GO

/* ================= 4. TAI KHOAN ================= */

-- Dang ky: tao tai khoan (vai tro User) + khach hang
CREATE PROCEDURE sp_DangKy
    @username VARCHAR(50), @password VARCHAR(100), @email VARCHAR(100),
    @hoTen NVARCHAR(100), @sdt VARCHAR(15), @cccd VARCHAR(20), @diaChi NVARCHAR(200)
AS
BEGIN
    IF EXISTS (SELECT 1 FROM TaiKhoan WHERE username = @username)
        THROW 50001, N'Tên đăng nhập đã tồn tại', 1;
    BEGIN TRAN;
        INSERT INTO TaiKhoan(username, password, email, idVaiTro)
        VALUES (@username, dbo.fn_HashPassword(@password), @email, (SELECT idVaiTro FROM VaiTro WHERE tenVaiTro = N'User'));
        DECLARE @idTK INT = SCOPE_IDENTITY();
        INSERT INTO KhachHang(hoTen, sdt, cccd, diaChi, idTaiKhoan)
        VALUES (@hoTen, @sdt, @cccd, @diaChi, @idTK);
    COMMIT;
END
GO

-- Dang nhap: tra ve 1 dong neu dung, 0 dong neu sai (Java chi can kiem tra rs.next())
CREATE PROCEDURE sp_DangNhap @username VARCHAR(50), @password VARCHAR(100)
AS
BEGIN
    SELECT tk.idTaiKhoan, tk.username, vt.tenVaiTro,
           kh.idKhachHang, nv.idNhanVien,
           ISNULL(kh.hoTen, nv.hoTen) AS hoTen
    FROM TaiKhoan tk
    JOIN VaiTro vt ON vt.idVaiTro = tk.idVaiTro
    LEFT JOIN KhachHang kh ON kh.idTaiKhoan = tk.idTaiKhoan
    LEFT JOIN NhanVien  nv ON nv.idTaiKhoan = tk.idTaiKhoan
    WHERE tk.username = @username AND tk.password = dbo.fn_HashPassword(@password)
      AND tk.trangThai = N'Hoạt động';
END
GO

CREATE PROCEDURE sp_DoiMatKhau @idTaiKhoan INT, @matKhauCu VARCHAR(100), @matKhauMoi VARCHAR(100)
AS
BEGIN
    IF NOT EXISTS (SELECT 1 FROM TaiKhoan WHERE idTaiKhoan = @idTaiKhoan AND password = dbo.fn_HashPassword(@matKhauCu))
        THROW 50002, N'Mật khẩu cũ không đúng', 1;
    UPDATE TaiKhoan SET password = dbo.fn_HashPassword(@matKhauMoi) WHERE idTaiKhoan = @idTaiKhoan;
END
GO

-- Admin: quan ly tai khoan
CREATE PROCEDURE sp_KhoaMoTaiKhoan @idTaiKhoan INT, @trangThai NVARCHAR(30)  -- N'Hoạt động' / N'Bị khóa'
AS
    UPDATE TaiKhoan SET trangThai = @trangThai WHERE idTaiKhoan = @idTaiKhoan;
GO

-- Admin: phan quyen (doi vai tro + chuc vu nhan vien)
CREATE PROCEDURE sp_PhanQuyenNhanVien @idNhanVien INT, @idVaiTro INT, @chucVu NVARCHAR(50)
AS
BEGIN
    UPDATE TaiKhoan SET idVaiTro = @idVaiTro
    WHERE idTaiKhoan = (SELECT idTaiKhoan FROM NhanVien WHERE idNhanVien = @idNhanVien);
    UPDATE NhanVien SET chucVu = @chucVu WHERE idNhanVien = @idNhanVien;
END
GO

/* ================= 5. PHONG / LOAI PHONG / DICH VU (Admin) ================= */
CREATE PROCEDURE sp_ThemLoaiPhong @tenLoai NVARCHAR(100), @gia DECIMAL(18,0), @sucChua INT, @moTa NVARCHAR(500)
AS INSERT INTO LoaiPhong(tenLoai, gia, sucChua, moTa) VALUES (@tenLoai, @gia, @sucChua, @moTa);
GO
CREATE PROCEDURE sp_SuaLoaiPhong @id INT, @tenLoai NVARCHAR(100), @gia DECIMAL(18,0), @sucChua INT, @moTa NVARCHAR(500)
AS UPDATE LoaiPhong SET tenLoai=@tenLoai, gia=@gia, sucChua=@sucChua, moTa=@moTa WHERE idLoaiPhong=@id;
GO
CREATE PROCEDURE sp_XoaLoaiPhong @id INT
AS DELETE FROM LoaiPhong WHERE idLoaiPhong = @id;   -- loi khoa ngoai neu con phong thuoc loai nay
GO

CREATE PROCEDURE sp_ThemPhong @soPhong VARCHAR(20), @hinhAnh VARCHAR(300), @idLoaiPhong INT
AS INSERT INTO Phong(soPhong, hinhAnh, idLoaiPhong) VALUES (@soPhong, @hinhAnh, @idLoaiPhong);
GO
CREATE PROCEDURE sp_SuaPhong @id INT, @soPhong VARCHAR(20), @hinhAnh VARCHAR(300), @idLoaiPhong INT
AS UPDATE Phong SET soPhong=@soPhong, hinhAnh=@hinhAnh, idLoaiPhong=@idLoaiPhong WHERE idPhong=@id;
GO
CREATE PROCEDURE sp_XoaPhong @id INT
AS DELETE FROM Phong WHERE idPhong = @id;
GO
CREATE PROCEDURE sp_CapNhatTrangThaiPhong @idPhong INT, @trangThai NVARCHAR(30)
AS UPDATE Phong SET trangThai = @trangThai WHERE idPhong = @idPhong;
GO

CREATE PROCEDURE sp_ThemDichVu @tenDichVu NVARCHAR(100), @donGia DECIMAL(18,0)
AS INSERT INTO DichVu(tenDichVu, donGia) VALUES (@tenDichVu, @donGia);
GO
CREATE PROCEDURE sp_SuaDichVu @id INT, @tenDichVu NVARCHAR(100), @donGia DECIMAL(18,0)
AS UPDATE DichVu SET tenDichVu=@tenDichVu, donGia=@donGia WHERE idDichVu=@id;
GO
CREATE PROCEDURE sp_XoaDichVu @id INT
AS DELETE FROM DichVu WHERE idDichVu = @id;
GO

-- Xem tong the trang thai phong (hom nay) cho Admin / Nhan vien
CREATE VIEW vw_TrangThaiPhongTongThe AS
SELECT p.idPhong, p.soPhong, lp.tenLoai, lp.gia, p.trangThai,
       CASE WHEN p.trangThai = N'Bảo trì' THEN N'Bảo trì'
            WHEN EXISTS (SELECT 1 FROM DatPhong d WHERE d.idPhong = p.idPhong
                         AND d.trangThai = N'Đã nhận phòng') THEN N'Đang ở'
            WHEN EXISTS (SELECT 1 FROM DatPhong d WHERE d.idPhong = p.idPhong
                         AND d.trangThai = N'Đã đặt' AND d.ngayCheckin >= CAST(GETDATE() AS DATE)) THEN N'Đã được đặt'
            ELSE N'Trống' END AS trangThaiHienTai
FROM Phong p JOIN LoaiPhong lp ON lp.idLoaiPhong = p.idLoaiPhong;
GO

/* ================= 6. TIM KIEM + DAT PHONG ================= */

-- Tim phong trong: tat ca tham so deu co the NULL
CREATE PROCEDURE sp_TimKiemPhong
    @ngayCheckin DATE = NULL, @ngayCheckout DATE = NULL,
    @idLoaiPhong INT = NULL, @sucChua INT = NULL, @giaToiDa DECIMAL(18,0) = NULL
AS
BEGIN
    SELECT p.idPhong, p.soPhong, p.trangThai, p.hinhAnh, p.idLoaiPhong, lp.tenLoai, lp.gia, lp.sucChua, lp.moTa
    FROM Phong p JOIN LoaiPhong lp ON lp.idLoaiPhong = p.idLoaiPhong
    WHERE (@idLoaiPhong IS NULL OR p.idLoaiPhong = @idLoaiPhong)
      AND (@sucChua     IS NULL OR lp.sucChua >= @sucChua)
      AND (@giaToiDa    IS NULL OR lp.gia <= @giaToiDa)
      AND (@ngayCheckin IS NULL OR @ngayCheckout IS NULL
           OR dbo.fn_KiemTraPhongTrong(p.idPhong, @ngayCheckin, @ngayCheckout) = 1)
      AND p.trangThai <> N'Bảo trì';
END
GO

-- Dat phong: dung chung cho khach online va nhan vien dat truc tiep
-- @idNhanVien = NULL -> khach tu dat (Online); co gia tri -> nhan vien dat (Trực tiếp)
CREATE PROCEDURE sp_DatPhong
    @idKhachHang INT, @idPhong INT, @ngayCheckin DATE, @ngayCheckout DATE,
    @idNhanVien INT = NULL
AS
BEGIN
    IF @ngayCheckout <= @ngayCheckin
        THROW 50003, N'Ngày trả phòng phải sau ngày nhận phòng', 1;
    IF dbo.fn_KiemTraPhongTrong(@idPhong, @ngayCheckin, @ngayCheckout) = 0
        THROW 50004, N'Phòng không còn trống trong thời gian này', 1;

    INSERT INTO DatPhong(ngayCheckin, ngayCheckout, hinhThuc, giaPhong, idKhachHang, idPhong, idNhanVien)
    SELECT @ngayCheckin, @ngayCheckout,
           CASE WHEN @idNhanVien IS NULL THEN N'Online' ELSE N'Trực tiếp' END,
           lp.gia, @idKhachHang, @idPhong, @idNhanVien
    FROM Phong p JOIN LoaiPhong lp ON lp.idLoaiPhong = p.idLoaiPhong
    WHERE p.idPhong = @idPhong;

    SELECT SCOPE_IDENTITY() AS idDatPhong;
END
GO

-- Dat truc tiep cho khach vang lai chua co trong he thong: tao khach luon
CREATE PROCEDURE sp_DatPhongTrucTiep
    @hoTen NVARCHAR(100), @sdt VARCHAR(15), @cccd VARCHAR(20),
    @idPhong INT, @ngayCheckin DATE, @ngayCheckout DATE, @idNhanVien INT
AS
BEGIN
    DECLARE @idKH INT = (SELECT TOP 1 idKhachHang FROM KhachHang WHERE cccd = @cccd);
    IF @idKH IS NULL
    BEGIN
        INSERT INTO KhachHang(hoTen, sdt, cccd) VALUES (@hoTen, @sdt, @cccd);
        SET @idKH = SCOPE_IDENTITY();
    END
    EXEC sp_DatPhong @idKH, @idPhong, @ngayCheckin, @ngayCheckout, @idNhanVien;
END
GO

CREATE PROCEDURE sp_HuyDatPhong @idDatPhong INT
AS
BEGIN
    IF NOT EXISTS (SELECT 1 FROM DatPhong WHERE idDatPhong = @idDatPhong AND trangThai = N'Đã đặt')
        THROW 50005, N'Chỉ hủy được đơn ở trạng thái Đã đặt', 1;
    UPDATE DatPhong SET trangThai = N'Đã hủy' WHERE idDatPhong = @idDatPhong;
END
GO

-- Lich su dat phong cua khach
CREATE PROCEDURE sp_LichSuDatPhong @idKhachHang INT
AS
    SELECT d.idDatPhong, p.soPhong, lp.tenLoai, d.ngayCheckin, d.ngayCheckout,
           d.hinhThuc, d.trangThai, dbo.fn_TinhTienPhong(d.idDatPhong) AS tienPhong
    FROM DatPhong d JOIN Phong p ON p.idPhong = d.idPhong
    JOIN LoaiPhong lp ON lp.idLoaiPhong = p.idLoaiPhong
    WHERE d.idKhachHang = @idKhachHang
    ORDER BY d.ngayDat DESC;
GO

/* ================= 7. CHECK-IN / CHECK-OUT ================= */
CREATE PROCEDURE sp_CheckIn @idDatPhong INT, @idNhanVien INT
AS
BEGIN
    IF NOT EXISTS (SELECT 1 FROM DatPhong WHERE idDatPhong = @idDatPhong AND trangThai = N'Đã đặt')
        THROW 50006, N'Đơn không ở trạng thái Đã đặt', 1;
    UPDATE DatPhong SET trangThai = N'Đã nhận phòng', idNhanVien = @idNhanVien WHERE idDatPhong = @idDatPhong;
    UPDATE Phong SET trangThai = N'Đang ở' WHERE idPhong = (SELECT idPhong FROM DatPhong WHERE idDatPhong = @idDatPhong);
END
GO

CREATE PROCEDURE sp_CheckOut @idDatPhong INT, @idNhanVien INT
AS
BEGIN
    IF NOT EXISTS (SELECT 1 FROM DatPhong WHERE idDatPhong = @idDatPhong AND trangThai = N'Đã nhận phòng')
        THROW 50007, N'Đơn chưa nhận phòng nên không thể trả phòng', 1;
    UPDATE DatPhong SET trangThai = N'Đã trả phòng', idNhanVien = @idNhanVien WHERE idDatPhong = @idDatPhong;
    UPDATE Phong SET trangThai = N'Trống' WHERE idPhong = (SELECT idPhong FROM DatPhong WHERE idDatPhong = @idDatPhong);
END
GO

/* ================= 8. DICH VU BO SUNG ================= */

-- Khach / nhan vien them yeu cau dich vu cho don dat phong
CREATE PROCEDURE sp_ThemYeuCauDichVu @idDatPhong INT, @idDichVu INT, @soLuong INT
AS
BEGIN
    IF NOT EXISTS (SELECT 1 FROM DatPhong WHERE idDatPhong = @idDatPhong AND trangThai = N'Đã nhận phòng')
        THROW 50008, N'Chỉ thêm dịch vụ cho đơn đang ở', 1;
    INSERT INTO ChiTietDichVu(soLuong, donGia, idDatPhong, idDichVu)
    SELECT @soLuong, donGia, @idDatPhong, idDichVu FROM DichVu WHERE idDichVu = @idDichVu;
END
GO

CREATE PROCEDURE sp_CapNhatTrangThaiDichVu @idChiTietDV INT, @trangThai NVARCHAR(30)
AS UPDATE ChiTietDichVu SET trangThai = @trangThai WHERE idChiTietDV = @idChiTietDV;
GO

-- Cap nhat chi phi dich vu (doi so luong)
CREATE PROCEDURE sp_CapNhatChiPhiDichVu @idChiTietDV INT, @soLuong INT
AS UPDATE ChiTietDichVu SET soLuong = @soLuong WHERE idChiTietDV = @idChiTietDV;
GO

CREATE PROCEDURE sp_XemDichVuCuaDonDat @idDatPhong INT
AS
    SELECT ct.idChiTietDV, dv.tenDichVu, ct.soLuong, ct.donGia, ct.thanhTien, ct.trangThai
    FROM ChiTietDichVu ct JOIN DichVu dv ON dv.idDichVu = ct.idDichVu
    WHERE ct.idDatPhong = @idDatPhong;
GO

/* ================= 9. HOA DON + THANH TOAN ================= */

-- Lap hoa don (neu da co thi tinh lai tong tien)
CREATE PROCEDURE sp_LapHoaDon @idDatPhong INT
AS
BEGIN
    IF EXISTS (SELECT 1 FROM HoaDon WHERE idDatPhong = @idDatPhong)
        UPDATE HoaDon SET tongTien = dbo.fn_TinhTongTien(@idDatPhong) WHERE idDatPhong = @idDatPhong;
    ELSE
        INSERT INTO HoaDon(tongTien, idDatPhong) VALUES (dbo.fn_TinhTongTien(@idDatPhong), @idDatPhong);
    SELECT * FROM HoaDon WHERE idDatPhong = @idDatPhong;
END
GO

-- Thanh toan: nhan vien thu tai quay (co @idNhanVien) hoac khach thanh toan (NULL)
CREATE PROCEDURE sp_ThanhToan
    @idHoaDon INT, @soTien DECIMAL(18,0), @phuongThuc NVARCHAR(30), @idNhanVien INT = NULL
AS
BEGIN
    IF EXISTS (SELECT 1 FROM HoaDon WHERE idHoaDon = @idHoaDon AND trangThai = N'Đã hủy')
        THROW 50013, N'Không thể thanh toán cho hóa đơn đã hủy', 1;

    INSERT INTO ThanhToan(soTien, phuongThuc, idHoaDon, idNhanVien)
    VALUES (@soTien, @phuongThuc, @idHoaDon, @idNhanVien);

    UPDATE HoaDon
    SET trangThai = CASE WHEN (SELECT SUM(soTien) FROM ThanhToan WHERE idHoaDon = @idHoaDon) >= tongTien
                         THEN N'Đã thanh toán' ELSE N'Thanh toán một phần' END
    WHERE idHoaDon = @idHoaDon;
END
GO

CREATE PROCEDURE sp_XemLichSuThanhToan @idHoaDon INT
AS SELECT * FROM ThanhToan WHERE idHoaDon = @idHoaDon ORDER BY ngayThanhToan;
GO

-- Theo doi hoa don (loc theo trang thai, NULL = tat ca)
CREATE PROCEDURE sp_TheoDoiHoaDon @trangThai NVARCHAR(30) = NULL
AS
    SELECT h.idHoaDon, h.ngayLap, h.tongTien, h.trangThai,
           ISNULL((SELECT SUM(soTien) FROM ThanhToan t WHERE t.idHoaDon = h.idHoaDon), 0) AS daThanhToan,
           kh.hoTen, p.soPhong
    FROM HoaDon h
    JOIN DatPhong d ON d.idDatPhong = h.idDatPhong
    JOIN KhachHang kh ON kh.idKhachHang = d.idKhachHang
    JOIN Phong p ON p.idPhong = d.idPhong
    WHERE @trangThai IS NULL OR h.trangThai = @trangThai
    ORDER BY h.ngayLap DESC;
GO

-- Admin huy hoa don (Lab 6 Bai 1)
CREATE PROCEDURE sp_HuyHoaDon @idHoaDon INT
AS
BEGIN
    IF NOT EXISTS (SELECT 1 FROM HoaDon WHERE idHoaDon = @idHoaDon)
        THROW 50011, N'Không tìm thấy hóa đơn', 1;
    IF EXISTS (SELECT 1 FROM HoaDon WHERE idHoaDon = @idHoaDon AND trangThai = N'Đã hủy')
        THROW 50012, N'Hóa đơn này đã bị hủy trước đó', 1;
    UPDATE HoaDon SET trangThai = N'Đã hủy' WHERE idHoaDon = @idHoaDon;
END
GO

-- Bao cao tai chinh theo ngay (bo qua hoa don da huy)
CREATE PROCEDURE sp_BaoCaoTaiChinh @tuNgay DATE, @denNgay DATE
AS
BEGIN
    SELECT CAST(t.ngayThanhToan AS DATE) AS ngay, COUNT(*) AS soGiaoDich, SUM(t.soTien) AS doanhThu
    FROM ThanhToan t
    JOIN HoaDon h ON h.idHoaDon = t.idHoaDon
    WHERE h.trangThai <> N'Đã hủy'
      AND CAST(t.ngayThanhToan AS DATE) BETWEEN @tuNgay AND @denNgay
    GROUP BY CAST(t.ngayThanhToan AS DATE)
    ORDER BY ngay;

    SELECT ISNULL(SUM(t.soTien), 0) AS tongDoanhThu
    FROM ThanhToan t
    JOIN HoaDon h ON h.idHoaDon = t.idHoaDon
    WHERE h.trangThai <> N'Đã hủy'
      AND CAST(t.ngayThanhToan AS DATE) BETWEEN @tuNgay AND @denNgay;
END
GO

-- Top 5 phong dat nhieu nhat (Lab 6 Bai 2)
CREATE PROCEDURE sp_Top5PhongDatNhieuNhat
    @tuNgay DATE = NULL, @denNgay DATE = NULL
AS
BEGIN
    SELECT TOP 5
           p.idPhong, p.soPhong, lp.tenLoai, lp.gia,
           COUNT(d.idDatPhong) AS soLuotDat,
           ISNULL(SUM(dbo.fn_TinhTienPhong(d.idDatPhong)), 0) AS tongTienPhong
    FROM Phong p
    JOIN LoaiPhong lp ON lp.idLoaiPhong = p.idLoaiPhong
    JOIN DatPhong d ON d.idPhong = p.idPhong
    WHERE d.trangThai <> N'Đã hủy'
      AND (@tuNgay IS NULL OR CAST(d.ngayDat AS DATE) >= @tuNgay)
      AND (@denNgay IS NULL OR CAST(d.ngayDat AS DATE) <= @denNgay)
    GROUP BY p.idPhong, p.soPhong, lp.tenLoai, lp.gia
    ORDER BY soLuotDat DESC, tongTienPhong DESC;
END
GO

/* ================= 10. DANH GIA ================= */
CREATE PROCEDURE sp_GuiDanhGia
    @idDatPhong INT, @soSaoPhong INT, @soSaoDichVu INT, @noiDung NVARCHAR(500)
AS
BEGIN
    IF NOT EXISTS (SELECT 1 FROM DatPhong WHERE idDatPhong = @idDatPhong AND trangThai = N'Đã trả phòng')
        THROW 50009, N'Chỉ đánh giá được sau khi đã trả phòng', 1;
    IF EXISTS (SELECT 1 FROM DanhGia WHERE idDatPhong = @idDatPhong)
        THROW 50010, N'Đơn này đã được đánh giá', 1;
    INSERT INTO DanhGia(soSaoPhong, soSaoDichVu, noiDung, idDatPhong)
    VALUES (@soSaoPhong, @soSaoDichVu, @noiDung, @idDatPhong);
END
GO

-- Xem danh gia cua 1 phong (NULL = tat ca)
CREATE PROCEDURE sp_XemDanhGia @idPhong INT = NULL
AS
    SELECT dg.idDanhGia, kh.hoTen, p.soPhong, dg.soSaoPhong, dg.soSaoDichVu, dg.noiDung, dg.ngayDanhGia
    FROM DanhGia dg
    JOIN DatPhong d ON d.idDatPhong = dg.idDatPhong
    JOIN KhachHang kh ON kh.idKhachHang = d.idKhachHang
    JOIN Phong p ON p.idPhong = d.idPhong
    WHERE @idPhong IS NULL OR d.idPhong = @idPhong
    ORDER BY dg.ngayDanhGia DESC;
GO

/* ---- Tai khoan, nhan vien, khach hang ---- */
INSERT INTO TaiKhoan(username, password, email, idVaiTro) VALUES
 ('nv02',    dbo.fn_HashPassword('123'), 'nv02@lunahomestay.vn', 2),
 ('khach02', dbo.fn_HashPassword('123'), 'khach02@gmail.com',    3),
 ('khach03', dbo.fn_HashPassword('123'), 'khach03@gmail.com',    3),
 ('khach04', dbo.fn_HashPassword('123'), 'khach04@gmail.com',    3),
 ('khach05', dbo.fn_HashPassword('123'), 'khach05@gmail.com',    3),
 ('khach06', dbo.fn_HashPassword('123'), 'khach06@gmail.com',    3);

INSERT INTO NhanVien(hoTen, sdt, chucVu, idTaiKhoan) VALUES
 (N'Phạm Thu Ngân', '0902845760', N'Thu ngân',
  (SELECT idTaiKhoan FROM TaiKhoan WHERE username = 'nv02'));

INSERT INTO KhachHang(hoTen, sdt, cccd, diaChi, idTaiKhoan) VALUES
 (N'Nguyễn Thị Mai', '0922222222', '079022222222', N'Đà Nẵng',  (SELECT idTaiKhoan FROM TaiKhoan WHERE username = 'khach02')),
 (N'Trần Minh Tuấn', '0933333333', '079033333333', N'Hà Nội',   (SELECT idTaiKhoan FROM TaiKhoan WHERE username = 'khach03')),
 (N'Võ Hoàng Long',  '0944444444', '079044444444', N'Cần Thơ',  (SELECT idTaiKhoan FROM TaiKhoan WHERE username = 'khach04')),
 (N'Phạm Thảo Vy',   '0966666666', '079066666666', N'Đà Nẵng',  (SELECT idTaiKhoan FROM TaiKhoan WHERE username = 'khach05')),
 (N'Lý Minh Anh',    '0977777777', '079077777777', N'TP.HCM',   (SELECT idTaiKhoan FROM TaiKhoan WHERE username = 'khach06'));

-- Khach vang lai (dat truc tiep, chua co tai khoan)
INSERT INTO KhachHang(hoTen, sdt, cccd, diaChi) VALUES
 (N'Đặng Quốc Bảo', '0955555555', '079055555555', N'Đồng Nai');

/* ---- Them phong (tong 12 phong thuoc 5 hang phong) ---- */
INSERT INTO Phong(soPhong, hinhAnh, idLoaiPhong, trangThai) VALUES
 ('P103', 'no-image.svg', 1, N'Trống'),
 ('P104', 'no-image.svg', 1, N'Bảo trì'),
 ('P203', 'no-image.svg', 2, N'Đang ở'),
 ('P204', 'no-image.svg', 3, N'Trống'),
 ('B01',  'no-image.svg', 4, N'Trống'),
 ('B02',  'no-image.svg', 4, N'Đang ở'),
 ('S01',  'no-image.svg', 5, N'Trống'),
 ('S02',  'no-image.svg', 5, N'Trống');

/* ---- Dat phong (id 1..10, theo thu tu insert) ----
   KH id: 1=Minh(khach01), 2=Mai, 3=Tuan, 4=Long, 5=ThaoVy, 6=MinhAnh, 7=Bao(vang lai)
   Phong id: 1=P101, 2=P102, 3=P201, 4=P202, 5=P103, 6=P104, 7=P203, 8=P204, 9=B01, 10=B02, 11=S01, 12=S02 */
INSERT INTO DatPhong(ngayDat, ngayCheckin, ngayCheckout, hinhThuc, trangThai, giaPhong, idKhachHang, idPhong, idNhanVien) VALUES
 ('2026-10-01', '2026-10-05', '2026-10-08', N'Online',    N'Đã trả phòng',   750000, 1,  2, 2),
 ('2026-10-12', '2026-10-12', '2026-10-14', N'Trực tiếp', N'Đã trả phòng',   750000, 2,  3, 2),
 ('2026-10-15', '2026-10-20', '2026-10-25', N'Online',    N'Đã trả phòng',  1250000, 3,  4, 3),
 ('2026-11-01', '2026-11-02', '2026-11-04', N'Online',    N'Đã trả phòng',  1450000, 5,  9, 2),
 ('2026-11-08', '2026-11-10', '2026-11-13', N'Online',    N'Đã trả phòng',  2100000, 6, 11, 3),
 ('2026-11-16', '2026-11-18', '2026-11-20', N'Trực tiếp', N'Đã trả phòng',  2100000, 7, 12, 2),
 ('2026-11-30', '2026-11-30', '2026-12-03', N'Trực tiếp', N'Đã nhận phòng',  450000, 7,  1, 2),
 ('2026-12-01', '2026-12-01', '2026-12-04', N'Online',    N'Đã nhận phòng',  750000, 4,  7, 2),
 ('2026-12-01', '2026-12-01', '2026-12-03', N'Online',    N'Đã nhận phòng', 1450000, 2, 10, 3),
 ('2026-12-02', '2026-12-12', '2026-12-14', N'Online',    N'Đã đặt',         750000, 1,  2, NULL);

-- Phong dang co khach o (khop voi cac don 'Đã nhận phòng' o tren: P101, P203, B02)
UPDATE Phong SET trangThai = N'Đang ở' WHERE idPhong IN (1, 7, 10);

/* ---- Dich vu su dung ---- */
INSERT INTO ChiTietDichVu(soLuong, donGia, trangThai, idDatPhong, idDichVu) VALUES
 (3,  65000, N'Đã xử lý', 1, 2),
 (2,  30000, N'Đã xử lý', 1, 1),
 (2,  90000, N'Đã xử lý', 2, 6),
 (2, 150000, N'Đã xử lý', 3, 3),
 (4,  65000, N'Đã xử lý', 3, 2),
 (1, 350000, N'Đã xử lý', 3, 4),
 (1, 180000, N'Đã xử lý', 4, 5),
 (2,  65000, N'Đã xử lý', 4, 2),
 (1, 250000, N'Đã xử lý', 5, 7),
 (1, 300000, N'Đã xử lý', 5, 8),
 (1, 350000, N'Đã xử lý', 6, 4),
 (1,  30000, N'Chờ xử lý', 7, 1),
 (2,  65000, N'Đã xử lý', 7, 2),
 (1, 150000, N'Đã xử lý', 8, 3);

/* ---- Hoa don + thanh toan (dung luon procedure de tinh tien) ---- */
EXEC sp_LapHoaDon 1;   -- 2.505.000
EXEC sp_LapHoaDon 2;   -- 1.680.000
EXEC sp_LapHoaDon 3;   -- 7.160.000
EXEC sp_LapHoaDon 4;   -- 3.210.000
EXEC sp_LapHoaDon 5;   -- 6.850.000
EXEC sp_LapHoaDon 6;   -- 4.550.000

EXEC sp_ThanhToan 1, 2505000, N'Tiền mặt',     2;      -- thanh toan du tai quay
EXEC sp_ThanhToan 2, 1680000, N'Chuyển khoản', NULL;   -- khach tu thanh toan online
EXEC sp_ThanhToan 3, 4000000, N'Chuyển khoản', 3;      -- thanh toan mot phan
EXEC sp_ThanhToan 4, 3210000, N'Chuyển khoản', NULL;
EXEC sp_ThanhToan 5, 6850000, N'Chuyển khoản', 3;
EXEC sp_ThanhToan 6, 4550000, N'Tiền mặt',     2;

-- Chinh ngay cho hop ly (de bao cao theo ngay co du lieu)
UPDATE HoaDon SET ngayLap = '2026-10-08' WHERE idHoaDon = 1;
UPDATE HoaDon SET ngayLap = '2026-10-14' WHERE idHoaDon = 2;
UPDATE HoaDon SET ngayLap = '2026-10-25' WHERE idHoaDon = 3;
UPDATE HoaDon SET ngayLap = '2026-11-04' WHERE idHoaDon = 4;
UPDATE HoaDon SET ngayLap = '2026-11-13' WHERE idHoaDon = 5;
UPDATE HoaDon SET ngayLap = '2026-11-20' WHERE idHoaDon = 6;
UPDATE ThanhToan SET ngayThanhToan = '2026-10-08' WHERE idHoaDon = 1;
UPDATE ThanhToan SET ngayThanhToan = '2026-10-14' WHERE idHoaDon = 2;
UPDATE ThanhToan SET ngayThanhToan = '2026-10-25' WHERE idHoaDon = 3;
UPDATE ThanhToan SET ngayThanhToan = '2026-11-04' WHERE idHoaDon = 4;
UPDATE ThanhToan SET ngayThanhToan = '2026-11-13' WHERE idHoaDon = 5;
UPDATE ThanhToan SET ngayThanhToan = '2026-11-20' WHERE idHoaDon = 6;

/* ---- Danh gia ---- */
INSERT INTO DanhGia(soSaoPhong, soSaoDichVu, noiDung, ngayDanhGia, idDatPhong) VALUES
 (5, 5, N'Phòng sạch sẽ, thơm mùi gỗ thông nhẹ, tối ngồi sân vườn đốt lửa trại ngắm trăng rất bình yên.', '2026-10-09', 1),
 (5, 4, N'Giá niêm yết rõ ràng, ban công nhìn ra đồi thông buổi sáng có sương rất đẹp.',                     '2026-10-15', 2),
 (4, 5, N'Gia đình đi 4 người ở rộng rãi, bữa sáng và BBQ sân vườn làm rất vừa miệng.',                     '2026-10-26', 3),
 (5, 5, N'Bungalow tách biệt yên tĩnh tuyệt đối, tối có trà thảo mộc và bánh ngọt miễn phí cực thích.',     '2026-11-05', 4),
 (5, 5, N'Suite có bồn tắm hướng thung lũng cực chill, lễ tân hỗ trợ nhiệt tình từ lúc đón sân bay.',      '2026-11-14', 5),
 (5, 4, N'Check-in nhanh gọn, không gian ấm cúng đúng chất nghỉ dưỡng cao nguyên.',                          '2026-11-21', 6);
GO

/* ---- Kiem tra nhanh ---- */
-- EXEC sp_TheoDoiHoaDon;
-- EXEC sp_BaoCaoTaiChinh '2026-10-01', '2026-10-31';
-- EXEC sp_XemDanhGia;
-- SELECT * FROM vw_TrangThaiPhongTongThe;
-- EXEC sp_LichSuDatPhong 1;


/* ================= 11. TEST NHANH (bo comment de chay thu) =================
EXEC sp_DangNhap 'khach01', '123';
EXEC sp_TimKiemPhong '2026-12-01', '2026-12-03', NULL, 2, NULL;
EXEC sp_DatPhong 1, 2, '2026-12-01', '2026-12-03';
EXEC sp_CheckIn 1, 2;
EXEC sp_ThemYeuCauDichVu 1, 2, 2;
EXEC sp_CheckOut 1, 2;
EXEC sp_LapHoaDon 1;
EXEC sp_ThanhToan 1, 1100000, N'Tiền mặt', 2;
EXEC sp_GuiDanhGia 1, 5, 4, N'Phòng sạch, nhân viên thân thiện';
EXEC sp_BaoCaoTaiChinh '2026-01-01', '2026-12-31';
============================================================================ */
CREATE OR ALTER PROCEDURE sp_LichSuDatPhong @idKhachHang INT
AS
    SELECT d.idDatPhong, kh.hoTen, kh.sdt,
           p.soPhong, lp.tenLoai, d.ngayCheckin, d.ngayCheckout,
           d.hinhThuc, d.trangThai, dbo.fn_TinhTienPhong(d.idDatPhong) AS tienPhong
    FROM DatPhong d
    JOIN KhachHang kh ON kh.idKhachHang = d.idKhachHang
    JOIN Phong p ON p.idPhong = d.idPhong
    JOIN LoaiPhong lp ON lp.idLoaiPhong = p.idLoaiPhong
    WHERE d.idKhachHang = @idKhachHang
    ORDER BY d.ngayDat DESC;
GO
