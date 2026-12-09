package com.homestay.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.homestay.entity.DatPhong;
import com.homestay.util.JdbcUtil;

public class DatPhongDAO implements CrudDAO<DatPhong, Integer> {

    /** Đặt phòng online và lấy mã đơn do stored procedure tạo ra. */
    public int createOnline(Integer idKhachHang, Integer idPhong,
            java.sql.Date ngayCheckin, java.sql.Date ngayCheckout) {
        String sql = "{CALL sp_DatPhong(?, ?, ?, ?, ?)}";
        try (Connection connection = JdbcUtil.getConnection();
                CallableStatement statement = connection.prepareCall(sql)) {
            statement.setInt(1, idKhachHang);
            statement.setInt(2, idPhong);
            statement.setDate(3, ngayCheckin);
            statement.setDate(4, ngayCheckout);
            statement.setNull(5, java.sql.Types.INTEGER);
            boolean hasResult = statement.execute();
            while (!hasResult && statement.getUpdateCount() != -1) {
                hasResult = statement.getMoreResults();
            }
            try (ResultSet rs = hasResult ? statement.getResultSet() : null) {
                return rs != null && rs.next() ? rs.getInt("idDatPhong") : 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public int createWalkIn(String hoTen, String sdt, String cccd, Integer idPhong,
            java.sql.Date ngayCheckin, java.sql.Date ngayCheckout, Integer idNhanVien) {
        String sql = "{CALL sp_DatPhongTrucTiep(?, ?, ?, ?, ?, ?, ?)}";
        try (Connection connection = JdbcUtil.getConnection();
                CallableStatement statement = connection.prepareCall(sql)) {
            statement.setString(1, hoTen);
            statement.setString(2, sdt);
            statement.setString(3, cccd);
            statement.setInt(4, idPhong);
            statement.setDate(5, ngayCheckin);
            statement.setDate(6, ngayCheckout);
            statement.setInt(7, idNhanVien);
            boolean hasResult = statement.execute();
            while (!hasResult && statement.getUpdateCount() != -1) hasResult = statement.getMoreResults();
            try (ResultSet rs = hasResult ? statement.getResultSet() : null) {
                return rs != null && rs.next() ? rs.getInt("idDatPhong") : 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public List<Map<String, Object>> findStaffBookings() {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT d.idDatPhong, kh.hoTen, kh.sdt, kh.cccd, p.soPhong, lp.tenLoai, "
                + "d.ngayCheckin, d.ngayCheckout, d.hinhThuc, d.trangThai "
                + "FROM DatPhong d JOIN KhachHang kh ON kh.idKhachHang=d.idKhachHang "
                + "JOIN Phong p ON p.idPhong=d.idPhong JOIN LoaiPhong lp ON lp.idLoaiPhong=p.idLoaiPhong "
                + "ORDER BY d.ngayDat DESC";
        try (ResultSet rs = JdbcUtil.executeQuery(sql)) {
            while (rs.next()) {
                Map<String,Object> row = new LinkedHashMap<>();
                row.put("idDatPhong", rs.getInt("idDatPhong")); row.put("hoTen", rs.getString("hoTen"));
                row.put("sdt", rs.getString("sdt")); row.put("cccd", rs.getString("cccd"));
                row.put("soPhong", rs.getString("soPhong")); row.put("tenLoai", rs.getString("tenLoai"));
                row.put("ngayCheckin", rs.getDate("ngayCheckin")); row.put("ngayCheckout", rs.getDate("ngayCheckout"));
                row.put("hinhThuc", rs.getString("hinhThuc")); row.put("trangThai", rs.getString("trangThai"));
                list.add(row);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    /** Lịch sử của đúng khách đang đăng nhập, dùng dữ liệu từ stored procedure. */
    public List<Map<String, Object>> findHistoryByCustomer(Integer idKhachHang) {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "{CALL sp_LichSuDatPhong(?)}";
        try (ResultSet rs = JdbcUtil.executeQuery(sql, idKhachHang)) {
            while (rs.next()) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("idDatPhong", rs.getInt("idDatPhong"));
                item.put("soPhong", rs.getString("soPhong"));
                item.put("tenLoai", rs.getString("tenLoai"));
                item.put("ngayCheckin", rs.getDate("ngayCheckin"));
                item.put("ngayCheckout", rs.getDate("ngayCheckout"));
                item.put("hinhThuc", rs.getString("hinhThuc"));
                item.put("trangThai", rs.getString("trangThai"));
                item.put("tienPhong", rs.getBigDecimal("tienPhong"));
                item.put("hoTen", rs.getString("hoTen"));
                item.put("sdt", rs.getString("sdt"));
                list.add(item);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Chỉ cho phép chủ đơn hủy khi đơn vẫn ở trạng thái Đã đặt (xác minh chủ đơn rồi gọi sp_HuyDatPhong). */
    public int cancelBookingForCustomer(Integer idDatPhong, Integer idKhachHang) {
        if (idDatPhong == null || idKhachHang == null) {
            return 0;
        }
        String checkSql = "SELECT COUNT(*) FROM DatPhong WHERE idDatPhong = ? AND idKhachHang = ? AND trangThai = N'Đã đặt'";
        try (ResultSet rs = JdbcUtil.executeQuery(checkSql, idDatPhong, idKhachHang)) {
            if (rs.next() && rs.getInt(1) > 0) {
                return cancelBooking(idDatPhong);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int create(DatPhong entity) {
        String sql = "INSERT INTO DatPhong(ngayCheckin, ngayCheckout, hinhThuc, trangThai, giaPhong, idKhachHang, idPhong, idNhanVien) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            return JdbcUtil.executeUpdate(sql,
                    entity.getNgayCheckin(),
                    entity.getNgayCheckout(),
                    entity.getHinhThuc(),
                    entity.getTrangThai(),
                    entity.getGiaPhong(),
                    entity.getIdKhachHang(),
                    entity.getIdPhong(),
                    entity.getIdNhanVien());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(DatPhong entity) {
        String sql = "UPDATE DatPhong SET ngayCheckin = ?, ngayCheckout = ?, hinhThuc = ?, trangThai = ?, giaPhong = ?, idKhachHang = ?, idPhong = ?, idNhanVien = ? WHERE idDatPhong = ?";
        try {
            return JdbcUtil.executeUpdate(sql,
                    entity.getNgayCheckin(),
                    entity.getNgayCheckout(),
                    entity.getHinhThuc(),
                    entity.getTrangThai(),
                    entity.getGiaPhong(),
                    entity.getIdKhachHang(),
                    entity.getIdPhong(),
                    entity.getIdNhanVien(),
                    entity.getIdDatPhong());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int delete(Integer id) {
        String sql = "DELETE FROM DatPhong WHERE idDatPhong = ?";
        try {
            return JdbcUtil.executeUpdate(sql, id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<DatPhong> findAll() {
        List<DatPhong> list = new ArrayList<>();
        String sql = "SELECT * FROM DatPhong ORDER BY ngayDat DESC";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql);
            while (rs.next()) {
                Integer idNV = rs.getObject("idNhanVien") != null ? rs.getInt("idNhanVien") : null;
                DatPhong dp = new DatPhong(
                        rs.getInt("idDatPhong"),
                        rs.getTimestamp("ngayDat"),
                        rs.getDate("ngayCheckin"),
                        rs.getDate("ngayCheckout"),
                        rs.getString("hinhThuc"),
                        rs.getString("trangThai"),
                        rs.getDouble("giaPhong"),
                        rs.getInt("idKhachHang"),
                        rs.getInt("idPhong"),
                        idNV);
                list.add(dp);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public DatPhong findById(Integer id) {
        DatPhong dp = null;
        String sql = "SELECT * FROM DatPhong WHERE idDatPhong = ?";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql, id);
            if (rs.next()) {
                Integer idNV = rs.getObject("idNhanVien") != null ? rs.getInt("idNhanVien") : null;
                dp = new DatPhong(
                        rs.getInt("idDatPhong"),
                        rs.getTimestamp("ngayDat"),
                        rs.getDate("ngayCheckin"),
                        rs.getDate("ngayCheckout"),
                        rs.getString("hinhThuc"),
                        rs.getString("trangThai"),
                        rs.getDouble("giaPhong"),
                        rs.getInt("idKhachHang"),
                        rs.getInt("idPhong"),
                        idNV);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return dp;
    }

    // Gọi sp_CheckIn
    public int checkIn(Integer idDatPhong, Integer idNhanVien) {
        String sql = "{CALL sp_CheckIn(?, ?)}";
        try {
            return JdbcUtil.executeUpdate(sql, idDatPhong, idNhanVien);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Gọi sp_CheckOut
    public int checkOut(Integer idDatPhong, Integer idNhanVien) {
        String sql = "{CALL sp_CheckOut(?, ?)}";
        try {
            return JdbcUtil.executeUpdate(sql, idDatPhong, idNhanVien);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Gọi sp_HuyDatPhong
    public int cancelBooking(Integer idDatPhong) {
        String sql = "{CALL sp_HuyDatPhong(?)}";
        try {
            return JdbcUtil.executeUpdate(sql, idDatPhong);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
}
