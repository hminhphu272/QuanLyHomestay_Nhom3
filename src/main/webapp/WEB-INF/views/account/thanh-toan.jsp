<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Thanh toán & Biên lai" scope="request" />
<fmt:setLocale value="vi_VN" scope="page" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />

<div class="container py-4 py-lg-5">
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-2">
        <div>
            <h1 class="h3 fw-semibold mb-1">Thanh toán &amp; Biên lai</h1>
            <p class="text-muted mb-0 luna-no-print">Theo dõi hóa đơn lưu trú, thanh toán trực tuyến và xem biên lai giao dịch</p>
        </div>
        <c:if test="${not empty khachHang}">
            <span class="pcx-badge pcx-badge-neutral"><i class="bi bi-person me-1" aria-hidden="true"></i><c:out value="${khachHang.hoTen}"/></span>
        </c:if>
    </div>

    <c:if test="${not empty message}">
        <div class="alert alert-success alert-dismissible fade show luna-no-print" role="status" aria-live="polite">
            <i class="bi bi-check-circle me-1" aria-hidden="true"></i> <c:out value="${message}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng thông báo"></button>
        </div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-danger alert-dismissible fade show luna-no-print" role="alert" aria-live="polite">
            <i class="bi bi-exclamation-triangle me-1" aria-hidden="true"></i> <c:out value="${error}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng thông báo"></button>
        </div>
    </c:if>

    <div class="row g-4">
        <!-- CỘT TRÁI: DANH SÁCH ĐƠN & HÓA ĐƠN CỦA KHÁCH -->
        <div class="col-lg-7 luna-no-print">
            <div class="pcx-panel overflow-hidden">
                <div class="pcx-panel-header">
                    <h2 class="h5 fw-semibold mb-0">Đơn đặt phòng &amp; Hóa đơn của bạn</h2>
                </div>
                <div class="table-responsive">
                    <table class="table pcx-table table-sm align-middle mb-0">
                        <thead>
                            <tr>
                                <th class="text-nowrap">Mã</th>
                                <th style="min-width: 130px;">Phòng</th>
                                <th class="text-nowrap">Nhận – Trả</th>
                                <th class="text-end text-nowrap">Tổng tiền</th>
                                <th class="text-nowrap">Trạng thái</th>
                                <th class="text-end text-nowrap">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="dp" items="${myBookings}">
                                <c:set var="p" value="${mapPhong[dp.idPhong]}" />
                                <c:set var="hd" value="${mapHoaDon[dp.idDatPhong]}" />
                                <tr class="${selectedDP != null && selectedDP.idDatPhong == dp.idDatPhong ? 'table-primary' : ''}">
                                    <td class="luna-tabular fw-semibold text-nowrap">#${dp.idDatPhong}</td>
                                    <td>
                                        <div class="fw-semibold text-nowrap"><c:out value="${p.soPhong}"/></div>
                                        <small class="text-muted d-block"><c:out value="${mapLoaiPhong[p.idLoaiPhong].tenLoai}"/></small>
                                    </td>
                                    <td class="small luna-tabular text-nowrap">
                                        <div><fmt:formatDate value="${dp.ngayCheckin}" pattern="dd/MM/yyyy"/></div>
                                        <div class="text-muted">→ <fmt:formatDate value="${dp.ngayCheckout}" pattern="dd/MM/yyyy"/></div>
                                    </td>
                                    <td class="text-end luna-tabular fw-semibold text-nowrap">
                                        <c:choose>
                                            <c:when test="${hd != null}">
                                                <fmt:formatNumber value="${hd.tongTien}" pattern="#,##0"/> đ
                                            </c:when>
                                            <c:otherwise><span class="text-muted small">Chưa lập</span></c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td class="text-nowrap">
                                        <c:choose>
                                            <c:when test="${hd == null}">
                                                <span class="pcx-badge pcx-badge-neutral d-inline-block">Chưa lập HĐ</span>
                                            </c:when>
                                            <c:when test="${hd.trangThai == 'Đã thanh toán'}">
                                                <span class="pcx-badge pcx-badge-success d-inline-block"><c:out value="${hd.trangThai}"/></span>
                                            </c:when>
                                            <c:when test="${hd.trangThai == 'Thanh toán một phần'}">
                                                <span class="pcx-badge pcx-badge-warning d-inline-block"><c:out value="${hd.trangThai}"/></span>
                                            </c:when>
                                            <c:when test="${hd.trangThai == 'Đã hủy'}">
                                                <span class="pcx-badge pcx-badge-danger d-inline-block"><c:out value="${hd.trangThai}"/></span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="pcx-badge pcx-badge-info d-inline-block"><c:out value="${hd.trangThai}"/></span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td class="text-end text-nowrap">
                                        <c:url var="detailPayUrl" value="/account/thanh-toan">
                                            <c:param name="idDatPhong" value="${dp.idDatPhong}" />
                                        </c:url>
                                        <a href="${detailPayUrl}" class="btn btn-sm btn-pcx-outline px-2 py-1 text-nowrap">
                                            <i class="bi bi-receipt me-1" aria-hidden="true"></i>Chi tiết
                                        </a>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty myBookings}">
                                <tr>
                                    <td colspan="6" class="text-center text-muted py-4">Bạn chưa có đơn đặt phòng nào cần thanh toán.</td>
                                </tr>
                            </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>

        <!-- CỘT PHẢI: BIÊN LAI & FORM THANH TOÁN TRỰC TUYẾN -->
        <div class="col-lg-5 luna-print-receipt">
            <div class="pcx-panel p-3 p-md-4">
                <c:choose>
                    <c:when test="${not empty selectedDP}">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <h2 class="h5 fw-semibold mb-0">
                                <c:choose>
                                    <c:when test="${not empty selectedHD}">Biên lai Hóa đơn #${selectedHD.idHoaDon}</c:when>
                                    <c:otherwise>Tạm tính Đơn #${selectedDP.idDatPhong}</c:otherwise>
                                </c:choose>
                            </h2>
                            <c:if test="${not empty selectedHD}">
                                <button type="button" onclick="window.print()" class="btn btn-sm btn-pcx-outline text-nowrap luna-no-print">
                                    <i class="bi bi-printer me-1" aria-hidden="true"></i>In biên lai
                                </button>
                            </c:if>
                        </div>

                        <div class="small mb-3">
                            <div class="d-flex justify-content-between py-1 border-bottom">
                                <span class="text-muted">Phòng / Đơn đặt:</span>
                                <span class="fw-semibold"><c:out value="${mapPhong[selectedDP.idPhong].soPhong}"/> (Đơn #${selectedDP.idDatPhong})</span>
                            </div>
                            <c:if test="${not empty selectedHD}">
                                <div class="d-flex justify-content-between py-1 border-bottom">
                                    <span class="text-muted">Ngày lập hóa đơn:</span>
                                    <span class="luna-tabular"><fmt:formatDate value="${selectedHD.ngayLap}" pattern="dd/MM/yyyy HH:mm"/></span>
                                </div>
                            </c:if>
                            <div class="d-flex justify-content-between py-1 border-bottom">
                                <span class="text-muted">Tiền phòng:</span>
                                <span class="luna-tabular fw-semibold"><fmt:formatNumber value="${tienPhong}" pattern="#,##0"/> đ</span>
                            </div>
                        </div>

                        <c:if test="${not empty listDichVu}">
                            <div class="mb-3">
                                <div class="small fw-semibold mb-1">Dịch vụ phát sinh:</div>
                                <ul class="list-group list-group-flush small">
                                    <c:forEach var="ct" items="${listDichVu}">
                                        <c:if test="${ct.trangThai != 'Đã hủy'}">
                                            <li class="list-group-item px-0 py-1 d-flex justify-content-between bg-transparent">
                                                <span><c:out value="${mapDichVu[ct.idDichVu].tenDichVu}"/> (x${ct.soLuong})</span>
                                                <span class="luna-tabular text-nowrap"><fmt:formatNumber value="${ct.thanhTien}" pattern="#,##0"/> đ</span>
                                            </li>
                                        </c:if>
                                    </c:forEach>
                                </ul>
                            </div>
                        </c:if>

                        <div class="p-3 rounded mb-3" style="background: rgba(184, 90, 50, 0.08);">
                            <div class="d-flex justify-content-between mb-1">
                                <span>Tổng hóa đơn:</span>
                                <strong class="luna-tabular text-nowrap"><fmt:formatNumber value="${previewTongTien}" pattern="#,##0"/> đ</strong>
                            </div>
                            <div class="d-flex justify-content-between mb-1 text-success">
                                <span>Đã thanh toán:</span>
                                <strong class="luna-tabular text-nowrap"><fmt:formatNumber value="${daThanhToan}" pattern="#,##0"/> đ</strong>
                            </div>
                            <div class="d-flex justify-content-between border-top pt-2 mt-1">
                                <span class="fw-semibold">Còn lại cần trả:</span>
                                <strong class="luna-tabular text-danger text-nowrap"><fmt:formatNumber value="${conLai}" pattern="#,##0"/> đ</strong>
                            </div>
                        </div>

                        <!-- Form thanh toán online khi vẫn còn số tiền cần trả -->
                        <c:if test="${conLai > 0 && (empty selectedHD || selectedHD.trangThai != 'Đã hủy')}">
                            <form method="post" action="${ctx}/account/thanh-toan" class="mb-4 luna-no-print">
                                <input type="hidden" name="idDatPhong" value="${selectedDP.idDatPhong}" />
                                <div class="mb-3">
                                    <label for="ttSoTien" class="form-label small fw-semibold">Số tiền thanh toán (VNĐ)</label>
                                    <input id="ttSoTien" type="number" name="soTien" class="form-control luna-tabular"
                                           value="<fmt:formatNumber value='${conLai}' pattern='0'/>"
                                           min="1" max="<fmt:formatNumber value='${conLai}' pattern='0'/>" step="1" required />
                                </div>
                                <div class="mb-3">
                                    <label for="ttPhuongThuc" class="form-label small fw-semibold">Phương thức thanh toán</label>
                                    <select id="ttPhuongThuc" name="phuongThuc" class="form-select" required>
                                        <option value="Chuyển khoản">Chuyển khoản ngân hàng / Quét mã QR</option>
                                    </select>
                                </div>

                                <div class="luna-qr-box mb-3">
                                    <div class="d-flex justify-content-between align-items-center mb-2">
                                        <span class="pcx-badge pcx-badge-info"><i class="bi bi-qr-code-scan" aria-hidden="true"></i>VietQR</span>
                                        <span class="small text-muted fw-medium">Chuyển khoản nhanh 24/7</span>
                                    </div>
                                    <div class="text-center my-2">
                                        <div class="luna-qr-frame">
                                            <img src="${ctx}/images/qr-thanh-toan.svg?v=1"
                                                 alt="Mã QR chuyển khoản LUNA Homestay"
                                                 width="156" height="156" class="img-fluid">
                                        </div>
                                    </div>
                                    <div class="luna-qr-meta mt-2">
                                        <div class="luna-qr-meta-row">
                                            <span class="text-muted">Ngân hàng</span>
                                            <span class="fw-semibold text-end">MB Bank (Quân Đội)</span>
                                        </div>
                                        <div class="luna-qr-meta-row">
                                            <span class="text-muted">Số tài khoản</span>
                                            <span class="d-inline-flex align-items-center gap-1">
                                                <strong class="luna-tabular">0902 845 758</strong>
                                                <button type="button" class="luna-copy-btn" data-copy="0902845758" aria-label="Sao chép số tài khoản">
                                                    <i class="bi bi-copy" aria-hidden="true"></i><span>Chép</span>
                                                </button>
                                            </span>
                                        </div>
                                        <div class="luna-qr-meta-row">
                                            <span class="text-muted">Chủ tài khoản</span>
                                            <span class="fw-semibold text-end">LUNA HOMESTAY DA LAT</span>
                                        </div>
                                        <div class="luna-qr-meta-row">
                                            <span class="text-muted">Nội dung CK</span>
                                            <span class="d-inline-flex align-items-center gap-1">
                                                <strong class="luna-tabular">LUNA DON ${selectedDP.idDatPhong}</strong>
                                                <button type="button" class="luna-copy-btn" data-copy="LUNA DON ${selectedDP.idDatPhong}" aria-label="Sao chép nội dung chuyển khoản">
                                                    <i class="bi bi-copy" aria-hidden="true"></i><span>Chép</span>
                                                </button>
                                            </span>
                                        </div>
                                        <div class="luna-qr-meta-row">
                                            <span class="text-muted">Số tiền</span>
                                            <strong id="lunaQrAmount" class="luna-tabular text-danger"><fmt:formatNumber value="${conLai}" pattern="#,##0"/> đ</strong>
                                        </div>
                                    </div>
                                    <p class="small text-muted mb-0 mt-2">
                                        Quét mã bằng ứng dụng ngân hàng hoặc ví điện tử, sau đó bấm xác nhận bên dưới để hoàn tất.
                                    </p>
                                </div>

                                <button type="submit" class="btn btn-pcx-primary w-100">
                                    <i class="bi bi-credit-card me-1" aria-hidden="true"></i>Xác nhận thanh toán trực tuyến
                                </button>
                            </form>
                        </c:if>

                        <!-- Lịch sử giao dịch -->
                        <h3 class="h6 fw-semibold mb-2">Lịch sử thanh toán</h3>
                        <c:choose>
                            <c:when test="${not empty listThanhToan}">
                                <div class="table-responsive">
                                    <table class="table table-sm pcx-table small mb-0">
                                        <thead>
                                            <tr>
                                                <th class="text-nowrap">Thời gian</th>
                                                <th class="text-nowrap">Phương thức</th>
                                                <th class="text-end text-nowrap">Số tiền</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:forEach var="tt" items="${listThanhToan}">
                                                <tr>
                                                    <td class="luna-tabular text-nowrap"><fmt:formatDate value="${tt.ngayThanhToan}" pattern="dd/MM/yyyy HH:mm"/></td>
                                                    <td class="text-nowrap"><c:out value="${tt.phuongThuc}"/></td>
                                                    <td class="text-end luna-tabular fw-semibold text-nowrap"><fmt:formatNumber value="${tt.soTien}" pattern="#,##0"/> đ</td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <p class="text-muted small mb-0">Chưa có giao dịch thanh toán nào cho hóa đơn này.</p>
                            </c:otherwise>
                        </c:choose>
                    </c:when>
                    <c:otherwise>
                        <div class="text-center text-muted py-5">
                            <i class="bi bi-receipt-cutoff fs-1 d-block mb-2" aria-hidden="true"></i>
                            Chọn nút <strong>Chi tiết</strong> ở một đơn đặt phòng bên trái để thanh toán hoặc xem biên lai.
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</div>

<script>
(function () {
    var amountInput = document.getElementById('ttSoTien');
    var qrAmount = document.getElementById('lunaQrAmount');
    if (amountInput && qrAmount) {
        var fmt = new Intl.NumberFormat('vi-VN');
        amountInput.addEventListener('input', function () {
            var val = Number(amountInput.value);
            if (!Number.isFinite(val) || val < 0) val = 0;
            qrAmount.textContent = fmt.format(Math.round(val)) + ' đ';
        });
    }

    document.querySelectorAll('.luna-copy-btn').forEach(function (btn) {
        btn.addEventListener('click', function () {
            var text = btn.getAttribute('data-copy') || '';
            var icon = btn.querySelector('i');
            var label = btn.querySelector('span');
            var markCopied = function () {
                btn.classList.add('is-copied');
                if (icon) icon.className = 'bi bi-check-lg';
                if (label) label.textContent = 'Đã chép';
                setTimeout(function () {
                    btn.classList.remove('is-copied');
                    if (icon) icon.className = 'bi bi-copy';
                    if (label) label.textContent = 'Chép';
                }, 1500);
            };
            if (navigator.clipboard && navigator.clipboard.writeText) {
                navigator.clipboard.writeText(text).then(markCopied).catch(function () {});
            } else {
                var ta = document.createElement('textarea');
                ta.value = text;
                ta.style.position = 'fixed';
                ta.style.opacity = '0';
                document.body.appendChild(ta);
                ta.select();
                try {
                    document.execCommand('copy');
                    markCopied();
                } finally {
                    document.body.removeChild(ta);
                }
            }
        });
    });
})();
</script>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />