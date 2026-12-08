package com.homestay.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.homestay.entity.Phong;
import com.homestay.util.JdbcUtil;

/**
 * DAO riêng cho chức năng Quản lý phòng (Admin) của Hùng.
 * Bổ sung những gì PhongDAO dùng chung chưa có: lọc kết hợp + chia trang 10 dòng/trang,
 * kiểm tra trùng số phòng, kiểm tra phòng đã từng được đặt, thêm phòng kèm trạng thái.
 *
 * Các hàm ghi (insert / updateInfo / remove / changeStatus) CHO PHÉP ném SQLException
 * để Servlet đọc được mã lỗi SQL Server (trùng khóa, vi phạm khóa ngoại...) và báo lỗi tiếng Việt.
 */
public class PhongManagerDAO {

    public static final int PAGE_SIZE = 10;

    // ===================== TÌM KIẾM + CHIA TRANG =====================

    /** Ghép điều kiện WHERE dùng chung cho count() và search() */
    private String buildWhere(List<Object> params, String keyword, Integer idLoaiPhong, String trangThai) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        if (keyword != null && !keyword.isBlank()) {
            // Escape ký tự đặc biệt của LIKE trong SQL Server để tìm đúng nghĩa đen
            String safe = keyword.trim().replace("[", "[[]").replace("%", "[%]").replace("_", "[_]");
            where.append(" AND p.soPhong LIKE ?");
            params.add("%" + safe + "%");
        }
        if (idLoaiPhong != null) {
            where.append(" AND p.idLoaiPhong = ?");
            params.add(idLoaiPhong);
        }
        if (trangThai != null && !trangThai.isBlank()) {
            where.append(" AND p.trangThai = ?");
            params.add(trangThai);
        }
        return where.toString();
    }

    /** Đếm tổng số phòng thỏa bộ lọc (để tính số trang) */
    public int count(String keyword, Integer idLoaiPhong, String trangThai) {
        List<Object> params = new ArrayList<>();
        String sql = "SELECT COUNT(*) FROM Phong p" + buildWhere(params, keyword, idLoaiPhong, trangThai);
        try (ResultSet rs = JdbcUtil.executeQuery(sql, params.toArray())) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    /** Lấy 1 trang phòng (page bắt đầu từ 1), sắp xếp theo số phòng */
    public List<Phong> search(String keyword, Integer idLoaiPhong, String trangThai, int page) {
        List<Phong> list = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        String sql = "SELECT p.idPhong, p.soPhong, p.trangThai, p.hinhAnh, p.idLoaiPhong FROM Phong p"
                + buildWhere(params, keyword, idLoaiPhong, trangThai)
                + " ORDER BY p.soPhong OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        params.add((Math.max(page, 1) - 1) * PAGE_SIZE);
        params.add(PAGE_SIZE);
        try (ResultSet rs = JdbcUtil.executeQuery(sql, params.toArray())) {
            while (rs.next()) {
                list.add(new Phong(
                        rs.getInt("idPhong"),
                        rs.getString("soPhong"),
                        rs.getString("trangThai"),
                        rs.getString("hinhAnh"),
                        rs.getInt("idLoaiPhong")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // ===================== KIỂM TRA RÀNG BUỘC =====================

    /** Số phòng đã tồn tại chưa? (excludeId: bỏ qua chính phòng đang sửa, null khi thêm mới) */
    public boolean existsSoPhong(String soPhong, Integer excludeId) {
        String sql = (excludeId == null)
                ? "SELECT COUNT(*) FROM Phong WHERE soPhong = ?"
                : "SELECT COUNT(*) FROM Phong WHERE soPhong = ? AND idPhong <> ?";
        Object[] args = (excludeId == null) ? new Object[] { soPhong } : new Object[] { soPhong, excludeId };
        try (ResultSet rs = JdbcUtil.executeQuery(sql, args)) {
            return rs.next() && rs.getInt(1) > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /** Phòng đã từng được đặt (bất kể trạng thái đơn)? -> nếu có (hoặc lỗi DB) thì CẤM xóa */
    public boolean hasBooking(Integer idPhong) {
        String sql = "SELECT COUNT(*) FROM DatPhong WHERE idPhong = ?";
        try (ResultSet rs = JdbcUtil.executeQuery(sql, idPhong)) {
            return rs.next() && rs.getInt(1) > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return true;
    }

    /** Phòng đang có khách ở (đơn 'Đã nhận phòng')? -> nếu có (hoặc lỗi DB) thì không cho đổi sang Trống / Bảo trì */
    public boolean hasCheckedInBooking(Integer idPhong) {
        String sql = "SELECT COUNT(*) FROM DatPhong WHERE idPhong = ? AND trangThai = ?";
        try (ResultSet rs = JdbcUtil.executeQuery(sql, idPhong, "Đã nhận phòng")) {
            return rs.next() && rs.getInt(1) > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return true;
    }

    /** Tập id các phòng đã từng được đặt (để JSP hiện nhãn / khóa nút xóa) */
    public Set<Integer> findBookedRoomIds() {
        Set<Integer> ids = new HashSet<>();
        try (ResultSet rs = JdbcUtil.executeQuery("SELECT DISTINCT idPhong FROM DatPhong")) {
            while (rs.next()) {
                ids.add(rs.getInt(1));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ids;
    }

    /** Đếm số phòng đang dùng 1 file ảnh (trả về -1 nếu lỗi DB để không xóa nhầm ảnh) */
    public int countUsingImage(String hinhAnh) {
        String sql = "SELECT COUNT(*) FROM Phong WHERE hinhAnh = ?";
        try (ResultSet rs = JdbcUtil.executeQuery(sql, hinhAnh)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    // ===================== GHI DỮ LIỆU =====================

    /** Thêm phòng mới kèm trạng thái ban đầu (Trống / Bảo trì) */
    public int insert(Phong p) throws SQLException {
        String sql = "INSERT INTO Phong(soPhong, hinhAnh, idLoaiPhong, trangThai) VALUES (?, ?, ?, ?)";
        return JdbcUtil.executeUpdate(sql, p.getSoPhong(), p.getHinhAnh(), p.getIdLoaiPhong(), p.getTrangThai());
    }

    /** Sửa thông tin phòng (số phòng, ảnh, loại) qua sp_SuaPhong */
    public int updateInfo(Phong p) throws SQLException {
        return JdbcUtil.executeUpdate("{CALL sp_SuaPhong(?, ?, ?, ?)}",
                p.getIdPhong(), p.getSoPhong(), p.getHinhAnh(), p.getIdLoaiPhong());
    }

    /** Xóa phòng qua sp_XoaPhong */
    public int remove(Integer idPhong) throws SQLException {
        return JdbcUtil.executeUpdate("{CALL sp_XoaPhong(?)}", idPhong);
    }

    /** Đổi trạng thái phòng qua sp_CapNhatTrangThaiPhong */
    public int changeStatus(Integer idPhong, String trangThai) throws SQLException {
        return JdbcUtil.executeUpdate("{CALL sp_CapNhatTrangThaiPhong(?, ?)}", idPhong, trangThai);
    }
}