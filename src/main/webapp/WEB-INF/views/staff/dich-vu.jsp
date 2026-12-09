<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Dịch vụ phát sinh" scope="request" />
<fmt:setLocale value="vi_VN" scope="page" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />
<c:set var="base" value="${ctx}/staff/dich-vu" />

<div class="container py-4 py-lg-5">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
        <div>
            <h1 class="h3 fw-semibold mb-1">Dịch vụ phát sinh</h1>
            <p class="text-muted small mb-0">Chọn phòng đang có khách để thêm dịch vụ, chỉnh số lượng hoặc trạng thái. Tiền hóa đơn tự cập nhật.</p>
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
        <%-- ===================== CỘT TRÁI: PHÒNG ĐANG CÓ KHÁCH ===================== --%>
        <div class="col-lg-4">
            <div class="pcx-panel">
                <div class="pcx-panel-header d-flex justify-content-between align-items-center">
                    <span>Phòng đang có khách</span>
                    <span class="pcx-badge pcx-badge-neutral luna-tabular">${empty staying ? 0 : staying.size()} phòng</span>
                </div>
                <div class="list-group list-group-flush">
                    <c:forEach var="d" items="${staying}">
                        <c:set var="ph" value="${mapPhong[d.idPhong]}" />
                        <c:set var="kh" value="${mapKhach[d.idKhachHang]}" />
                        <c:set var="isSel" value="${selected.idDatPhong == d.idDatPhong}" />
                        <a href="${base}?idDatPhong=${d.idDatPhong}"
                           class="list-group-item list-group-item-action py-3"
                           ${isSel ? 'aria-current="true"' : ''}
                           style="${isSel ? 'border-left: 4px solid var(--pcx-accent); background: var(--pcx-accent-soft);' : ''}">
                            <div class="d-flex justify-content-between align-items-center">
                                <span class="fw-semibold text-dark luna-tabular">Phòng <c:out value="${ph.soPhong}"/></span>
                                <span class="pcx-badge pcx-badge-info luna-tabular">Đơn #${d.idDatPhong}</span>
                            </div>
                            <div class="small text-dark mt-1"><i class="bi bi-person me-1" aria-hidden="true"></i><c:out value="${kh.hoTen}"/></div>
                            <div class="small text-muted luna-tabular">
                                <fmt:formatDate value="${d.ngayCheckin}" pattern="dd/MM/yyyy" /> &rarr;
                                <fmt:formatDate value="${d.ngayCheckout}" pattern="dd/MM/yyyy" />
                            </div>
                        </a>
                    </c:forEach>
                    <c:if test="${empty staying}">
                        <div class="text-center text-muted py-4 px-3 small">Hiện chưa có phòng nào đang có khách ở.</div>
                    </c:if>
                </div>
            </div>
        </div>

        <%-- ===================== CỘT PHẢI: THÊM + DANH SÁCH DỊCH VỤ ===================== --%>
        <div class="col-lg-8">
            <c:choose>
                <c:when test="${empty selected}">
                    <div class="pcx-panel p-4 text-center text-muted">
                        <i class="bi bi-hand-index fs-3 d-block mb-2" aria-hidden="true"></i>
                        Hãy chọn một phòng ở danh sách bên trái để quản lý dịch vụ phát sinh.
                    </div>
                </c:when>
                <c:otherwise>
                    <c:set var="selPhong" value="${mapPhong[selected.idPhong]}" />
                    <c:set var="selKhach" value="${mapKhach[selected.idKhachHang]}" />

                    <%-- Thêm dịch vụ --%>
                    <div class="pcx-panel mb-4">
                        <div class="pcx-panel-header d-flex justify-content-between align-items-center">
                            <span>Thêm dịch vụ &bull; Phòng <c:out value="${selPhong.soPhong}"/></span>
                            <span class="small text-muted"><c:out value="${selKhach.hoTen}"/></span>
                        </div>
                        <div class="p-3 p-md-4">
                            <form method="post" action="${base}" class="row g-3 align-items-end">
                                <input type="hidden" name="action" value="add">
                                <input type="hidden" name="idDatPhong" value="${selected.idDatPhong}">
                                <div class="col-md-6">
                                    <label for="idDichVu" class="form-label small fw-medium text-muted">Dịch vụ <span class="text-danger">*</span></label>
                                    <select id="idDichVu" name="idDichVu" class="form-select" required>
                                        <option value="">-- Chọn dịch vụ --</option>
                                        <c:forEach var="dv" items="${dichVuList}">
                                            <option value="${dv.idDichVu}" ${addDichVu == dv.idDichVu ? 'selected' : ''}>
                                                <c:out value="${dv.tenDichVu}"/> &bull; <fmt:formatNumber value="${dv.donGia}" pattern="#,###" />₫
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="col-6 col-md-3">
                                    <label for="soLuongAdd" class="form-label small fw-medium text-muted">Số lượng <span class="text-danger">*</span></label>
                                    <input id="soLuongAdd" name="soLuong" type="number" min="1" max="999" inputmode="numeric"
                                           autocomplete="off" value="<c:out value='${empty addSoLuong ? 1 : addSoLuong}'/>"
                                           class="form-control luna-tabular" required>
                                </div>
                                <div class="col-6 col-md-3">
                                    <button type="submit" class="btn btn-pcx w-100">
                                        <i class="bi bi-plus-lg me-1" aria-hidden="true"></i>Thêm dịch vụ
                                    </button>
                                </div>
                            </form>
                        </div>
                    </div>

                    <%-- Danh sách dịch vụ đã dùng --%>
                    <div class="pcx-panel">
                        <div class="pcx-panel-header d-flex justify-content-between align-items-center">
                            <span>Dịch vụ đã sử dụng &bull; Đơn #${selected.idDatPhong}</span>
                            <span class="pcx-badge pcx-badge-neutral luna-tabular">${empty chiTietList ? 0 : chiTietList.size()} dòng</span>
                        </div>
                        <div class="table-responsive">
                            <table class="table table-hover align-middle mb-0 pcx-table">
                                <thead class="text-nowrap">
                                <tr>
                                    <th>Dịch vụ</th>
                                    <th class="text-end">Đơn giá</th>
                                    <th style="min-width: 100px;">Số lượng</th>
                                    <th class="text-end">Thành tiền</th>
                                    <th style="min-width: 145px;">Trạng thái</th>
                                    <th class="text-end">Lưu</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="ct" items="${chiTietList}">
                                    <c:set var="locked" value="${ct.trangThai == 'Đã hủy'}" />
                                    <tr class="${locked ? 'text-muted' : ''}">
                                        <td class="fw-semibold ${locked ? '' : 'text-dark'}">
                                            <c:out value="${mapDichVu[ct.idDichVu].tenDichVu}"/>
                                        </td>
                                        <td class="text-end luna-tabular text-nowrap"><fmt:formatNumber value="${ct.donGia}" pattern="#,###" />₫</td>
                                        <td>
                                            <input name="soLuong" form="fct${ct.idChiTietDV}" type="number" min="1" max="999"
                                                   inputmode="numeric" autocomplete="off" required value="${ct.soLuong}"
                                                   class="form-control form-control-sm luna-tabular"
                                                   aria-label="Số lượng dịch vụ #${ct.idChiTietDV}" ${locked ? 'disabled' : ''}>
                                        </td>
                                        <td class="text-end fw-semibold luna-tabular text-nowrap" style="${locked ? 'text-decoration: line-through;' : ''}">
                                            <fmt:formatNumber value="${ct.thanhTien}" pattern="#,###" />₫
                                        </td>
                                        <td>
                                            <select name="trangThai" form="fct${ct.idChiTietDV}" class="form-select form-select-sm"
                                                    aria-label="Trạng thái dịch vụ #${ct.idChiTietDV}" ${locked ? 'disabled' : ''}>
                                                <option value="Chờ xử lý" ${ct.trangThai == 'Chờ xử lý' ? 'selected' : ''}>Chờ xử lý</option>
                                                <option value="Đã xử lý" ${ct.trangThai == 'Đã xử lý' ? 'selected' : ''}>Đã xử lý</option>
                                                <option value="Đã hủy" ${ct.trangThai == 'Đã hủy' ? 'selected' : ''}>Đã hủy</option>
                                            </select>
                                        </td>
                                        <td class="text-end">
                                            <form id="fct${ct.idChiTietDV}" method="post" action="${base}" class="m-0"
                                                  onsubmit="if (this.trangThai.value === 'Đã hủy') return confirm('Xác nhận hủy dịch vụ này?');">
                                                <input type="hidden" name="action" value="update">
                                                <input type="hidden" name="idDatPhong" value="${selected.idDatPhong}">
                                                <input type="hidden" name="idChiTietDV" value="${ct.idChiTietDV}">
                                                <button type="submit" class="btn btn-sm btn-pcx-primary"
                                                        style="min-width: 38px; min-height: 38px;"
                                                        ${locked ? 'disabled' : ''}
                                                        aria-label="Lưu dịch vụ #${ct.idChiTietDV}" title="Lưu thay đổi">
                                                    <i class="bi bi-check2" aria-hidden="true"></i>
                                                </button>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty chiTietList}">
                                    <tr><td colspan="6" class="text-center text-muted py-4">Phòng này chưa sử dụng dịch vụ nào.</td></tr>
                                </c:if>
                                </tbody>
                                <c:if test="${not empty chiTietList}">
                                    <tfoot>
                                    <tr>
                                        <td colspan="3" class="text-end fw-semibold">Tổng dịch vụ (không tính đã hủy)</td>
                                        <td class="text-end fw-bold luna-tabular text-dark"><fmt:formatNumber value="${tongDichVu}" pattern="#,###" />₫</td>
                                        <td colspan="2"></td>
                                    </tr>
                                    </tfoot>
                                </c:if>
                            </table>
                        </div>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />