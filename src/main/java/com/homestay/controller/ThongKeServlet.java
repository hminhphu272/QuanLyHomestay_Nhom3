package com.homestay.controller;

import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

import com.homestay.dao.HoaDonDAO;
import com.homestay.util.ParamUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Thống kê (Admin): Top 5 phòng đặt nhiều nhất & Biểu đồ doanh thu theo ngày (Chart.js).
 * AuthFilter tự chặn /manager/* chỉ cho Admin.
 */
@WebServlet("/manager/thong-ke")
public class ThongKeServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/views/manager/thong-ke.jsp";
    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        LocalDate today = LocalDate.now();
        // Mặc định lấy từ đầu năm hiện tại đến hôm nay để luôn hiện dữ liệu mẫu
        LocalDate fromDate = LocalDate.of(today.getYear(), 1, 1);
        LocalDate toDate = today;

        String tuNgayStr = ParamUtil.getString(req, "tuNgay");
        String denNgayStr = ParamUtil.getString(req, "denNgay");

        try {
            if (tuNgayStr != null) fromDate = LocalDate.parse(tuNgayStr);
            if (denNgayStr != null) toDate = LocalDate.parse(denNgayStr);
        } catch (Exception e) {
            req.setAttribute("error", "Định dạng ngày lọc không hợp lệ, đã đặt lại khoảng mặc định!");
        }

        if (fromDate.isAfter(toDate)) {
            req.setAttribute("error", "Ngày bắt đầu không được lớn hơn ngày kết thúc!");
            LocalDate tmp = fromDate;
            fromDate = toDate;
            toDate = tmp;
        }

        boolean hasDateFilter = (tuNgayStr != null && !tuNgayStr.isBlank())
                || (denNgayStr != null && !denNgayStr.isBlank());
        Date sqlFrom = Date.valueOf(fromDate);
        Date sqlTo = Date.valueOf(toDate);

        List<Object[]> revenueList = hoaDonDAO.getRevenueByDay(sqlFrom, sqlTo);
        List<Object[]> topRooms = hasDateFilter
                ? hoaDonDAO.getTop5BookedRooms(sqlFrom, sqlTo)
                : hoaDonDAO.getTop5BookedRooms(null, null);

        double tongDoanhThu = 0;
        int tongGiaoDich = 0;
        for (Object[] row : revenueList) {
            tongGiaoDich += (Integer) row[1];
            tongDoanhThu += (Double) row[2];
        }

        int tongHoaDonDaTT = hoaDonDAO.countFiltered("Đã thanh toán", null);
        int tongHoaDonChuaTT = hoaDonDAO.countFiltered("Chưa thanh toán", null)
                + hoaDonDAO.countFiltered("Thanh toán một phần", null);

        req.setAttribute("tuNgay", fromDate.toString());
        req.setAttribute("denNgay", toDate.toString());
        req.setAttribute("revenueList", revenueList);
        req.setAttribute("topRooms", topRooms);
        req.setAttribute("tongDoanhThu", tongDoanhThu);
        req.setAttribute("tongGiaoDich", tongGiaoDich);
        req.setAttribute("tongHoaDonDaTT", tongHoaDonDaTT);
        req.setAttribute("tongHoaDonChuaTT", tongHoaDonChuaTT);
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }
}