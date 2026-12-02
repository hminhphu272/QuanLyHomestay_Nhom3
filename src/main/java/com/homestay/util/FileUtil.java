package com.homestay.util;

import java.io.File;
import java.io.IOException;
import java.util.Set;
import java.util.UUID;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.Part;

/**
 * Tiện ích upload file (Lab4 - Bài 1).
 * Servlet dùng hàm này phải có @MultipartConfig và form enctype="multipart/form-data".
 */
public class FileUtil {
    private static final Set<String> IMAGE_EXT = Set.of("jpg", "jpeg", "png", "gif", "webp");
    private static final Set<String> PROTECTED_FILES = Set.of("no-image.svg", "logo.jpg");

    /**
     * Lưu file upload vào thư mục (tính từ gốc webapp), ví dụ "/images".
     *
     * @return tên file đã lưu, hoặc null nếu người dùng không chọn file
     */
    public static String save(HttpServletRequest request, String fieldName, String folder)
            throws IOException, ServletException {
        Part part = request.getPart(fieldName);
        if (part == null || part.getSize() == 0) {
            return null;
        }
        String submitted = part.getSubmittedFileName();
        if (submitted == null || submitted.isBlank()) {
            return null;
        }
        String original = new File(submitted).getName();
        String ext = getExtension(original);
        if (!IMAGE_EXT.contains(ext)) {
            throw new IllegalArgumentException("Chỉ cho phép file ảnh: " + IMAGE_EXT);
        }

        String realPath = request.getServletContext().getRealPath(folder);
        if (realPath == null) {
            throw new IOException("Không xác định được thư mục lưu ảnh: " + folder);
        }
        File dir = new File(realPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        // Đặt tên ngẫu nhiên để tránh trùng tên / ghi đè file cũ
        String fileName = UUID.randomUUID().toString().substring(0, 8) + "_" + original.replaceAll("[^\\w.\\-]", "_");
        part.write(new File(dir, fileName).getAbsolutePath());
        return fileName;
    }

    /** Xóa file trong thư mục webapp */
    public static boolean delete(HttpServletRequest request, String folder, String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return false;
        }
        String safeName = new File(fileName).getName();
        if (safeName.isBlank() || PROTECTED_FILES.contains(safeName.toLowerCase())) {
            return false;
        }
        String realPath = request.getServletContext().getRealPath(folder);
        if (realPath == null) {
            return false;
        }
        File file = new File(realPath, safeName);
        return file.exists() && file.delete();
    }

    public static String getExtension(String fileName) {
        int i = fileName.lastIndexOf('.');
        return (i >= 0) ? fileName.substring(i + 1).toLowerCase() : "";
    }
}
