package com.homestay.dao;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.homestay.util.JdbcUtil;

/** Truy vấn dành riêng cho chức năng khách xem, tìm phòng và đọc đánh giá. */
public class PhongClientDAO {

    public List<Map<String, Object>> findRoomTypes() throws SQLException {
        String sql = "SELECT idLoaiPhong, tenLoai, gia, sucChua, moTa FROM LoaiPhong ORDER BY gia, tenLoai";
        List<Map<String, Object>> result = new ArrayList<>();
        try (ResultSet rs = JdbcUtil.executeQuery(sql)) {
            while (rs.next()) {
                Map<String, Object> roomType = new LinkedHashMap<>();
                roomType.put("idLoaiPhong", rs.getInt("idLoaiPhong"));
                roomType.put("tenLoai", rs.getString("tenLoai"));
                roomType.put("gia", rs.getBigDecimal("gia"));
                roomType.put("sucChua", rs.getInt("sucChua"));
                roomType.put("moTa", rs.getString("moTa"));
                result.add(roomType);
            }
        }
        return result;
    }

    /** Dùng stored procedure có sẵn để lọc loại phòng và ngày còn trống. */
    public List<Map<String, Object>> searchRooms(java.sql.Date checkIn, java.sql.Date checkOut,
            Integer roomTypeId) throws SQLException {
        return searchRooms(checkIn, checkOut, roomTypeId, null, null);
    }

    /** Lọc phòng trống đa tiêu chí qua sp_TimKiemPhong (ngày, loại phòng, sức chứa, giá tối đa). */
    public List<Map<String, Object>> searchRooms(java.sql.Date checkIn, java.sql.Date checkOut,
            Integer roomTypeId, Integer sucChua, BigDecimal giaToiDa) throws SQLException {
        List<Map<String, Object>> result = new ArrayList<>();
        // Bind explicit SQL types. JdbcUtil's generic NULL binding becomes VARBINARY
        // on SQL Server, which cannot be converted to DATE in this procedure.
        try (Connection connection = JdbcUtil.getConnection();
             CallableStatement statement = connection.prepareCall("{CALL sp_TimKiemPhong(?, ?, ?, ?, ?)}")) {
            if (checkIn == null) {
                statement.setNull(1, Types.DATE);
            } else {
                statement.setDate(1, checkIn);
            }
            if (checkOut == null) {
                statement.setNull(2, Types.DATE);
            } else {
                statement.setDate(2, checkOut);
            }
            if (roomTypeId == null) {
                statement.setNull(3, Types.INTEGER);
            } else {
                statement.setInt(3, roomTypeId);
            }
            if (sucChua == null) {
                statement.setNull(4, Types.INTEGER);
            } else {
                statement.setInt(4, sucChua);
            }
            if (giaToiDa == null) {
                statement.setNull(5, Types.DECIMAL);
            } else {
                statement.setBigDecimal(5, giaToiDa);
            }
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    result.add(readRoom(rs));
                }
            }
        }
        return result;
    }

    public Map<String, Object> findRoomById(int roomId) throws SQLException {
        String sql = "SELECT p.idPhong, p.soPhong, p.trangThai, p.hinhAnh, p.idLoaiPhong, "
                + "lp.tenLoai, lp.gia, lp.sucChua, lp.moTa "
                + "FROM Phong p JOIN LoaiPhong lp ON lp.idLoaiPhong = p.idLoaiPhong "
                + "WHERE p.idPhong = ?";
        try (ResultSet rs = JdbcUtil.executeQuery(sql, roomId)) {
            return rs.next() ? readRoom(rs) : null;
        }
    }

    /** Stored procedure đã trả về tên khách, điểm sao, nội dung và ngày đánh giá. */
    public List<Map<String, Object>> findReviews(int roomId) throws SQLException {
        String sql = "{CALL sp_XemDanhGia(?)}";
        List<Map<String, Object>> result = new ArrayList<>();
        try (ResultSet rs = JdbcUtil.executeQuery(sql, roomId)) {
            while (rs.next()) {
                Map<String, Object> review = new LinkedHashMap<>();
                review.put("hoTen", rs.getString("hoTen"));
                review.put("soSaoPhong", rs.getObject("soSaoPhong"));
                review.put("soSaoDichVu", rs.getObject("soSaoDichVu"));
                review.put("noiDung", rs.getString("noiDung"));
                review.put("ngayDanhGia", rs.getTimestamp("ngayDanhGia"));
                result.add(review);
            }
        }
        return result;
    }

    private Map<String, Object> readRoom(ResultSet rs) throws SQLException {
        Map<String, Object> room = new LinkedHashMap<>();
        room.put("idPhong", rs.getInt("idPhong"));
        room.put("soPhong", rs.getString("soPhong"));
        room.put("trangThai", rs.getString("trangThai"));
        room.put("hinhAnh", rs.getString("hinhAnh"));
        room.put("idLoaiPhong", rs.getInt("idLoaiPhong"));
        room.put("tenLoai", rs.getString("tenLoai"));
        room.put("gia", rs.getBigDecimal("gia"));
        room.put("sucChua", rs.getInt("sucChua"));
        room.put("moTa", rs.getString("moTa"));
        return room;
    }
}
