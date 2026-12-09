<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Quản lý dịch vụ" scope="request" />
<fmt:setLocale value="vi_VN" scope="page" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />
<c:set var="base" value="${ctx}/manager/dich-vu" />
<c:set var="isEdit" value="${not empty form.idDichVu}" />

<div class="container py-4 py-lg-5">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
        <div>
            <h1 class="h3 fw-semibold mb-1">Quản lý dịch vụ</h1>
            <p class="text-muted small mb-0">Danh mục dịch vụ phát sinh (giặt ủi, ăn sáng, thuê xe, BBQ…) và đơn giá niêm yết tại <span translate="no">LUNA</span></p>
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
                    <span>${isEdit ? 'Cập nhật dịch vụ' : 'Thêm dịch vụ mới'}</span>
                    <c:if test="${isEdit}">
                        <span class="pcx-badge pcx-badge-info luna-tabular">#${form.idDichVu}</span>
                    </c:if>
                </div>
                <div class="p-3 p-md-4">
                    <form method="post" action="${base}/${isEdit ? 'update' : 'create'}">
                        <div class="mb-3">
                            <label for="idDichVu" class="form-label small fw-medium text-muted">Mã dịch vụ</label>
                            <input id="idDichVu" name="idDichVu" value="${form.idDichVu}"
                                   class="form-control luna-readonly-input luna-tabular" readonly placeholder="Tự động tạo…">
                        </div>
                        <div class="mb-3">
                            <label for="tenDichVu" class="form-label small fw-medium text-muted">Tên dịch vụ <span class="text-danger">*</span></label>
                            <input id="tenDichVu" name="tenDichVu" value="<c:out value='${form.tenDichVu}'/>"
                                   class="form-control" maxlength="100" autocomplete="off"
                                   placeholder="Nhập tên dịch vụ" required>
                        </div>
                        <div class="mb-4">
                            <label for="donGia" class="form-label small fw-medium text-muted">Đơn giá (₫) <span class="text-danger">*</span></label>
                            <input id="donGia" name="donGia" type="number" min="0" max="100000000" step="1000" inputmode="numeric"
                                   class="form-control luna-tabular" autocomplete="off"
                                   placeholder="Nhập đơn giá" required
                                   value="<fmt:formatNumber value='${form.donGia}' pattern='0' />">
                        </div>

                        <c:if test="${isEdit && formUsage > 0}">
                            <div class="alert alert-warning py-2 small rounded-3" role="note">
                                <i class="bi bi-info-circle me-1" aria-hidden="true"></i>Dịch vụ này đã được dùng <strong>${formUsage}</strong> lượt nên không thể xóa.
                            </div>
                        </c:if>

                        <div class="d-flex flex-wrap gap-2">
                            <c:choose>
                                <c:when test="${isEdit}">
                                    <button type="submit" formaction="${base}/update" class="btn btn-pcx-primary text-nowrap">
                                        <i class="bi bi-check2 me-1" aria-hidden="true"></i>Lưu thay đổi
                                    </button>
                                    <c:if test="${formUsage == 0}">
                                        <button type="submit" formaction="${base}/delete" class="btn btn-outline-danger rounded-3"
                                                style="min-width: 44px; min-height: 44px;"
                                                aria-label="Xóa dịch vụ" title="Xóa dịch vụ"
                                                formnovalidate
                                                onclick="return confirm('Bạn chắc chắn muốn xóa dịch vụ này?')">
                                            <i class="bi bi-trash" aria-hidden="true"></i>
                                        </button>
                                    </c:if>
                                    <a href="${base}" class="btn btn-pcx-outline ms-auto text-nowrap">Hủy / Thêm mới</a>
                                </c:when>
                                <c:otherwise>
                                    <button type="submit" formaction="${base}/create" class="btn btn-pcx text-nowrap">
                                        <i class="bi bi-plus-lg me-1" aria-hidden="true"></i>Thêm dịch vụ
                                    </button>
                                    <a href="${base}" class="btn btn-pcx-outline ms-auto text-nowrap">Nhập mới</a>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <%-- ===================== DANH SÁCH ===================== --%>
        <div class="col-lg-8">
            <div class="pcx-panel">
                <div class="pcx-panel-header d-flex justify-content-between align-items-center">
                    <span>Danh sách dịch vụ</span>
                    <span class="pcx-badge pcx-badge-neutral luna-tabular">${empty items ? 0 : items.size()} dịch vụ</span>
                </div>
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0 pcx-table">
                        <thead class="text-nowrap">
                        <tr>
                            <th>Mã</th>
                            <th>Tên dịch vụ</th>
                            <th class="text-end">Đơn giá</th>
                            <th class="text-center">Đã sử dụng</th>
                            <th class="text-end">Thao tác</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="item" items="${items}">
                            <c:set var="used" value="${empty usageMap[item.idDichVu] ? 0 : usageMap[item.idDichVu]}" />
                            <tr class="${item.idDichVu == form.idDichVu ? 'table-primary' : ''}">
                                <td class="fw-semibold text-muted luna-tabular">#${item.idDichVu}</td>
                                <td class="fw-semibold text-dark"><c:out value="${item.tenDichVu}"/></td>
                                <td class="text-end fw-semibold text-dark luna-tabular text-nowrap">
                                    <fmt:formatNumber value="${item.donGia}" pattern="#,###" />₫
                                </td>
                                <td class="text-center text-nowrap">
                                    <span class="pcx-badge ${used > 0 ? 'pcx-badge-info' : 'pcx-badge-neutral'} luna-tabular">${used} lượt</span>
                                </td>
                                <td class="text-end">
                                    <a href="${base}/edit?id=${item.idDichVu}" class="btn btn-sm btn-pcx-outline text-nowrap">Chỉnh sửa</a>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty items}">
                            <tr><td colspan="5" class="text-center text-muted py-4">Chưa có dữ liệu dịch vụ.</td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />