package com.homestay.dao;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.homestay.entity.DanhGia;
import com.homestay.util.JdbcUtil;

public class DanhGiaDAO implements CrudDAO<DanhGia, Integer> {

    @Override
    public int create(DanhGia entity) {
        String sql = "{CALL sp_GuiDanhGia(?, ?, ?, ?)}";
        try {
            return JdbcUtil.executeUpdate(sql,
                    entity.getIdDatPhong(),
                    entity.getSoSaoPhong(),
                    entity.getSoSaoDichVu(),
                    entity.getNoiDung());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(DanhGia entity) {
        String sql = "UPDATE DanhGia SET soSaoPhong = ?, soSaoDichVu = ?, noiDung = ? WHERE idDanhGia = ?";
        try {
            return JdbcUtil.executeUpdate(sql,
                    entity.getSoSaoPhong(),
                    entity.getSoSaoDichVu(),
                    entity.getNoiDung(),
                    entity.getIdDanhGia());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int delete(Integer id) {
        String sql = "DELETE FROM DanhGia WHERE idDanhGia = ?";
        try {
            return JdbcUtil.executeUpdate(sql, id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<DanhGia> findAll() {
        List<DanhGia> list = new ArrayList<>();
        String sql = "SELECT * FROM DanhGia ORDER BY ngayDanhGia DESC";
        try (ResultSet rs = JdbcUtil.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new DanhGia(
                        rs.getInt("idDanhGia"),
                        rs.getInt("soSaoPhong"),
                        rs.getInt("soSaoDichVu"),
                        rs.getString("noiDung"),
                        rs.getTimestamp("ngayDanhGia"),
                        rs.getInt("idDatPhong")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public DanhGia findById(Integer id) {
        String sql = "SELECT * FROM DanhGia WHERE idDanhGia = ?";
        try (ResultSet rs = JdbcUtil.executeQuery(sql, id)) {
            if (rs.next()) {
                return new DanhGia(
                        rs.getInt("idDanhGia"),
                        rs.getInt("soSaoPhong"),
                        rs.getInt("soSaoDichVu"),
                        rs.getString("noiDung"),
                        rs.getTimestamp("ngayDanhGia"),
                        rs.getInt("idDatPhong"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean existsByDatPhong(Integer idDatPhong) {
        String sql = "SELECT 1 FROM DanhGia WHERE idDatPhong = ?";
        try (ResultSet rs = JdbcUtil.executeQuery(sql, idDatPhong)) {
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public String getBookingStatusForCustomer(Integer idDatPhong, Integer idKhachHang) {
        String sql = "SELECT trangThai FROM DatPhong WHERE idDatPhong = ? AND idKhachHang = ?";
        try (ResultSet rs = JdbcUtil.executeQuery(sql, idDatPhong, idKhachHang)) {
            if (rs.next()) {
                return rs.getString("trangThai");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Object[]> findEligibleBookingsByKhachHang(Integer idKhachHang) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT d.idDatPhong, p.soPhong, lp.tenLoai, d.ngayCheckin, d.ngayCheckout, p.hinhAnh "
                + "FROM DatPhong d "
                + "JOIN Phong p ON p.idPhong = d.idPhong "
                + "JOIN LoaiPhong lp ON lp.idLoaiPhong = p.idLoaiPhong "
                + "LEFT JOIN DanhGia dg ON dg.idDatPhong = d.idDatPhong "
                + "WHERE d.idKhachHang = ? AND d.trangThai = N'Đã trả phòng' AND dg.idDanhGia IS NULL "
                + "ORDER BY d.ngayCheckout DESC, d.idDatPhong DESC";
        try (ResultSet rs = JdbcUtil.executeQuery(sql, idKhachHang)) {
            while (rs.next()) {
                list.add(new Object[] {
                        rs.getInt("idDatPhong"),
                        rs.getString("soPhong"),
                        rs.getString("tenLoai"),
                        rs.getDate("ngayCheckin"),
                        rs.getDate("ngayCheckout"),
                        rs.getString("hinhAnh")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Object[]> findHistoryByKhachHang(Integer idKhachHang) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT dg.idDanhGia, dg.idDatPhong, p.soPhong, lp.tenLoai, "
                + "d.ngayCheckin, d.ngayCheckout, dg.soSaoPhong, dg.soSaoDichVu, dg.noiDung, dg.ngayDanhGia "
                + "FROM DanhGia dg "
                + "JOIN DatPhong d ON d.idDatPhong = dg.idDatPhong "
                + "JOIN Phong p ON p.idPhong = d.idPhong "
                + "JOIN LoaiPhong lp ON lp.idLoaiPhong = p.idLoaiPhong "
                + "WHERE d.idKhachHang = ? "
                + "ORDER BY dg.ngayDanhGia DESC, dg.idDanhGia DESC";
        try (ResultSet rs = JdbcUtil.executeQuery(sql, idKhachHang)) {
            while (rs.next()) {
                list.add(new Object[] {
                        rs.getInt("idDanhGia"),
                        rs.getInt("idDatPhong"),
                        rs.getString("soPhong"),
                        rs.getString("tenLoai"),
                        rs.getDate("ngayCheckin"),
                        rs.getDate("ngayCheckout"),
                        rs.getInt("soSaoPhong"),
                        rs.getInt("soSaoDichVu"),
                        rs.getString("noiDung"),
                        rs.getTimestamp("ngayDanhGia")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}