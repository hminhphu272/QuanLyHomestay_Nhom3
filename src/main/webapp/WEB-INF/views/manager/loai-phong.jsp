<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Quản lý loại phòng" scope="request" />
<fmt:setLocale value="vi_VN" scope="page" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />
<c:set var="base" value="${ctx}/manager/loai-phong" />

<div class="container py-4 py-lg-5">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
        <div>
            <h1 class="h3 fw-semibold mb-1">Quản lý loại phòng</h1>
            <p class="text-muted small mb-0">Thiết lập phân khúc phòng, đơn giá niêm yết và sức chứa tiêu chuẩn tại <span translate="no">LUNA</span></p>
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
        <div class="col-lg-4">
            <div class="pcx-panel">
                <div class="pcx-panel-header d-flex justify-content-between align-items-center">
                    <span>${empty form.idLoaiPhong ? 'Thêm loại phòng mới' : 'Cập nhật loại phòng'}</span>
                    <c:if test="${not empty form.idLoaiPhong}">
                        <span class="pcx-badge pcx-badge-info luna-tabular">#${form.idLoaiPhong}</span>
                    </c:if>
                </div>
                <div class="p-3 p-md-4">
                    <form method="post" action="${base}/${empty form.idLoaiPhong ? 'create' : 'update'}">
                        <div class="mb-3">
                            <label for="idLoaiPhong" class="form-label small fw-medium text-muted">Mã loại phòng</label>
                            <input id="idLoaiPhong" name="idLoaiPhong" value="${form.idLoaiPhong}"
                                   class="form-control luna-readonly-input luna-tabular" readonly placeholder="Tự động tạo…">
                        </div>
                        <div class="mb-3">
                            <label for="tenLoai" class="form-label small fw-medium text-muted">Tên loại phòng <span class="text-danger">*</span></label>
                            <input id="tenLoai" name="tenLoai" value="<c:out value='${form.tenLoai}'/>"
                                   class="form-control" maxlength="100" autocomplete="off"
                                   placeholder="Nhập tên loại phòng" required>
                        </div>
                        <div class="row">
                            <div class="col-7 mb-3">
                                <label for="gia" class="form-label small fw-medium text-muted">Đơn giá / đêm (₫) <span class="text-danger">*</span></label>
                                <input id="gia" name="gia" type="number" min="0" max="100000000" step="1000" inputmode="numeric"
                                       class="form-control luna-tabular" autocomplete="off"
                                       placeholder="Nhập đơn giá" required
                                       value="<fmt:formatNumber value='${form.gia}' pattern='0' />">
                            </div>
                            <div class="col-5 mb-3">
                                <label for="sucChua" class="form-label small fw-medium text-muted">Sức chứa <span class="text-danger">*</span></label>
                                <input id="sucChua" name="sucChua" type="number" min="1" inputmode="numeric"
                                       value="${form.sucChua}" class="form-control luna-tabular"
                                       autocomplete="off" placeholder="Số khách" required>
                            </div>
                        </div>
                        <div class="mb-4">
                            <label for="moTa" class="form-label small fw-medium text-muted">Mô tả tiện nghi</label>
                            <textarea id="moTa" name="moTa" rows="3" maxlength="500" class="form-control"
                                      placeholder="Mô tả diện tích, hướng nhìn, tiện nghi…"><c:out value="${form.moTa}"/></textarea>
                        </div>
                        <div class="d-flex flex-wrap gap-2">
                            <c:choose>
                                <c:when test="${not empty form.idLoaiPhong}">
                                    <button type="submit" formaction="${base}/update" class="btn btn-pcx-primary text-nowrap">
                                        <i class="bi bi-check2 me-1" aria-hidden="true"></i>Lưu thay đổi
                                    </button>
                                    <button type="submit" formaction="${base}/delete" class="btn btn-outline-danger rounded-3"
                                            style="min-width: 44px; min-height: 44px;"
                                            aria-label="Xóa loại phòng" title="Xóa loại phòng"
                                            formnovalidate
                                            onclick="return confirm('Bạn chắc chắn muốn xóa loại phòng này?')">
                                        <i class="bi bi-trash" aria-hidden="true"></i>
                                    </button>
                                    <a href="${base}" class="btn btn-pcx-outline ms-auto text-nowrap">Hủy / Thêm mới</a>
                                </c:when>
                                <c:otherwise>
                                    <button type="submit" formaction="${base}/create" class="btn btn-pcx text-nowrap">
                                        <i class="bi bi-plus-lg me-1" aria-hidden="true"></i>Thêm loại phòng
                                    </button>
                                    <a href="${base}" class="btn btn-pcx-outline ms-auto text-nowrap">Nhập mới</a>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <div class="col-lg-8">
            <div class="pcx-panel">
                <div class="pcx-panel-header d-flex justify-content-between align-items-center">
                    <span>Danh sách loại phòng</span>
                    <span class="pcx-badge pcx-badge-neutral luna-tabular">${empty items ? 0 : items.size()} danh mục</span>
                </div>
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0 pcx-table">
                        <thead class="text-nowrap">
                        <tr>
                            <th>Mã</th>
                            <th>Tên loại phòng</th>
                            <th class="text-end">Giá niêm yết</th>
                            <th class="text-center">Sức chứa</th>
                            <th>Mô tả</th>
                            <th class="text-end">Thao tác</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="item" items="${items}">
                            <tr class="${item.idLoaiPhong == form.idLoaiPhong ? 'table-primary' : ''}">
                                <td class="fw-semibold text-muted luna-tabular">#${item.idLoaiPhong}</td>
                                <td class="fw-semibold text-dark"><c:out value="${item.tenLoai}"/></td>
                                <td class="text-end fw-semibold text-dark luna-tabular text-nowrap">
                                    <fmt:formatNumber value="${item.gia}" pattern="#,###" />₫
                                </td>
                                <td class="text-center">
                                    <span class="pcx-spec-chip luna-tabular"><i class="bi bi-people" aria-hidden="true"></i> ${item.sucChua}</span>
                                </td>
                                <td class="text-muted small"><div class="luna-table-desc" title="<c:out value='${item.moTa}'/>"><c:out value="${item.moTa}"/></div></td>
                                <td class="text-end">
                                    <a href="${base}/edit?id=${item.idLoaiPhong}" class="btn btn-sm btn-pcx-outline text-nowrap">Chỉnh sửa</a>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty items}">
                            <tr><td colspan="6" class="text-center text-muted py-4">Chưa có dữ liệu loại phòng.</td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />
