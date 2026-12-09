<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Thống kê Doanh thu & Top Phòng" scope="request" />
<fmt:setLocale value="vi_VN" scope="page" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />

<div class="container py-4 py-lg-5">
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-2">
        <div>
            <h1 class="h3 fw-semibold mb-1">Thống kê Doanh thu &amp; Top 5 Phòng</h1>
            <p class="text-muted mb-0">Báo cáo doanh thu thực thu theo ngày và hiệu suất đặt phòng</p>
        </div>
    </div>

    <c:if test="${not empty error}">
        <div class="alert alert-danger alert-dismissible fade show" role="alert" aria-live="polite">
            <i class="bi bi-exclamation-triangle me-1" aria-hidden="true"></i> <c:out value="${error}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng thông báo"></button>
        </div>
    </c:if>

    <!-- BỘ LỌC KHOẢNG NGÀY -->
    <div class="pcx-filter-box p-3 mb-4">
        <form method="get" action="${ctx}/manager/thong-ke" class="row g-3 align-items-end">
            <div class="col-sm-4 col-md-3">
                <label for="tkTuNgay" class="form-label small fw-semibold mb-1">Từ ngày</label>
                <input id="tkTuNgay" type="date" name="tuNgay" value="<c:out value='${tuNgay}'/>" class="form-control" required />
            </div>
            <div class="col-sm-4 col-md-3">
                <label for="tkDenNgay" class="form-label small fw-semibold mb-1">Đến ngày</label>
                <input id="tkDenNgay" type="date" name="denNgay" value="<c:out value='${denNgay}'/>" class="form-control" required />
            </div>
            <div class="col-sm-4 col-md-3">
                <button type="submit" class="btn btn-pcx-primary text-nowrap"><i class="bi bi-bar-chart-line me-1" aria-hidden="true"></i>Xem thống kê</button>
            </div>
        </form>
    </div>

    <!-- 4 THẺ KPI TỔNG QUAN -->
    <div class="row g-3 mb-4">
        <div class="col-sm-6 col-lg-3">
            <div class="pcx-stat-card p-3">
                <div class="text-muted small">Tổng doanh thu trong kỳ</div>
                <div class="h4 fw-bold luna-tabular mt-1 mb-0" style="color: var(--pcx-accent);">
                    <fmt:formatNumber value="${tongDoanhThu}" pattern="#,##0"/> đ
                </div>
            </div>
        </div>
        <div class="col-sm-6 col-lg-3">
            <div class="pcx-stat-card p-3">
                <div class="text-muted small">Tổng lượt thanh toán</div>
                <div class="h4 fw-bold luna-tabular mt-1 mb-0">${tongGiaoDich}</div>
            </div>
        </div>
        <div class="col-sm-6 col-lg-3">
            <div class="pcx-stat-card p-3">
                <div class="text-muted small">Hóa đơn đã thanh toán đủ</div>
                <div class="h4 fw-bold luna-tabular mt-1 mb-0 text-success">${tongHoaDonDaTT}</div>
            </div>
        </div>
        <div class="col-sm-6 col-lg-3">
            <div class="pcx-stat-card p-3">
                <div class="text-muted small">Hóa đơn chờ / trả một phần</div>
                <div class="h4 fw-bold luna-tabular mt-1 mb-0" style="color: var(--pcx-amber);">${tongHoaDonChuaTT}</div>
            </div>
        </div>
    </div>

    <div class="row g-4">
        <!-- BIỂU ĐỒ DOANH THU THEO NGÀY (CHART.JS) -->
        <div class="col-lg-7">
            <div class="pcx-panel p-3 p-md-4 h-100">
                <h2 class="h5 fw-semibold mb-3">Biểu đồ doanh thu theo ngày</h2>
                <c:choose>
                    <c:when test="${not empty revenueList}">
                        <div style="position: relative; height: 320px;">
                            <canvas id="revenueChart" role="img" aria-label="Biểu đồ doanh thu theo ngày"></canvas>
                        </div>
                        <div class="table-responsive mt-4">
                            <table class="table table-sm pcx-table small mb-0">
                                <thead class="text-nowrap">
                                    <tr>
                                        <th>Ngày thanh toán</th>
                                        <th class="text-center">Số giao dịch</th>
                                        <th class="text-end">Doanh thu</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="r" items="${revenueList}">
                                        <tr>
                                            <td class="luna-tabular text-nowrap"><fmt:formatDate value="${r[0]}" pattern="dd/MM/yyyy"/></td>
                                            <td class="text-center luna-tabular">${r[1]}</td>
                                            <td class="text-end luna-tabular fw-semibold text-nowrap"><fmt:formatNumber value="${r[2]}" pattern="#,##0"/> đ</td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <p class="text-muted text-center py-5 mb-0">Không có giao dịch doanh thu nào trong khoảng ngày đã chọn.</p>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <!-- TOP 5 PHÒNG ĐẶT NHIỀU NHẤT -->
        <div class="col-lg-5">
            <div class="pcx-panel p-3 p-md-4 h-100">
                <h2 class="h5 fw-semibold mb-3">Top 5 phòng đặt nhiều nhất</h2>
                <div class="table-responsive">
                    <table class="table pcx-table align-middle mb-0">
                        <thead class="text-nowrap">
                            <tr>
                                <th>#</th>
                                <th>Phòng</th>
                                <th class="text-center">Lượt đặt</th>
                                <th class="text-end">Tiền phòng</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="room" items="${topRooms}" varStatus="st">
                                <tr>
                                    <td class="fw-bold luna-tabular">${st.index + 1}</td>
                                    <td>
                                        <div class="fw-semibold"><c:out value="${room[1]}"/></div>
                                        <small class="text-muted"><c:out value="${room[2]}"/></small>
                                    </td>
                                    <td class="text-center text-nowrap">
                                        <span class="pcx-badge pcx-badge-info luna-tabular">${room[4]} lượt</span>
                                    </td>
                                    <td class="text-end luna-tabular fw-semibold text-nowrap">
                                        <fmt:formatNumber value="${room[5]}" pattern="#,##0"/> đ
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty topRooms}">
                                <tr><td colspan="4" class="text-center text-muted py-4">Chưa có dữ liệu đặt phòng.</td></tr>
                            </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</div>

<!-- CHART.JS: ĐỔ MẢNG SỐ LIỆU TRỰC TIẾP BẰNG JSTL (KHÔNG DÙNG API/AJAX) -->
<c:if test="${not empty revenueList}">
<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.3/dist/chart.umd.min.js"></script>
<script>
    const labels = [
        <c:forEach var="r" items="${revenueList}" varStatus="st">
            '<fmt:formatDate value="${r[0]}" pattern="dd/MM/yyyy"/>'${!st.last ? ',' : ''}
        </c:forEach>
    ];
    const revenues = [
        <c:forEach var="r" items="${revenueList}" varStatus="st">
            <fmt:formatNumber value="${r[2]}" pattern="0" groupingUsed="false"/>${!st.last ? ',' : ''}
        </c:forEach>
    ];
    const reduceMotion = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;

    new Chart(document.getElementById('revenueChart'), {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [{
                label: 'Doanh thu (VNĐ)',
                data: revenues,
                backgroundColor: 'rgba(184, 90, 50, 0.78)',
                borderColor: '#B85A32',
                borderWidth: 1,
                borderRadius: 6
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            animation: reduceMotion ? false : undefined,
            plugins: { legend: { display: false } },
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: {
                        callback: (value) => value.toLocaleString('vi-VN') + ' đ'
                    }
                }
            }
        }
    });
</script>
</c:if>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />