<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Tài khoản cá nhân" scope="request" />
<c:set var="pageCss" value="kien-khachhang.css" scope="request" />
<fmt:setLocale value="vi_VN" scope="page" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />

<c:set var="displayName" value="${isStaffAccount ? nhanVien.hoTen : khachHang.hoTen}" />
<c:set var="phoneValue" value="${isStaffAccount ? nhanVien.sdt : khachHang.sdt}" />
<c:set var="roleLabel" value="${account.idVaiTro == 1 ? 'Quản trị viên' : (account.idVaiTro == 2 ? 'Nhân viên' : 'Khách hàng')}" />

<div class="container py-4 py-lg-5">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
        <div>
            <h1 class="h3 fw-semibold mb-1">Tài khoản cá nhân</h1>
            <p class="text-muted small mb-0">Quản lý thông tin hồ sơ và bảo mật tài khoản tại <span translate="no">LUNA</span></p>
        </div>
        <a href="${ctx}/home" class="btn btn-pcx-outline btn-sm">
            <i class="bi bi-arrow-left me-1" aria-hidden="true"></i>Trang chủ
        </a>
    </div>

    <c:if test="${not empty message}">
        <div class="alert alert-success d-flex align-items-center gap-2 py-2 rounded-3 mb-4" role="status" aria-live="polite">
            <i class="bi bi-check-circle" aria-hidden="true"></i>
            <div><c:out value="${message}"/></div>
        </div>
    </c:if>

    <div class="row g-4">
        <div class="col-lg-4">
            <div class="pcx-panel mb-4">
                <div class="p-4 text-center">
                    <div class="luna-avatar-circle mx-auto mb-3">
                        <i class="bi ${isStaffAccount ? 'bi-person-badge' : 'bi-person'}" aria-hidden="true"></i>
                    </div>
                    <h2 class="h5 fw-semibold mb-1">
                        <c:out value="${empty displayName ? account.username : displayName}"/>
                    </h2>
                    <div class="text-muted small mb-3">@<c:out value="${account.username}"/></div>
                    <div class="d-flex flex-wrap justify-content-center gap-2">
                        <span class="pcx-badge pcx-badge-info">
                            <i class="bi bi-shield-check" aria-hidden="true"></i>
                            <c:out value="${roleLabel}"/>
                        </span>
                        <span class="pcx-badge ${account.trangThai == 'Hoạt động' ? 'pcx-badge-success' : 'pcx-badge-danger'}">
                            <c:out value="${account.trangThai}"/>
                        </span>
                    </div>
                </div>
                <div class="border-top px-4 py-3 small">
                    <div class="d-flex justify-content-between py-1">
                        <span class="text-muted">Mã tài khoản</span>
                        <span class="fw-semibold text-dark luna-tabular">#${account.idTaiKhoan}</span>
                    </div>
                    <div class="d-flex justify-content-between py-1">
                        <span class="text-muted">Email</span>
                        <span class="fw-medium text-dark text-break text-end ms-2"><c:out value="${account.email}"/></span>
                    </div>
                    <c:if test="${isStaffAccount && not empty nhanVien}">
                        <div class="d-flex justify-content-between py-1">
                            <span class="text-muted">Chức vụ</span>
                            <span class="fw-medium text-dark"><c:out value="${nhanVien.chucVu}"/></span>
                        </div>
                    </c:if>
                </div>
            </div>

            <div class="pcx-panel">
                <div class="pcx-panel-header">Lối tắt tài khoản</div>
                <div class="list-group list-group-flush small">
                    <a href="${ctx}/account/dat-phong" class="list-group-item list-group-item-action d-flex align-items-center justify-content-between py-3 px-3">
                        <span><i class="bi bi-clock-history me-2 text-muted" aria-hidden="true"></i>Lịch sử đặt phòng</span>
                        <i class="bi bi-chevron-right text-muted" aria-hidden="true"></i>
                    </a>
                    <a href="${ctx}/account/thanh-toan" class="list-group-item list-group-item-action d-flex align-items-center justify-content-between py-3 px-3">
                        <span><i class="bi bi-credit-card me-2 text-muted" aria-hidden="true"></i>Thanh toán &amp; Biên lai</span>
                        <i class="bi bi-chevron-right text-muted" aria-hidden="true"></i>
                    </a>
                    <a href="${ctx}/account/danh-gia" class="list-group-item list-group-item-action d-flex align-items-center justify-content-between py-3 px-3">
                        <span><i class="bi bi-star me-2 text-muted" aria-hidden="true"></i>Đánh giá của tôi</span>
                        <i class="bi bi-chevron-right text-muted" aria-hidden="true"></i>
                    </a>
                </div>
            </div>
        </div>

        <div class="col-lg-8">
            <div class="pcx-panel mb-4">
                <div class="pcx-panel-header d-flex justify-content-between align-items-center">
                    <span><i class="bi bi-person-vcard me-2" aria-hidden="true"></i>Thông tin cá nhân</span>
                    <span class="pcx-badge pcx-badge-neutral">${isStaffAccount ? 'Hồ sơ nhân sự' : 'Hồ sơ khách hàng'}</span>
                </div>
                <div class="p-3 p-md-4">
                    <c:if test="${not empty error}">
                        <div class="alert alert-danger d-flex align-items-center gap-2 py-2 rounded-3 mb-3" role="alert" aria-live="polite">
                            <i class="bi bi-exclamation-circle" aria-hidden="true"></i>
                            <div><c:out value="${error}"/></div>
                        </div>
                    </c:if>

                    <form method="post" action="${ctx}/account/ho-so">
                        <input type="hidden" name="action" value="profile">
                        <div class="row g-3">
                            <div class="col-md-6">
                                <label for="username" class="form-label small fw-medium text-muted">Tên đăng nhập</label>
                                <input id="username" type="text" value="<c:out value='${account.username}'/>"
                                       class="form-control luna-readonly-input" readonly>
                            </div>
                            <div class="col-md-6">
                                <label for="vaiTro" class="form-label small fw-medium text-muted">Vai trò</label>
                                <input id="vaiTro" type="text" value="<c:out value='${roleLabel}'/>"
                                       class="form-control luna-readonly-input" readonly>
                            </div>

                            <div class="col-md-6">
                                <label for="hoTen" class="form-label small fw-medium text-muted">
                                    Họ và tên <span class="text-danger">*</span>
                                </label>
                                <input id="hoTen" name="hoTen" type="text"
                                       value="<c:out value='${displayName}'/>"
                                       class="form-control" maxlength="100"
                                       autocomplete="name" placeholder="Nhập họ và tên" required>
                            </div>
                            <div class="col-md-6">
                                <label for="email" class="form-label small fw-medium text-muted">
                                    Email <span class="text-danger">*</span>
                                </label>
                                <input id="email" name="email" type="email"
                                       value="<c:out value='${emailValue}'/>"
                                       class="form-control" maxlength="100"
                                       autocomplete="email" spellcheck="false" placeholder="tenban@gmail.com…" required>
                            </div>

                            <div class="col-md-6">
                                <label for="sdt" class="form-label small fw-medium text-muted">Số điện thoại</label>
                                <input id="sdt" name="sdt" type="tel"
                                       value="<c:out value='${phoneValue}'/>"
                                       class="form-control luna-tabular" maxlength="15"
                                       pattern="0[0-9]{9,10}" inputmode="numeric"
                                       title="Bắt đầu bằng 0 và gồm 10–11 chữ số"
                                       autocomplete="tel" placeholder="VD: 0901234567">
                            </div>

                            <c:choose>
                                <c:when test="${isStaffAccount}">
                                    <div class="col-md-6">
                                        <label for="chucVu" class="form-label small fw-medium text-muted">Chức vụ</label>
                                        <input id="chucVu" type="text"
                                               value="<c:out value='${nhanVien.chucVu}'/>"
                                               class="form-control luna-readonly-input" readonly>
                                    </div>
                                </c:when>
                                <c:otherwise>
                                    <div class="col-md-6">
                                        <label for="cccd" class="form-label small fw-medium text-muted">Số CCCD / CMND</label>
                                        <input id="cccd" name="cccd" type="text"
                                               value="<c:out value='${khachHang.cccd}'/>"
                                               class="form-control luna-tabular" maxlength="20"
                                               pattern="[0-9]{9,12}" inputmode="numeric" autocomplete="off"
                                               title="Gồm 9–12 chữ số"
                                               placeholder="VD: 079204001234…">
                                    </div>
                                    <div class="col-12">
                                        <label for="diaChi" class="form-label small fw-medium text-muted">Địa chỉ</label>
                                        <input id="diaChi" name="diaChi" type="text"
                                               value="<c:out value='${khachHang.diaChi}'/>"
                                               class="form-control" maxlength="200"
                                               autocomplete="street-address" placeholder="VD: Quận 12, TP. Hồ Chí Minh">
                                    </div>
                                </c:otherwise>
                            </c:choose>
                        </div>

                        <div class="d-flex justify-content-end mt-4">
                            <button type="submit" class="btn btn-pcx">
                                <i class="bi bi-check2 me-1" aria-hidden="true"></i>Lưu thay đổi
                            </button>
                        </div>
                    </form>
                </div>
            </div>

            <div class="pcx-panel">
                <div class="pcx-panel-header">
                    <i class="bi bi-key me-2" aria-hidden="true"></i>Đổi mật khẩu
                </div>
                <div class="p-3 p-md-4">
                    <c:if test="${not empty passwordError}">
                        <div class="alert alert-danger d-flex align-items-center gap-2 py-2 rounded-3 mb-3" role="alert" aria-live="polite">
                            <i class="bi bi-exclamation-circle" aria-hidden="true"></i>
                            <div><c:out value="${passwordError}"/></div>
                        </div>
                    </c:if>

                    <form method="post" action="${ctx}/account/ho-so">
                        <input type="hidden" name="action" value="password">
                        <div class="row g-3">
                            <div class="col-12">
                                <label for="matKhauCu" class="form-label small fw-medium text-muted">
                                    Mật khẩu hiện tại <span class="text-danger">*</span>
                                </label>
                                <div class="input-group">
                                    <input id="matKhauCu" name="matKhauCu" type="password"
                                           class="form-control" maxlength="100"
                                           autocomplete="current-password" placeholder="Nhập mật khẩu hiện tại" required>
                                    <button type="button" class="btn luna-pass-btn" data-toggle-pass="matKhauCu"
                                            aria-label="Hiện hoặc ẩn mật khẩu hiện tại">
                                        <i class="bi bi-eye" aria-hidden="true"></i>
                                    </button>
                                </div>
                            </div>
                            <div class="col-md-6">
                                <label for="matKhauMoi" class="form-label small fw-medium text-muted">
                                    Mật khẩu mới <span class="text-danger">*</span>
                                </label>
                                <div class="input-group">
                                    <input id="matKhauMoi" name="matKhauMoi" type="password"
                                           class="form-control" minlength="6" maxlength="100"
                                           autocomplete="new-password" placeholder="Tối thiểu 6 ký tự" required>
                                    <button type="button" class="btn luna-pass-btn" data-toggle-pass="matKhauMoi"
                                            aria-label="Hiện hoặc ẩn mật khẩu mới">
                                        <i class="bi bi-eye" aria-hidden="true"></i>
                                    </button>
                                </div>
                            </div>
                            <div class="col-md-6">
                                <label for="xacNhanMatKhau" class="form-label small fw-medium text-muted">
                                    Xác nhận mật khẩu mới <span class="text-danger">*</span>
                                </label>
                                <div class="input-group">
                                    <input id="xacNhanMatKhau" name="xacNhanMatKhau" type="password"
                                           class="form-control" minlength="6" maxlength="100"
                                           autocomplete="new-password" placeholder="Nhập lại mật khẩu mới" required>
                                    <button type="button" class="btn luna-pass-btn" data-toggle-pass="xacNhanMatKhau"
                                            aria-label="Hiện hoặc ẩn xác nhận mật khẩu mới">
                                        <i class="bi bi-eye" aria-hidden="true"></i>
                                    </button>
                                </div>
                            </div>
                        </div>

                        <div class="d-flex justify-content-end mt-4">
                            <button type="submit" class="btn btn-pcx-primary">
                                <i class="bi bi-shield-lock me-1" aria-hidden="true"></i>Cập nhật mật khẩu
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</div>

<script>
document.querySelectorAll('[data-toggle-pass]').forEach(function(btn) {
    btn.addEventListener('click', function() {
        var input = document.getElementById(btn.getAttribute('data-toggle-pass'));
        var icon = btn.querySelector('i');
        if (!input) return;
        var show = input.type === 'password';
        input.type = show ? 'text' : 'password';
        icon.className = show ? 'bi bi-eye-slash' : 'bi bi-eye';
    });
});
</script>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />