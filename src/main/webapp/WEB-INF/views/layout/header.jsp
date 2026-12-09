<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" scope="request" />
<c:set var="user" value="${sessionScope.currentUser}" />
<c:set var="reqPath" value="${not empty requestScope['jakarta.servlet.forward.servlet_path'] ? requestScope['jakarta.servlet.forward.servlet_path'] : pageContext.request.servletPath}" />
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="theme-color" content="#111517">
    <title>${empty pageTitle ? 'LUNA Homestay' : pageTitle} | LUNA Homestay</title>
    <link rel="icon" type="image/png" sizes="64x64" href="${ctx}/images/favicon.png?v=1">
    <link rel="shortcut icon" href="${ctx}/images/favicon.png?v=1">
    <link rel="apple-touch-icon" href="${ctx}/images/logo.jpg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link rel="preconnect" href="https://cdn.jsdelivr.net" crossorigin>
    <link rel="preconnect" href="https://images.unsplash.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;500;600;700&family=Lora:ital,wght@0,500;0,600;0,700;1,500&display=swap" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${ctx}/css/style.css?v=10" rel="stylesheet">
    <c:if test="${not empty pageCss}">
        <link href="${ctx}/css/${pageCss}" rel="stylesheet">
    </c:if>
</head>
<body class="d-flex flex-column min-vh-100">
<a class="visually-hidden-focusable luna-skip-link" href="#main-content">Chuyển đến nội dung chính</a>

<nav id="lunaNavbar" class="navbar navbar-expand-lg navbar-dark pcx-navbar sticky-top">
    <div class="container">
        <a class="navbar-brand pcx-brand me-lg-4" href="${ctx}/home">
            <img src="${ctx}/images/logo.jpg" alt="Logo LUNA Homestay" width="38" height="38"
                 fetchpriority="high" class="luna-logo-img">
            <span class="luna-brand-wordmark" translate="no">LUNA</span>
        </a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#mainNav"
                aria-controls="mainNav" aria-expanded="false" aria-label="Mở menu điều hướng">
            <span class="navbar-toggler-icon"></span>
        </button>

        <div class="collapse navbar-collapse" id="mainNav">
            <ul class="navbar-nav me-auto gap-lg-1">
                <li class="nav-item">
                    <a class="nav-link ${pageTitle == 'Trang chủ' ? 'active' : ''}"
                       href="${ctx}/home"${pageTitle == 'Trang chủ' ? ' aria-current="page"' : ''}>Trang chủ</a>
                </li>
                <li class="nav-item dropdown">
                    <button type="button" class="nav-link dropdown-toggle ${fn:startsWith(reqPath, '/phong') ? 'active' : ''}" data-bs-toggle="dropdown" aria-expanded="false">
                        Phòng nghỉ
                    </button>
                    <ul class="dropdown-menu pcx-dropdown-menu">
                        <li><a class="dropdown-item" href="${ctx}/phong"><i class="bi bi-calendar-range me-2 text-muted" aria-hidden="true"></i>Xem &amp; Tìm phòng</a></li>
                        <li><a class="dropdown-item" href="${ctx}/home#room-showcase"><i class="bi bi-grid me-2 text-muted" aria-hidden="true"></i>Hạng phòng nổi bật</a></li>
                    </ul>
                </li>
                <li class="nav-item">
                    <a class="nav-link" href="${ctx}/home#story">Trải nghiệm</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link" href="${ctx}/home#reviews">Đánh giá</a>
                </li>

                <c:if test="${not empty user && (user.idVaiTro == 1 || user.idVaiTro == 2)}">
                    <li class="nav-item dropdown">
                        <button type="button" class="nav-link dropdown-toggle ${fn:startsWith(reqPath, '/staff/') ? 'active' : ''}" data-bs-toggle="dropdown" aria-expanded="false">
                            Lễ tân
                        </button>
                        <ul class="dropdown-menu pcx-dropdown-menu">
                            <li><a class="dropdown-item" href="${ctx}/staff/tinh-trang-phong"><i class="bi bi-grid-3x3-gap me-2 text-muted" aria-hidden="true"></i>Tình trạng phòng</a></li>
                            <li><a class="dropdown-item" href="${ctx}/staff/dat-phong"><i class="bi bi-calendar-check me-2 text-muted" aria-hidden="true"></i>Đặt phòng &amp; Check-in/out</a></li>
                            <li><a class="dropdown-item" href="${ctx}/staff/dich-vu"><i class="bi bi-cup-hot me-2 text-muted" aria-hidden="true"></i>Dịch vụ phát sinh</a></li>
                            <li><a class="dropdown-item" href="${ctx}/staff/hoa-don"><i class="bi bi-receipt me-2 text-muted" aria-hidden="true"></i>Hóa đơn &amp; Thu tiền</a></li>
                        </ul>
                    </li>
                </c:if>

                <c:if test="${not empty user && user.idVaiTro == 1}">
                    <li class="nav-item dropdown">
                        <button type="button" class="nav-link dropdown-toggle ${fn:startsWith(reqPath, '/manager/') ? 'active' : ''}" data-bs-toggle="dropdown" aria-expanded="false">
                            Quản trị
                        </button>
                        <ul class="dropdown-menu pcx-dropdown-menu">
                            <li><a class="dropdown-item" href="${ctx}/manager/dashboard"><i class="bi bi-speedometer2 me-2 text-muted" aria-hidden="true"></i>Tổng quan</a></li>
                            <li><a class="dropdown-item" href="${ctx}/manager/loai-phong"><i class="bi bi-layers me-2 text-muted" aria-hidden="true"></i>Quản lý loại phòng</a></li>
                            <li><a class="dropdown-item" href="${ctx}/manager/phong"><i class="bi bi-door-open me-2 text-muted" aria-hidden="true"></i>Quản lý phòng</a></li>
                            <li><a class="dropdown-item" href="${ctx}/manager/dich-vu"><i class="bi bi-bag-check me-2 text-muted" aria-hidden="true"></i>Quản lý dịch vụ</a></li>
                            <li><a class="dropdown-item" href="${ctx}/manager/tai-khoan"><i class="bi bi-people me-2 text-muted" aria-hidden="true"></i>Tài khoản &amp; Nhân viên</a></li>
                            <li><a class="dropdown-item" href="${ctx}/manager/thong-ke"><i class="bi bi-bar-chart-line me-2 text-muted" aria-hidden="true"></i>Thống kê doanh thu</a></li>
                        </ul>
                    </li>
                </c:if>
            </ul>

            <div class="d-flex align-items-center gap-2 mt-3 mt-lg-0">
                <c:choose>
                    <c:when test="${empty user}">
                        <div class="d-flex align-items-center gap-2">
                            <a class="btn btn-pcx-outline btn-sm px-3" href="${ctx}/login">Đăng nhập</a>
                            <a class="btn btn-pcx btn-sm px-3" href="${ctx}/register">Đăng ký</a>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="dropdown">
                            <button type="button" class="btn btn-pcx-outline btn-sm dropdown-toggle d-inline-flex align-items-center gap-2"
                                    data-bs-toggle="dropdown" aria-expanded="false">
                                <i class="bi bi-person" aria-hidden="true"></i>
                                <span><c:out value="${user.username}"/></span>
                            </button>
                            <ul class="dropdown-menu dropdown-menu-end pcx-dropdown-menu">
                                <li class="px-3 py-2 border-bottom mb-1">
                                    <div class="fw-semibold small text-dark"><c:out value="${user.username}"/></div>
                                    <div class="text-muted" style="font-size: 0.75rem;">
                                        ${user.idVaiTro == 1 ? 'Quản trị viên' : (user.idVaiTro == 2 ? 'Nhân viên' : 'Khách hàng')}
                                    </div>
                                </li>
                                <li><a class="dropdown-item" href="${ctx}/account/ho-so"><i class="bi bi-person-vcard me-2 text-muted" aria-hidden="true"></i>Tài khoản cá nhân</a></li>
                                <c:if test="${user.idVaiTro == 3}">
                                    <li><a class="dropdown-item" href="${ctx}/account/dat-phong"><i class="bi bi-clock-history me-2 text-muted" aria-hidden="true"></i>Lịch sử đặt phòng</a></li>
                                    <li><a class="dropdown-item" href="${ctx}/account/thanh-toan"><i class="bi bi-credit-card me-2 text-muted" aria-hidden="true"></i>Thanh toán &amp; Biên lai</a></li>
                                    <li><a class="dropdown-item" href="${ctx}/account/danh-gia"><i class="bi bi-star me-2 text-muted" aria-hidden="true"></i>Đánh giá của tôi</a></li>
                                </c:if>
                                <li><hr class="dropdown-divider my-1"></li>
                                <li><a class="dropdown-item text-danger" href="${ctx}/logout"><i class="bi bi-box-arrow-right me-2" aria-hidden="true"></i>Đăng xuất</a></li>
                            </ul>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
    <div class="luna-scroll-progress" id="lunaScrollProgress" aria-hidden="true"></div>
</nav>
<main id="main-content" class="flex-grow-1">
