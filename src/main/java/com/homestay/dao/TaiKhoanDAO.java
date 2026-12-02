package com.homestay.dao;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import com.homestay.entity.TaiKhoan;
import com.homestay.util.JdbcUtil;
import com.homestay.util.PasswordUtil;

public class TaiKhoanDAO implements CrudDAO<TaiKhoan, Integer> {

    @Override
    public int create(TaiKhoan entity) {
        String sql = "INSERT INTO TaiKhoan(username, password, email, trangThai, idVaiTro) VALUES (?, ?, ?, ?, ?)";
        try {
            return JdbcUtil.executeUpdate(sql, 
                    entity.getUsername(), 
                    PasswordUtil.ensureHashed(entity.getPassword()), 
                    entity.getEmail(), 
                    entity.getTrangThai() != null ? entity.getTrangThai() : "Hoạt động", 
                    entity.getIdVaiTro());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(TaiKhoan entity) {
        String sql = "UPDATE TaiKhoan SET username = ?, password = ?, email = ?, trangThai = ?, idVaiTro = ? WHERE idTaiKhoan = ?";
        try {
            return JdbcUtil.executeUpdate(sql, 
                    entity.getUsername(), 
                    PasswordUtil.ensureHashed(entity.getPassword()), 
                    entity.getEmail(), 
                    entity.getTrangThai(), 
                    entity.getIdVaiTro(),
                    entity.getIdTaiKhoan());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int delete(Integer id) {
        String sql = "DELETE FROM TaiKhoan WHERE idTaiKhoan = ?";
        try {
            return JdbcUtil.executeUpdate(sql, id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<TaiKhoan> findAll() {
        List<TaiKhoan> list = new ArrayList<>();
        String sql = "SELECT * FROM TaiKhoan";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql);
            while (rs.next()) {
                TaiKhoan tk = new TaiKhoan(
                        rs.getInt("idTaiKhoan"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("email"),
                        rs.getString("trangThai"),
                        rs.getInt("idVaiTro"));
                list.add(tk);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public TaiKhoan findById(Integer id) {
        TaiKhoan tk = null;
        String sql = "SELECT * FROM TaiKhoan WHERE idTaiKhoan = ?";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql, id);
            if (rs.next()) {
                tk = new TaiKhoan(
                        rs.getInt("idTaiKhoan"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("email"),
                        rs.getString("trangThai"),
                        rs.getInt("idVaiTro"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return tk;
    }

    // Kiểm tra đăng nhập (theo username & password đã băm SHA-256)
    public TaiKhoan login(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        String sql = "SELECT * FROM TaiKhoan WHERE username = ? AND password = ? AND trangThai = N'Hoạt động'";
        try (ResultSet rs = JdbcUtil.executeQuery(sql, username, PasswordUtil.hash(password))) {
            if (rs.next()) {
                return new TaiKhoan(
                        rs.getInt("idTaiKhoan"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("email"),
                        rs.getString("trangThai"),
                        rs.getInt("idVaiTro"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // Lab4 - Bài 3: lấy thông tin tài khoản qua email
    public TaiKhoan findByEmail(String email) {
        return findOne("SELECT * FROM TaiKhoan WHERE email = ?", email);
    }

    // Lấy thông tin tài khoản qua username
    public TaiKhoan findByUsername(String username) {
        return findOne("SELECT * FROM TaiKhoan WHERE username = ?", username);
    }

    /** Đăng nhập bằng email hoặc username: có ký tự '@' thì coi là email */
    public TaiKhoan findByEmailOrUsername(String login) {
        if (login == null || login.isBlank()) {
            return null;
        }
        return login.contains("@") ? findByEmail(login.trim()) : findByUsername(login.trim());
    }

    private TaiKhoan findOne(String sql, Object... args) {
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql, args);
            if (rs.next()) {
                return new TaiKhoan(
                        rs.getInt("idTaiKhoan"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("email"),
                        rs.getString("trangThai"),
                        rs.getInt("idVaiTro"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // Đăng ký tài khoản + khách hàng mới bằng sp_DangKy
    public int registerCustomer(String username, String password, String email, String hoTen, String sdt, String cccd, String diaChi) {
        String sql = "{CALL sp_DangKy(?, ?, ?, ?, ?, ?, ?)}";
        try {
            return JdbcUtil.executeUpdate(sql, username, PasswordUtil.ensureHashed(password), email, hoTen, sdt, cccd, diaChi);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Đổi mật khẩu bằng sp_DoiMatKhau
    public int changePassword(Integer idTaiKhoan, String matKhauCu, String matKhauMoi) {
        if (idTaiKhoan == null || matKhauCu == null || matKhauMoi == null) {
            return 0;
        }
        String sql = "{CALL sp_DoiMatKhau(?, ?, ?)}";
        try {
            return JdbcUtil.executeUpdate(sql, idTaiKhoan, PasswordUtil.hash(matKhauCu), PasswordUtil.ensureHashed(matKhauMoi));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Khóa / Mở tài khoản bằng sp_KhoaMoTaiKhoan
    public int updateTrangThai(Integer idTaiKhoan, String trangThai) {
        String sql = "{CALL sp_KhoaMoTaiKhoan(?, ?)}";
        try {
            return JdbcUtil.executeUpdate(sql, idTaiKhoan, trangThai);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
}