<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Quản lý phòng" scope="request" />
<fmt:setLocale value="vi_VN" scope="page" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />
<c:set var="base" value="${ctx}/manager/phong" />
<c:set var="isEdit" value="${not empty form.idPhong}" />
<c:set var="formImg" value="${empty form.hinhAnh || form.hinhAnh == 'no-image.svg' ? 'no-image.svg?v=5' : form.hinhAnh}" />

<div class="container py-4 py-lg-5">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
        <div>
            <h1 class="h3 fw-semibold mb-1">Quản lý phòng</h1>
            <p class="text-muted small mb-0">Thêm, chỉnh sửa, tải ảnh và cập nhật trạng thái từng phòng tại <span translate="no">LUNA</span></p>
        </div>
        <a href="${ctx}/home" class="btn btn-pcx-outline btn-sm">
            <i class="bi bi-arrow-left me-1" aria-hidden="true"></i>Trang chủ
        </a>
    </div>

    <c:if test="${not empty message}">
        <div class="alert alert-success d-flex align-items-center gap-2 py-2 rounded-3" role="status" aria-live="polite">
            <i class="bi bi-check-circle" aria-hidden="true"></i><div><c:out value="${message}"/></div>
        </div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-danger d-flex align-items-center gap-2 py-2 rounded-3" role="alert" aria-live="polite">
            <i class="bi bi-exclamation-circle" aria-hidden="true"></i><div><c:out value="${error}"/></div>
        </div>
    </c:if>

    <div class="row g-4">
        <%-- ===================== FORM THÊM / SỬA ===================== --%>
        <div class="col-lg-4">
            <div class="pcx-panel">
                <div class="pcx-panel-header d-flex justify-content-between align-items-center">
                    <span>${isEdit ? 'Cập nhật phòng' : 'Thêm phòng mới'}</span>
                    <c:if test="${isEdit}">
                        <span class="pcx-badge pcx-badge-info luna-tabular">#${form.idPhong}</span>
                    </c:if>
                </div>
                <div class="p-3 p-md-4">
                    <form method="post" action="${base}/${isEdit ? 'update' : 'create'}" enctype="multipart/form-data">
                        <%-- Giữ nguyên bộ lọc + trang hiện tại khi thao tác --%>
                        <input type="hidden" name="keyword" value="<c:out value='${keyword}'/>">
                        <input type="hidden" name="loai" value="${selectedLoai}">
                        <input type="hidden" name="tt" value="<c:out value='${selectedTt}'/>">
                        <input type="hidden" name="page" value="${currentPage}">

                        <div class="mb-3">
                            <label for="idPhong" class="form-label small fw-medium text-muted">Mã phòng</label>
                            <input id="idPhong" name="idPhong" value="${form.idPhong}"
                                   class="form-control luna-readonly-input luna-tabular" readonly placeholder="Tự động tạo…">
                        </div>

                        <div class="mb-3">
                            <label for="soPhong" class="form-label small fw-medium text-muted">Số phòng <span class="text-danger">*</span></label>
                            <input id="soPhong" name="soPhong" value="<c:out value='${form.soPhong}'/>"
                                   class="form-control luna-tabular" maxlength="20" autocomplete="off" spellcheck="false"
                                   pattern="[A-Za-z0-9\-]+" title="Chỉ gồm chữ cái, chữ số và dấu gạch ngang"
                                   placeholder="Nhập số phòng" required>
                        </div>

                        <div class="mb-3">
                            <label for="idLoaiPhong" class="form-label small fw-medium text-muted">Loại phòng <span class="text-danger">*</span></label>
                            <select id="idLoaiPhong" name="idLoaiPhong" class="form-select" required>
                                <option value="">-- Chọn loại phòng --</option>
                                <c:forEach var="lp" items="${loaiList}">
                                    <option value="${lp.idLoaiPhong}" ${form.idLoaiPhong == lp.idLoaiPhong ? 'selected' : ''}>
                                        <c:out value="${lp.tenLoai}"/> &bull; <fmt:formatNumber value="${lp.gia}" pattern="#,###" />₫
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                        <div class="mb-3">
                            <label for="trangThai" class="form-label small fw-medium text-muted">Trạng thái</label>
                            <select id="trangThai" name="trangThai" class="form-select">
                                <option value="Trống" ${form.trangThai == 'Trống' ? 'selected' : ''}>Trống</option>
                                <c:if test="${isEdit}">
                                    <option value="Đang ở" ${form.trangThai == 'Đang ở' ? 'selected' : ''}>Đang ở</option>
                                </c:if>
                                <option value="Bảo trì" ${form.trangThai == 'Bảo trì' ? 'selected' : ''}>Bảo trì</option>
                            </select>
                        </div>

                        <div class="mb-4">
                            <label for="hinhAnhFile" class="form-label small fw-medium text-muted">Ảnh phòng</label>
                            <div class="mb-2">
                                <img id="previewImg" src="${ctx}/images/<c:out value='${formImg}'/>"
                                     onerror="this.onerror=null;this.src='${ctx}/images/no-image.svg?v=5'"
                                     alt="Ảnh phòng hiện tại" class="rounded-3 border"
                                     width="320" height="180"
                                     style="width: 100%; height: 180px; object-fit: cover;">
                            </div>
                            <input id="hinhAnhFile" name="hinhAnhFile" type="file" class="form-control"
                                   accept="image/png,image/jpeg,image/gif,image/webp">
                            <div class="form-text">JPG, PNG, GIF hoặc WEBP, tối đa 5MB.<c:if test="${isEdit}"> Để trống nếu giữ ảnh hiện tại.</c:if></div>
                        </div>

                        <c:if test="${isEdit && formBooked}">
                            <div class="alert alert-warning py-2 small rounded-3" role="note">
                                <i class="bi bi-info-circle me-1" aria-hidden="true"></i>Phòng này đã từng được đặt nên không thể xóa.
                            </div>
                        </c:if>

                        <div class="d-flex flex-wrap gap-2">
                            <c:choose>
                                <c:when test="${isEdit}">
                                    <button type="submit" formaction="${base}/update" class="btn btn-pcx-primary">
                                        <i class="bi bi-check2 me-1" aria-hidden="true"></i>Lưu thay đổi
                                    </button>
                                    <c:if test="${!formBooked}">
                                        <button type="submit" formaction="${base}/delete" class="btn btn-outline-danger rounded-3"
                                                style="min-width: 44px; min-height: 44px;"
                                                aria-label="Xóa phòng" title="Xóa phòng"
                                                formnovalidate
                                                onclick="return confirm('Bạn chắc chắn muốn xóa phòng này?')">
                                            <i class="bi bi-trash" aria-hidden="true"></i>
                                        </button>
                                    </c:if>
                                    <a href="${base}" class="btn btn-pcx-outline ms-auto">Hủy / Thêm mới</a>
                                </c:when>
                                <c:otherwise>
                                    <button type="submit" formaction="${base}/create" class="btn btn-pcx-primary">
                                        <i class="bi bi-plus-lg me-1" aria-hidden="true"></i>Thêm phòng
                                    </button>
                                    <a href="${base}" class="btn btn-pcx-outline ms-auto">Nhập mới</a>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <%-- ===================== BỘ LỌC + DANH SÁCH ===================== --%>
        <div class="col-lg-8">
            <div class="pcx-filter-box mb-3">
                <form method="get" action="${base}" class="row g-2 align-items-end">
                    <div class="col-sm-6 col-md-3">
                        <label for="fKeyword" class="form-label small fw-medium text-muted mb-1">Số phòng</label>
                        <input id="fKeyword" name="keyword" value="<c:out value='${keyword}'/>"
                               class="form-control" autocomplete="off" spellcheck="false" placeholder="Tìm theo số phòng">
                    </div>
                    <div class="col-sm-6 col-md-3">
                        <label for="fLoai" class="form-label small fw-medium text-muted mb-1">Loại phòng</label>
                        <select id="fLoai" name="loai" class="form-select">
                            <option value="">Tất cả</option>
                            <c:forEach var="lp" items="${loaiList}">
                                <option value="${lp.idLoaiPhong}" ${selectedLoai == lp.idLoaiPhong ? 'selected' : ''}>
                                    <c:out value="${lp.tenLoai}"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="col-sm-6 col-md-3">
                        <label for="fTt" class="form-label small fw-medium text-muted mb-1">Trạng thái</label>
                        <select id="fTt" name="tt" class="form-select">
                            <option value="">Tất cả</option>
                            <option value="Trống" ${selectedTt == 'Trống' ? 'selected' : ''}>Trống</option>
                            <option value="Đang ở" ${selectedTt == 'Đang ở' ? 'selected' : ''}>Đang ở</option>
                            <option value="Bảo trì" ${selectedTt == 'Bảo trì' ? 'selected' : ''}>Bảo trì</option>
                        </select>
                    </div>
                    <div class="col-sm-6 col-md-3 d-flex gap-1">
                        <button type="submit" class="btn btn-pcx px-2 flex-grow-1 text-nowrap" style="min-height: 42px;" aria-label="Lọc phòng" title="Lọc">
                            <i class="bi bi-search" aria-hidden="true"></i>
                        </button>
                        <a href="${base}" class="btn btn-pcx-outline px-2 text-nowrap d-inline-flex align-items-center justify-content-center" style="min-width: 42px; min-height: 42px;" aria-label="Xóa bộ lọc" title="Xóa bộ lọc">
                            <i class="bi bi-x-lg" aria-hidden="true"></i>
                        </a>
                    </div>
                </form>
            </div>

            <div class="pcx-panel">
                <div class="pcx-panel-header d-flex justify-content-between align-items-center">
                    <span>Danh sách phòng</span>
                    <span class="pcx-badge pcx-badge-neutral luna-tabular">${totalItems} phòng</span>
                </div>
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0 pcx-table">
                        <thead class="text-nowrap">
                        <tr>
                            <th>Ảnh</th>
                            <th>Số phòng</th>
                            <th>Loại phòng</th>
                            <th>Trạng thái</th>
                            <th class="text-end">Thao tác</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="p" items="${items}">
                            <c:set var="lp" value="${mapLoaiPhong[p.idLoaiPhong]}" />
                            <c:set var="img" value="${empty p.hinhAnh || p.hinhAnh == 'no-image.svg' ? 'no-image.svg?v=5' : p.hinhAnh}" />
                            <c:url var="editUrl" value="/manager/phong/edit">
                                <c:param name="id" value="${p.idPhong}" />
                                <c:param name="keyword" value="${keyword}" />
                                <c:param name="loai" value="${selectedLoai}" />
                                <c:param name="tt" value="${selectedTt}" />
                                <c:param name="page" value="${currentPage}" />
                            </c:url>
                            <tr class="${p.idPhong == form.idPhong ? 'table-primary' : ''}">
                                <td>
                                    <img src="${ctx}/images/<c:out value='${img}'/>"
                                         onerror="this.onerror=null;this.src='${ctx}/images/no-image.svg?v=5'"
                                         alt="Phòng <c:out value='${p.soPhong}'/>" class="rounded-2 border"
                                         width="64" height="48"
                                         style="width: 64px; height: 48px; object-fit: cover;">
                                </td>
                                <td>
                                    <div class="fw-semibold text-dark luna-tabular"><c:out value="${p.soPhong}"/></div>
                                    <div class="text-muted luna-tabular" style="font-size: 0.75rem;">#${p.idPhong}
                                        <c:if test="${bookedIds.contains(p.idPhong)}"> &bull; đã từng được đặt</c:if>
                                    </div>
                                </td>
                                <td>
                                    <div class="fw-medium"><c:out value="${lp.tenLoai}"/></div>
                                    <div class="text-muted small luna-tabular">
                                        <fmt:formatNumber value="${lp.gia}" pattern="#,###" />₫ &bull; <i class="bi bi-people" aria-hidden="true"></i> ${lp.sucChua}
                                    </div>
                                </td>
                                <td>
                                    <span class="pcx-badge ${p.trangThai == 'Trống' ? 'pcx-badge-success' : (p.trangThai == 'Đang ở' ? 'pcx-badge-info' : 'pcx-badge-warning')}">
                                        <c:out value="${p.trangThai}"/>
                                    </span>
                                </td>
                                <td class="text-end">
                                    <div class="d-inline-flex align-items-center gap-2">
                                        <%-- Đổi nhanh trạng thái: chọn xong tự gửi form (POST/Redirect/GET) --%>
                                        <form method="post" action="${base}/status" class="m-0">
                                            <input type="hidden" name="idPhong" value="${p.idPhong}">
                                            <input type="hidden" name="keyword" value="<c:out value='${keyword}'/>">
                                            <input type="hidden" name="loai" value="${selectedLoai}">
                                            <input type="hidden" name="tt" value="<c:out value='${selectedTt}'/>">
                                            <input type="hidden" name="page" value="${currentPage}">
                                            <select name="trangThai" class="form-select form-select-sm" style="min-width: 115px;"
                                                    aria-label="Đổi trạng thái phòng <c:out value='${p.soPhong}'/>"
                                                    onchange="this.form.submit()">
                                                <option value="Trống" ${p.trangThai == 'Trống' ? 'selected' : ''}>Trống</option>
                                                <option value="Đang ở" ${p.trangThai == 'Đang ở' ? 'selected' : ''}>Đang ở</option>
                                                <option value="Bảo trì" ${p.trangThai == 'Bảo trì' ? 'selected' : ''}>Bảo trì</option>
                                            </select>
                                        </form>
                                        <a href="${editUrl}" class="btn btn-sm btn-pcx-outline text-nowrap">Chỉnh sửa</a>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty items}">
                            <tr><td colspan="5" class="text-center text-muted py-4">Không có phòng nào phù hợp.</td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>

                <%-- Chia trang 10 phòng / trang --%>
                <c:if test="${totalPages > 1}">
                    <nav class="p-3 d-flex flex-wrap justify-content-between align-items-center gap-2" aria-label="Phân trang danh sách phòng">
                        <div class="text-muted small luna-tabular">Trang ${currentPage} / ${totalPages}</div>
                        <ul class="pagination pcx-pagination mb-0">
                            <c:url var="prevUrl" value="/manager/phong">
                                <c:param name="keyword" value="${keyword}" />
                                <c:param name="loai" value="${selectedLoai}" />
                                <c:param name="tt" value="${selectedTt}" />
                                <c:param name="page" value="${currentPage - 1}" />
                            </c:url>
                            <li class="page-item ${currentPage <= 1 ? 'disabled' : ''}">
                                <a class="page-link" href="${prevUrl}" aria-label="Trang trước"${currentPage <= 1 ? ' tabindex="-1" aria-disabled="true"' : ''}>&laquo;</a>
                            </li>
                            <c:forEach var="i" begin="1" end="${totalPages}">
                                <c:url var="pageUrl" value="/manager/phong">
                                    <c:param name="keyword" value="${keyword}" />
                                    <c:param name="loai" value="${selectedLoai}" />
                                    <c:param name="tt" value="${selectedTt}" />
                                    <c:param name="page" value="${i}" />
                                </c:url>
                                <li class="page-item ${i == currentPage ? 'active' : ''}">
                                    <a class="page-link luna-tabular" href="${pageUrl}"${i == currentPage ? ' aria-current="page"' : ''}>${i}</a>
                                </li>
                            </c:forEach>
                            <c:url var="nextUrl" value="/manager/phong">
                                <c:param name="keyword" value="${keyword}" />
                                <c:param name="loai" value="${selectedLoai}" />
                                <c:param name="tt" value="${selectedTt}" />
                                <c:param name="page" value="${currentPage + 1}" />
                            </c:url>
                            <li class="page-item ${currentPage >= totalPages ? 'disabled' : ''}">
                                <a class="page-link" href="${nextUrl}" aria-label="Trang sau"${currentPage >= totalPages ? ' tabindex="-1" aria-disabled="true"' : ''}>&raquo;</a>
                            </li>
                        </ul>
                    </nav>
                </c:if>
            </div>
        </div>
    </div>
</div>

<%-- Xem trước ảnh ngay khi chọn file (chỉ xử lý phía trình duyệt, không gọi server) --%>
<script>
    (function () {
        var input = document.getElementById('hinhAnhFile');
        var preview = document.getElementById('previewImg');
        if (!input || !preview) return;
        input.addEventListener('change', function () {
            var f = input.files && input.files[0];
            if (f && f.type.indexOf('image/') === 0) {
                preview.src = URL.createObjectURL(f);
            }
        });
    })();
</script>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />