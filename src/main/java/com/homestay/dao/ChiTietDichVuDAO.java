package com.homestay.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import com.homestay.entity.ChiTietDichVu;
import com.homestay.util.JdbcUtil;

public class ChiTietDichVuDAO implements CrudDAO<ChiTietDichVu, Integer> {

    @Override
    public int create(ChiTietDichVu entity) {
        String sql = "{CALL sp_ThemYeuCauDichVu(?, ?, ?)}";
        try {
            return JdbcUtil.executeUpdate(sql, 
                    entity.getIdDatPhong(), 
                    entity.getIdDichVu(), 
                    entity.getSoLuong());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(ChiTietDichVu entity) {
        String sql = "UPDATE ChiTietDichVu SET soLuong = ?, donGia = ?, trangThai = ?, idDatPhong = ?, idDichVu = ? WHERE idChiTietDV = ?";
        try {
            return JdbcUtil.executeUpdate(sql, 
                    entity.getSoLuong(), 
                    entity.getDonGia(), 
                    entity.getTrangThai(), 
                    entity.getIdDatPhong(), 
                    entity.getIdDichVu(), 
                    entity.getIdChiTietDV());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int delete(Integer id) {
        String sql = "DELETE FROM ChiTietDichVu WHERE idChiTietDV = ?";
        try {
            return JdbcUtil.executeUpdate(sql, id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<ChiTietDichVu> findAll() {
        List<ChiTietDichVu> list = new ArrayList<>();
        String sql = "SELECT * FROM ChiTietDichVu";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql);
            while (rs.next()) {
                ChiTietDichVu ct = new ChiTietDichVu(
                        rs.getInt("idChiTietDV"),
                        rs.getInt("soLuong"),
                        rs.getDouble("donGia"),
                        rs.getDouble("thanhTien"),
                        rs.getString("trangThai"),
                        rs.getInt("idDatPhong"),
                        rs.getInt("idDichVu"));
                list.add(ct);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public ChiTietDichVu findById(Integer id) {
        ChiTietDichVu ct = null;
        String sql = "SELECT * FROM ChiTietDichVu WHERE idChiTietDV = ?";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql, id);
            if (rs.next()) {
                ct = new ChiTietDichVu(
                        rs.getInt("idChiTietDV"),
                        rs.getInt("soLuong"),
                        rs.getDouble("donGia"),
                        rs.getDouble("thanhTien"),
                        rs.getString("trangThai"),
                        rs.getInt("idDatPhong"),
                        rs.getInt("idDichVu"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ct;
    }

    // Lấy danh sách dịch vụ của 1 đơn đặt phòng
    public List<ChiTietDichVu> findByDatPhongId(Integer idDatPhong) {
        List<ChiTietDichVu> list = new ArrayList<>();
        String sql = "SELECT * FROM ChiTietDichVu WHERE idDatPhong = ?";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql, idDatPhong);
            while (rs.next()) {
                ChiTietDichVu ct = new ChiTietDichVu(
                        rs.getInt("idChiTietDV"),
                        rs.getInt("soLuong"),
                        rs.getDouble("donGia"),
                        rs.getDouble("thanhTien"),
                        rs.getString("trangThai"),
                        rs.getInt("idDatPhong"),
                        rs.getInt("idDichVu"));
                list.add(ct);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // ===================== BỔ SUNG CHO NGHIỆP VỤ TIẾP NHẬN DỊCH VỤ (Sương) =====================
    // Các hàm dưới đây CHO PHÉP ném SQLException để Servlet đọc mã lỗi SQL Server và báo lỗi tiếng Việt.

    /** Thêm yêu cầu dịch vụ cho đơn đang ở qua sp_ThemYeuCauDichVu (lỗi 50008 nếu đơn chưa nhận phòng) */
    public int addService(Integer idDatPhong, Integer idDichVu, Integer soLuong) throws SQLException {
        return JdbcUtil.executeUpdate("{CALL sp_ThemYeuCauDichVu(?, ?, ?)}", idDatPhong, idDichVu, soLuong);
    }

    /** Đổi số lượng qua sp_CapNhatChiPhiDichVu (thành tiền là cột tự tính trong SQL) */
    public int updateSoLuong(Integer idChiTietDV, Integer soLuong) throws SQLException {
        return JdbcUtil.executeUpdate("{CALL sp_CapNhatChiPhiDichVu(?, ?)}", idChiTietDV, soLuong);
    }

    /** Đổi trạng thái (Chờ xử lý / Đã xử lý / Đã hủy) qua sp_CapNhatTrangThaiDichVu */
    public int updateTrangThai(Integer idChiTietDV, String trangThai) throws SQLException {
        return JdbcUtil.executeUpdate("{CALL sp_CapNhatTrangThaiDichVu(?, ?)}", idChiTietDV, trangThai);
    }

    /**
     * Tự cập nhật tiền hóa đơn của đơn đặt phòng (nếu đơn đã có hóa đơn và hóa đơn chưa bị hủy):
     * tongTien = fn_TinhTongTien (tiền phòng + dịch vụ, bỏ dịch vụ đã hủy).
     * - Hóa đơn đang "Đã thanh toán" mà tổng mới lớn hơn số đã thu -> chuyển về "Thanh toán một phần".
     * - Hóa đơn đang "Thanh toán một phần" mà tổng mới nhỏ hơn hoặc bằng số đã thu (và đã thu > 0) -> chuyển thành "Đã thanh toán".
     *
     * @return số hóa đơn đã cập nhật (0 = đơn này chưa có hóa đơn)
     */
    public int refreshInvoice(Integer idDatPhong) throws SQLException {
        String sql = "UPDATE HoaDon SET "
                + "tongTien = dbo.fn_TinhTongTien(idDatPhong), "
                + "trangThai = CASE "
                + "  WHEN trangThai = N'Đã thanh toán' "
                + "   AND ISNULL((SELECT SUM(t.soTien) FROM ThanhToan t WHERE t.idHoaDon = HoaDon.idHoaDon), 0) "
                + "       < dbo.fn_TinhTongTien(idDatPhong) "
                + "  THEN N'Thanh toán một phần' "
                + "  WHEN trangThai = N'Thanh toán một phần' "
                + "   AND ISNULL((SELECT SUM(t.soTien) FROM ThanhToan t WHERE t.idHoaDon = HoaDon.idHoaDon), 0) > 0 "
                + "   AND ISNULL((SELECT SUM(t.soTien) FROM ThanhToan t WHERE t.idHoaDon = HoaDon.idHoaDon), 0) "
                + "       >= dbo.fn_TinhTongTien(idDatPhong) "
                + "  THEN N'Đã thanh toán' "
                + "  ELSE trangThai END "
                + "WHERE idDatPhong = ? AND trangThai <> N'Đã hủy'";
        return JdbcUtil.executeUpdate(sql, idDatPhong);
    }
}