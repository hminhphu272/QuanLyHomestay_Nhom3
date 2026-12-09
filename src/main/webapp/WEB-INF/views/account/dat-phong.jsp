<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Lịch sử đặt phòng" scope="request" />
<fmt:setLocale value="vi_VN" scope="page" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />

<section class="container py-4 py-lg-5">
    <div class="d-flex flex-wrap justify-content-between align-items-end gap-3 mb-4">
        <div>
            <p class="text-uppercase small fw-semibold text-muted mb-1">Tài khoản khách hàng</p>
            <h1 class="pcx-section-title mb-2">Lịch sử đặt phòng</h1>
            <p class="text-muted mb-0">Theo dõi các đơn đã đặt và hủy đơn khi còn ở trạng thái Đã đặt.</p>
        </div>
        <a href="${ctx}/phong" class="btn btn-pcx-primary"><i class="bi bi-search me-1" aria-hidden="true"></i>Tìm phòng</a>
    </div>

    <c:if test="${not empty message}"><div class="alert alert-success" role="status" aria-live="polite"><c:out value="${message}"/></div></c:if>
    <c:if test="${not empty error}"><div class="alert alert-danger" role="alert" aria-live="polite"><c:out value="${error}"/></div></c:if>

    <div class="pcx-panel overflow-hidden">
        <div class="pcx-panel-header">Các đơn đặt phòng của tôi</div>
        <div class="table-responsive">
            <table class="table table-hover table-sm align-middle mb-0 pcx-table">
                <thead class="text-nowrap"><tr><th>Mã</th><th>Khách / SĐT</th><th>Phòng</th><th>Thời gian</th><th>Hình thức</th><th>Tiền phòng</th><th>Trạng thái</th><th class="text-end">Thao tác</th></tr></thead>
                <tbody>
                    <c:forEach var="item" items="${history}">
                        <tr>
                            <td class="fw-semibold luna-tabular text-nowrap">#<c:out value="${item.idDatPhong}"/></td>
                            <td><div class="fw-semibold"><c:out value="${item.hoTen}"/></div><div class="small text-muted luna-tabular"><c:out value="${item.sdt}"/></div></td>
                            <td><div class="fw-semibold text-nowrap">Phòng <c:out value="${item.soPhong}"/></div><div class="text-muted small"><c:out value="${item.tenLoai}"/></div></td>
                            <td class="small luna-tabular text-nowrap">
                                <div><fmt:formatDate value="${item.ngayCheckin}" pattern="dd/MM/yyyy"/></div>
                                <div class="text-muted">→ <fmt:formatDate value="${item.ngayCheckout}" pattern="dd/MM/yyyy"/></div>
                            </td>
                            <td class="text-nowrap"><c:out value="${item.hinhThuc}"/></td>
                            <td class="luna-tabular text-nowrap"><fmt:formatNumber value="${item.tienPhong}" pattern="#,###"/>₫</td>
                            <td class="text-nowrap"><span class="pcx-badge ${item.trangThai == 'Đã hủy' ? 'pcx-badge-danger' : item.trangThai == 'Đã đặt' ? 'pcx-badge-info' : 'pcx-badge-success'}"><c:out value="${item.trangThai}"/></span></td>
                            <td class="text-end text-nowrap">
                                <div class="d-inline-flex align-items-center justify-content-end gap-1">
                                    <c:if test="${item.trangThai != 'Đã hủy'}">
                                        <c:url var="payUrl" value="/account/thanh-toan">
                                            <c:param name="idDatPhong" value="${item.idDatPhong}" />
                                        </c:url>
                                        <a href="${payUrl}" class="btn btn-sm ${item.trangThai == 'Đã trả phòng' ? 'btn-pcx-outline' : 'btn-pcx-primary'} px-2 py-1 text-nowrap">
                                            <c:choose>
                                                <c:when test="${item.trangThai == 'Đã trả phòng'}"><i class="bi bi-receipt me-1" aria-hidden="true"></i>Biên lai</c:when>
                                                <c:otherwise><i class="bi bi-credit-card me-1" aria-hidden="true"></i>Thanh toán</c:otherwise>
                                            </c:choose>
                                        </a>
                                    </c:if>
                                    <c:if test="${item.trangThai == 'Đã đặt'}">
                                        <form method="post" action="${ctx}/account/dat-phong" class="d-inline" onsubmit="return confirm('Bạn chắc chắn muốn hủy đơn này?');">
                                            <input type="hidden" name="action" value="cancel"><input type="hidden" name="idDatPhong" value="${item.idDatPhong}">
                                            <button type="submit" class="btn btn-sm btn-outline-danger px-2 py-1 text-nowrap" aria-label="Hủy đặt phòng">Hủy đơn</button>
                                        </form>
                                    </c:if>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty history}"><tr><td colspan="8" class="text-center text-muted py-5">Bạn chưa có lịch sử đặt phòng.</td></tr></c:if>
                </tbody>
            </table>
        </div>
    </div>
</section>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />
