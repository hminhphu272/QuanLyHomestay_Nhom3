package com.homestay.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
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

    /** Thêm mới tài khoản và trả về idTaiKhoan vừa sinh (0 nếu thất bại) */
    public int createAndReturnId(TaiKhoan entity) {
        String sql = "INSERT INTO TaiKhoan(username, password, email, trangThai, idVaiTro) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, entity.getUsername());
            stmt.setString(2, PasswordUtil.ensureHashed(entity.getPassword()));
            stmt.setString(3, entity.getEmail());
            stmt.setString(4, entity.getTrangThai() != null ? entity.getTrangThai() : "Hoạt động");
            stmt.setInt(5, entity.getIdVaiTro());
            if (stmt.executeUpdate() > 0) {
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    /** Cập nhật mật khẩu mới (tự băm SHA-256) */
    public int updatePassword(Integer idTaiKhoan, String newPassword) {
        if (idTaiKhoan == null || newPassword == null) {
            return 0;
        }
        String sql = "UPDATE TaiKhoan SET password = ? WHERE idTaiKhoan = ?";
        try {
            return JdbcUtil.executeUpdate(sql, PasswordUtil.ensureHashed(newPassword), idTaiKhoan);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    /** Cập nhật email và vai trò mà không làm thay đổi mật khẩu hiện tại */
    public int updateEmailAndRole(Integer idTaiKhoan, String email, Integer idVaiTro) {
        String sql = "UPDATE TaiKhoan SET email = ?, idVaiTro = ? WHERE idTaiKhoan = ?";
        try {
            return JdbcUtil.executeUpdate(sql, email, idVaiTro, idTaiKhoan);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    /** Tìm kiếm kết hợp phân trang tài khoản & nhân viên (Lab 5 - Bài 2) */
    public List<TaiKhoan> search(String keyword, String email, Integer idVaiTro, String trangThai,
            int page, int pageSize) {
        List<TaiKhoan> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT tk.* FROM TaiKhoan tk "
                + "LEFT JOIN NhanVien nv ON nv.idTaiKhoan = tk.idTaiKhoan "
                + "LEFT JOIN KhachHang kh ON kh.idTaiKhoan = tk.idTaiKhoan "
                + "WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();
        buildWhereClause(sql, params, keyword, email, idVaiTro, trangThai);
        sql.append(" ORDER BY tk.idTaiKhoan ASC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        params.add(Math.max(0, (page - 1) * pageSize));
        params.add(pageSize);

        try (ResultSet rs = JdbcUtil.executeQuery(sql.toString(), params.toArray())) {
            while (rs.next()) {
                list.add(new TaiKhoan(
                        rs.getInt("idTaiKhoan"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("email"),
                        rs.getString("trangThai"),
                        rs.getInt("idVaiTro")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Đếm tổng số tài khoản khớp điều kiện tìm kiếm để tính số trang */
    public int countSearch(String keyword, String email, Integer idVaiTro, String trangThai) {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM TaiKhoan tk "
                + "LEFT JOIN NhanVien nv ON nv.idTaiKhoan = tk.idTaiKhoan "
                + "LEFT JOIN KhachHang kh ON kh.idTaiKhoan = tk.idTaiKhoan "
                + "WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();
        buildWhereClause(sql, params, keyword, email, idVaiTro, trangThai);

        try (ResultSet rs = JdbcUtil.executeQuery(sql.toString(), params.toArray())) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    private void buildWhereClause(StringBuilder sql, List<Object> params,
            String keyword, String email, Integer idVaiTro, String trangThai) {
        if (keyword != null && !keyword.isBlank()) {
            String pattern = "%" + keyword.trim() + "%";
            sql.append(" AND (tk.username LIKE ? OR ISNULL(nv.hoTen, N'') LIKE ? OR ISNULL(kh.hoTen, N'') LIKE ?) ");
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        if (email != null && !email.isBlank()) {
            sql.append(" AND ISNULL(tk.email, '') LIKE ? ");
            params.add("%" + email.trim() + "%");
        }
        if (idVaiTro != null) {
            sql.append(" AND tk.idVaiTro = ? ");
            params.add(idVaiTro);
        }
        if (trangThai != null && !trangThai.isBlank()) {
            sql.append(" AND tk.trangThai = ? ");
            params.add(trangThai.trim());
        }
    }
}