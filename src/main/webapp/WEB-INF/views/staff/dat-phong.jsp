<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Đặt phòng tại quầy" scope="request" />
<fmt:setLocale value="vi_VN" scope="page" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />
<section class="container py-4 py-lg-5">
  <h1 class="pcx-section-title mb-3">Đặt phòng tại quầy</h1>
  <c:if test="${not empty message}"><div class="alert alert-success" role="status" aria-live="polite"><c:out value="${message}"/></div></c:if>
  <c:if test="${not empty error}"><div class="alert alert-danger" role="alert" aria-live="polite"><c:out value="${error}"/></div></c:if>
  <div class="pcx-panel p-3 p-md-4">
    <form method="post" action="${ctx}/staff/dat-phong" class="row g-3">
      <div class="col-md-6"><label class="form-label" for="hoTen">Tên khách</label><input class="form-control" id="hoTen" name="hoTen" maxlength="100" autocomplete="off" required value="<c:out value='${param.hoTen}'/>"/></div>
      <div class="col-md-6"><label class="form-label" for="sdt">Số điện thoại</label><input class="form-control luna-tabular" id="sdt" name="sdt" type="tel" inputmode="tel" autocomplete="off" pattern="[0-9+(). -]{9,15}" title="Gồm 9–15 chữ số" placeholder="Nhập số điện thoại" required value="<c:out value='${param.sdt}'/>"/></div>
      <div class="col-md-6"><label class="form-label" for="cccd">CCCD</label><input class="form-control luna-tabular" id="cccd" name="cccd" inputmode="numeric" autocomplete="off" pattern="[0-9]{9,20}" title="Gồm 9–20 chữ số" placeholder="Nhập số CCCD / CMND" required value="<c:out value='${param.cccd}'/>"/></div>
      <div class="col-md-6"><label class="form-label" for="idPhong">Phòng</label><select class="form-select" id="idPhong" name="idPhong" required><option value="">Chọn phòng</option><c:forEach var="room" items="${rooms}"><c:if test="${room.trangThai != 'Bảo trì'}"><option value="${room.idPhong}" ${param.idPhong == room.idPhong ? 'selected' : ''}>Phòng <c:out value="${room.soPhong}"/> (<c:out value="${room.trangThai}"/>)</option></c:if></c:forEach></select></div>
      <div class="col-md-6"><label class="form-label" for="ngayCheckin">Ngày nhận</label><input class="form-control" id="ngayCheckin" name="ngayCheckin" type="date" min="<c:out value='${today}'/>" required value="<c:out value='${param.ngayCheckin}'/>"/></div>
      <div class="col-md-6"><label class="form-label" for="ngayCheckout">Ngày trả</label><input class="form-control" id="ngayCheckout" name="ngayCheckout" type="date" min="<c:out value='${today}'/>" required value="<c:out value='${param.ngayCheckout}'/>"/></div>
      <div class="col-12"><button class="btn btn-pcx-primary" type="submit">Tạo đặt phòng</button></div>
    </form>
  </div>
  <div class="d-flex justify-content-between align-items-center mt-5 mb-3"><h2 class="h4 fw-semibold mb-0">Danh sách đơn đặt phòng</h2><span class="pcx-badge pcx-badge-neutral luna-tabular">${empty bookings ? 0 : bookings.size()} đơn</span></div>
  <div class="pcx-panel overflow-hidden"><div class="table-responsive"><table class="table table-hover align-middle mb-0 pcx-table">
    <thead class="text-nowrap"><tr><th>Mã đơn</th><th>Khách hàng</th><th>Phòng</th><th>Thời gian</th><th>Hình thức</th><th>Trạng thái</th><th>Thao tác</th></tr></thead><tbody>
    <c:forEach var="b" items="${bookings}"><tr>
      <td class="luna-tabular fw-semibold">#<c:out value="${b.idDatPhong}"/></td>
      <td><div class="fw-semibold"><c:out value="${b.hoTen}"/></div><div class="small text-muted luna-tabular"><c:out value="${b.sdt}"/> · CCCD <c:out value="${b.cccd}"/></div></td>
      <td><div class="fw-semibold"><c:out value="${b.soPhong}"/></div><div class="small text-muted"><c:out value="${b.tenLoai}"/></div></td>
      <td class="luna-tabular text-nowrap"><fmt:formatDate value="${b.ngayCheckin}" pattern="dd/MM/yyyy"/> – <fmt:formatDate value="${b.ngayCheckout}" pattern="dd/MM/yyyy"/></td>
      <td><c:out value="${b.hinhThuc}"/></td>
      <td><span class="pcx-badge ${b.trangThai == 'Đã hủy' ? 'pcx-badge-danger' : b.trangThai == 'Đã đặt' ? 'pcx-badge-info' : b.trangThai == 'Đã nhận phòng' ? 'pcx-badge-warning' : 'pcx-badge-success'}"><c:out value="${b.trangThai}"/></span></td>
      <td><c:choose><c:when test="${b.trangThai == 'Đã đặt'}"><form method="post" action="${ctx}/staff/dat-phong"><input type="hidden" name="action" value="checkIn"><input type="hidden" name="idDatPhong" value="${b.idDatPhong}"><button class="btn btn-sm btn-pcx-primary text-nowrap">Check-in</button></form></c:when><c:when test="${b.trangThai == 'Đã nhận phòng'}"><form method="post" action="${ctx}/staff/dat-phong"><input type="hidden" name="action" value="checkOut"><input type="hidden" name="idDatPhong" value="${b.idDatPhong}"><button class="btn btn-sm btn-pcx-outline text-nowrap">Check-out</button></form></c:when><c:otherwise><span class="text-muted small">—</span></c:otherwise></c:choose></td>
    </tr></c:forEach>
    <c:if test="${empty bookings}"><tr><td colspan="7" class="text-center text-muted py-4">Chưa có đơn đặt phòng.</td></tr></c:if>
    </tbody></table></div></div>
</section>
<jsp:include page="/WEB-INF/views/layout/footer.jsp" />
