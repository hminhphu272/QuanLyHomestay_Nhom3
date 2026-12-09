<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Tình trạng phòng" scope="request" />
<fmt:setLocale value="vi_VN" scope="page" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />
<section class="container py-4 py-lg-5"><h1 class="pcx-section-title mb-4">Tình trạng toàn bộ phòng</h1>
<div class="pcx-panel overflow-hidden"><div class="table-responsive"><table class="table table-hover align-middle mb-0 pcx-table">
<thead><tr><th>Phòng</th><th>Hạng phòng</th><th>Giá/đêm</th><th>Trạng thái hiện tại</th></tr></thead><tbody>
<c:forEach var="room" items="${rooms}"><tr><td class="fw-semibold luna-tabular"><c:out value="${room.soPhong}"/></td><td><c:out value="${room.tenLoai}"/></td><td class="luna-tabular"><fmt:formatNumber value="${room.gia}" pattern="#,###"/>₫</td><td><span class="pcx-badge ${room.trangThaiHienTai == 'Trống' ? 'pcx-badge-success' : room.trangThaiHienTai == 'Đang ở' ? 'pcx-badge-info' : room.trangThaiHienTai == 'Đã được đặt' ? 'pcx-badge-warning' : 'pcx-badge-danger'}"><c:out value="${room.trangThaiHienTai}"/></span></td></tr></c:forEach>
<c:if test="${empty rooms}"><tr><td colspan="4" class="text-center text-muted py-4">Chưa có phòng.</td></tr></c:if>
</tbody></table></div></div></section>
<jsp:include page="/WEB-INF/views/layout/footer.jsp" />
