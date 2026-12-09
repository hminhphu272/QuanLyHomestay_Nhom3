<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Quản lý tài khoản & Nhân viên" scope="request" />
<c:set var="pageCss" value="phu-manager.css" scope="request" />
<fmt:setLocale value="vi_VN" scope="page" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />
<c:set var="base" value="${ctx}/manager/tai-khoan" />
<c:set var="isEdit" value="${not empty form.idTaiKhoan}" />

<div class="container py-4 py-lg-5">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
        <div>
            <h1 class="h3 fw-semibold mb-1">Quản lý tài khoản &amp; Nhân viên</h1>
            <p class="text-muted small mb-0">
                Tìm kiếm theo tên hoặc email, phân quyền nhân viên, khóa/mở khóa và cấp lại mật khẩu qua Email tại <span translate="no">LUNA</span>
            </p>
        </div>
        <div class="d-flex flex-wrap gap-2">
            <a href="${ctx}/manager/dashboard" class="btn btn-pcx-outline btn-sm">
                <i class="bi bi-speedometer2 me-1" aria-hidden="true"></i>Tổng quan
            </a>
            <a href="${ctx}/home" class="btn btn-pcx-outline btn-sm">
                <i class="bi bi-arrow-left me-1" aria-hidden="true"></i>Trang chủ
            </a>
        </div>
    </div>

    <c:if test="${not empty message}">
        <div class="alert alert-success d-flex align-items-center gap-2 py-2 rounded-3" role="status" aria-live="polite">
            <i class="bi bi-check-circle" aria-hidden="true"></i>
            <div><c:out value="${message}"/></div>
        </div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-danger d-flex align-items-center gap-2 py-2 rounded-3" role="alert" aria-live="polite">
            <i class="bi bi-exclamation-circle" aria-hidden="true"></i>
            <div><c:out value="${error}"/></div>
        </div>
    </c:if>
    <c:if test="${not mailConfigured}">
        <div class="alert alert-warning d-flex align-items-center gap-2 py-2 rounded-3 small">
            <i class="bi bi-envelope-exclamation" aria-hidden="true"></i>
            <div>
                Chức năng <strong>Cấp mật khẩu qua Email</strong> cần điền Gmail và App Password trong
                <code>MailUtil.java</code> (hoặc biến môi trường <code>HOMESTAY_MAIL_USER</code> / <code>HOMESTAY_MAIL_PASS</code>).
            </div>
        </div>
    </c:if>

    <!-- BỘ LỌC TÌM KIẾM (Lab 5 - Bài 2) -->
    <div class="pcx-filter-box mb-4">
        <form method="get" action="${base}" class="row g-2 align-items-end">
            <div class="col-md-3">
                <label for="filterKeyword" class="form-label small fw-medium text-muted mb-1">Tên nhân viên / Tài khoản</label>
                <input id="filterKeyword" type="text" name="keyword" value="<c:out value='${keyword}'/>"
                       class="form-control" autocomplete="off" placeholder="Tên hoặc tài khoản">
            </div>
            <div class="col-md-3">
                <label for="filterEmail" class="form-label small fw-medium text-muted mb-1">Email</label>
                <input id="filterEmail" type="text" name="email" value="<c:out value='${emailFilter}'/>"
                       class="form-control" spellcheck="false" autocomplete="off" placeholder="Tìm theo email">
            </div>
            <div class="col-md-2">
                <label for="filterVaiTro" class="form-label small fw-medium text-muted mb-1">Vai trò</label>
                <select id="filterVaiTro" name="vaiTro" class="form-select">
                    <option value="">Tất cả vai trò</option>
                    <c:forEach var="vt" items="${listVaiTro}">
                        <option value="${vt.idVaiTro}" ${vt.idVaiTro == vaiTroFilter ? 'selected' : ''}>
                            <c:out value="${vt.moTa}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-2">
                <label for="filterTrangThai" class="form-label small fw-medium text-muted mb-1">Trạng thái</label>
                <select id="filterTrangThai" name="trangThai" class="form-select">
                    <option value="">Tất cả trạng thái</option>
                    <option value="Hoạt động" ${trangThaiFilter == 'Hoạt động' ? 'selected' : ''}>Hoạt động</option>
                    <option value="Bị khóa" ${trangThaiFilter == 'Bị khóa' ? 'selected' : ''}>Bị khóa</option>
                </select>
            </div>
            <div class="col-md-2 d-flex gap-1">
                <button type="submit" class="btn btn-pcx px-2 flex-grow-1 luna-nowrap" style="min-height: 42px;" aria-label="Tìm kiếm tài khoản">
                    <i class="bi bi-search me-1" aria-hidden="true"></i>Tìm
                </button>
                <a href="${base}" class="btn btn-pcx-outline px-2 d-inline-flex align-items-center justify-content-center" style="min-width: 42px; min-height: 42px;"
                   aria-label="Đặt lại bộ lọc" title="Đặt lại bộ lọc">
                    <i class="bi bi-arrow-counterclockwise" aria-hidden="true"></i>
                </a>
            </div>
        </form>
    </div>

    <div class="row g-4">
        <!-- FORM THÊM / SỬA & PHÂN QUYỀN -->
        <div class="col-lg-4">
            <div class="pcx-panel">
                <div class="pcx-panel-header d-flex justify-content-between align-items-center">
                    <span>${isEdit ? 'Cập nhật &amp; Phân quyền' : 'Thêm tài khoản mới'}</span>
                    <c:if test="${isEdit}">
                        <span class="pcx-badge pcx-badge-info luna-tabular">#${form.idTaiKhoan}</span>
                    </c:if>
                </div>
                <div class="p-3 p-md-4">
                    <form method="post" action="${base}/${isEdit ? 'update' : 'create'}">
                        <!-- Giữ lại trạng thái bộ lọc & trang hiện tại sau khi POST -->
                        <input type="hidden" name="filterKeyword" value="<c:out value='${keyword}'/>">
                        <input type="hidden" name="filterEmail" value="<c:out value='${emailFilter}'/>">
                        <input type="hidden" name="filterVaiTro" value="${vaiTroFilter}">
                        <input type="hidden" name="filterTrangThai" value="<c:out value='${trangThaiFilter}'/>">
                        <input type="hidden" name="page" value="${currentPage}">

                        <div class="mb-3">
                            <label for="idTaiKhoan" class="form-label small fw-medium text-muted">Mã tài khoản</label>
                            <input id="idTaiKhoan" name="idTaiKhoan" value="${form.idTaiKhoan}"
                                   class="form-control luna-readonly-input luna-tabular" readonly placeholder="Tự động tạo…">
                        </div>

                        <div class="mb-3">
                            <label for="username" class="form-label small fw-medium text-muted">Tên đăng nhập <span class="text-danger">*</span></label>
                            <input id="username" name="username" value="<c:out value='${form.username}'/>"
                                   class="form-control ${isEdit ? 'luna-readonly-input' : ''}"
                                   maxlength="50" spellcheck="false" autocomplete="off"
                                   placeholder="Nhập tên đăng nhập" ${isEdit ? 'readonly' : 'required'}>
                        </div>

                        <c:choose>
                            <c:when test="${not isEdit}">
                                <div class="mb-3">
                                    <label for="password" class="form-label small fw-medium text-muted">Mật khẩu ban đầu <span class="text-danger">*</span></label>
                                    <input id="password" name="password" type="password" class="form-control"
                                           minlength="3" maxlength="50" autocomplete="new-password"
                                           placeholder="Tối thiểu 3 ký tự…" required>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="mb-3 small text-muted p-2 rounded-3" style="background: var(--pcx-surface-soft);">
                                    <i class="bi bi-key me-1" aria-hidden="true"></i>
                                    Để đổi mật khẩu ngẫu nhiên và gửi mail, dùng nút <strong>Cấp MK</strong> ở bảng bên cạnh.
                                </div>
                            </c:otherwise>
                        </c:choose>

                        <div class="mb-3">
                            <label for="email" class="form-label small fw-medium text-muted">Email <span class="text-danger">*</span></label>
                            <input id="email" name="email" type="email" value="<c:out value='${form.email}'/>"
                                   class="form-control" maxlength="100" spellcheck="false" autocomplete="off"
                                   placeholder="Nhập địa chỉ email" required>
                        </div>

                        <div class="mb-3">
                            <label for="idVaiTro" class="form-label small fw-medium text-muted">Vai trò hệ thống <span class="text-danger">*</span></label>
                            <select id="idVaiTro" name="idVaiTro" class="form-select" required>
                                <option value="">-- Chọn vai trò --</option>
                                <c:forEach var="vt" items="${listVaiTro}">
                                    <option value="${vt.idVaiTro}" ${vt.idVaiTro == form.idVaiTro ? 'selected' : ''}>
                                        <c:out value="${vt.moTa}"/> (<c:out value="${vt.tenVaiTro}"/>)
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                        <div class="mb-3">
                            <label for="hoTen" class="form-label small fw-medium text-muted">Họ và tên <span class="text-danger">*</span></label>
                            <input id="hoTen" name="hoTen" value="<c:out value='${hoTenForm}'/>"
                                   class="form-control" maxlength="100" autocomplete="off"
                                   placeholder="Nhập họ và tên" required>
                        </div>

                        <div class="row">
                            <div class="col-6 mb-4">
                                <label for="sdt" class="form-label small fw-medium text-muted">Số điện thoại</label>
                                <input id="sdt" name="sdt" type="tel" inputmode="tel" value="<c:out value='${sdtForm}'/>"
                                       class="form-control luna-tabular" maxlength="15" autocomplete="off"
                                       placeholder="Nhập số điện thoại">
                            </div>
                            <div class="col-6 mb-4">
                                <label for="chucVu" class="form-label small fw-medium text-muted">Chức vụ</label>
                                <input id="chucVu" name="chucVu" value="<c:out value='${chucVuForm}'/>"
                                       class="form-control" maxlength="50" autocomplete="off"
                                       placeholder="Nhập chức vụ">
                            </div>
                        </div>

                        <div class="d-flex flex-wrap gap-2">
                            <c:choose>
                                <c:when test="${not isEdit}">
                                    <button type="submit" formaction="${base}/create" class="btn btn-pcx text-nowrap">
                                        <i class="bi bi-person-plus me-1" aria-hidden="true"></i>Tạo tài khoản
                                    </button>
                                    <a href="${base}" class="btn btn-pcx-outline ms-auto text-nowrap">Nhập mới</a>
                                </c:when>
                                <c:otherwise>
                                    <button type="submit" formaction="${base}/update" class="btn btn-pcx-primary text-nowrap">
                                        <i class="bi bi-check2 me-1" aria-hidden="true"></i>Lưu thay đổi
                                    </button>
                                    <a href="${base}" class="btn btn-pcx-outline ms-auto text-nowrap">Hủy / Thêm mới</a>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <!-- BẢNG DANH SÁCH + CHIA 10 DÒNG/TRANG -->
        <div class="col-lg-8">
            <div class="pcx-panel">
                <div class="pcx-panel-header d-flex justify-content-between align-items-center">
                    <span>Danh sách tài khoản</span>
                    <span class="pcx-badge pcx-badge-neutral luna-tabular">
                        ${totalItems} tài khoản &middot; Trang ${currentPage}/${totalPages}
                    </span>
                </div>
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0 pcx-table luna-admin-table">
                        <thead>
                        <tr>
                            <th class="luna-nowrap">Mã</th>
                            <th>Tài khoản</th>
                            <th class="luna-nowrap">Vai trò</th>
                            <th class="luna-nowrap">Trạng thái</th>
                            <th class="text-end luna-nowrap">Thao tác</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="item" items="${items}">
                            <c:set var="vt" value="${mapVaiTro[item.idVaiTro]}" />
                            <c:set var="nv" value="${mapNhanVien[item.idTaiKhoan]}" />
                            <c:set var="kh" value="${mapKhachHang[item.idTaiKhoan]}" />
                            <c:set var="isSelf" value="${sessionScope.currentUser.idTaiKhoan == item.idTaiKhoan}" />
                            <tr class="${item.idTaiKhoan == form.idTaiKhoan ? 'table-primary' : ''}">
                                <td class="fw-semibold text-muted luna-tabular luna-nowrap">#${item.idTaiKhoan}</td>
                                <td>
                                    <div class="fw-semibold text-dark">
                                        <c:out value="${not empty nv ? nv.hoTen : (not empty kh ? kh.hoTen : item.username)}"/>
                                    </div>
                                    <div class="luna-user-meta">
                                        <span translate="no">@<c:out value="${item.username}"/></span>
                                        <c:if test="${not empty item.email}">
                                            &middot; <c:out value="${item.email}"/>
                                        </c:if>
                                    </div>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${item.idVaiTro == 1}">
                                            <span class="pcx-badge pcx-badge-info"><c:out value="${vt.moTa}"/></span>
                                        </c:when>
                                        <c:when test="${item.idVaiTro == 2}">
                                            <span class="pcx-badge pcx-badge-warning"><c:out value="${vt.moTa}"/></span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="pcx-badge pcx-badge-neutral"><c:out value="${vt.moTa}"/></span>
                                        </c:otherwise>
                                    </c:choose>
                                    <c:if test="${not empty nv && not empty nv.chucVu}">
                                        <div class="small text-muted mt-1"><c:out value="${nv.chucVu}"/></div>
                                    </c:if>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${item.trangThai == 'Hoạt động'}">
                                            <span class="pcx-badge pcx-badge-success">
                                                <i class="bi bi-check-circle" aria-hidden="true"></i>Hoạt động
                                            </span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="pcx-badge pcx-badge-danger">
                                                <i class="bi bi-lock" aria-hidden="true"></i>Bị khóa
                                            </span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="text-end">
                                    <div class="luna-action-group">
                                        <c:url var="editUrl" value="/manager/tai-khoan/edit">
                                            <c:param name="id" value="${item.idTaiKhoan}" />
                                            <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}" /></c:if>
                                            <c:if test="${not empty emailFilter}"><c:param name="email" value="${emailFilter}" /></c:if>
                                            <c:if test="${not empty vaiTroFilter}"><c:param name="vaiTro" value="${vaiTroFilter}" /></c:if>
                                            <c:if test="${not empty trangThaiFilter}"><c:param name="trangThai" value="${trangThaiFilter}" /></c:if>
                                            <c:param name="page" value="${currentPage}" />
                                        </c:url>
                                        <a href="${editUrl}" class="btn btn-pcx-outline luna-action-btn">Chọn</a>

                                        <form method="post" action="${base}/toggle-status" class="d-inline">
                                            <input type="hidden" name="idTaiKhoan" value="${item.idTaiKhoan}">
                                            <input type="hidden" name="filterKeyword" value="<c:out value='${keyword}'/>">
                                            <input type="hidden" name="filterEmail" value="<c:out value='${emailFilter}'/>">
                                            <input type="hidden" name="filterVaiTro" value="${vaiTroFilter}">
                                            <input type="hidden" name="filterTrangThai" value="<c:out value='${trangThaiFilter}'/>">
                                            <input type="hidden" name="page" value="${currentPage}">
                                            <button type="submit"
                                                    class="btn luna-action-btn ${item.trangThai == 'Hoạt động' ? 'btn-outline-danger' : 'btn-outline-success'}"
                                                    ${isSelf ? 'disabled title="Không thể tự khóa tài khoản đang đăng nhập"' : ''}>
                                                <i class="bi ${item.trangThai == 'Hoạt động' ? 'bi-lock' : 'bi-unlock'}" aria-hidden="true"></i>
                                                ${item.trangThai == 'Hoạt động' ? 'Khóa' : 'Mở'}
                                            </button>
                                        </form>

                                        <form method="post" action="${base}/reset-password" class="d-inline"
                                              data-email="<c:out value='${item.email}'/>"
                                              onsubmit="return confirm('Tạo mật khẩu ngẫu nhiên mới và gửi tới email ' + this.dataset.email + '?')">
                                            <input type="hidden" name="idTaiKhoan" value="${item.idTaiKhoan}">
                                            <input type="hidden" name="filterKeyword" value="<c:out value='${keyword}'/>">
                                            <input type="hidden" name="filterEmail" value="<c:out value='${emailFilter}'/>">
                                            <input type="hidden" name="filterVaiTro" value="${vaiTroFilter}">
                                            <input type="hidden" name="filterTrangThai" value="<c:out value='${trangThaiFilter}'/>">
                                            <input type="hidden" name="page" value="${currentPage}">
                                            <button type="submit" class="btn btn-pcx-dark luna-action-btn"
                                                    title="Tạo mật khẩu mới và gửi qua Email">
                                                <i class="bi bi-envelope-paper" aria-hidden="true"></i>Cấp MK
                                            </button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty items}">
                            <tr>
                                <td colspan="5" class="text-center text-muted py-5">
                                    <div class="mb-2">Không tìm thấy tài khoản nào phù hợp với điều kiện lọc.</div>
                                    <a href="${base}" class="btn btn-pcx-outline btn-sm">Xem tất cả tài khoản</a>
                                </td>
                            </tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>

                <!-- PHÂN TRANG 10 DÒNG/TRANG -->
                <c:if test="${totalPages > 1}">
                    <nav aria-label="Phân trang danh sách tài khoản" class="p-3 border-top">
                        <ul class="pcx-pagination">
                            <li class="page-item ${currentPage <= 1 ? 'disabled' : ''}">
                                <c:url var="prevUrl" value="/manager/tai-khoan">
                                    <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}" /></c:if>
                                    <c:if test="${not empty emailFilter}"><c:param name="email" value="${emailFilter}" /></c:if>
                                    <c:if test="${not empty vaiTroFilter}"><c:param name="vaiTro" value="${vaiTroFilter}" /></c:if>
                                    <c:if test="${not empty trangThaiFilter}"><c:param name="trangThai" value="${trangThaiFilter}" /></c:if>
                                    <c:param name="page" value="${currentPage - 1}" />
                                </c:url>
                                <a class="page-link" href="${prevUrl}" aria-label="Trang trước">
                                    <i class="bi bi-chevron-left" aria-hidden="true"></i>
                                </a>
                            </li>

                            <c:forEach var="p" begin="1" end="${totalPages}">
                                <c:url var="pageUrl" value="/manager/tai-khoan">
                                    <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}" /></c:if>
                                    <c:if test="${not empty emailFilter}"><c:param name="email" value="${emailFilter}" /></c:if>
                                    <c:if test="${not empty vaiTroFilter}"><c:param name="vaiTro" value="${vaiTroFilter}" /></c:if>
                                    <c:if test="${not empty trangThaiFilter}"><c:param name="trangThai" value="${trangThaiFilter}" /></c:if>
                                    <c:param name="page" value="${p}" />
                                </c:url>
                                <li class="page-item ${p == currentPage ? 'active' : ''}">
                                    <a class="page-link" href="${pageUrl}"${p == currentPage ? ' aria-current="page"' : ''}>${p}</a>
                                </li>
                            </c:forEach>

                            <li class="page-item ${currentPage >= totalPages ? 'disabled' : ''}">
                                <c:url var="nextUrl" value="/manager/tai-khoan">
                                    <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}" /></c:if>
                                    <c:if test="${not empty emailFilter}"><c:param name="email" value="${emailFilter}" /></c:if>
                                    <c:if test="${not empty vaiTroFilter}"><c:param name="vaiTro" value="${vaiTroFilter}" /></c:if>
                                    <c:if test="${not empty trangThaiFilter}"><c:param name="trangThai" value="${trangThaiFilter}" /></c:if>
                                    <c:param name="page" value="${currentPage + 1}" />
                                </c:url>
                                <a class="page-link" href="${nextUrl}" aria-label="Trang sau">
                                    <i class="bi bi-chevron-right" aria-hidden="true"></i>
                                </a>
                            </li>
                        </ul>
                    </nav>
                </c:if>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />
