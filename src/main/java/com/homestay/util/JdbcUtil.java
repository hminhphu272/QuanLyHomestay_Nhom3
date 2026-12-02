package com.homestay.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

import javax.sql.rowset.CachedRowSet;
import javax.sql.rowset.RowSetProvider;

public class JdbcUtil {
    static String driver = "com.microsoft.sqlserver.jdbc.SQLServerDriver";
    static String dburl = "jdbc:sqlserver://localhost:1433;database=HomestayDB;encrypt=false;trustServerCertificate=true";
    static String username = "sa";
    // Chạy: git update-index --skip-worktree src/main/java/com/homestay/util/JdbcUtil.java
    // rồi thay YOUR_SQL_PASSWORD bằng mật khẩu sa trên máy cá nhân (hoặc đặt biến môi trường HOMESTAY_DB_PASS).
    static String password = System.getenv("HOMESTAY_DB_PASS") != null
            ? System.getenv("HOMESTAY_DB_PASS")
            : "YOUR_SQL_PASSWORD";

    // nạp driver
    static {
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    /** Mở kết nối */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(dburl, username, password);
    }

    /**
     * Tạo PreparedStatement làm việc với SQL hoặc PROC.
     * LƯU Ý: người gọi phải tự đóng Statement và Connection.
     */
    public static PreparedStatement createPreStmt(Connection connection, String sql, Object... values)
            throws SQLException {
        PreparedStatement stmt;
        if (sql.trim().startsWith("{")) {
            stmt = connection.prepareCall(sql);
        } else {
            stmt = connection.prepareStatement(sql);
        }
        for (int i = 0; i < values.length; i++) {
            if (values[i] == null) {
                stmt.setNull(i + 1, Types.NULL);
            } else if (values[i] instanceof java.util.Date d && !(values[i] instanceof java.sql.Date)
                    && !(values[i] instanceof java.sql.Timestamp)) {
                stmt.setTimestamp(i + 1, new java.sql.Timestamp(d.getTime()));
            } else {
                stmt.setObject(i + 1, values[i]);
            }
        }
        return stmt;
    }

    /** Thao tác dữ liệu (INSERT, UPDATE, DELETE, PROC) - tự đóng kết nối */
    public static int executeUpdate(String sql, Object... values) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement stmt = createPreStmt(conn, sql, values)) {
            return stmt.executeUpdate();
        }
    }

    /**
     * Truy vấn dữ liệu - tự đóng kết nối.
     * Kết quả được sao chép vào CachedRowSet (ngắt kết nối) nên các DAO
     * vẫn dùng như ResultSet bình thường mà không bị rò rỉ Connection.
     */
    public static ResultSet executeQuery(String sql, Object... values) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement stmt = createPreStmt(conn, sql, values);
             ResultSet rs = stmt.executeQuery()) {
            CachedRowSet crs = RowSetProvider.newFactory().createCachedRowSet();
            crs.populate(rs);
            return crs;
        }
    }

    /** Truy vấn 1 giá trị đơn (COUNT, SUM, ...) */
    public static Object value(String sql, Object... values) throws SQLException {
        try (ResultSet rs = executeQuery(sql, values)) {
            return rs.next() ? rs.getObject(1) : null;
        }
    }

    // Hàm main kiểm tra nhanh kết nối SQL Server và dữ liệu mẫu
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            if (conn != null) {
                System.out.println("✅ KẾT NỐI SQL SERVER (HomestayDB) THÀNH CÔNG!");

                try (ResultSet rs = executeQuery("SELECT idLoaiPhong, tenLoai, gia FROM LoaiPhong")) {
                    System.out.println("--- Danh sách loại phòng hiện có ---");
                    while (rs.next()) {
                        System.out.println("ID: " + rs.getInt("idLoaiPhong")
                                + " | Tên: " + rs.getString("tenLoai")
                                + " | Giá: " + String.format("%,.0f", rs.getDouble("gia")) + " VNĐ");
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("❌ LỖI KẾT NỐI CSDL: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
