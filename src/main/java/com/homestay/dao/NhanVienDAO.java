package com.homestay.dao;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import com.homestay.entity.NhanVien;
import com.homestay.util.JdbcUtil;

public class NhanVienDAO implements CrudDAO<NhanVien, Integer> {

    @Override
    public int create(NhanVien entity) {
        String sql = "INSERT INTO NhanVien(hoTen, sdt, chucVu, idTaiKhoan) VALUES (?, ?, ?, ?)";
        try {
            return JdbcUtil.executeUpdate(sql, entity.getHoTen(), entity.getSdt(), entity.getChucVu(), entity.getIdTaiKhoan());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(NhanVien entity) {
        String sql = "UPDATE NhanVien SET hoTen = ?, sdt = ?, chucVu = ?, idTaiKhoan = ? WHERE idNhanVien = ?";
        try {
            return JdbcUtil.executeUpdate(sql, entity.getHoTen(), entity.getSdt(), entity.getChucVu(), entity.getIdTaiKhoan(), entity.getIdNhanVien());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int delete(Integer id) {
        String sql = "DELETE FROM NhanVien WHERE idNhanVien = ?";
        try {
            return JdbcUtil.executeUpdate(sql, id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<NhanVien> findAll() {
        List<NhanVien> list = new ArrayList<>();
        String sql = "SELECT * FROM NhanVien";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql);
            while (rs.next()) {
                list.add(new NhanVien(rs.getInt("idNhanVien"), rs.getString("hoTen"), rs.getString("sdt"), rs.getString("chucVu"), rs.getInt("idTaiKhoan")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public NhanVien findById(Integer id) {
        String sql = "SELECT * FROM NhanVien WHERE idNhanVien = ?";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql, id);
            if (rs.next()) {
                return new NhanVien(rs.getInt("idNhanVien"), rs.getString("hoTen"), rs.getString("sdt"), rs.getString("chucVu"), rs.getInt("idTaiKhoan"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Tìm nhân viên theo idTaiKhoan (trả về null nếu không phải nhân viên) */
    public NhanVien findByTaiKhoan(Integer idTaiKhoan) {
        if (idTaiKhoan == null) {
            return null;
        }
        String sql = "SELECT * FROM NhanVien WHERE idTaiKhoan = ?";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql, idTaiKhoan);
            if (rs.next()) {
                return new NhanVien(
                        rs.getInt("idNhanVien"),
                        rs.getString("hoTen"),
                        rs.getString("sdt"),
                        rs.getString("chucVu"),
                        rs.getInt("idTaiKhoan"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Phân quyền nhân viên (đổi vai trò & chức vụ) qua sp_PhanQuyenNhanVien */
    public int phanQuyen(Integer idNhanVien, Integer idVaiTro, String chucVu) {
        String sql = "{CALL sp_PhanQuyenNhanVien(?, ?, ?)}";
        try {
            return JdbcUtil.executeUpdate(sql, idNhanVien, idVaiTro, chucVu);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
}