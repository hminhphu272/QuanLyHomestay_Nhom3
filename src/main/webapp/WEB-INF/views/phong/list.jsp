<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Tìm phòng" scope="request" />
<fmt:setLocale value="vi_VN" scope="page" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />

<section class="container py-4 py-lg-5">
    <div class="mb-4">
        <p class="text-uppercase small fw-semibold text-muted mb-1">LUNA Homestay</p>
        <h1 class="pcx-section-title mb-2">Tìm phòng nghỉ phù hợp</h1>
        <p class="text-muted mb-0">Chọn ngày lưu trú và hạng phòng để xem những phòng còn trống.</p>
    </div>

    <c:if test="${not empty errorMessage}">
        <div class="alert alert-warning" role="alert"><c:out value="${errorMessage}"/></div>
    </c:if>

    <form action="${ctx}/phong" method="get" class="pcx-panel p-3 p-md-4 mb-4">
        <div class="row g-3 align-items-end">
            <div class="col-md-4">
                <label for="loai" class="form-label">Hạng phòng</label>
                <select id="loai" name="loai" class="form-select">
                    <option value="">Tất cả hạng phòng</option>
                    <c:forEach var="type" items="${roomTypes}">
                        <option value="${type.idLoaiPhong}" ${selectedLoai == type.idLoaiPhong ? 'selected' : ''}>
                            <c:out value="${type.tenLoai}"/> · <fmt:formatNumber value="${type.gia}" pattern="#,###"/>₫/đêm
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-sm-6 col-md-3">
                <label for="ngayCheckin" class="form-label">Ngày nhận phòng</label>
                <input id="ngayCheckin" name="ngayCheckin" type="date" class="form-control"
                       min="<c:out value='${today}'/>" value="<c:out value='${ngayCheckin}'/>" autocomplete="off">
            </div>
            <div class="col-sm-6 col-md-3">
                <label for="ngayCheckout" class="form-label">Ngày trả phòng</label>
                <input id="ngayCheckout" name="ngayCheckout" type="date" class="form-control"
                       min="<c:out value='${today}'/>" value="<c:out value='${ngayCheckout}'/>" autocomplete="off">
            </div>
            <div class="col-md-2 d-grid">
                <button type="submit" class="btn btn-pcx-primary">
                    <i class="bi bi-search me-1" aria-hidden="true"></i>Tìm phòng
                </button>
            </div>
        </div>
    </form>

    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
        <h2 class="h5 fw-semibold mb-0">Danh sách phòng</h2>
        <span class="pcx-badge pcx-badge-neutral"><span class="luna-tabular">${rooms.size()}</span>&nbsp;phòng phù hợp</span>
    </div>

    <c:choose>
        <c:when test="${empty rooms}">
            <div class="pcx-panel p-5 text-center">
                <i class="bi bi-search fs-1 text-muted" aria-hidden="true"></i>
                <h2 class="h5 fw-semibold mt-3">Chưa tìm thấy phòng phù hợp</h2>
                <p class="text-muted mb-0">Thử chọn hạng phòng khác hoặc thay đổi ngày lưu trú.</p>
            </div>
        </c:when>
        <c:otherwise>
            <div class="row row-cols-1 row-cols-md-2 row-cols-xl-3 g-4">
                <c:forEach var="room" items="${rooms}">
                    <c:url var="detailUrl" value="/phong">
                        <c:param name="id" value="${room.idPhong}"/>
                        <c:if test="${not empty ngayCheckin}"><c:param name="ngayCheckin" value="${ngayCheckin}"/></c:if>
                        <c:if test="${not empty ngayCheckout}"><c:param name="ngayCheckout" value="${ngayCheckout}"/></c:if>
                    </c:url>
                    <c:set var="roomImage" value="${empty room.hinhAnh || room.hinhAnh == 'no-image.svg' ? 'no-image.svg?v=5' : room.hinhAnh}" />
                    <div class="col">
                        <article class="pcx-card h-100 d-flex flex-column">
                            <div class="pcx-card-img-wrap">
                                <img src="${ctx}/images/<c:out value='${roomImage}'/>"
                                     onerror="this.onerror=null;this.src='${ctx}/images/no-image.svg?v=5'"
                                     width="600" height="390" loading="lazy" class="pcx-card-img"
                                     alt="Phòng <c:out value='${room.soPhong}'/>">
                                <span class="pcx-code-badge">#<c:out value="${room.soPhong}"/></span>
                                <c:choose>
                                    <c:when test="${datesValid && room.trangThai == 'Trống'}">
                                        <span class="pcx-status-badge pcx-status-available">Có thể đặt</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="pcx-status-badge ${room.trangThai == 'Trống' ? 'pcx-status-available' : 'pcx-status-busy'}">
                                            <c:out value="${room.trangThai}"/>
                                        </span>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                            <div class="p-3 d-flex flex-column flex-grow-1">
                                <div class="text-muted small mb-1"><c:out value="${room.tenLoai}"/></div>
                                <h3 class="pcx-card-title mb-2">Phòng <c:out value="${room.soPhong}"/></h3>
                                <div class="d-flex flex-wrap gap-2 mb-3">
                                    <span class="pcx-spec-chip"><i class="bi bi-people" aria-hidden="true"></i> ${room.sucChua} khách</span>
                                </div>
                                <c:if test="${not empty room.moTa}">
                                    <p class="text-muted small mb-3"><c:out value="${room.moTa}"/></p>
                                </c:if>
                                <div class="mt-auto pt-3 border-top d-flex justify-content-between align-items-end gap-2 flex-wrap">
                                    <div>
                                        <div class="text-muted small">Giá mỗi đêm</div>
                                        <div class="pcx-price"><fmt:formatNumber value="${room.gia}" pattern="#,###"/>₫</div>
                                    </div>
                                    <div class="d-flex gap-2 flex-wrap justify-content-end">
                                        <a href="<c:out value='${detailUrl}'/>" class="btn btn-pcx-outline">Xem chi tiết</a>
                                        <c:if test="${datesValid && room.trangThai == 'Trống'}">
                                            <c:choose>
                                                <c:when test="${not empty sessionScope.currentUser}">
                                                    <form action="${ctx}/account/dat-phong" method="post" class="d-inline">
                                                        <input type="hidden" name="action" value="book">
                                                        <input type="hidden" name="idPhong" value="${room.idPhong}">
                                                        <input type="hidden" name="ngayCheckin" value="<c:out value='${ngayCheckin}'/>">
                                                        <input type="hidden" name="ngayCheckout" value="<c:out value='${ngayCheckout}'/>">
                                                        <button type="submit" class="btn btn-pcx-primary">Đặt phòng</button>
                                                    </form>
                                                </c:when>
                                                <c:otherwise>
                                                    <a href="${ctx}/login" class="btn btn-pcx-primary">Đăng nhập để đặt</a>
                                                </c:otherwise>
                                            </c:choose>
                                        </c:if>
                                    </div>
                                </div>
                            </div>
                        </article>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</section>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />
