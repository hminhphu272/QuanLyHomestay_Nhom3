<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Đăng ký tài khoản" scope="request" />
<c:set var="pageCss" value="kien-khachhang.css" scope="request" />
<fmt:setLocale value="vi_VN" scope="page" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />

<div class="container py-4 py-lg-5">
    <div class="row justify-content-center">
        <div class="col-md-10 col-lg-7 col-xl-6">
            <div class="pcx-panel">
                <div class="luna-auth-header">
                    <img src="${ctx}/images/logo.jpg" alt="Logo LUNA Homestay" width="54" height="54"
                         class="luna-logo-img mb-2">
                    <h1 class="h3 fw-semibold mb-1">Đăng ký</h1>
                    <p class="small mb-0 opacity-75">Tạo tài khoản khách hàng <span translate="no">LUNA Homestay</span></p>
                </div>

                <div class="p-4 p-md-5">
                    <c:if test="${not empty message}">
                        <div class="alert alert-success d-flex align-items-center gap-2 py-2 rounded-3 mb-3" role="status" aria-live="polite">
                            <i class="bi bi-check-circle" aria-hidden="true"></i>
                            <div><c:out value="${message}"/></div>
                        </div>
                    </c:if>
                    <c:if test="${not empty error}">
                        <div class="alert alert-danger d-flex align-items-center gap-2 py-2 rounded-3 mb-3" role="alert" aria-live="polite">
                            <i class="bi bi-exclamation-circle" aria-hidden="true"></i>
                            <div><c:out value="${error}"/></div>
                        </div>
                    </c:if>

                    <form id="lunaRegisterForm" method="post" action="${ctx}/register">
                        <div class="row g-3">
                            <div class="col-md-6">
                                <label for="hoTen" class="form-label small fw-medium text-dark">
                                    Họ và tên <span class="text-danger">*</span>
                                </label>
                                <input id="hoTen" name="hoTen" type="text"
                                       value="<c:out value='${hoTen}'/>"
                                       class="form-control" maxlength="100"
                                       autocomplete="name" placeholder="Nhập họ và tên" required>
                            </div>

                            <div class="col-md-6">
                                <label for="sdt" class="form-label small fw-medium text-dark">
                                    Số điện thoại <span class="text-danger">*</span>
                                </label>
                                <input id="sdt" name="sdt" type="tel"
                                       value="<c:out value='${sdt}'/>"
                                       class="form-control luna-tabular" maxlength="15"
                                       pattern="0[0-9]{9,10}" inputmode="numeric"
                                       title="Bắt đầu bằng 0 và gồm 10–11 chữ số"
                                       autocomplete="tel" placeholder="Nhập số điện thoại" required>
                            </div>

                            <div class="col-md-6">
                                <label for="email" class="form-label small fw-medium text-dark">
                                    Email <span class="text-danger">*</span>
                                </label>
                                <input id="email" name="email" type="email"
                                       value="<c:out value='${email}'/>"
                                       class="form-control" maxlength="100"
                                       autocomplete="email" spellcheck="false" placeholder="Nhập địa chỉ email" required>
                            </div>

                            <div class="col-md-6">
                                <label for="username" class="form-label small fw-medium text-dark">
                                    Tên đăng nhập <span class="text-danger">*</span>
                                </label>
                                <input id="username" name="username" type="text"
                                       value="<c:out value='${username}'/>"
                                       class="form-control" minlength="3" maxlength="50"
                                       pattern="[A-Za-z0-9._-]{3,50}"
                                       title="Từ 3–50 ký tự gồm chữ không dấu, số hoặc . _ -"
                                       autocomplete="username" spellcheck="false" placeholder="Nhập tên đăng nhập" required>
                                <div class="form-text">3–50 ký tự, không dấu (chữ, số, . _ -)</div>
                            </div>

                            <div class="col-md-6">
                                <label for="password" class="form-label small fw-medium text-dark">
                                    Mật khẩu <span class="text-danger">*</span>
                                </label>
                                <div class="input-group">
                                    <input id="password" name="password" type="password"
                                           class="form-control" minlength="6" maxlength="100"
                                           autocomplete="new-password" placeholder="Tối thiểu 6 ký tự" required>
                                    <button type="button" class="btn luna-pass-btn" data-toggle-pass="password"
                                            aria-label="Hiện hoặc ẩn mật khẩu">
                                        <i class="bi bi-eye" aria-hidden="true"></i>
                                    </button>
                                </div>
                            </div>

                            <div class="col-md-6">
                                <label for="confirmPassword" class="form-label small fw-medium text-dark">
                                    Xác nhận mật khẩu <span class="text-danger">*</span>
                                </label>
                                <div class="input-group">
                                    <input id="confirmPassword" name="confirmPassword" type="password"
                                           class="form-control" minlength="6" maxlength="100"
                                           autocomplete="new-password" placeholder="Nhập lại mật khẩu" required>
                                    <button type="button" class="btn luna-pass-btn" data-toggle-pass="confirmPassword"
                                            aria-label="Hiện hoặc ẩn mật khẩu xác nhận">
                                        <i class="bi bi-eye" aria-hidden="true"></i>
                                    </button>
                                </div>
                            </div>
                        </div>

                        <details class="luna-optional-box mt-3" ${(not empty cccd || not empty diaChi) ? 'open' : ''}>
                            <summary class="luna-optional-summary">
                                <span><i class="bi bi-card-text me-2" aria-hidden="true"></i>Thông tin bổ sung (không bắt buộc)</span>
                                <i class="bi bi-chevron-down luna-optional-chevron" aria-hidden="true"></i>
                            </summary>
                            <div class="row g-3 mt-1 pt-2 border-top">
                                <div class="col-md-6">
                                    <label for="cccd" class="form-label small fw-medium text-dark">Số CCCD / CMND</label>
                                    <input id="cccd" name="cccd" type="text"
                                           value="<c:out value='${cccd}'/>"
                                           class="form-control luna-tabular" maxlength="12"
                                           pattern="[0-9]{9,12}" inputmode="numeric" autocomplete="off"
                                           title="Gồm 9–12 chữ số" placeholder="Nhập số CCCD / CMND">
                                </div>

                                <div class="col-md-6">
                                    <label for="diaChi" class="form-label small fw-medium text-dark">Địa chỉ</label>
                                    <input id="diaChi" name="diaChi" type="text"
                                           value="<c:out value='${diaChi}'/>"
                                           class="form-control" maxlength="200"
                                           autocomplete="street-address" placeholder="Nhập địa chỉ liên hệ">
                                </div>
                            </div>
                        </details>

                        <div class="d-grid mt-4">
                            <button id="lunaRegisterBtn" type="submit" class="btn btn-pcx py-2">
                                Đăng ký tài khoản
                            </button>
                        </div>
                    </form>

                    <div class="luna-oauth-divider">Hoặc tiếp tục bằng</div>

                    <div class="d-grid gap-2">
                        <a href="${ctx}/oauth/google?from=register" class="btn-oauth btn-oauth-google">
                            <svg width="18" height="18" viewBox="0 0 24 24" aria-hidden="true">
                                <path fill="#4285F4" d="M23.49 12.27c0-.79-.07-1.54-.2-2.27H12v4.51h6.47c-.29 1.48-1.14 2.73-2.4 3.58v3h3.86c2.26-2.09 3.56-5.17 3.56-8.82z"/>
                                <path fill="#34A853" d="M12 24c3.24 0 5.95-1.08 7.93-2.91l-3.86-3c-1.08.72-2.45 1.16-4.07 1.16-3.13 0-5.78-2.11-6.73-4.96H1.29v3.09C3.26 21.3 7.31 24 12 24z"/>
                                <path fill="#FBBC05" d="M5.27 14.29c-.25-.72-.38-1.49-.38-2.29s.14-1.57.38-2.29V6.62H1.29C.47 8.24 0 10.06 0 12s.47 3.76 1.29 5.38l3.98-3.09z"/>
                                <path fill="#EA4335" d="M12 4.75c1.77 0 3.35.61 4.6 1.8l3.42-3.42C17.95 1.19 15.24 0 12 0 7.31 0 3.26 2.7 1.29 6.62l3.98 3.09c.95-2.85 3.6-4.96 6.73-4.96z"/>
                            </svg>
                            <span>Tiếp tục với Google</span>
                        </a>

                        <a href="${ctx}/oauth/github?from=register" class="btn-oauth btn-oauth-github">
                            <svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
                                <path d="M12 .5C5.65.5.5 5.65.5 12c0 5.08 3.29 9.39 7.86 10.91.58.11.79-.25.79-.56 0-.28-.01-1.02-.02-2-3.2.7-3.88-1.54-3.88-1.54-.52-1.33-1.28-1.69-1.28-1.69-1.05-.72.08-.7.08-.7 1.16.08 1.77 1.19 1.77 1.19 1.03 1.76 2.7 1.25 3.36.96.1-.75.4-1.25.73-1.54-2.55-.29-5.24-1.28-5.24-5.68 0-1.25.45-2.28 1.18-3.08-.12-.29-.51-1.46.11-3.04 0 0 .97-.31 3.17 1.18a11.03 11.03 0 0 1 5.77 0c2.2-1.49 3.16-1.18 3.16-1.18.63 1.58.24 2.75.12 3.04.74.8 1.18 1.83 1.18 3.08 0 4.41-2.69 5.38-5.26 5.67.41.36.78 1.06.78 2.14 0 1.55-.01 2.8-.01 3.18 0 .31.21.67.8.56A11.51 11.51 0 0 0 23.5 12C23.5 5.65 18.35.5 12 .5z"/>
                            </svg>
                            <span>Tiếp tục với GitHub</span>
                        </a>
                    </div>

                    <hr class="my-4">
                    <div class="text-center small text-muted">
                        Đã có tài khoản?
                        <a href="${ctx}/login" class="luna-link">Đăng nhập ngay</a>
                    </div>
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
(function() {
    var form = document.getElementById('lunaRegisterForm');
    var regBtn = document.getElementById('lunaRegisterBtn');
    var passInput = document.getElementById('password');
    var confirmInput = document.getElementById('confirmPassword');

    function syncConfirmValidity() {
        if (!passInput || !confirmInput) return;
        if (confirmInput.value && confirmInput.value !== passInput.value) {
            confirmInput.setCustomValidity('Mật khẩu xác nhận không khớp!');
        } else {
            confirmInput.setCustomValidity('');
        }
    }

    if (passInput && confirmInput) {
        passInput.addEventListener('input', syncConfirmValidity);
        confirmInput.addEventListener('input', syncConfirmValidity);
    }
    if (form && regBtn) {
        form.addEventListener('submit', function() {
            syncConfirmValidity();
            if (!form.checkValidity()) return;
            regBtn.disabled = true;
            regBtn.textContent = 'Đang đăng ký…';
        });
    }
})();
</script>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />