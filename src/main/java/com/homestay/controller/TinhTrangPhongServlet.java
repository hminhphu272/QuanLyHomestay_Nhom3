package com.homestay.controller;

import java.io.IOException;
import com.homestay.util.JdbcUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/staff/tinh-trang-phong")
public class TinhTrangPhongServlet extends HttpServlet {
  private static final long serialVersionUID = 1L;
  @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
    List<Map<String,Object>> rooms = new ArrayList<>();
    String sql = "SELECT idPhong, soPhong, tenLoai, gia, trangThai, trangThaiHienTai FROM vw_TrangThaiPhongTongThe ORDER BY soPhong";
    try (ResultSet rs = JdbcUtil.executeQuery(sql)) {
      while (rs.next()) {
        Map<String,Object> row = new LinkedHashMap<>();
        row.put("idPhong", rs.getInt("idPhong")); row.put("soPhong", rs.getString("soPhong"));
        row.put("tenLoai", rs.getString("tenLoai")); row.put("gia", rs.getBigDecimal("gia"));
        row.put("trangThai", rs.getString("trangThai")); row.put("trangThaiHienTai", rs.getString("trangThaiHienTai")); rooms.add(row);
      }
    } catch (Exception e) { throw new ServletException("Không tải được tình trạng phòng.", e); }
    req.setAttribute("rooms", rooms);
    req.getRequestDispatcher("/WEB-INF/views/staff/tinh-trang-phong.jsp").forward(req, resp);
  }
}
