<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Quản lý Hóa đơn" scope="request" />
<fmt:setLocale value="vi_VN" scope="page" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />

<div class="container py-4 py-lg-5">
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-2">
        <div>
            <h1 class="h3 fw-semibold mb-1">Quản lý Hóa đơn &amp; Thu tiền</h1>
            <p class="text-muted mb-0">Theo dõi hóa đơn (10 dòng/trang), xem chi tiết phòng + dịch vụ và thu tiền tại quầy</p>
        </div>
        <span class="pcx-badge pcx-badge-neutral">Tổng cộng: <strong class="luna-tabular">${totalItems}</strong> hóa đơn</span>
    </div>

    <c:if test="${not empty message}">
        <div class="alert alert-success alert-dismissible fade show" role="status" aria-live="polite">
            <i class="bi bi-check-circle me-1" aria-hidden="true"></i> <c:out value="${message}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng thông báo"></button>
        </div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-danger alert-dismissible fade show" role="alert" aria-live="polite">
            <i class="bi bi-exclamation-triangle me-1" aria-hidden="true"></i> <c:out value="${error}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng thông báo"></button>
        </div>
    </c:if>

    <!-- BỘ LỌC TÌM KIẾM + LẬP NHANH HÓA ĐƠN -->
    <div class="pcx-filter-box p-3 mb-4">
        <div class="row g-3 align-items-end">
            <div class="col-lg-8">
                <form method="get" action="${pageContext.request.contextPath}/staff/hoa-don" class="row g-2 align-items-end">
                    <div class="col-md-5">
                        <label for="hdKeyword" class="form-label small fw-semibold mb-1">Tìm kiếm</label>
                        <input id="hdKeyword" type="text" name="keyword" value="<c:out value='${keyword}'/>"
                               class="form-control" autocomplete="off" placeholder="Mã HĐ, tên khách, số phòng…" />
                    </div>
                    <div class="col-md-4">
                        <label for="hdTrangThai" class="form-label small fw-semibold mb-1">Trạng thái</label>
                        <select id="hdTrangThai" name="trangThai" class="form-select">
                            <option value="">-- Tất cả trạng thái --</option>
                            <option value="Chưa thanh toán" ${selectedTrangThai == 'Chưa thanh toán' ? 'selected' : ''}>Chưa thanh toán</option>
                            <option value="Thanh toán một phần" ${selectedTrangThai == 'Thanh toán một phần' ? 'selected' : ''}>Thanh toán một phần</option>
                            <option value="Đã thanh toán" ${selectedTrangThai == 'Đã thanh toán' ? 'selected' : ''}>Đã thanh toán</option>
                            <option value="Đã hủy" ${selectedTrangThai == 'Đã hủy' ? 'selected' : ''}>Đã hủy</option>
                        </select>
                    </div>
                    <div class="col-md-3 d-flex gap-2">
                        <button type="submit" class="btn btn-pcx-primary flex-grow-1"><i class="bi bi-search me-1" aria-hidden="true"></i>Lọc</button>
                        <a href="${pageContext.request.contextPath}/staff/hoa-don" class="btn btn-pcx-outline" aria-label="Làm mới bộ lọc" title="Làm mới">
                            <i class="bi bi-arrow-clockwise" aria-hidden="true"></i>
                        </a>
                    </div>
                </form>
            </div>

            <div class="col-lg-4">
                <form method="post" action="${pageContext.request.contextPath}/staff/hoa-don" class="d-flex gap-2 align-items-end">
                    <input type="hidden" name="action" value="create" />
                    <div class="flex-grow-1">
                        <label for="hdDatPhong" class="form-label small fw-semibold mb-1">Lập hóa đơn cho đơn chưa có HĐ</label>
                        <select id="hdDatPhong" name="idDatPhong" class="form-select" required>
                            <option value="">-- Chọn đơn đặt phòng --</option>
                            <c:forEach var="dp" items="${unbilledBookings}">
                                <option value="${dp.idDatPhong}">
                                    Đơn #${dp.idDatPhong} - <c:out value="${mapPhong[dp.idPhong].soPhong}"/> (<c:out value="${mapKhachHang[dp.idKhachHang].hoTen}"/>)
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <button type="submit" class="btn btn-pcx-primary text-nowrap"><i class="bi bi-plus-circle me-1" aria-hidden="true"></i>Lập HĐ</button>
                </form>
            </div>
        </div>
    </div>

    <!-- BẢNG DANH SÁCH HÓA ĐƠN (10 DÒNG / TRANG) -->
    <div class="pcx-panel p-3 p-md-4 mb-4">
        <div class="table-responsive">
            <table class="table pcx-table align-middle mb-0">
                <thead>
                    <tr>
                        <th>Mã HĐ</th>
                        <th>Ngày lập</th>
                        <th>Khách hàng</th>
                        <th>Phòng</th>
                        <th>NV xử lý</th>
                        <th class="text-end">Tổng tiền</th>
                        <th class="text-end">Đã thu</th>
                        <th>Trạng thái</th>
                        <th class="text-end">Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="row" items="${invoices}">
                        <c:url var="detailUrl" value="/staff/hoa-don">
                            <c:param name="detailId" value="${row[0]}" />
                            <c:param name="page" value="${currentPage}" />
                            <c:param name="trangThai" value="${selectedTrangThai}" />
                            <c:param name="keyword" value="${keyword}" />
                        </c:url>
                        <tr class="${detailHD != null && detailHD.idHoaDon == row[0] ? 'table-primary' : ''}">
                            <td class="luna-tabular fw-semibold">#${row[0]}</td>
                            <td class="small luna-tabular"><fmt:formatDate value="${row[1]}" pattern="dd/MM/yyyy HH:mm"/></td>
                            <td><c:out value="${row[6]}"/></td>
                            <td><span class="fw-semibold"><c:out value="${row[7]}"/></span></td>
                            <td class="small"><c:out value="${row[8]}"/></td>
                            <td class="text-end luna-tabular fw-semibold"><fmt:formatNumber value="${row[2]}" pattern="#,##0"/> đ</td>
                            <td class="text-end luna-tabular text-success"><fmt:formatNumber value="${row[5]}" pattern="#,##0"/> đ</td>
                            <td>
                                <c:choose>
                                    <c:when test="${row[3] == 'Đã thanh toán'}"><span class="pcx-badge pcx-badge-success"><c:out value="${row[3]}"/></span></c:when>
                                    <c:when test="${row[3] == 'Thanh toán một phần'}"><span class="pcx-badge pcx-badge-warning"><c:out value="${row[3]}"/></span></c:when>
                                    <c:when test="${row[3] == 'Đã hủy'}"><span class="pcx-badge pcx-badge-danger"><c:out value="${row[3]}"/></span></c:when>
                                    <c:otherwise><span class="pcx-badge pcx-badge-info"><c:out value="${row[3]}"/></span></c:otherwise>
                                </c:choose>
                            </td>
                            <td class="text-end">
                                <a href="${detailUrl}" class="btn btn-sm btn-pcx-outline text-nowrap">
                                    <i class="bi bi-eye me-1" aria-hidden="true"></i>Chi tiết
                                </a>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty invoices}">
                        <tr>
                            <td colspan="9" class="text-center text-muted py-4">Không tìm thấy hóa đơn phù hợp.</td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>

        <!-- PHÂN TRANG -->
        <c:if test="${totalPages > 1}">
            <nav class="mt-3 d-flex justify-content-center" aria-label="Phân trang hóa đơn">
                <ul class="pagination pcx-pagination mb-0">
                    <c:url var="prevUrl" value="/staff/hoa-don">
                        <c:param name="page" value="${currentPage - 1}" />
                        <c:param name="trangThai" value="${selectedTrangThai}" />
                        <c:param name="keyword" value="${keyword}" />
                    </c:url>
                    <li class="page-item ${currentPage <= 1 ? 'disabled' : ''}">
                        <a class="page-link" href="${prevUrl}"${currentPage <= 1 ? ' tabindex="-1" aria-disabled="true"' : ''}>Trước</a>
                    </li>
                    <c:forEach begin="1" end="${totalPages}" var="p">
                        <c:url var="pageUrl" value="/staff/hoa-don">
                            <c:param name="page" value="${p}" />
                            <c:param name="trangThai" value="${selectedTrangThai}" />
                            <c:param name="keyword" value="${keyword}" />
                        </c:url>
                        <li class="page-item ${p == currentPage ? 'active' : ''}">
                            <a class="page-link luna-tabular" href="${pageUrl}"${p == currentPage ? ' aria-current="page"' : ''}>${p}</a>
                        </li>
                    </c:forEach>
                    <c:url var="nextUrl" value="/staff/hoa-don">
                        <c:param name="page" value="${currentPage + 1}" />
                        <c:param name="trangThai" value="${selectedTrangThai}" />
                        <c:param name="keyword" value="${keyword}" />
                    </c:url>
                    <li class="page-item ${currentPage >= totalPages ? 'disabled' : ''}">
                        <a class="page-link" href="${nextUrl}"${currentPage >= totalPages ? ' tabindex="-1" aria-disabled="true"' : ''}>Sau</a>
                    </li>
                </ul>
            </nav>
        </c:if>
    </div>

    <!-- CHI TIẾT HÓA ĐƠN + THU TIỀN TẠI QUẦY + ADMIN HỦY HÓA ĐƠN -->
    <c:if test="${not empty detailHD}">
        <div class="pcx-panel p-3 p-md-4">
            <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
                <div class="d-flex flex-wrap align-items-center gap-2">
                    <h2 class="h5 fw-semibold mb-0">
                        Chi tiết Hóa đơn #${detailHD.idHoaDon}
                        <small class="text-muted fw-normal">(Đơn đặt #${detailDP.idDatPhong})</small>
                    </h2>
                    <c:choose>
                        <c:when test="${detailHD.trangThai == 'Đã thanh toán'}"><span class="pcx-badge pcx-badge-success"><c:out value="${detailHD.trangThai}"/></span></c:when>
                        <c:when test="${detailHD.trangThai == 'Thanh toán một phần'}"><span class="pcx-badge pcx-badge-warning"><c:out value="${detailHD.trangThai}"/></span></c:when>
                        <c:when test="${detailHD.trangThai == 'Đã hủy'}"><span class="pcx-badge pcx-badge-danger"><c:out value="${detailHD.trangThai}"/></span></c:when>
                        <c:otherwise><span class="pcx-badge pcx-badge-info"><c:out value="${detailHD.trangThai}"/></span></c:otherwise>
                    </c:choose>
                </div>
                <div class="d-flex gap-2">
                    <!-- Tính lại tổng tiền nếu vừa thêm dịch vụ -->
                    <c:if test="${detailHD.trangThai != 'Đã thanh toán' && detailHD.trangThai != 'Đã hủy'}">
                        <form method="post" action="${pageContext.request.contextPath}/staff/hoa-don" class="d-inline">
                            <input type="hidden" name="action" value="create" />
                            <input type="hidden" name="idDatPhong" value="${detailDP.idDatPhong}" />
                            <button type="submit" class="btn btn-sm btn-pcx-outline">
                                <i class="bi bi-calculator me-1" aria-hidden="true"></i>Tính lại tổng tiền
                            </button>
                        </form>
                    </c:if>

                    <!-- CHỈ ADMIN ĐƯỢC HỦY HÓA ĐƠN -->
                    <c:if test="${isAdmin && detailHD.trangThai != 'Đã thanh toán' && detailHD.trangThai != 'Đã hủy'}">
                        <form method="post" action="${pageContext.request.contextPath}/staff/hoa-don" class="d-inline"
                              onsubmit="return confirm('Xác nhận hủy hóa đơn #${detailHD.idHoaDon}?');">
                            <input type="hidden" name="action" value="cancel" />
                            <input type="hidden" name="idHoaDon" value="${detailHD.idHoaDon}" />
                            <button type="submit" class="btn btn-sm btn-danger">
                                <i class="bi bi-x-circle me-1" aria-hidden="true"></i>Hủy hóa đơn (Admin)
                            </button>
                        </form>
                    </c:if>
                </div>
            </div>

            <div class="row g-4">
                <div class="col-lg-7">
                    <div class="row g-2 small mb-3">
                        <div class="col-sm-6"><strong>Khách hàng:</strong> <c:out value="${detailKH.hoTen}"/> (<c:out value="${detailKH.sdt}"/>)</div>
                        <div class="col-sm-6"><strong>Phòng:</strong> <c:out value="${detailPhong.soPhong}"/> – <c:out value="${detailLoaiPhong.tenLoai}"/></div>
                        <div class="col-sm-6"><strong>Check-in / Check-out:</strong>
                            <span class="luna-tabular"><fmt:formatDate value="${detailDP.ngayCheckin}" pattern="dd/MM/yyyy"/> – <fmt:formatDate value="${detailDP.ngayCheckout}" pattern="dd/MM/yyyy"/></span>
                        </div>
                        <div class="col-sm-6"><strong>Ngày lập hóa đơn:</strong>
                            <span class="luna-tabular"><fmt:formatDate value="${detailHD.ngayLap}" pattern="dd/MM/yyyy HH:mm"/></span>
                        </div>
                        <div class="col-sm-12"><strong>Nhân viên phụ trách:</strong>
                            <c:out value="${detailNV != null ? detailNV.hoTen : 'Khách đặt Online'}"/>
                        </div>
                    </div>

                    <h3 class="h6 fw-semibold mb-2">Khoản mục tiền phòng &amp; dịch vụ</h3>
                    <div class="table-responsive mb-3">
                        <table class="table table-sm pcx-table small mb-0">
                            <thead>
                                <tr>
                                    <th>Khoản mục</th>
                                    <th class="text-center">SL</th>
                                    <th class="text-end">Đơn giá</th>
                                    <th class="text-end">Thành tiền</th>
                                </tr>
                            </thead>
                            <tbody>
                                <tr>
                                    <td class="fw-semibold">Tiền phòng (<c:out value="${detailPhong.soPhong}"/>)</td>
                                    <td class="text-center">—</td>
                                    <td class="text-end luna-tabular"><fmt:formatNumber value="${detailDP.giaPhong}" pattern="#,##0"/> đ/đêm</td>
                                    <td class="text-end luna-tabular fw-semibold"><fmt:formatNumber value="${tienPhong}" pattern="#,##0"/> đ</td>
                                </tr>
                                <c:forEach var="ct" items="${listDichVu}">
                                    <tr class="${ct.trangThai == 'Đã hủy' ? 'text-decoration-line-through text-muted' : ''}">
                                        <td><c:out value="${mapDichVu[ct.idDichVu].tenDichVu}"/> <span class="badge bg-light text-dark"><c:out value="${ct.trangThai}"/></span></td>
                                        <td class="text-center luna-tabular">${ct.soLuong}</td>
                                        <td class="text-end luna-tabular"><fmt:formatNumber value="${ct.donGia}" pattern="#,##0"/> đ</td>
                                        <td class="text-end luna-tabular"><fmt:formatNumber value="${ct.thanhTien}" pattern="#,##0"/> đ</td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>

                    <h3 class="h6 fw-semibold mb-2">Lịch sử thu tiền</h3>
                    <div class="table-responsive">
                        <table class="table table-sm pcx-table small mb-0">
                            <thead>
                                <tr>
                                    <th>Ngày thu</th>
                                    <th>Phương thức</th>
                                    <th>Nhân viên thu</th>
                                    <th class="text-end">Số tiền</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="tt" items="${listThanhToan}">
                                    <tr>
                                        <td class="luna-tabular"><fmt:formatDate value="${tt.ngayThanhToan}" pattern="dd/MM/yyyy HH:mm"/></td>
                                        <td><c:out value="${tt.phuongThuc}"/></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${tt.idNhanVien != null}"><c:out value="${mapNhanVien[tt.idNhanVien].hoTen}"/></c:when>
                                                <c:otherwise><span class="text-muted">Khách tự thanh toán</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td class="text-end luna-tabular fw-semibold"><fmt:formatNumber value="${tt.soTien}" pattern="#,##0"/> đ</td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty listThanhToan}">
                                    <tr><td colspan="4" class="text-center text-muted">Chưa có lần thanh toán nào.</td></tr>
                                </c:if>
                            </tbody>
                        </table>
                    </div>
                </div>

                <!-- CỘT PHẢI: TỔNG KẾT & FORM THU TIỀN TẠI QUẦY -->
                <div class="col-lg-5">
                    <div class="p-3 rounded mb-3" style="background: rgba(63, 105, 91, 0.08);">
                        <div class="d-flex justify-content-between mb-1">
                            <span>Tổng cộng hóa đơn:</span>
                            <strong class="luna-tabular"><fmt:formatNumber value="${detailHD.tongTien}" pattern="#,##0"/> đ</strong>
                        </div>
                        <div class="d-flex justify-content-between mb-1 text-success">
                            <span>Đã thanh toán:</span>
                            <strong class="luna-tabular"><fmt:formatNumber value="${daThanhToan}" pattern="#,##0"/> đ</strong>
                        </div>
                        <div class="d-flex justify-content-between border-top pt-2 mt-1">
                            <span class="fw-semibold">Còn phải thu:</span>
                            <strong class="luna-tabular text-danger"><fmt:formatNumber value="${conLai}" pattern="#,##0"/> đ</strong>
                        </div>
                    </div>

                    <c:if test="${conLai > 0 && detailHD.trangThai != 'Đã hủy'}">
                        <form method="post" action="${pageContext.request.contextPath}/staff/hoa-don" class="border rounded p-3">
                            <h3 class="h6 fw-semibold mb-3"><i class="bi bi-cash-coin me-1" aria-hidden="true"></i>Thu tiền tại quầy</h3>
                            <input type="hidden" name="action" value="pay" />
                            <input type="hidden" name="idHoaDon" value="${detailHD.idHoaDon}" />
                            <div class="mb-3">
                                <label for="hdSoTien" class="form-label small fw-semibold">Số tiền thu (VNĐ)</label>
                                <input id="hdSoTien" type="number" name="soTien" class="form-control luna-tabular"
                                       value="<fmt:formatNumber value='${conLai}' pattern='0'/>"
                                       min="1" max="<fmt:formatNumber value='${conLai}' pattern='0'/>" step="1" required />
                            </div>
                            <div class="mb-3">
                                <label for="hdPhuongThuc" class="form-label small fw-semibold">Phương thức</label>
                                <select id="hdPhuongThuc" name="phuongThuc" class="form-select" required>
                                    <option value="Tiền mặt">Tiền mặt</option>
                                    <option value="Chuyển khoản">Chuyển khoản</option>
                                </select>
                            </div>
                            <button type="submit" class="btn btn-pcx-primary w-100">
                                <i class="bi bi-check2-circle me-1" aria-hidden="true"></i>Xác nhận thu tiền
                            </button>
                        </form>
                    </c:if>
                </div>
            </div>
        </div>
    </c:if>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />