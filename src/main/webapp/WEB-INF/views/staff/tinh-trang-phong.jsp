<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Tình trạng phòng" scope="request" />
<fmt:setLocale value="vi_VN" scope="page" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />
<section class="container py-4 py-lg-5">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
        <div>
            <h1 class="pcx-section-title mb-1">Tình trạng toàn bộ phòng</h1>
            <p class="text-muted small mb-0">Theo dõi trạng thái sử dụng thực tế trong ngày tại <span translate="no">LUNA</span></p>
        </div>
        <a href="${ctx}/staff/dat-phong" class="btn btn-pcx-outline btn-sm text-nowrap">
            <i class="bi bi-calendar-check me-1" aria-hidden="true"></i>Đặt phòng tại quầy
        </a>
    </div>
    <div class="pcx-panel overflow-hidden">
        <div class="pcx-panel-header d-flex justify-content-between align-items-center">
            <span>Bảng trạng thái phòng hôm nay</span>
            <span class="pcx-badge pcx-badge-neutral luna-tabular">${empty rooms ? 0 : rooms.size()} phòng</span>
        </div>
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0 pcx-table">
                <thead class="text-nowrap"><tr><th>Phòng</th><th>Hạng phòng</th><th class="text-end">Giá/đêm</th><th>Trạng thái hiện tại</th></tr></thead>
                <tbody>
                    <c:forEach var="room" items="${rooms}"><tr><td class="fw-semibold luna-tabular"><c:out value="${room.soPhong}"/></td><td><c:out value="${room.tenLoai}"/></td><td class="text-end luna-tabular text-nowrap"><fmt:formatNumber value="${room.gia}" pattern="#,###"/>₫</td><td><span class="pcx-badge ${room.trangThaiHienTai == 'Trống' ? 'pcx-badge-success' : room.trangThaiHienTai == 'Đang ở' ? 'pcx-badge-info' : room.trangThaiHienTai == 'Đã được đặt' ? 'pcx-badge-warning' : 'pcx-badge-danger'}"><c:out value="${room.trangThaiHienTai}"/></span></td></tr></c:forEach>
                    <c:if test="${empty rooms}"><tr><td colspan="4" class="text-center text-muted py-4">Chưa có phòng.</td></tr></c:if>
                </tbody>
            </table>
        </div>
    </div>
</section>
<jsp:include page="/WEB-INF/views/layout/footer.jsp" />
