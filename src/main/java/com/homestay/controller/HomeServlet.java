package com.homestay.controller;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.homestay.dao.LoaiPhongDAO;
import com.homestay.dao.PhongDAO;
import com.homestay.entity.LoaiPhong;
import com.homestay.entity.Phong;
import com.homestay.util.ParamUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Trang chủ: hiển thị danh sách phòng (sản phẩm), lọc theo loại phòng / trạng thái / số phòng */
@WebServlet({ "", "/home", "/index" })
public class HomeServlet extends HttpServlet {
    private final PhongDAO phongDAO = new PhongDAO();
    private final LoaiPhongDAO loaiPhongDAO = new LoaiPhongDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer idLoai = ParamUtil.getInteger(req, "loai");
        String trangThai = ParamUtil.getString(req, "trangThai");
        String keyword = ParamUtil.getString(req, "keyword", "").toLowerCase();

        // Map idLoaiPhong -> LoaiPhong để JSP tra cứu tên loại, giá, sức chứa
        Map<Integer, LoaiPhong> mapLoaiPhong = new LinkedHashMap<>();
        for (LoaiPhong lp : loaiPhongDAO.findAll()) {
            mapLoaiPhong.put(lp.getIdLoaiPhong(), lp);
        }

        List<Phong> listPhong = phongDAO.findAll().stream()
                .filter(p -> idLoai == null || idLoai.equals(p.getIdLoaiPhong()))
                .filter(p -> trangThai == null || trangThai.equalsIgnoreCase(p.getTrangThai()))
                .filter(p -> keyword.isEmpty() || p.getSoPhong().toLowerCase().contains(keyword))
                .toList();

        req.setAttribute("listPhong", listPhong);
        req.setAttribute("mapLoaiPhong", mapLoaiPhong);
        req.setAttribute("selectedLoai", idLoai);
        req.setAttribute("selectedTrangThai", trangThai);
        req.setAttribute("keyword", ParamUtil.getString(req, "keyword", ""));
        req.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(req, resp);
    }
}
