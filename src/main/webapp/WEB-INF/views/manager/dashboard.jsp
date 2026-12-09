<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Tổng quan quản trị" scope="request" />
<c:set var="pageCss" value="phu-manager.css" scope="request" />
<fmt:setLocale value="vi_VN" scope="page" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />

<div class="container py-4 py-lg-5">
    <!-- HEADER BAND -->
    <div class="luna-admin-band mb-4">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3">
            <div>
                <h1 class="h3 fw-semibold mb-1">Tổng quan quản trị</h1>
                <p class="luna-admin-band-sub mb-0">
                    Theo dõi nhanh tình trạng phòng, doanh thu, đơn đặt phòng và đội ngũ vận hành tại <span translate="no">LUNA</span> Homestay.
                </p>
            </div>
            <div class="d-flex flex-wrap gap-2">
                <a href="${ctx}/manager/tai-khoan" class="btn btn-pcx btn-sm">
                    <i class="bi bi-people me-1" aria-hidden="true"></i>Quản lý tài khoản
                </a>
                <a href="${ctx}/home" class="btn btn-luna-ghost-light btn-sm">
                    <i class="bi bi-arrow-left me-1" aria-hidden="true"></i>Trang chủ
                </a>
            </div>
        </div>
    </div>

    <!-- 4-COLUMN HAIRLINE KPI RAIL -->
    <div class="pcx-panel mb-4">
        <div class="luna-kpi-rail">
            <div class="luna-kpi-cell">
                <div class="luna-kpi-label"><i class="bi bi-cash-coin me-1" aria-hidden="true"></i>Doanh thu đã thu</div>
                <div class="luna-kpi-value"><fmt:formatNumber value="${tongDoanhThu}" pattern="#,###" />₫</div>
                <div class="luna-kpi-note luna-tabular">
                    ${totalHoaDon} hóa đơn &middot; ${hoaDonChuaDu} chờ thu đủ
                </div>
            </div>
            <div class="luna-kpi-cell">
                <div class="luna-kpi-label"><i class="bi bi-door-open me-1" aria-hidden="true"></i>Công suất phòng hiện tại</div>
                <div class="luna-kpi-value">${tyLeLapDay}% <span class="fs-6 fw-normal text-muted">đang ở</span></div>
                <div class="luna-kpi-note luna-tabular">
                    ${phongTrong}/${totalPhong} phòng sẵn sàng đón khách
                </div>
            </div>
            <div class="luna-kpi-cell">
                <div class="luna-kpi-label"><i class="bi bi-calendar2-check me-1" aria-hidden="true"></i>Đơn đặt phòng</div>
                <div class="luna-kpi-value">${totalDatPhong} <span class="fs-6 fw-normal text-muted">đơn</span></div>
                <div class="luna-kpi-note luna-tabular">
                    ${donDaDat} chờ nhận &middot; ${donDangO} đang ở &middot; ${donDaTra} đã trả
                </div>
            </div>
            <div class="luna-kpi-cell">
                <div class="luna-kpi-label"><i class="bi bi-shield-check me-1" aria-hidden="true"></i>Tài khoản &amp; Đánh giá</div>
                <div class="luna-kpi-value">
                    <fmt:formatNumber value="${diemTrungBinh}" pattern="0.0" />
                    <span class="fs-6 fw-normal text-muted">/ 5 sao</span>
                </div>
                <div class="luna-kpi-note luna-tabular">
                    ${taiKhoanHoatDong}/${totalTaiKhoan} tài khoản hoạt động &middot; ${totalDanhGia} đánh giá
                </div>
            </div>
        </div>
    </div>

    <div class="row g-4">
        <!-- LEFT COLUMN: OCCUPANCY + RECENT BOOKINGS -->
        <div class="col-lg-8 d-flex flex-column gap-4">
            <!-- ROOM OCCUPANCY BREAKDOWN -->
            <div class="pcx-panel">
                <div class="pcx-panel-header d-flex justify-content-between align-items-center">
                    <span>Phân bổ tình trạng phòng</span>
                    <span class="pcx-badge pcx-badge-neutral luna-tabular">${totalPhong} phòng</span>
                </div>
                <div class="p-3 p-md-4">
                    <c:set var="pctTrong" value="${totalPhong > 0 ? (phongTrong * 100.0 / totalPhong) : 0}" />
                    <c:set var="pctDangO" value="${totalPhong > 0 ? (phongDangO * 100.0 / totalPhong) : 0}" />
                    <c:set var="pctBaoTri" value="${totalPhong > 0 ? (phongBaoTri * 100.0 / totalPhong) : 0}" />

                    <div class="luna-occupancy-bar mb-3" role="img"
                         aria-label="Phòng trống ${phongTrong}, đang ở ${phongDangO}, bảo trì ${phongBaoTri}">
                        <div class="luna-occ-free" style="width: ${pctTrong}%;"></div>
                        <div class="luna-occ-busy" style="width: ${pctDangO}%;"></div>
                        <div class="luna-occ-maint" style="width: ${pctBaoTri}%;"></div>
                    </div>

                    <div class="d-flex flex-wrap gap-4 small">
                        <div class="luna-tabular">
                            <span class="luna-legend-dot" style="background: var(--pcx-green);" aria-hidden="true"></span>
                            Trống: <strong>${phongTrong}</strong> phòng
                        </div>
                        <div class="luna-tabular">
                            <span class="luna-legend-dot" style="background: var(--pcx-accent);" aria-hidden="true"></span>
                            Đang ở: <strong>${phongDangO}</strong> phòng
                        </div>
                        <div class="luna-tabular">
                            <span class="luna-legend-dot" style="background: #C6BBA6;" aria-hidden="true"></span>
                            Bảo trì: <strong>${phongBaoTri}</strong> phòng
                        </div>
                    </div>
                </div>
            </div>

            <!-- RECENT BOOKINGS -->
            <div class="pcx-panel">
                <div class="pcx-panel-header d-flex justify-content-between align-items-center">
                    <span>Đơn đặt phòng gần đây</span>
                    <a href="${ctx}/staff/dat-phong" class="small luna-link">Xem điều phối lễ tân</a>
                </div>
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0 pcx-table luna-admin-table">
                        <thead>
                        <tr>
                            <th class="luna-nowrap">Mã đơn</th>
                            <th>Phòng</th>
                            <th>Khách hàng</th>
                            <th class="luna-nowrap">Lưu trú</th>
                            <th class="luna-nowrap">Trạng thái</th>
                            <th class="text-end luna-nowrap">Giá / đêm</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="dp" items="${recentBookings}">
                            <c:set var="p" value="${mapPhong[dp.idPhong]}" />
                            <c:set var="lp" value="${not empty p ? mapLoaiPhong[p.idLoaiPhong] : null}" />
                            <c:set var="kh" value="${mapKhachHang[dp.idKhachHang]}" />
                            <tr>
                                <td class="fw-semibold text-muted luna-tabular">#${dp.idDatPhong}</td>
                                <td>
                                    <div class="fw-semibold text-dark"><c:out value="${not empty p ? p.soPhong : '—'}"/></div>
                                    <div class="small text-muted"><c:out value="${not empty lp ? lp.tenLoai : ''}"/></div>
                                </td>
                                <td>
                                    <div class="fw-medium text-dark"><c:out value="${not empty kh ? kh.hoTen : 'Khách hàng'}"/></div>
                                    <div class="small text-muted"><c:out value="${dp.hinhThuc}"/></div>
                                </td>
                                <td class="small luna-tabular luna-nowrap">
                                    <fmt:formatDate value="${dp.ngayCheckin}" pattern="dd/MM/yyyy" />
                                    &ndash;
                                    <fmt:formatDate value="${dp.ngayCheckout}" pattern="dd/MM/yyyy" />
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${dp.trangThai == 'Đã nhận phòng'}">
                                            <span class="pcx-badge pcx-badge-info"><i class="bi bi-door-closed" aria-hidden="true"></i><c:out value="${dp.trangThai}"/></span>
                                        </c:when>
                                        <c:when test="${dp.trangThai == 'Đã trả phòng'}">
                                            <span class="pcx-badge pcx-badge-success"><i class="bi bi-check-circle" aria-hidden="true"></i><c:out value="${dp.trangThai}"/></span>
                                        </c:when>
                                        <c:when test="${dp.trangThai == 'Đã hủy'}">
                                            <span class="pcx-badge pcx-badge-danger"><i class="bi bi-x-circle" aria-hidden="true"></i><c:out value="${dp.trangThai}"/></span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="pcx-badge pcx-badge-warning"><i class="bi bi-clock" aria-hidden="true"></i><c:out value="${dp.trangThai}"/></span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="text-end fw-semibold luna-tabular luna-nowrap">
                                    <fmt:formatNumber value="${dp.giaPhong}" pattern="#,###" />₫
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty recentBookings}">
                            <tr>
                                <td colspan="6" class="text-center text-muted py-4">Chưa có đơn đặt phòng nào trong hệ thống.</td>
                            </tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>

        <!-- RIGHT COLUMN: SHORTCUTS + SYSTEM SNAPSHOT -->
        <div class="col-lg-4 d-flex flex-column gap-4">
            <div class="pcx-panel">
                <div class="pcx-panel-header">Chức năng quản trị &amp; Lễ tân</div>
                <div class="p-3 d-flex flex-column gap-2">
                    <a href="${ctx}/manager/tai-khoan" class="luna-quick-link">
                        <span class="d-inline-flex align-items-center gap-2">
                            <span class="luna-quick-icon"><i class="bi bi-people" aria-hidden="true"></i></span>
                            <span>Tài khoản &amp; Phân quyền</span>
                        </span>
                        <i class="bi bi-chevron-right text-muted small" aria-hidden="true"></i>
                    </a>
                    <a href="${ctx}/manager/loai-phong" class="luna-quick-link">
                        <span class="d-inline-flex align-items-center gap-2">
                            <span class="luna-quick-icon"><i class="bi bi-layers" aria-hidden="true"></i></span>
                            <span>Quản lý loại phòng</span>
                        </span>
                        <i class="bi bi-chevron-right text-muted small" aria-hidden="true"></i>
                    </a>
                    <a href="${ctx}/manager/phong" class="luna-quick-link">
                        <span class="d-inline-flex align-items-center gap-2">
                            <span class="luna-quick-icon"><i class="bi bi-door-open" aria-hidden="true"></i></span>
                            <span>Quản lý danh sách phòng</span>
                        </span>
                        <i class="bi bi-chevron-right text-muted small" aria-hidden="true"></i>
                    </a>
                    <a href="${ctx}/manager/dich-vu" class="luna-quick-link">
                        <span class="d-inline-flex align-items-center gap-2">
                            <span class="luna-quick-icon"><i class="bi bi-cup-hot" aria-hidden="true"></i></span>
                            <span>Quản lý dịch vụ</span>
                        </span>
                        <i class="bi bi-chevron-right text-muted small" aria-hidden="true"></i>
                    </a>
                    <a href="${ctx}/manager/thong-ke" class="luna-quick-link">
                        <span class="d-inline-flex align-items-center gap-2">
                            <span class="luna-quick-icon"><i class="bi bi-bar-chart-line" aria-hidden="true"></i></span>
                            <span>Thống kê doanh thu</span>
                        </span>
                        <i class="bi bi-chevron-right text-muted small" aria-hidden="true"></i>
                    </a>
                    <a href="${ctx}/staff/tinh-trang-phong" class="luna-quick-link">
                        <span class="d-inline-flex align-items-center gap-2">
                            <span class="luna-quick-icon"><i class="bi bi-grid-3x3-gap" aria-hidden="true"></i></span>
                            <span>Tình trạng phòng hôm nay</span>
                        </span>
                        <i class="bi bi-chevron-right text-muted small" aria-hidden="true"></i>
                    </a>
                    <a href="${ctx}/staff/hoa-don" class="luna-quick-link">
                        <span class="d-inline-flex align-items-center gap-2">
                            <span class="luna-quick-icon"><i class="bi bi-receipt" aria-hidden="true"></i></span>
                            <span>Hóa đơn &amp; Thu tiền</span>
                        </span>
                        <i class="bi bi-chevron-right text-muted small" aria-hidden="true"></i>
                    </a>
                </div>
            </div>

            <div class="pcx-panel">
                <div class="pcx-panel-header">Thông số danh mục</div>
                <div class="p-3 p-md-4">
                    <div class="luna-kv-row">
                        <span class="text-muted">Số hạng phòng</span>
                        <span class="fw-semibold luna-tabular">${totalLoaiPhong} hạng</span>
                    </div>
                    <div class="luna-kv-row">
                        <span class="text-muted">Dịch vụ bổ sung</span>
                        <span class="fw-semibold luna-tabular">${totalDichVu} dịch vụ</span>
                    </div>
                    <div class="luna-kv-row">
                        <span class="text-muted">Nhân sự hệ thống</span>
                        <span class="fw-semibold luna-tabular">${totalNhanVien} nhân viên</span>
                    </div>
                    <div class="luna-kv-row">
                        <span class="text-muted">Hồ sơ khách hàng</span>
                        <span class="fw-semibold luna-tabular">${totalKhachHang} khách</span>
                    </div>
                    <div class="luna-kv-row">
                        <span class="text-muted">Tài khoản đang bị khóa</span>
                        <span class="fw-semibold luna-tabular ${taiKhoanBiKhoa > 0 ? 'text-danger' : ''}">${taiKhoanBiKhoa} tài khoản</span>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />
