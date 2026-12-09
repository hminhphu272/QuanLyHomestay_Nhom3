<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Đánh giá của tôi" scope="request" />
<c:set var="pageCss" value="kien-khachhang.css" scope="request" />
<fmt:setLocale value="vi_VN" scope="page" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />

<c:set var="roomStarVal" value="${empty soSaoPhong ? 5 : soSaoPhong}" />
<c:set var="serviceStarVal" value="${empty soSaoDichVu ? 5 : soSaoDichVu}" />

<div class="container py-4 py-lg-5">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
        <div>
            <h1 class="h3 fw-semibold mb-1">Đánh giá của tôi</h1>
            <p class="text-muted small mb-0">Chia sẻ trải nghiệm lưu trú và xem lại các nhận xét bạn đã gửi tại <span translate="no">LUNA</span></p>
        </div>
        <div class="d-flex gap-2">
            <a href="${ctx}/account/dat-phong" class="btn btn-pcx-outline btn-sm">
                <i class="bi bi-clock-history me-1" aria-hidden="true"></i>Lịch sử đặt phòng
            </a>
            <a href="${ctx}/home" class="btn btn-pcx-outline btn-sm">
                <i class="bi bi-arrow-left me-1" aria-hidden="true"></i>Trang chủ
            </a>
        </div>
    </div>

    <c:if test="${not empty message}">
        <div class="alert alert-success d-flex align-items-center gap-2 py-2 rounded-3 mb-4" role="status" aria-live="polite">
            <i class="bi bi-check-circle" aria-hidden="true"></i>
            <div><c:out value="${message}"/></div>
        </div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-danger d-flex align-items-center gap-2 py-2 rounded-3 mb-4" role="alert" aria-live="polite">
            <i class="bi bi-exclamation-circle" aria-hidden="true"></i>
            <div><c:out value="${error}"/></div>
        </div>
    </c:if>

    <c:choose>
        <c:when test="${not isCustomer}">
            <div class="pcx-panel p-4 p-md-5 text-center">
                <div class="pcx-stat-icon mx-auto mb-3">
                    <i class="bi bi-info-circle" aria-hidden="true"></i>
                </div>
                <h2 class="h5 fw-semibold mb-2">Tính năng dành riêng cho tài khoản khách hàng</h2>
                <p class="text-muted small mb-4">
                    Tài khoản hiện tại không gắn với hồ sơ khách hàng nên không có đơn đặt phòng để gửi đánh giá.
                </p>
                <a href="${ctx}/account/ho-so" class="btn btn-pcx-outline btn-sm">Quay lại hồ sơ cá nhân</a>
            </div>
        </c:when>

        <c:otherwise>
            <div class="row g-4">
                <div class="col-lg-5">
                    <div class="pcx-panel">
                        <div class="pcx-panel-header d-flex justify-content-between align-items-center">
                            <span><i class="bi bi-pencil-square me-2" aria-hidden="true"></i>Gửi đánh giá mới</span>
                            <span class="pcx-badge pcx-badge-info luna-tabular">
                                ${empty eligibleBookings ? 0 : eligibleBookings.size()} đơn chờ đánh giá
                            </span>
                        </div>
                        <div class="p-3 p-md-4">
                            <c:choose>
                                <c:when test="${empty eligibleBookings}">
                                    <div class="text-center py-4">
                                        <div class="pcx-stat-icon mx-auto mb-3">
                                            <i class="bi bi-star" aria-hidden="true"></i>
                                        </div>
                                        <h2 class="h6 fw-semibold mb-1">Chưa có đơn cần đánh giá</h2>
                                        <p class="text-muted small mb-3">
                                            Bạn chỉ có thể đánh giá các đơn ở trạng thái <strong>Đã trả phòng</strong> và mỗi đơn được đánh giá 1 lần duy nhất.
                                        </p>
                                        <a href="${ctx}/phong" class="btn btn-pcx btn-sm">Khám phá phòng nghỉ</a>
                                    </div>
                                </c:when>

                                <c:otherwise>
                                    <form method="post" action="${ctx}/account/danh-gia">
                                        <div class="mb-3">
                                            <label for="idDatPhong" class="form-label small fw-medium text-muted">
                                                Chọn đơn đã trả phòng <span class="text-danger">*</span>
                                            </label>
                                            <select id="idDatPhong" name="idDatPhong" class="form-select" required>
                                                <option value="">-- Chọn đơn đặt phòng --</option>
                                                <c:forEach var="b" items="${eligibleBookings}">
                                                    <option value="${b[0]}" ${selectedDatPhong == b[0] ? 'selected' : ''}>
                                                        #<c:out value="${b[0]}"/> • Phòng <c:out value="${b[1]}"/> (<c:out value="${b[2]}"/>) —
                                                        <fmt:formatDate value="${b[3]}" pattern="dd/MM/yyyy"/> đến
                                                        <fmt:formatDate value="${b[4]}" pattern="dd/MM/yyyy"/>
                                                    </option>
                                                </c:forEach>
                                            </select>
                                        </div>

                                        <div class="row g-3 mb-3">
                                            <div class="col-sm-6">
                                                <div class="form-label small fw-medium text-muted mb-1">
                                                    Chất lượng phòng <span class="text-danger">*</span>
                                                </div>
                                                <div class="luna-star-picker" role="radiogroup" aria-label="Đánh giá sao chất lượng phòng">
                                                    <c:forEach var="idx" begin="0" end="4">
                                                        <c:set var="star" value="${5 - idx}" />
                                                        <input type="radio" id="roomStar${star}" name="soSaoPhong" value="${star}"
                                                               ${roomStarVal == star ? 'checked' : ''} required>
                                                        <label for="roomStar${star}" title="${star} sao" aria-label="${star} sao">
                                                            <i class="bi bi-star-fill" aria-hidden="true"></i>
                                                        </label>
                                                    </c:forEach>
                                                </div>
                                            </div>

                                            <div class="col-sm-6">
                                                <div class="form-label small fw-medium text-muted mb-1">
                                                    Chất lượng dịch vụ <span class="text-danger">*</span>
                                                </div>
                                                <div class="luna-star-picker" role="radiogroup" aria-label="Đánh giá sao chất lượng dịch vụ">
                                                    <c:forEach var="idx" begin="0" end="4">
                                                        <c:set var="star" value="${5 - idx}" />
                                                        <input type="radio" id="serviceStar${star}" name="soSaoDichVu" value="${star}"
                                                               ${serviceStarVal == star ? 'checked' : ''} required>
                                                        <label for="serviceStar${star}" title="${star} sao" aria-label="${star} sao">
                                                            <i class="bi bi-star-fill" aria-hidden="true"></i>
                                                        </label>
                                                    </c:forEach>
                                                </div>
                                            </div>
                                        </div>

                                        <div class="mb-4">
                                            <div class="d-flex justify-content-between align-items-center mb-1">
                                                <label for="noiDung" class="form-label small fw-medium text-muted mb-0">
                                                    Nhận xét của bạn <span class="text-danger">*</span>
                                                </label>
                                                <span id="noiDungCounter" class="small text-muted luna-tabular">0/500</span>
                                            </div>
                                            <textarea id="noiDung" name="noiDung" rows="4" maxlength="500"
                                                      class="form-control" required
                                                      placeholder="Chia sẻ cảm nhận về không gian phòng, sự sạch sẽ và thái độ phục vụ…"><c:out value="${noiDung}"/></textarea>
                                        </div>

                                        <div class="d-grid">
                                            <button id="lunaReviewBtn" type="submit" class="btn btn-pcx">
                                                <i class="bi bi-send me-1" aria-hidden="true"></i>Gửi đánh giá
                                            </button>
                                        </div>
                                    </form>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </div>

                <div class="col-lg-7">
                    <div class="pcx-panel">
                        <div class="pcx-panel-header d-flex justify-content-between align-items-center">
                            <span><i class="bi bi-chat-square-quote me-2" aria-hidden="true"></i>Lịch sử đánh giá đã gửi</span>
                            <span class="pcx-badge pcx-badge-neutral luna-tabular">
                                ${empty reviewHistory ? 0 : reviewHistory.size()} đánh giá
                            </span>
                        </div>

                        <div class="p-3 p-md-4">
                            <c:choose>
                                <c:when test="${empty reviewHistory}">
                                    <div class="text-center text-muted py-5 small">
                                        Bạn chưa gửi đánh giá nào cho các chuyến lưu trú tại <span translate="no">LUNA</span>.
                                    </div>
                                </c:when>

                                <c:otherwise>
                                    <div class="d-flex flex-column gap-3">
                                        <c:forEach var="r" items="${reviewHistory}">
                                            <div class="luna-quote-card p-3 p-md-4">
                                                <div class="d-flex flex-wrap justify-content-between align-items-start gap-2 mb-2">
                                                    <div>
                                                        <div class="fw-semibold text-dark">
                                                            Phòng <c:out value="${r[2]}"/>
                                                            <span class="text-muted fw-normal">• <c:out value="${r[3]}"/></span>
                                                        </div>
                                                        <div class="small text-muted luna-tabular">
                                                            Đơn #<c:out value="${r[1]}"/> • Lưu trú:
                                                            <fmt:formatDate value="${r[4]}" pattern="dd/MM/yyyy"/> –
                                                            <fmt:formatDate value="${r[5]}" pattern="dd/MM/yyyy"/>
                                                        </div>
                                                    </div>
                                                    <span class="pcx-badge pcx-badge-success luna-tabular">
                                                        <i class="bi bi-clock" aria-hidden="true"></i>
                                                        <fmt:formatDate value="${r[9]}" pattern="dd/MM/yyyy HH:mm"/>
                                                    </span>
                                                </div>

                                                <div class="d-flex flex-wrap gap-3 small mb-2 pt-2 border-top">
                                                    <div class="d-inline-flex align-items-center gap-1">
                                                        <span class="text-muted">Phòng:</span>
                                                        <span class="pcx-stars" aria-label="${r[6]} trên 5 sao">
                                                            <c:forEach var="i" begin="1" end="5">
                                                                <i class="bi bi-star-fill ${i <= r[6] ? '' : 'muted'}" aria-hidden="true"></i>
                                                            </c:forEach>
                                                        </span>
                                                        <span class="fw-semibold text-dark luna-tabular">${r[6]}/5</span>
                                                    </div>

                                                    <div class="d-inline-flex align-items-center gap-1">
                                                        <span class="text-muted">Dịch vụ:</span>
                                                        <span class="pcx-stars" aria-label="${r[7]} trên 5 sao">
                                                            <c:forEach var="i" begin="1" end="5">
                                                                <i class="bi bi-star-fill ${i <= r[7] ? '' : 'muted'}" aria-hidden="true"></i>
                                                            </c:forEach>
                                                        </span>
                                                        <span class="fw-semibold text-dark luna-tabular">${r[7]}/5</span>
                                                    </div>
                                                </div>

                                                <p class="mb-0 text-dark small" style="white-space: pre-line;"><c:out value="${r[8]}"/></p>
                                            </div>
                                        </c:forEach>
                                    </div>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </div>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<script>
(function() {
    var textarea = document.getElementById('noiDung');
    var counter = document.getElementById('noiDungCounter');
    if (!textarea || !counter) return;
    function updateCount() {
        counter.textContent = textarea.value.length + '/500';
    }
    textarea.addEventListener('input', updateCount);
    updateCount();
    var reviewBtn = document.getElementById('lunaReviewBtn');
    var form = reviewBtn ? reviewBtn.closest('form') : null;
    if (form && reviewBtn) {
        form.addEventListener('submit', function() {
            if (!form.checkValidity()) return;
            reviewBtn.disabled = true;
            reviewBtn.textContent = 'Đang gửi…';
        });
    }
})();
</script>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />