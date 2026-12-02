package com.homestay.dao;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import com.homestay.entity.KhachHang;
import com.homestay.util.JdbcUtil;

public class KhachHangDAO implements CrudDAO<KhachHang, Integer> {

    @Override
    public int create(KhachHang entity) {
        String sql = "INSERT INTO KhachHang(hoTen, sdt, cccd, diaChi, idTaiKhoan) VALUES (?, ?, ?, ?, ?)";
        try {
            return JdbcUtil.executeUpdate(sql, entity.getHoTen(), entity.getSdt(), entity.getCccd(), entity.getDiaChi(), entity.getIdTaiKhoan());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(KhachHang entity) {
        String sql = "UPDATE KhachHang SET hoTen = ?, sdt = ?, cccd = ?, diaChi = ?, idTaiKhoan = ? WHERE idKhachHang = ?";
        try {
            return JdbcUtil.executeUpdate(sql, entity.getHoTen(), entity.getSdt(), entity.getCccd(), entity.getDiaChi(), entity.getIdTaiKhoan(), entity.getIdKhachHang());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int delete(Integer id) {
        String sql = "DELETE FROM KhachHang WHERE idKhachHang = ?";
        try {
            return JdbcUtil.executeUpdate(sql, id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<KhachHang> findAll() {
        List<KhachHang> list = new ArrayList<>();
        String sql = "SELECT * FROM KhachHang";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql);
            while (rs.next()) {
                Integer idTK = rs.getObject("idTaiKhoan") != null ? rs.getInt("idTaiKhoan") : null;
                list.add(new KhachHang(rs.getInt("idKhachHang"), rs.getString("hoTen"), rs.getString("sdt"), rs.getString("cccd"), rs.getString("diaChi"), idTK));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public KhachHang findById(Integer id) {
        String sql = "SELECT * FROM KhachHang WHERE idKhachHang = ?";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql, id);
            if (rs.next()) {
                Integer idTK = rs.getObject("idTaiKhoan") != null ? rs.getInt("idTaiKhoan") : null;
                return new KhachHang(rs.getInt("idKhachHang"), rs.getString("hoTen"), rs.getString("sdt"), rs.getString("cccd"), rs.getString("diaChi"), idTK);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Tìm khách hàng theo idTaiKhoan (trả về null nếu chưa có hồ sơ) */
    public KhachHang findByTaiKhoan(Integer idTaiKhoan) {
        if (idTaiKhoan == null) {
            return null;
        }
        String sql = "SELECT * FROM KhachHang WHERE idTaiKhoan = ?";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql, idTaiKhoan);
            if (rs.next()) {
                return new KhachHang(
                        rs.getInt("idKhachHang"),
                        rs.getString("hoTen"),
                        rs.getString("sdt"),
                        rs.getString("cccd"),
                        rs.getString("diaChi"),
                        rs.getInt("idTaiKhoan"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}