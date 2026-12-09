<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Chi tiết phòng" scope="request" />
<fmt:setLocale value="vi_VN" scope="page" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />

<section class="container py-4 py-lg-5">
    <a href="${ctx}/phong" class="luna-link small d-inline-flex align-items-center gap-2 mb-3">
        <i class="bi bi-arrow-left" aria-hidden="true"></i>Quay lại danh sách phòng
    </a>

    <div class="row g-4 g-lg-5 align-items-start">
        <div class="col-lg-7">
            <c:set var="roomImage" value="${empty room.hinhAnh || room.hinhAnh == 'no-image.svg' ? 'no-image.svg?v=5' : room.hinhAnh}" />
            <div class="pcx-panel overflow-hidden">
                <img src="${ctx}/images/<c:out value='${roomImage}'/>"
                     onerror="this.onerror=null;this.src='${ctx}/images/no-image.svg?v=5'"
                     width="720" height="480"
                     alt="Phòng <c:out value='${room.soPhong}'/>" class="w-100"
                     style="width: 100%; height: auto; max-height: 520px; object-fit: cover;">
                <div class="p-3 p-md-4">
                    <div class="text-muted small mb-1"><c:out value="${room.tenLoai}"/></div>
                    <h1 class="pcx-section-title mb-3">Phòng <c:out value="${room.soPhong}"/></h1>
                    <div class="d-flex flex-wrap gap-2 mb-3">
                        <span class="pcx-spec-chip luna-tabular"><i class="bi bi-people" aria-hidden="true"></i> ${room.sucChua} khách</span>
                        <span class="pcx-badge pcx-badge-neutral"><c:out value="${room.trangThai}"/></span>
                    </div>
                    <c:if test="${not empty room.moTa}">
                        <h2 class="h6 fw-semibold mt-4">Giới thiệu</h2>
                        <p class="text-muted mb-0"><c:out value="${room.moTa}"/></p>
                    </c:if>
                </div>
            </div>
        </div>

        <aside class="col-lg-5">
            <div class="pcx-panel p-3 p-md-4 mb-4">
                <div class="text-muted small">Giá niêm yết mỗi đêm</div>
                <div class="pcx-price fs-3 mb-3"><fmt:formatNumber value="${room.gia}" pattern="#,###"/>₫</div>
                <c:if test="${not empty formError}"><div class="alert alert-danger small" role="alert" aria-live="polite"><c:out value="${formError}"/></div></c:if>
                <c:if test="${not empty dateMessage}"><div class="alert alert-warning small" role="alert" aria-live="polite"><c:out value="${dateMessage}"/></div></c:if>
                <c:if test="${availabilityChecked && availableForDates}"><div class="alert alert-success small" role="status" aria-live="polite">Phòng còn trống trong ngày đã chọn.</div></c:if>
                <c:if test="${availabilityChecked && not availableForDates}"><div class="alert alert-warning small" role="status" aria-live="polite">Phòng đang được sử dụng, bảo trì hoặc đã có người đặt trong khoảng ngày này.</div></c:if>
                <c:if test="${room.trangThai == 'Bảo trì'}"><div class="alert alert-warning small" role="status" aria-live="polite">Phòng đang bảo trì.</div></c:if>
                <form action="${ctx}/account/dat-phong" method="post" class="border-top pt-3">
                    <input type="hidden" name="action" value="book">
                    <input type="hidden" name="idPhong" value="${room.idPhong}">
                    <label for="hoTen" class="form-label">Họ tên</label>
                    <input id="hoTen" name="hoTen" type="text" maxlength="100" class="form-control mb-3"
                           value="<c:out value='${currentCustomer.hoTen}'/>" placeholder="Nhập họ và tên" required autocomplete="name">
                    <label for="sdt" class="form-label">Số điện thoại</label>
                    <input id="sdt" name="sdt" type="tel" minlength="9" maxlength="15" pattern="[0-9+(). -]{9,15}"
                           value="<c:out value='${currentCustomer.sdt}'/>" class="form-control luna-tabular mb-3"
                           placeholder="Nhập số điện thoại" required autocomplete="tel">
                    <label for="ngayCheckin" class="form-label">Ngày nhận phòng</label>
                    <input id="ngayCheckin" name="ngayCheckin" type="date" class="form-control mb-3" autocomplete="off" required min="<c:out value='${today}'/>" value="<c:out value='${ngayCheckin}'/>">
                    <label for="ngayCheckout" class="form-label">Ngày trả phòng</label>
                    <input id="ngayCheckout" name="ngayCheckout" type="date" class="form-control mb-3" autocomplete="off" required min="<c:out value='${today}'/>" value="<c:out value='${ngayCheckout}'/>">
                    <c:choose>
                        <c:when test="${not empty sessionScope.currentUser && room.trangThai != 'Bảo trì'}">
                            <button type="submit" class="btn btn-pcx-primary w-100">Đặt phòng</button>
                        </c:when>
                        <c:when test="${empty sessionScope.currentUser}"><a href="${ctx}/login" class="btn btn-pcx-primary w-100">Đăng nhập để đặt phòng</a></c:when>
                        <c:otherwise><button type="button" class="btn btn-pcx-outline w-100" disabled>Phòng đang bảo trì</button></c:otherwise>
                    </c:choose>
                </form>
            </div>
        </aside>
    </div>

    <section class="mt-5" aria-labelledby="reviewsHeading">
        <div class="d-flex flex-wrap justify-content-between align-items-end gap-2 mb-3">
            <div>
                <h2 id="reviewsHeading" class="pcx-section-title mb-1">Đánh giá của khách</h2>
                <p class="text-muted small mb-0">Nhận xét từ những khách đã lưu trú tại phòng này.</p>
            </div>
            <span class="pcx-badge pcx-badge-neutral"><span class="luna-tabular">${reviews.size()}</span>&nbsp;đánh giá</span>
        </div>
        <c:choose>
            <c:when test="${empty reviews}">
                <div class="pcx-panel p-4 text-center text-muted">Phòng này chưa có đánh giá.</div>
            </c:when>
            <c:otherwise>
                <div class="row row-cols-1 row-cols-md-2 g-3">
                    <c:forEach var="review" items="${reviews}">
                        <article class="col">
                            <div class="luna-quote-card h-100">
                                <div class="d-flex justify-content-between gap-3 mb-2">
                                    <div class="fw-semibold"><c:out value="${review.hoTen}"/></div>
                                    <span class="pcx-badge pcx-badge-info"><c:out value="${review.soSaoPhong}"/>/5 sao</span>
                                </div>
                                <c:if test="${not empty review.soSaoDichVu}">
                                    <div class="text-muted small mb-2">Dịch vụ: <c:out value="${review.soSaoDichVu}"/>/5 sao</div>
                                </c:if>
                                <c:if test="${not empty review.noiDung}">
                                    <p class="luna-quote-text mb-2"><c:out value="${review.noiDung}"/></p>
                                </c:if>
                                <c:if test="${not empty review.ngayDanhGia}">
                                    <div class="text-muted small mt-auto"><fmt:formatDate value="${review.ngayDanhGia}" pattern="dd/MM/yyyy"/></div>
                                </c:if>
                            </div>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</section>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />
