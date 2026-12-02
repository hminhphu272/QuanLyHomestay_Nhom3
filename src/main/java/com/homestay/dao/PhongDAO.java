package com.homestay.dao;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import com.homestay.entity.Phong;
import com.homestay.util.JdbcUtil;

public class PhongDAO implements CrudDAO<Phong, Integer> {

    @Override
    public int create(Phong entity) {
        String sql = "{CALL sp_ThemPhong(?, ?, ?)}";
        try {
            return JdbcUtil.executeUpdate(sql, 
                    entity.getSoPhong(), 
                    entity.getHinhAnh(), 
                    entity.getIdLoaiPhong());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(Phong entity) {
        String sql = "{CALL sp_SuaPhong(?, ?, ?, ?)}";
        try {
            return JdbcUtil.executeUpdate(sql, 
                    entity.getIdPhong(),
                    entity.getSoPhong(), 
                    entity.getHinhAnh(), 
                    entity.getIdLoaiPhong());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int delete(Integer id) {
        String sql = "{CALL sp_XoaPhong(?)}";
        try {
            return JdbcUtil.executeUpdate(sql, id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<Phong> findAll() {
        List<Phong> list = new ArrayList<>();
        String sql = "SELECT * FROM Phong";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql);
            while (rs.next()) {
                Phong p = new Phong(
                        rs.getInt("idPhong"),
                        rs.getString("soPhong"),
                        rs.getString("trangThai"),
                        rs.getString("hinhAnh"),
                        rs.getInt("idLoaiPhong"));
                list.add(p);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public Phong findById(Integer id) {
        Phong p = null;
        String sql = "SELECT * FROM Phong WHERE idPhong = ?";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql, id);
            if (rs.next()) {
                p = new Phong(
                        rs.getInt("idPhong"),
                        rs.getString("soPhong"),
                        rs.getString("trangThai"),
                        rs.getString("hinhAnh"),
                        rs.getInt("idLoaiPhong"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return p;
    }

    // Cập nhật trạng thái phòng (Trống / Đang ở / Bảo trì) từ sp_CapNhatTrangThaiPhong
    public int updateTrangThai(Integer idPhong, String trangThai) {
        String sql = "{CALL sp_CapNhatTrangThaiPhong(?, ?)}";
        try {
            return JdbcUtil.executeUpdate(sql, idPhong, trangThai);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Tìm kiếm phòng trống theo sp_TimKiemPhong
    public List<Phong> searchAvailableRooms(Date ngayCheckin, Date ngayCheckout, Integer idLoaiPhong, Integer sucChua, Double giaToiDa) {
        List<Phong> list = new ArrayList<>();
        String sql = "{CALL sp_TimKiemPhong(?, ?, ?, ?, ?)}";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql, ngayCheckin, ngayCheckout, idLoaiPhong, sucChua, giaToiDa);
            while (rs.next()) {
                Phong p = Phong.builder()
                        .idPhong(rs.getInt("idPhong"))
                        .soPhong(rs.getString("soPhong"))
                        .trangThai(rs.getString("trangThai"))
                        .hinhAnh(rs.getString("hinhAnh"))
                        .idLoaiPhong(rs.getInt("idLoaiPhong"))
                        .build();
                list.add(p);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}