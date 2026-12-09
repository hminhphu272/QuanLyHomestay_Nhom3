package com.homestay.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import com.homestay.dao.LoaiPhongDAO;
import com.homestay.dao.PhongDAO;
import com.homestay.dao.PhongManagerDAO;
import com.homestay.entity.LoaiPhong;
import com.homestay.entity.Phong;
import com.homestay.util.FileUtil;
import com.homestay.util.ParamUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Quản lý phòng - Admin (Hùng). AuthFilter đã chặn /manager/* chỉ cho Admin.
 *
 *  GET  /manager/phong                : danh sách (lọc + chia 10 phòng/trang) + form trống
 *  GET  /manager/phong/edit?id=1      : đổ dữ liệu lên form sửa
 *  POST /manager/phong/create         : thêm phòng (có upload ảnh)
 *  POST /manager/phong/update         : sửa phòng (ảnh mới tùy chọn)
 *  POST /manager/phong/delete         : xóa an toàn (cấm nếu phòng đã từng được đặt)
 *  POST /manager/phong/status         : đổi nhanh trạng thái Trống / Đang ở / Bảo trì
 *
 * Tham số lọc (giữ nguyên khi thao tác): keyword (số phòng), loai (idLoaiPhong), tt (trạng thái), page.
 */
@WebServlet("/manager/phong/*")
@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class PhongManagerServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/views/manager/phong.jsp";
    private static final String IMAGE_FOLDER = "/images";
    private static final String IMAGE_FIELD = "hinhAnhFile";

    private static final String TT_TRONG = "Trống";
    private static final String TT_DANG_O = "Đang ở";
    private static final String TT_BAO_TRI = "Bảo trì";
    private static final List<String> ALL_STATUS = List.of(TT_TRONG, TT_DANG_O, TT_BAO_TRI);

    /** Các file ảnh dùng chung của hệ thống: tuyệt đối không xóa */
    private static final Set<String> PROTECTED_FILES = Set.of("logo.jpg", "no-image.svg");

    private final PhongManagerDAO dao = new PhongManagerDAO();
    private final PhongDAO phongDAO = new PhongDAO();
    private final LoaiPhongDAO loaiPhongDAO = new LoaiPhongDAO();

    // ===================== GET =====================

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Phong form = new Phong();
        form.setTrangThai(TT_TRONG);

        if ("/edit".equals(req.getPathInfo())) {
            Integer id = ParamUtil.getInteger(req, "id");
            Phong found = (id != null) ? phongDAO.findById(id) : null;
            if (found != null) {
                form = found;
            } else {
                req.setAttribute("error", "Không tìm thấy phòng cần sửa!");
            }
        }

        // Thông báo từ lần redirect trước (Post/Redirect/Get)
        Object flash = req.getSession().getAttribute("flash");
        if (flash != null) {
            req.setAttribute("message", flash);
            req.getSession().removeAttribute("flash");
        }
        show(req, resp, form);
    }

    // ===================== POST =====================

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getPathInfo() == null ? "" : req.getPathInfo();

        // Form multipart: nếu ảnh vượt giới hạn dung lượng thì Tomcat không đọc được các trường khác
        if (isMultipart(req)) {
            try {
                req.getPart(IMAGE_FIELD);
            } catch (IllegalStateException e) {
                req.setAttribute("error", "Ảnh vượt quá 5MB hoặc dữ liệu gửi lên không hợp lệ!");
                show(req, resp, defaultForm());
                return;
            }
        }

        switch (action) {
            case "/create" -> create(req, resp);
            case "/update" -> update(req, resp);
            case "/delete" -> delete(req, resp);
            case "/status" -> changeStatus(req, resp);
            default -> resp.sendRedirect(req.getContextPath() + "/manager/phong");
        }
    }

    private void create(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Phong form = readForm(req);
        form.setIdPhong(null);
        String error = validate(form, false);
        if (error != null) {
            fail(req, resp, error, form);
            return;
        }

        // Upload ảnh (không chọn ảnh -> null -> trang web tự dùng no-image.svg)
        String newImage;
        try {
            newImage = FileUtil.save(req, IMAGE_FIELD, IMAGE_FOLDER);
        } catch (IllegalArgumentException e) {
            fail(req, resp, e.getMessage(), form);
            return;
        } catch (IllegalStateException e) {
            fail(req, resp, "Ảnh vượt quá 5MB hoặc dữ liệu gửi lên không hợp lệ!", form);
            return;
        }
        form.setHinhAnh(newImage);

        try {
            if (dao.insert(form) > 0) {
                success(req, resp, "Thêm phòng " + form.getSoPhong() + " thành công!", false);
                return;
            }
            deleteImageIfUnused(req, newImage);
            form.setHinhAnh(null);
            fail(req, resp, "Thêm phòng thất bại!", form);
        } catch (SQLException e) {
            deleteImageIfUnused(req, newImage);
            form.setHinhAnh(null);
            fail(req, resp, sqlMessage(e, "Thêm phòng thất bại!"), form);
        }
    }

    private void update(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Phong form = readForm(req);
        if (form.getIdPhong() == null) {
            fail(req, resp, "Vui lòng chọn phòng cần cập nhật!", form);
            return;
        }
        Phong current = phongDAO.findById(form.getIdPhong());
        if (current == null) {
            fail(req, resp, "Phòng không còn tồn tại!", defaultForm());
            return;
        }
        form.setHinhAnh(current.getHinhAnh()); // mặc định giữ ảnh cũ

        String error = validate(form, true);
        if (error == null) {
            error = checkStatusChange(current, form.getTrangThai());
        }
        if (error != null) {
            fail(req, resp, error, form);
            return;
        }

        String newImage;
        try {
            newImage = FileUtil.save(req, IMAGE_FIELD, IMAGE_FOLDER);
        } catch (IllegalArgumentException e) {
            fail(req, resp, e.getMessage(), form);
            return;
        } catch (IllegalStateException e) {
            fail(req, resp, "Ảnh vượt quá 5MB hoặc dữ liệu gửi lên không hợp lệ!", form);
            return;
        }
        if (newImage != null) {
            form.setHinhAnh(newImage);
        }

        try {
            if (dao.updateInfo(form) <= 0) {
                deleteImageIfUnused(req, newImage);
                form.setHinhAnh(current.getHinhAnh());
                fail(req, resp, "Cập nhật thất bại!", form);
                return;
            }
            if (!form.getTrangThai().equals(current.getTrangThai())) {
                dao.changeStatus(form.getIdPhong(), form.getTrangThai());
            }
        } catch (SQLException e) {
            deleteImageIfUnused(req, newImage);
            form.setHinhAnh(current.getHinhAnh());
            fail(req, resp, sqlMessage(e, "Cập nhật thất bại!"), form);
            return;
        }

        // Đã thay ảnh mới -> dọn file ảnh cũ nếu không còn phòng nào dùng
        if (newImage != null) {
            deleteImageIfUnused(req, current.getHinhAnh());
        }
        success(req, resp, "Cập nhật phòng " + form.getSoPhong() + " thành công!", true);
    }

    private void delete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = ParamUtil.getInteger(req, "idPhong");
        if (id == null) {
            fail(req, resp, "Vui lòng chọn phòng cần xóa!", defaultForm());
            return;
        }
        Phong current = phongDAO.findById(id);
        if (current == null) {
            fail(req, resp, "Phòng không còn tồn tại!", defaultForm());
            return;
        }
        // Xóa an toàn: cấm xóa nếu phòng đã từng được đặt
        if (dao.hasBooking(id)) {
            fail(req, resp, "Không thể xóa phòng " + current.getSoPhong()
                    + " vì phòng đã từng được đặt! Hãy chuyển sang trạng thái Bảo trì nếu không còn sử dụng.", current);
            return;
        }
        try {
            if (dao.remove(id) > 0) {
                deleteImageIfUnused(req, current.getHinhAnh());
                success(req, resp, "Xóa phòng " + current.getSoPhong() + " thành công!", true);
            } else {
                fail(req, resp, "Xóa phòng thất bại!", current);
            }
        } catch (SQLException e) {
            fail(req, resp, sqlMessage(e, "Xóa phòng thất bại!"), current);
        }
    }

    private void changeStatus(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Integer id = ParamUtil.getInteger(req, "idPhong");
        String trangThai = ParamUtil.getString(req, "trangThai", "");
        Phong current = (id != null) ? phongDAO.findById(id) : null;
        if (current == null) {
            fail(req, resp, "Phòng không còn tồn tại!", defaultForm());
            return;
        }
        if (!ALL_STATUS.contains(trangThai)) {
            fail(req, resp, "Trạng thái không hợp lệ!", defaultForm());
            return;
        }
        String error = checkStatusChange(current, trangThai);
        if (error != null) {
            fail(req, resp, error, defaultForm());
            return;
        }
        if (trangThai.equals(current.getTrangThai())) {
            success(req, resp, "Phòng " + current.getSoPhong() + " đã ở trạng thái " + trangThai + ".", true);
            return;
        }
        try {
            if (dao.changeStatus(id, trangThai) > 0) {
                success(req, resp, "Đã đổi phòng " + current.getSoPhong() + " sang trạng thái " + trangThai + "!", true);
            } else {
                fail(req, resp, "Đổi trạng thái thất bại!", defaultForm());
            }
        } catch (SQLException e) {
            fail(req, resp, sqlMessage(e, "Đổi trạng thái thất bại!"), defaultForm());
        }
    }

    // ===================== HÀM HỖ TRỢ =====================

    private Phong defaultForm() {
        Phong p = new Phong();
        p.setTrangThai(TT_TRONG);
        return p;
    }

    private Phong readForm(HttpServletRequest req) {
        return Phong.builder()
                .idPhong(ParamUtil.getInteger(req, "idPhong"))
                .soPhong(ParamUtil.getString(req, "soPhong", "").toUpperCase(Locale.ROOT))
                .idLoaiPhong(ParamUtil.getInteger(req, "idLoaiPhong"))
                .trangThai(ParamUtil.getString(req, "trangThai", TT_TRONG))
                .build();
    }

    /** Kiểm tra dữ liệu form ở phía Servlet (ngoài required của HTML) */
    private String validate(Phong f, boolean isUpdate) {
        if (f.getSoPhong().isEmpty()) {
            return "Số phòng không được để trống!";
        }
        if (f.getSoPhong().length() > 20) {
            return "Số phòng tối đa 20 ký tự!";
        }
        if (!f.getSoPhong().matches("[A-Z0-9\\-]+")) {
            return "Số phòng chỉ gồm chữ cái, chữ số và dấu gạch ngang (VD: P101)!";
        }
        if (f.getIdLoaiPhong() == null || loaiPhongDAO.findById(f.getIdLoaiPhong()) == null) {
            return "Vui lòng chọn loại phòng hợp lệ!";
        }
        if (!ALL_STATUS.contains(f.getTrangThai())) {
            return "Trạng thái không hợp lệ!";
        }
        if (!isUpdate && TT_DANG_O.equals(f.getTrangThai())) {
            return "Phòng mới chỉ có thể ở trạng thái Trống hoặc Bảo trì (trạng thái Đang ở do Check-in quyết định)!";
        }
        if (dao.existsSoPhong(f.getSoPhong(), isUpdate ? f.getIdPhong() : null)) {
            return "Số phòng " + f.getSoPhong() + " đã tồn tại!";
        }
        return null;
    }

    /** Phòng đang có khách không được đổi sang Trống/Bảo trì; đồng thời không cho đổi tay sang Đang ở khi chưa Check-in */
    private String checkStatusChange(Phong current, String newStatus) {
        if (newStatus.equals(current.getTrangThai())) {
            return null;
        }
        if (TT_DANG_O.equals(newStatus)) {
            if (!dao.hasCheckedInBooking(current.getIdPhong())) {
                return "Trạng thái Đang ở do Lễ tân Check-in quyết định, không thể đổi thủ công!";
            }
            return null;
        }
        if (dao.hasCheckedInBooking(current.getIdPhong())) {
            return "Phòng " + current.getSoPhong() + " đang có khách ở. Vui lòng Check-out trước khi chuyển sang "
                    + newStatus + "!";
        }
        return null;
    }

    private boolean isMultipart(HttpServletRequest req) {
        String type = req.getContentType();
        return type != null && type.toLowerCase(Locale.ROOT).startsWith("multipart/");
    }

    /** Dịch mã lỗi SQL Server sang thông báo tiếng Việt dễ hiểu */
    private String sqlMessage(SQLException e, String fallback) {
        int code = e.getErrorCode();
        if (code == 2627 || code == 2601) {
            return "Số phòng đã tồn tại, vui lòng chọn số phòng khác!";
        }
        if (code == 547) {
            return "Không thực hiện được: dữ liệu đang được liên kết với đặt phòng hoặc loại phòng!";
        }
        e.printStackTrace();
        return fallback;
    }

    /** Xóa file ảnh trong /images nếu không phải file hệ thống và không còn phòng nào dùng */
    private void deleteImageIfUnused(HttpServletRequest req, String fileName) {
        if (fileName == null || fileName.isBlank() || PROTECTED_FILES.contains(fileName)) {
            return;
        }
        if (dao.countUsingImage(fileName) == 0) {
            FileUtil.delete(req, IMAGE_FOLDER, fileName);
        }
    }

    /** Dựng query string giữ nguyên bộ lọc + trang hiện tại, VD: ?keyword=P1&loai=2&tt=Tr%E1%BB%91ng&page=2 */
    private String filterQuery(HttpServletRequest req) {
        StringBuilder qs = new StringBuilder();
        appendParam(qs, "keyword", ParamUtil.getString(req, "keyword"));
        appendParam(qs, "loai", ParamUtil.getString(req, "loai"));
        appendParam(qs, "tt", ParamUtil.getString(req, "tt"));
        appendParam(qs, "page", ParamUtil.getString(req, "page"));
        return qs.toString();
    }

    private void appendParam(StringBuilder qs, String name, String value) {
        if (value == null) {
            return;
        }
        qs.append(qs.length() == 0 ? "?" : "&").append(name).append("=")
                .append(URLEncoder.encode(value, StandardCharsets.UTF_8));
    }

    /** Thành công -> redirect (tránh gửi lại form khi F5), thông báo qua session "flash" */
    private void success(HttpServletRequest req, HttpServletResponse resp, String message, boolean keepFilter)
            throws IOException {
        req.getSession().setAttribute("flash", message);
        resp.sendRedirect(req.getContextPath() + "/manager/phong" + (keepFilter ? filterQuery(req) : ""));
    }

    /** Thất bại -> hiện lỗi ngay trên trang, giữ dữ liệu form */
    private void fail(HttpServletRequest req, HttpServletResponse resp, String error, Phong form)
            throws ServletException, IOException {
        req.setAttribute("error", error);
        show(req, resp, form);
    }

    /** Nạp danh sách (đã lọc + chia trang) rồi forward sang JSP */
    private void show(HttpServletRequest req, HttpServletResponse resp, Phong form)
            throws ServletException, IOException {
        String keyword = ParamUtil.getString(req, "keyword", "");
        Integer idLoai = ParamUtil.getInteger(req, "loai");
        String tt = ParamUtil.getString(req, "tt");
        if (tt != null && !ALL_STATUS.contains(tt)) {
            tt = null;
        }

        int totalItems = dao.count(keyword, idLoai, tt);
        int totalPages = Math.max(1, (int) Math.ceil(totalItems / (double) PhongManagerDAO.PAGE_SIZE));
        int page = Math.min(Math.max(1, ParamUtil.getInt(req, "page", 1)), totalPages);

        // Map idLoaiPhong -> LoaiPhong để JSP tra tên loại, giá (không dùng DTO)
        List<LoaiPhong> loaiList = loaiPhongDAO.findAll();
        Map<Integer, LoaiPhong> mapLoaiPhong = new LinkedHashMap<>();
        for (LoaiPhong lp : loaiList) {
            mapLoaiPhong.put(lp.getIdLoaiPhong(), lp);
        }
        Set<Integer> bookedIds = dao.findBookedRoomIds();

        req.setAttribute("form", form);
        req.setAttribute("formBooked", form.getIdPhong() != null && bookedIds.contains(form.getIdPhong()));
        req.setAttribute("items", dao.search(keyword, idLoai, tt, page));
        req.setAttribute("loaiList", loaiList);
        req.setAttribute("mapLoaiPhong", mapLoaiPhong);
        req.setAttribute("bookedIds", bookedIds);
        req.setAttribute("keyword", keyword);
        req.setAttribute("selectedLoai", idLoai);
        req.setAttribute("selectedTt", tt);
        req.setAttribute("currentPage", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("totalItems", totalItems);
        req.setAttribute("pageSize", PhongManagerDAO.PAGE_SIZE);
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }
}