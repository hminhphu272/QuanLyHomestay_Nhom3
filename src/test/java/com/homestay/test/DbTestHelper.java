package com.homestay.test;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.homestay.util.JdbcUtil;

/**
 * Hỗ trợ kiểm tra dữ liệu trong SQL Server (HomestayDB) và dọn dẹp dữ liệu sinh ra trong lúc test.
 */
public final class DbTestHelper {

    private DbTestHelper() {
    }

    public static int queryInt(String sql, Object... params) {
        try {
            Object val = JdbcUtil.value(sql, params);
            return val == null ? 0 : ((Number) val).intValue();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy vấn SQL: " + sql, e);
        }
    }

    public static double queryDouble(String sql, Object... params) {
        try {
            Object val = JdbcUtil.value(sql, params);
            return val == null ? 0.0 : ((Number) val).doubleValue();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy vấn SQL: " + sql, e);
        }
    }

    public static boolean queryBoolean(String sql, Object... params) {
        try {
            Object val = JdbcUtil.value(sql, params);
            if (val == null) {
                return false;
            }
            if (val instanceof Boolean b) {
                return b;
            }
            if (val instanceof Number n) {
                return n.intValue() != 0;
            }
            return Boolean.parseBoolean(String.valueOf(val));
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy vấn SQL: " + sql, e);
        }
    }

    public static String queryString(String sql, Object... params) {
        try {
            Object val = JdbcUtil.value(sql, params);
            return val == null ? null : String.valueOf(val);
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy vấn SQL: " + sql, e);
        }
    }

    public static int update(String sql, Object... params) {
        try {
            return JdbcUtil.executeUpdate(sql, params);
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật SQL: " + sql, e);
        }
    }

    /**
     * Dọn sạch toàn bộ dữ liệu test sinh ra dựa trên tiền tố tên/mã hoặc ID đơn đặt, giữ nguyên dữ liệu mẫu ban đầu.
     */
    public static void cleanupTestArtifacts(String testUsernamePrefix, String testWalkInCccd,
            List<Integer> bookingIds, List<Integer> roomIds, List<Integer> roomTypeIds, List<Integer> serviceIds) {
        List<Integer> allBookingIds = new ArrayList<>();
        if (bookingIds != null) {
            allBookingIds.addAll(bookingIds);
        }
        try (ResultSet rs = JdbcUtil.executeQuery(
                "SELECT d.idDatPhong FROM DatPhong d "
                        + "JOIN KhachHang kh ON kh.idKhachHang = d.idKhachHang "
                        + "LEFT JOIN TaiKhoan tk ON tk.idTaiKhoan = kh.idTaiKhoan "
                        + "WHERE (tk.username LIKE ? OR kh.cccd = ?)",
                testUsernamePrefix + "%", testWalkInCccd)) {
            while (rs.next()) {
                int id = rs.getInt(1);
                if (!allBookingIds.contains(id)) {
                    allBookingIds.add(id);
                }
            }
        } catch (SQLException ignored) {
        }

        for (Integer idDatPhong : allBookingIds) {
            if (idDatPhong == null) {
                continue;
            }
            safeExec("DELETE FROM DanhGia WHERE idDatPhong = ?", idDatPhong);
            safeExec("DELETE FROM ThanhToan WHERE idHoaDon IN (SELECT idHoaDon FROM HoaDon WHERE idDatPhong = ?)",
                    idDatPhong);
            safeExec("DELETE FROM HoaDon WHERE idDatPhong = ?", idDatPhong);
            safeExec("DELETE FROM ChiTietDichVu WHERE idDatPhong = ?", idDatPhong);
            safeExec("DELETE FROM DatPhong WHERE idDatPhong = ?", idDatPhong);
        }

        // Xóa khách vãng lai tạo lúc test tại quầy
        if (testWalkInCccd != null && !testWalkInCccd.isBlank()) {
            safeExec("DELETE FROM KhachHang WHERE cccd = ? AND idTaiKhoan IS NULL", testWalkInCccd);
        }

        // Xóa tài khoản test (kèm hồ sơ khách hàng/nhân viên nếu có)
        if (testUsernamePrefix != null && !testUsernamePrefix.isBlank()) {
            safeExec("DELETE FROM KhachHang WHERE idTaiKhoan IN (SELECT idTaiKhoan FROM TaiKhoan WHERE username LIKE ?)",
                    testUsernamePrefix + "%");
            safeExec("DELETE FROM NhanVien WHERE idTaiKhoan IN (SELECT idTaiKhoan FROM TaiKhoan WHERE username LIKE ?)",
                    testUsernamePrefix + "%");
            safeExec("DELETE FROM TaiKhoan WHERE username LIKE ?", testUsernamePrefix + "%");
        }

        if (roomIds != null) {
            for (Integer idPhong : roomIds) {
                if (idPhong != null) {
                    safeExec("DELETE FROM Phong WHERE idPhong = ?", idPhong);
                }
            }
        }
        safeExec("DELETE FROM Phong WHERE soPhong LIKE 'PT%'");

        if (roomTypeIds != null) {
            for (Integer idLoai : roomTypeIds) {
                if (idLoai != null) {
                    safeExec("DELETE FROM LoaiPhong WHERE idLoaiPhong = ?", idLoai);
                }
            }
        }
        safeExec("DELETE FROM LoaiPhong WHERE tenLoai LIKE N'Loại Test%'");

        if (serviceIds != null) {
            for (Integer idDV : serviceIds) {
                if (idDV != null) {
                    safeExec("DELETE FROM DichVu WHERE idDichVu = ?", idDV);
                }
            }
        }
        safeExec("DELETE FROM DichVu WHERE tenDichVu LIKE N'Dịch vụ Test%'");

        // Khôi phục trạng thái Trống cho các phòng dùng để test (P204, S01, S02)
        safeExec("UPDATE Phong SET trangThai = N'Trống' WHERE soPhong IN ('P204', 'S01', 'S02')");
    }

    private static void safeExec(String sql, Object... params) {
        try {
            JdbcUtil.executeUpdate(sql, params);
        } catch (SQLException ignored) {
        }
    }
}
