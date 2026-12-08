package com.homestay.dao;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.homestay.entity.ThanhToan;
import com.homestay.util.JdbcUtil;

public class ThanhToanDAO implements CrudDAO<ThanhToan, Integer> {

    @Override
    public int create(ThanhToan entity) {
        String sql = "{CALL sp_ThanhToan(?, ?, ?, ?)}";
        try {
            return JdbcUtil.executeUpdate(sql,
                    entity.getIdHoaDon(),
                    entity.getSoTien(),
                    entity.getPhuongThuc(),
                    entity.getIdNhanVien());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(ThanhToan entity) {
        String sql = "UPDATE ThanhToan SET soTien = ?, phuongThuc = ?, idHoaDon = ?, idNhanVien = ? WHERE idThanhToan = ?";
        try {
            return JdbcUtil.executeUpdate(sql,
                    entity.getSoTien(),
                    entity.getPhuongThuc(),
                    entity.getIdHoaDon(),
                    entity.getIdNhanVien(),
                    entity.getIdThanhToan());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int delete(Integer id) {
        String sql = "DELETE FROM ThanhToan WHERE idThanhToan = ?";
        try {
            return JdbcUtil.executeUpdate(sql, id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<ThanhToan> findAll() {
        List<ThanhToan> list = new ArrayList<>();
        String sql = "SELECT * FROM ThanhToan ORDER BY ngayThanhToan DESC";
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
    public ThanhToan findById(Integer id) {
        String sql = "SELECT * FROM ThanhToan WHERE idThanhToan = ?";
        try (ResultSet rs = JdbcUtil.executeQuery(sql, id)) {
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Lấy lịch sử các lần thanh toán của 1 hóa đơn bằng sp_XemLichSuThanhToan */
    public List<ThanhToan> findByHoaDonId(Integer idHoaDon) {
        List<ThanhToan> list = new ArrayList<>();
        String sql = "{CALL sp_XemLichSuThanhToan(?)}";
        try (ResultSet rs = JdbcUtil.executeQuery(sql, idHoaDon)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Tổng số tiền đã thanh toán cho 1 hóa đơn */
    public double sumPaidByHoaDonId(Integer idHoaDon) {
        String sql = "SELECT ISNULL(SUM(soTien), 0) FROM ThanhToan WHERE idHoaDon = ?";
        try (ResultSet rs = JdbcUtil.executeQuery(sql, idHoaDon)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    private ThanhToan mapRow(ResultSet rs) throws Exception {
        Integer idNV = rs.getObject("idNhanVien") != null ? rs.getInt("idNhanVien") : null;
        return new ThanhToan(
                rs.getInt("idThanhToan"),
                rs.getDouble("soTien"),
                rs.getString("phuongThuc"),
                rs.getTimestamp("ngayThanhToan"),
                rs.getInt("idHoaDon"),
                idNV);
    }
}