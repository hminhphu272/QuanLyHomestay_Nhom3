<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Trang chủ" scope="request" />
<fmt:setLocale value="vi_VN" scope="page" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />

<!-- HERO SHOWCASE (Photographic Pine Forest + Vintage Nocturnal Emblem) -->
<section class="luna-hero">
    <img src="https://images.unsplash.com/photo-1449158743715-0a90ebb6d2d8?auto=format&fit=crop&w=1800&q=80"
         alt="" aria-hidden="true" width="1800" height="1000" fetchpriority="high"
         onerror="this.style.display='none'" class="luna-hero-bg-img">
    <div class="luna-hero-scrim" aria-hidden="true"></div>
    <div class="luna-starfield" aria-hidden="true">
        <span class="luna-star luna-star-1"></span>
        <span class="luna-star luna-star-2"></span>
        <span class="luna-star luna-star-3"></span>
        <span class="luna-star luna-star-4"></span>
        <span class="luna-star luna-star-5"></span>
        <span class="luna-star luna-star-6"></span>
        <span class="luna-star luna-star-7"></span>
    </div>

    <div class="container luna-hero-inner">
        <div class="row align-items-center g-5">
            <div class="col-lg-7">
                <h1 class="luna-hero-title mb-3 luna-enter luna-enter-1">
                    Chốn dừng chân an yên dưới ánh trăng Đà Lạt
                </h1>
                <p class="luna-hero-meta mb-3 luna-enter luna-enter-2">
                    <i class="bi bi-geo-alt me-1" aria-hidden="true"></i>Ngoại ô Đà Lạt &middot; Không gian nghỉ dưỡng gỗ thông
                </p>
                <p class="luna-hero-subtitle mb-4 luna-enter luna-enter-3">
                    Ẩn mình nơi triền thông xanh mát, <span translate="no">LUNA</span> mang đến những căn phòng gỗ ấm áp đón ánh trăng đêm, sân vườn thảo mộc tĩnh lặng cùng bảng giá niêm yết minh bạch cho từng đêm nghỉ.
                </p>
                <div class="d-flex flex-wrap gap-3 luna-enter luna-enter-4">
                    <a href="${ctx}/phong" class="btn btn-pcx px-4 py-2">
                        <i class="bi bi-calendar2-check me-2" aria-hidden="true"></i>Tìm &amp; Đặt phòng
                    </a>
                    <a href="#story" class="btn btn-luna-ghost-light px-4 py-2">
                        Khám phá không gian
                    </a>
                </div>
            </div>

            <div class="col-lg-5">
                <div class="luna-hero-visual luna-enter luna-enter-2">
                    <div class="luna-emblem-ring">
                        <img src="${ctx}/images/logo.jpg" alt="Biểu tượng trăng khuyết và ngôi sao của LUNA Homestay"
                             width="194" height="194" fetchpriority="high" class="luna-emblem-img">
                    </div>
                    <p class="luna-emblem-caption">
                        “Đêm trăng cao nguyên — Bình yên từ ô cửa gỗ”
                    </p>
                    <div class="luna-live-strip">
                        <div>
                            <div class="luna-live-item-value" data-countup="${listPhong.size()}">${listPhong.size()}</div>
                            <div class="luna-live-item-label">Phòng đang phục vụ</div>
                        </div>
                        <div>
                            <div class="luna-live-item-value" data-countup="${mapLoaiPhong.size()}">${mapLoaiPhong.size()}</div>
                            <div class="luna-live-item-label">Hạng phòng nghỉ</div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</section>

<!-- CÂU CHUYỆN & TRẢI NGHIỆM ĐẶC TRƯNG -->
<section id="story" class="luna-story-section">
    <div class="container">
        <div class="row align-items-center g-5">
            <div class="col-lg-5 luna-reveal">
                <h2 class="pcx-section-title mb-3">Trải nghiệm nghỉ dưỡng mang nhịp thở rừng thông</h2>
                <p class="luna-lead-copy mb-4">
                    Được ấp ủ từ niềm yêu thích những đêm trăng cao nguyên tĩnh mịch, <span translate="no">LUNA</span> chăm chút từng khung cửa kính hướng thung lũng, mùi gỗ thông dịu nhẹ và tách trà ấm mỗi chiều để mỗi chuyến đi đều trở thành một khoảng lặng đáng nhớ.
                </p>

                <div class="d-flex flex-wrap gap-2 mb-3">
                    <a href="#room-showcase" class="btn btn-pcx btn-sm px-3">Xem các hạng phòng</a>
                    <a href="tel:0902845758" class="btn btn-pcx-outline btn-sm px-3">
                        <i class="bi bi-telephone me-1" aria-hidden="true"></i>Gọi tư vấn <span class="luna-tabular">0902 845 758</span>
                    </a>
                </div>

                <div class="luna-metrics-bar">
                    <div>
                        <div class="luna-metric-num" data-countup="4.9" data-decimals="1" data-suffix="/5">4,9/5</div>
                        <div class="luna-metric-label">Điểm đánh giá khách lưu trú</div>
                    </div>
                    <div>
                        <div class="luna-metric-num" data-countup="1200" data-suffix="+">1.200+</div>
                        <div class="luna-metric-label">Lượt khách ghé thăm mỗi năm</div>
                    </div>
                    <div>
                        <div class="luna-metric-num" data-countup="10" data-suffix=" phút">10 phút</div>
                        <div class="luna-metric-label">Di chuyển tới trung tâm</div>
                    </div>
                    <div>
                        <div class="luna-metric-num" data-countup="100" data-suffix="%">100%</div>
                        <div class="luna-metric-label">Giá phòng niêm yết minh bạch</div>
                    </div>
                </div>
            </div>

            <div class="col-lg-7 luna-reveal">
                <div class="luna-feature-grid">
                    <div class="luna-feature-item">
                        <div class="luna-feature-icon"><i class="bi bi-brightness-alt-high" aria-hidden="true"></i></div>
                        <h3 class="luna-feature-title">Kiến trúc gỗ &amp; cửa kính đón trăng</h3>
                        <p class="luna-feature-desc">Thiết kế trần gỗ thông kết hợp ô cửa rộng hướng thung lũng, đón nắng sớm và ánh trăng đêm dịu nhẹ.</p>
                    </div>
                    <div class="luna-feature-item">
                        <div class="luna-feature-icon"><i class="bi bi-tree" aria-hidden="true"></i></div>
                        <h3 class="luna-feature-title">Sân vườn thảo mộc &amp; lửa trại đêm</h3>
                        <p class="luna-feature-desc">Khoảng sân rợp bóng hương thảo, cúc họa mi và bếp lửa ngoài trời dành cho những buổi trò chuyện tối se lạnh.</p>
                    </div>
                    <div class="luna-feature-item">
                        <div class="luna-feature-icon"><i class="bi bi-cup-hot" aria-hidden="true"></i></div>
                        <h3 class="luna-feature-title">Trà chiều thủ công miễn phí</h3>
                        <p class="luna-feature-desc">Mỗi buổi chiều từ <span class="luna-tabular">15:30</span> đều có sẵn trà atiso ấm, bánh quy bơ nướng và mứt dâu tự làm.</p>
                    </div>
                    <div class="luna-feature-item">
                        <div class="luna-feature-icon"><i class="bi bi-shield-check" aria-hidden="true"></i></div>
                        <h3 class="luna-feature-title">Lễ tân hỗ trợ 24/7</h3>
                        <p class="luna-feature-desc">Hỗ trợ nhận phòng muộn, gợi ý lịch trình bản địa và chuẩn bị dịch vụ phát sinh nhanh chóng theo nhu cầu.</p>
                    </div>
                </div>
            </div>
        </div>
    </div>
</section>

<!-- GIỚI THIỆU HẠNG PHÒNG & PHÒNG TIÊU BIỂU -->
<div id="room-showcase" class="container py-5">
    <section class="mb-5 luna-reveal">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
            <div>
                <h2 class="pcx-section-title mb-1">Các hạng phòng tại <span translate="no">LUNA</span></h2>
                <p class="text-muted small mb-0">Bấm vào từng hạng phòng để chuyển sang trang tìm phòng trống theo ngày</p>
            </div>
            <a href="${ctx}/phong" class="luna-link small">
                Xem toàn bộ phòng <i class="bi bi-chevron-right" aria-hidden="true"></i>
            </a>
        </div>

        <div class="row row-cols-2 row-cols-sm-3 row-cols-lg-5 g-3 luna-stagger">
            <c:forEach var="lp" items="${mapLoaiPhong.values()}">
                <div class="col">
                    <a href="${ctx}/phong?loai=${lp.idLoaiPhong}" class="pcx-cat-card">
                        <div class="pcx-cat-icon">
                            <i class="bi ${lp.sucChua <= 1 ? 'bi-person' : (lp.sucChua == 2 ? 'bi-houses' : 'bi-people')}" aria-hidden="true"></i>
                        </div>
                        <div class="pcx-cat-label">
                            <c:out value="${lp.tenLoai}"/>
                            <div class="text-muted fw-normal mt-1" style="font-size: 0.78rem;">
                                Từ <fmt:formatNumber value="${lp.gia}" pattern="#,###"/>₫/đêm &middot; ${lp.sucChua} khách
                            </div>
                        </div>
                    </a>
                </div>
            </c:forEach>
        </div>
    </section>

    <div class="luna-divider" aria-hidden="true"><i class="bi bi-stars"></i></div>

    <!-- PHÒNG TIÊU BIỂU (Chỉ hiển thị tối đa 4 phòng giới thiệu, trang tìm/đặt phòng chi tiết nằm ở /phong) -->
    <section class="mb-5 luna-reveal">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
            <div>
                <h2 class="pcx-section-title mb-1">Không gian phòng nghỉ nổi bật</h2>
                <p class="text-muted small mb-0">Một vài phòng tiêu biểu trong tổng số <span class="luna-tabular fw-semibold">${listPhong.size()}</span> phòng tại <span translate="no">LUNA</span></p>
            </div>
            <a href="${ctx}/phong" class="btn btn-pcx-outline btn-sm">
                <i class="bi bi-search me-1" aria-hidden="true"></i>Tìm phòng theo ngày
            </a>
        </div>

        <c:choose>
            <c:when test="${empty listPhong}">
                <div class="pcx-panel p-5 text-center">
                    <i class="bi bi-houses fs-1 text-muted" aria-hidden="true"></i>
                    <h3 class="h5 fw-bold mt-3 mb-1">Đang cập nhật danh sách phòng</h3>
                    <p class="text-muted small mb-0">Vui lòng quay lại sau hoặc liên hệ lễ tân <span class="luna-tabular">0902 845 758</span>.</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="row row-cols-1 row-cols-sm-2 row-cols-lg-4 g-4 luna-stagger">
                    <c:forEach var="p" items="${listPhong}" end="3">
                        <c:set var="lp" value="${mapLoaiPhong[p.idLoaiPhong]}" />
                        <c:set var="roomImg" value="${empty p.hinhAnh || p.hinhAnh == 'no-image.svg' ? 'no-image.svg?v=5' : p.hinhAnh}" />
                        <div class="col">
                            <div class="pcx-card h-100 d-flex flex-column">
                                <div class="pcx-card-img-wrap">
                                    <img src="${ctx}/images/<c:out value='${roomImg}'/>"
                                         onerror="this.onerror=null;this.src='${ctx}/images/no-image.svg?v=5'"
                                         width="400" height="260" loading="lazy"
                                         class="pcx-card-img" alt="Phòng <c:out value='${p.soPhong}'/>">
                                    <span class="pcx-status-badge
                                        ${p.trangThai == 'Trống' ? 'pcx-status-available' : (p.trangThai == 'Đang ở' ? 'pcx-status-busy' : 'pcx-status-maint')}">
                                        <c:out value="${p.trangThai}"/>
                                    </span>
                                    <span class="pcx-code-badge">#<c:out value="${p.soPhong}"/></span>
                                </div>

                                <div class="p-3 d-flex flex-column flex-grow-1">
                                    <div class="pcx-card-category mb-1"><c:out value="${lp.tenLoai}"/></div>
                                    <h3 class="pcx-card-title mb-2">Phòng <c:out value="${p.soPhong}"/></h3>

                                    <div class="d-flex flex-wrap gap-1 mb-2">
                                        <span class="pcx-spec-chip luna-tabular">
                                            <i class="bi bi-people" aria-hidden="true"></i> ${lp.sucChua} khách
                                        </span>
                                    </div>
                                    <c:if test="${not empty lp.moTa}">
                                        <p class="luna-room-desc mb-3"><c:out value="${lp.moTa}"/></p>
                                    </c:if>

                                    <div class="mt-auto pt-3 border-top d-flex flex-wrap justify-content-between align-items-end gap-2">
                                        <div>
                                            <div class="text-muted" style="font-size: 0.78rem; font-weight: 500;">Giá mỗi đêm</div>
                                            <div class="pcx-price" style="font-size: 1.05rem;">
                                                <fmt:formatNumber value="${lp.gia}" pattern="#,###" />₫
                                            </div>
                                        </div>
                                        <c:choose>
                                            <c:when test="${p.trangThai == 'Trống'}">
                                                <span class="pcx-badge pcx-badge-success px-2">
                                                    <i class="bi bi-check2-circle" aria-hidden="true"></i>Sẵn sàng
                                                </span>
                                            </c:when>
                                            <c:when test="${p.trangThai == 'Đang ở'}">
                                                <span class="pcx-badge pcx-badge-danger"><c:out value="${p.trangThai}"/></span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="pcx-badge pcx-badge-neutral"><c:out value="${p.trangThai}"/></span>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </c:forEach>
                </div>

                <div class="text-center mt-4 pt-2">
                    <a href="${ctx}/phong" class="btn btn-pcx px-4 py-2">
                        Xem tất cả <span class="luna-tabular">${listPhong.size()}</span> phòng &amp; Đặt phòng <i class="bi bi-arrow-right ms-1" aria-hidden="true"></i>
                    </a>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <!-- CÁC CHỨC NĂNG TRỰC TUYẾN CHO KHÁCH (Gắn sẵn đường dẫn nối nhánh của nhóm) -->
    <section class="luna-reveal">
        <div class="d-flex flex-wrap justify-content-between align-items-end gap-2 mb-3">
            <div>
                <h2 class="pcx-section-title mb-1">Tiện ích trực tuyến dành cho khách</h2>
                <p class="text-muted small mb-0">Truy cập nhanh các thao tác đặt phòng, thanh toán và đánh giá sau kỳ nghỉ</p>
            </div>
        </div>
        <div class="row g-4 luna-stagger">
            <div class="col-md-4">
                <div class="luna-service-card">
                    <div class="luna-feature-icon"><i class="bi bi-calendar-check" aria-hidden="true"></i></div>
                    <h3 class="luna-feature-title">Đặt phòng &amp; Theo dõi đơn</h3>
                    <p class="luna-feature-desc mb-3">Tìm phòng trống theo ngày nhận – trả phòng, đặt phòng trực tuyến hoặc kiểm tra lịch sử đặt phòng của bạn.</p>
                    <div class="mt-auto d-flex flex-wrap gap-2">
                        <a href="${ctx}/phong" class="btn btn-pcx-outline btn-sm">Tìm phòng trống</a>
                        <a href="${ctx}/account/dat-phong" class="btn btn-pcx-outline btn-sm">Lịch sử đặt phòng</a>
                    </div>
                </div>
            </div>

            <div class="col-md-4">
                <div class="luna-service-card">
                    <div class="luna-feature-icon"><i class="bi bi-credit-card" aria-hidden="true"></i></div>
                    <h3 class="luna-feature-title">Thanh toán &amp; Biên lai</h3>
                    <p class="luna-feature-desc mb-3">Xem chi tiết tiền phòng, dịch vụ phát sinh và thanh toán hóa đơn trực tuyến minh bạch, nhanh gọn.</p>
                    <div class="mt-auto">
                        <a href="${ctx}/account/thanh-toan" class="btn btn-pcx-outline btn-sm">Thanh toán &amp; Biên lai</a>
                    </div>
                </div>
            </div>

            <div class="col-md-4">
                <div class="luna-service-card">
                    <div class="luna-feature-icon"><i class="bi bi-person-heart" aria-hidden="true"></i></div>
                    <h3 class="luna-feature-title">Thành viên &amp; Đánh giá</h3>
                    <p class="luna-feature-desc mb-3">Đăng ký tài khoản thành viên để quản lý hồ sơ cá nhân, đổi mật khẩu và chia sẻ đánh giá sau lưu trú.</p>
                    <div class="mt-auto d-flex flex-wrap gap-2">
                        <c:choose>
                            <c:when test="${empty sessionScope.currentUser}">
                                <a href="${ctx}/register" class="btn btn-pcx-outline btn-sm">Đăng ký tài khoản</a>
                            </c:when>
                            <c:otherwise>
                                <a href="${ctx}/account/ho-so" class="btn btn-pcx-outline btn-sm">Hồ sơ cá nhân</a>
                            </c:otherwise>
                        </c:choose>
                        <a href="${ctx}/account/danh-gia" class="btn btn-pcx-outline btn-sm">Đánh giá phòng</a>
                    </div>
                </div>
            </div>
        </div>
    </section>
</div>

<!-- CẢM NHẬN KHÁCH HÀNG -->
<section id="reviews" class="luna-testimonials">
    <div class="container">
        <div class="d-flex flex-column flex-md-row justify-content-between align-items-md-end gap-2 mb-4 luna-reveal">
            <div>
                <h2 class="pcx-section-title mb-1">Cảm nhận từ những vị khách đã ghé thăm</h2>
                <span class="small text-muted">Chia sẻ thực tế sau các kỳ nghỉ tại <span translate="no">LUNA</span></span>
            </div>
            <a href="${ctx}/account/danh-gia" class="luna-link small">
                Viết đánh giá của bạn <i class="bi bi-chevron-right" aria-hidden="true"></i>
            </a>
        </div>

        <div class="row g-4 luna-reveal luna-stagger">
            <div class="col-md-4">
                <div class="luna-quote-card">
                    <div class="luna-quote-stars" role="img" aria-label="Đánh giá 5 trên 5 sao">
                        <i class="bi bi-star-fill" aria-hidden="true"></i>
                        <i class="bi bi-star-fill" aria-hidden="true"></i>
                        <i class="bi bi-star-fill" aria-hidden="true"></i>
                        <i class="bi bi-star-fill" aria-hidden="true"></i>
                        <i class="bi bi-star-fill" aria-hidden="true"></i>
                    </div>
                    <p class="luna-quote-text">
                        “Phòng sạch và thơm mùi gỗ thông dịu nhẹ. Buổi tối ngồi ngoài sân vườn đốt lửa trại ngắm trăng rất bình yên, đúng chất nghỉ dưỡng tách khỏi phố thị.”
                    </p>
                    <div class="mt-auto pt-3 border-top">
                        <div class="fw-semibold text-dark small">Minh Anh</div>
                        <div class="text-muted" style="font-size: 0.78rem;">Suite Thung Lũng &middot; TP. Hồ Chí Minh</div>
                    </div>
                </div>
            </div>

            <div class="col-md-4">
                <div class="luna-quote-card">
                    <div class="luna-quote-stars" role="img" aria-label="Đánh giá 5 trên 5 sao">
                        <i class="bi bi-star-fill" aria-hidden="true"></i>
                        <i class="bi bi-star-fill" aria-hidden="true"></i>
                        <i class="bi bi-star-fill" aria-hidden="true"></i>
                        <i class="bi bi-star-fill" aria-hidden="true"></i>
                        <i class="bi bi-star-fill" aria-hidden="true"></i>
                    </div>
                    <p class="luna-quote-text">
                        “Gia đình mình đặt phòng 4 người, mọi chi phí từ tiền phòng tới BBQ sân vườn đều niêm yết rõ ràng. Các bạn lễ tân hỗ trợ rất chu đáo.”
                    </p>
                    <div class="mt-auto pt-3 border-top">
                        <div class="fw-semibold text-dark small">Quốc Bảo</div>
                        <div class="text-muted" style="font-size: 0.78rem;">Chuyến đi gia đình &middot; Đồng Nai</div>
                    </div>
                </div>
            </div>

            <div class="col-md-4">
                <div class="luna-quote-card">
                    <div class="luna-quote-stars" role="img" aria-label="Đánh giá 5 trên 5 sao">
                        <i class="bi bi-star-fill" aria-hidden="true"></i>
                        <i class="bi bi-star-fill" aria-hidden="true"></i>
                        <i class="bi bi-star-fill" aria-hidden="true"></i>
                        <i class="bi bi-star-fill" aria-hidden="true"></i>
                        <i class="bi bi-star-fill" aria-hidden="true"></i>
                    </div>
                    <p class="luna-quote-text">
                        “Bungalow gỗ tách biệt cực kỳ yên tĩnh, buổi sáng mở cửa là thấy sương giăng qua rừng thông. Check-in nhanh gọn dù tụi mình tới Đà Lạt khá muộn.”
                    </p>
                    <div class="mt-auto pt-3 border-top">
                        <div class="fw-semibold text-dark small">Thảo Vy</div>
                        <div class="text-muted" style="font-size: 0.78rem;">Bungalow Gỗ &middot; Đà Nẵng</div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</section>

<!-- CTA CUỐI TRANG (Photographic Campfire Banner) -->
<section class="container pt-5 pb-2 luna-reveal">
    <div class="luna-cta-banner">
        <img src="https://images.unsplash.com/photo-1508873696983-2df5c920ac1c?auto=format&fit=crop&w=1600&q=80"
             alt="" aria-hidden="true" width="1600" height="700" loading="lazy"
             onerror="this.style.display='none'" class="luna-cta-bg-img">
        <div class="luna-cta-scrim" aria-hidden="true"></div>

        <div class="luna-cta-inner d-flex flex-column flex-lg-row align-items-lg-center justify-content-between gap-4">
            <div>
                <h2 class="mb-2">Sẵn sàng cho kỳ nghỉ bình yên tại <span translate="no">LUNA</span>?</h2>
                <p class="mb-0" style="color: rgba(247, 242, 232, 0.86); max-width: 54ch;">
                    Tìm phòng trống theo ngày phù hợp cho lịch trình của bạn hoặc liên hệ trực tiếp lễ tân để được hỗ trợ chu đáo.
                </p>
            </div>
            <div class="d-flex flex-wrap gap-3 flex-shrink-0">
                <a href="${ctx}/phong" class="btn btn-pcx px-4 py-2">Tìm phòng trống ngay</a>
                <c:choose>
                    <c:when test="${empty sessionScope.currentUser}">
                        <a href="${ctx}/register" class="btn btn-luna-ghost-light px-4 py-2">Đăng ký thành viên</a>
                    </c:when>
                    <c:otherwise>
                        <a href="${ctx}/account/ho-so" class="btn btn-luna-ghost-light px-4 py-2">Hồ sơ của tôi</a>
                    </c:otherwise>
                </c:choose>
                <a href="tel:0902845758" class="btn btn-luna-ghost-light px-4 py-2">
                    <i class="bi bi-telephone me-2" aria-hidden="true"></i>Gọi <span class="luna-tabular">0902 845 758</span>
                </a>
            </div>
        </div>
    </div>
</section>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />
