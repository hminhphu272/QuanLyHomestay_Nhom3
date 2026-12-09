<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="Quên mật khẩu" scope="request" />
<c:set var="pageCss" value="kien-khachhang.css" scope="request" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />

<div class="container py-5">
    <div class="row justify-content-center">
        <div class="col-md-7 col-lg-5 col-xl-4">
            <div class="pcx-panel">
                <div class="luna-auth-header">
                    <img src="${ctx}/images/logo.jpg" alt="Logo LUNA Homestay" width="56" height="56"
                         fetchpriority="high" class="luna-logo-img mb-3">
                    <h1 class="h4 fw-semibold mb-1">Quên mật khẩu</h1>
                    <p class="small mb-0" style="color: rgba(250, 247, 242, 0.78);">
                        Nhận mật khẩu mới qua Email đã đăng ký
                    </p>
                </div>

                <div class="p-4">
                    <c:if test="${not empty error}">
                        <div class="alert alert-danger d-flex align-items-center gap-2 py-2 small rounded-3" role="alert" aria-live="polite">
                            <i class="bi bi-x-circle" aria-hidden="true"></i>
                            <div><c:out value="${error}" /></div>
                        </div>
                    </c:if>

                    <p class="small text-muted mb-3">
                        Nhập Email hoặc tên đăng nhập của bạn. Hệ thống sẽ gửi một mật khẩu tạm thời qua hộp thư để bạn đăng nhập lại.
                    </p>

                    <form method="post" action="${ctx}/forgot-password">
                        <div class="mb-4">
                            <label for="forgotLogin" class="form-label fw-medium small text-muted">Email hoặc tên đăng nhập</label>
                            <input id="forgotLogin" type="text" name="login" value="<c:out value='${login}'/>"
                                   class="form-control" autocomplete="username" spellcheck="false"
                                   placeholder="Nhập email hoặc tên đăng nhập" required>
                        </div>
                        <button type="submit" class="btn btn-pcx w-100 py-2">
                            <i class="bi bi-envelope me-1" aria-hidden="true"></i>Gửi mật khẩu mới qua Email
                        </button>
                    </form>

                    <div class="text-center mt-4 pt-3 border-top small text-muted">
                        <div>
                            Đã nhớ mật khẩu?
                            <a href="${ctx}/login" class="luna-link">Quay lại đăng nhập</a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />
