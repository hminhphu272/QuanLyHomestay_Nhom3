package com.homestay.dao;

import java.sql.Date;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.homestay.entity.HoaDon;
import com.homestay.util.JdbcUtil;

public class HoaDonDAO implements CrudDAO<HoaDon, Integer> {

    @Override
    public int create(HoaDon entity) {
        String sql = "INSERT INTO HoaDon(tongTien, trangThai, idDatPhong) VALUES (?, ?, ?)";
        try {
            return JdbcUtil.executeUpdate(sql,
                    entity.getTongTien(),
                    entity.getTrangThai(),
                    entity.getIdDatPhong());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(HoaDon entity) {
        String sql = "UPDATE HoaDon SET tongTien = ?, trangThai = ?, idDatPhong = ? WHERE idHoaDon = ?";
        try {
            return JdbcUtil.executeUpdate(sql,
                    entity.getTongTien(),
                    entity.getTrangThai(),
                    entity.getIdDatPhong(),
                    entity.getIdHoaDon());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int delete(Integer id) {
        String sql = "DELETE FROM HoaDon WHERE idHoaDon = ?";
        try {
            return JdbcUtil.executeUpdate(sql, id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<HoaDon> findAll() {
        List<HoaDon> list = new ArrayList<>();
        String sql = "SELECT * FROM HoaDon ORDER BY ngayLap DESC, idHoaDon DESC";
        try (ResultSet rs = JdbcUtil.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public HoaDon findById(Integer id) {
        String sql = "SELECT * FROM HoaDon WHERE idHoaDon = ?";
        try (ResultSet rs = JdbcUtil.executeQuery(sql, id)) {
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Tìm hóa đơn theo idDatPhong */
    public HoaDon findByDatPhongId(Integer idDatPhong) {
        String sql = "SELECT * FROM HoaDon WHERE idDatPhong = ?";
        try (ResultSet rs = JdbcUtil.executeQuery(sql, idDatPhong)) {
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Tự động tính tiền phòng + dịch vụ và lập/cập nhật hóa đơn bằng sp_LapHoaDon */
    public HoaDon createOrUpdateInvoiceByDatPhong(Integer idDatPhong) {
        String sql = "{CALL sp_LapHoaDon(?)}";
        try (ResultSet rs = JdbcUtil.executeQuery(sql, idDatPhong)) {
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Đếm tổng hóa đơn theo bộ lọc (dùng cho phân trang 10 dòng/trang) */
    public int countFiltered(String trangThai, String keyword) {
        StringBuilder sql = new StringBuilder("""
                SELECT COUNT(*)
                FROM HoaDon h
                JOIN DatPhong d ON d.idDatPhong = h.idDatPhong
                JOIN KhachHang kh ON kh.idKhachHang = d.idKhachHang
                JOIN Phong p ON p.idPhong = d.idPhong
                WHERE 1 = 1
                """);
        List<Object> params = new ArrayList<>();
        appendFilter(sql, params, trangThai, keyword);

        try (ResultSet rs = JdbcUtil.executeQuery(sql.toString(), params.toArray())) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Lấy danh sách hóa đơn có lọc + phân trang (Object[] để không cần DTO):
     * [0] idHoaDon, [1] ngayLap, [2] tongTien, [3] trangThai, [4] idDatPhong,
     * [5] daThanhToan, [6] hoTenKhach, [7] soPhong, [8] tenNhanVien
     */
    public List<Object[]> findFilteredPage(String trangThai, String keyword, int page, int pageSize) {
        List<Object[]> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
                SELECT h.idHoaDon, h.ngayLap, h.tongTien, h.trangThai, h.idDatPhong,
                       ISNULL((SELECT SUM(t.soTien) FROM ThanhToan t WHERE t.idHoaDon = h.idHoaDon), 0) AS daThanhToan,
                       kh.hoTen AS tenKhach, p.soPhong,
                       ISNULL(nv.hoTen, N'Đặt Online') AS tenNhanVien
                FROM HoaDon h
                JOIN DatPhong d ON d.idDatPhong = h.idDatPhong
                JOIN KhachHang kh ON kh.idKhachHang = d.idKhachHang
                JOIN Phong p ON p.idPhong = d.idPhong
                LEFT JOIN NhanVien nv ON nv.idNhanVien = d.idNhanVien
                WHERE 1 = 1
                """);
        List<Object> params = new ArrayList<>();
        appendFilter(sql, params, trangThai, keyword);

        sql.append(" ORDER BY h.ngayLap DESC, h.idHoaDon DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        params.add((page - 1) * pageSize);
        params.add(pageSize);

        try (ResultSet rs = JdbcUtil.executeQuery(sql.toString(), params.toArray())) {
            while (rs.next()) {
                list.add(new Object[] {
                        rs.getInt("idHoaDon"),
                        rs.getTimestamp("ngayLap"),
                        rs.getDouble("tongTien"),
                        rs.getString("trangThai"),
                        rs.getInt("idDatPhong"),
                        rs.getDouble("daThanhToan"),
                        rs.getString("tenKhach"),
                        rs.getString("soPhong"),
                        rs.getString("tenNhanVien")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Admin hủy hóa đơn (không cho hủy nếu đã thanh toán đủ hoặc đã hủy) */
    public int cancelInvoice(Integer idHoaDon) {
        // Có thể thay bằng "{CALL sp_HuyHoaDon(?)}" nếu DB trên nhánh main đã có sẵn SP này
        String sql = "UPDATE HoaDon SET trangThai = N'Đã hủy' WHERE idHoaDon = ? AND trangThai NOT IN (N'Đã thanh toán', N'Đã hủy')";
        try {
            return JdbcUtil.executeUpdate(sql, idHoaDon);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    /** Tính tiền phòng chính xác từ SQL Function fn_TinhTienPhong */
    public double getRoomCharge(Integer idDatPhong) {
        String sql = "SELECT dbo.fn_TinhTienPhong(?)";
        try (ResultSet rs = JdbcUtil.executeQuery(sql, idDatPhong)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Báo cáo doanh thu theo ngày bằng sp_BaoCaoTaiChinh:
     * [0] ngay (java.sql.Date), [1] soGiaoDich (int), [2] doanhThu (double)
     */
    public List<Object[]> getRevenueByDay(Date tuNgay, Date denNgay) {
        List<Object[]> list = new ArrayList<>();
        String sql = "{CALL sp_BaoCaoTaiChinh(?, ?)}";
        try (ResultSet rs = JdbcUtil.executeQuery(sql, tuNgay, denNgay)) {
            while (rs.next()) {
                list.add(new Object[] {
                        rs.getDate("ngay"),
                        rs.getInt("soGiaoDich"),
                        rs.getDouble("doanhThu")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Top 5 phòng đặt nhiều nhất (bỏ đơn Đã hủy):
     * [0] idPhong, [1] soPhong, [2] tenLoai, [3] gia, [4] soLanDat, [5] tongDoanhThu
     */
    public List<Object[]> getTop5BookedRooms() {
        List<Object[]> list = new ArrayList<>();
        String sql = """
                SELECT TOP 5 p.idPhong, p.soPhong, lp.tenLoai, lp.gia,
                       COUNT(d.idDatPhong) AS soLanDat,
                       ISNULL(SUM(CASE WHEN h.trangThai <> N'Đã hủy' THEN h.tongTien ELSE 0 END), 0) AS tongDoanhThu
                FROM Phong p
                JOIN LoaiPhong lp ON lp.idLoaiPhong = p.idLoaiPhong
                LEFT JOIN DatPhong d ON d.idPhong = p.idPhong AND d.trangThai <> N'Đã hủy'
                LEFT JOIN HoaDon h ON h.idDatPhong = d.idDatPhong
                GROUP BY p.idPhong, p.soPhong, lp.tenLoai, lp.gia
                ORDER BY soLanDat DESC, tongDoanhThu DESC, p.soPhong ASC
                """;
        try (ResultSet rs = JdbcUtil.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Object[] {
                        rs.getInt("idPhong"),
                        rs.getString("soPhong"),
                        rs.getString("tenLoai"),
                        rs.getDouble("gia"),
                        rs.getInt("soLanDat"),
                        rs.getDouble("tongDoanhThu")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    private void appendFilter(StringBuilder sql, List<Object> params, String trangThai, String keyword) {
        if (trangThai != null && !trangThai.isBlank()) {
            sql.append(" AND h.trangThai = ?");
            params.add(trangThai.trim());
        }
        if (keyword != null && !keyword.isBlank()) {
            String kw = "%" + keyword.trim() + "%";
            sql.append(" AND (CAST(h.idHoaDon AS VARCHAR(20)) LIKE ? OR kh.hoTen LIKE ? OR p.soPhong LIKE ?)");
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
    }

    private HoaDon mapRow(ResultSet rs) throws Exception {
        return new HoaDon(
                rs.getInt("idHoaDon"),
                rs.getTimestamp("ngayLap"),
                rs.getDouble("tongTien"),
                rs.getString("trangThai"),
                rs.getInt("idDatPhong"));
    }
}