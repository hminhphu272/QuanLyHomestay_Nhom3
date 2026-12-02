<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="Đăng nhập" scope="request" />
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
                                   placeholder="VD: khach01 hoặc email@domain.com…" required>
                        </div>
                        <div class="mb-4">
                            <label for="passwordInput" class="form-label fw-medium small text-muted">Mật khẩu</label>
                            <input id="passwordInput" type="password" name="password" class="form-control"
                                   autocomplete="current-password" placeholder="Nhập mật khẩu…" required>
                        </div>
                        <button id="lunaLoginBtn" type="submit" class="btn btn-pcx w-100 py-2">Đăng nhập vào tài khoản</button>
                    </form>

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
    var form = document.getElementById('lunaLoginForm');
    var btn = document.getElementById('lunaLoginBtn');
    if (form && btn) {
        form.addEventListener('submit', function () {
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
