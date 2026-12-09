<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="Đăng nhập" scope="request" />
<c:set var="pageCss" value="kien-khachhang.css" scope="request" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />

<div class="container py-5">
    <div class="row justify-content-center">
        <div class="col-md-7 col-lg-5 col-xl-4">
            <div class="pcx-panel">
                <div class="luna-auth-header">
                    <img src="${ctx}/images/logo.jpg" alt="Logo LUNA Homestay" width="56" height="56"
                         fetchpriority="high" class="luna-logo-img mb-3">
                    <h1 class="h4 fw-semibold mb-1">Đăng nhập</h1>
                    <p class="small mb-0" style="color: rgba(250, 247, 242, 0.78);">
                        Chào mừng bạn trở lại <span translate="no">LUNA</span> Homestay
                    </p>
                </div>

                <div class="p-4">
                    <c:if test="${not empty message}">
                        <div class="alert alert-warning d-flex align-items-center gap-2 py-2 small rounded-3" role="status" aria-live="polite">
                            <i class="bi bi-exclamation-circle" aria-hidden="true"></i>
                            <div><c:out value="${message}" /></div>
                        </div>
                    </c:if>

                    <c:if test="${not empty error}">
                        <div class="alert alert-danger d-flex align-items-center gap-2 py-2 small rounded-3" role="alert" aria-live="polite">
                            <i class="bi bi-x-circle" aria-hidden="true"></i>
                            <div><c:out value="${error}" /></div>
                        </div>
                    </c:if>

                    <form id="lunaLoginForm" method="post" action="${ctx}/login">
                        <div class="mb-3">
                            <label for="loginInput" class="form-label fw-medium small text-muted">Email hoặc tên đăng nhập</label>
                            <input id="loginInput" type="text" name="login" value="<c:out value='${login}'/>"
                                   class="form-control" autocomplete="username" spellcheck="false"
                                   placeholder="Nhập email hoặc tên đăng nhập" required>
                        </div>
                        <div class="mb-4">
                            <div class="d-flex justify-content-between align-items-center mb-1">
                                <label for="passwordInput" class="form-label fw-medium small text-muted mb-0">Mật khẩu</label>
                                <a href="${ctx}/forgot-password" class="luna-link small">Quên mật khẩu?</a>
                            </div>
                            <div class="input-group">
                                <input id="passwordInput" type="password" name="password" class="form-control"
                                       autocomplete="current-password" placeholder="Nhập mật khẩu" required>
                                <button type="button" class="btn luna-pass-btn" data-toggle-pass="passwordInput"
                                        aria-label="Hiện hoặc ẩn mật khẩu">
                                    <i class="bi bi-eye" aria-hidden="true"></i>
                                </button>
                            </div>
                        </div>
                        <button id="lunaLoginBtn" type="submit" class="btn btn-pcx w-100 py-2">Đăng nhập vào tài khoản</button>
                    </form>

                    <div class="luna-oauth-divider">Hoặc tiếp tục bằng</div>

                    <div class="d-grid gap-2">
                        <a href="${ctx}/oauth/google?from=login" class="btn-oauth btn-oauth-google">
                            <svg width="18" height="18" viewBox="0 0 24 24" aria-hidden="true">
                                <path fill="#4285F4" d="M23.49 12.27c0-.79-.07-1.54-.2-2.27H12v4.51h6.47c-.29 1.48-1.14 2.73-2.4 3.58v3h3.86c2.26-2.09 3.56-5.17 3.56-8.82z"/>
                                <path fill="#34A853" d="M12 24c3.24 0 5.95-1.08 7.93-2.91l-3.86-3c-1.08.72-2.45 1.16-4.07 1.16-3.13 0-5.78-2.11-6.73-4.96H1.29v3.09C3.26 21.3 7.31 24 12 24z"/>
                                <path fill="#FBBC05" d="M5.27 14.29c-.25-.72-.38-1.49-.38-2.29s.14-1.57.38-2.29V6.62H1.29C.47 8.24 0 10.06 0 12s.47 3.76 1.29 5.38l3.98-3.09z"/>
                                <path fill="#EA4335" d="M12 4.75c1.77 0 3.35.61 4.6 1.8l3.42-3.42C17.95 1.19 15.24 0 12 0 7.31 0 3.26 2.7 1.29 6.62l3.98 3.09c.95-2.85 3.6-4.96 6.73-4.96z"/>
                            </svg>
                            <span>Tiếp tục với Google</span>
                        </a>

                        <a href="${ctx}/oauth/github?from=login" class="btn-oauth btn-oauth-github">
                            <svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
                                <path d="M12 .5C5.65.5.5 5.65.5 12c0 5.08 3.29 9.39 7.86 10.91.58.11.79-.25.79-.56 0-.28-.01-1.02-.02-2-3.2.7-3.88-1.54-3.88-1.54-.52-1.33-1.28-1.69-1.28-1.69-1.05-.72.08-.7.08-.7 1.16.08 1.77 1.19 1.77 1.19 1.03 1.76 2.7 1.25 3.36.96.1-.75.4-1.25.73-1.54-2.55-.29-5.24-1.28-5.24-5.68 0-1.25.45-2.28 1.18-3.08-.12-.29-.51-1.46.11-3.04 0 0 .97-.31 3.17 1.18a11.03 11.03 0 0 1 5.77 0c2.2-1.49 3.16-1.18 3.16-1.18.63 1.58.24 2.75.12 3.04.74.8 1.18 1.83 1.18 3.08 0 4.41-2.69 5.38-5.26 5.67.41.36.78 1.06.78 2.14 0 1.55-.01 2.8-.01 3.18 0 .31.21.67.8.56A11.51 11.51 0 0 0 23.5 12C23.5 5.65 18.35.5 12 .5z"/>
                            </svg>
                            <span>Tiếp tục với GitHub</span>
                        </a>
                    </div>

                    <div class="text-center mt-4 pt-3 border-top small text-muted">
                        <div>
                            Chưa có tài khoản?
                            <a href="${ctx}/register" class="luna-link">Đăng ký ngay</a>
                        </div>
                        <div class="mt-2">
                            Cần hỗ trợ? Gọi lễ tân <a href="tel:0902845758" class="fw-semibold text-dark luna-tabular">0902 845 758</a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>
<script>
document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('[data-toggle-pass]').forEach(function (toggleBtn) {
        toggleBtn.addEventListener('click', function () {
            var input = document.getElementById(toggleBtn.getAttribute('data-toggle-pass'));
            var icon = toggleBtn.querySelector('i');
            if (!input) return;
            var show = input.type === 'password';
            input.type = show ? 'text' : 'password';
            if (icon) icon.className = show ? 'bi bi-eye-slash' : 'bi bi-eye';
        });
    });
    var form = document.getElementById('lunaLoginForm');
    var btn = document.getElementById('lunaLoginBtn');
    if (form && btn) {
        form.addEventListener('submit', function () {
            if (!form.checkValidity()) return;
            btn.disabled = true;
            btn.textContent = 'Đang đăng nhập…';
        });
    }
    <c:if test="${not empty error}">
    var loginInput = document.getElementById('loginInput');
    if (loginInput) loginInput.focus();
    </c:if>
});
</script>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />
