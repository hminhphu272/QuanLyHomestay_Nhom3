<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
</main>
<footer class="pcx-footer pt-5 pb-4 mt-5">
    <div class="container">
        <div class="row g-4 pb-4">
            <div class="col-lg-5">
                <a href="${ctx}/home" class="d-inline-flex align-items-center gap-2 mb-3">
                    <img src="${ctx}/images/logo.jpg" alt="Logo LUNA Homestay" width="44" height="44"
                         loading="lazy" class="luna-logo-img">
                    <span class="luna-brand-wordmark fs-5 fw-bold" translate="no">LUNA</span>
                </a>
                <p class="small mb-0" style="max-width: 42ch;">
                    Chốn dừng chân dưới ánh trăng — Nghỉ dưỡng giữa rừng thông &amp; mây trời Đà Lạt với không gian gỗ ấm áp và giá niêm yết minh bạch.
                </p>
            </div>
            <div class="col-sm-6 col-lg-3">
                <h2 class="pcx-footer-title">Khám phá</h2>
                <ul class="list-unstyled small d-flex flex-column gap-2 mb-0">
                    <li><a href="${ctx}/home">Trang chủ</a></li>
                    <li><a href="${ctx}/phong">Xem &amp; Tìm phòng</a></li>
                    <li><a href="${ctx}/home#room-showcase">Các hạng phòng</a></li>
                    <li><a href="${ctx}/home#story">Trải nghiệm <span translate="no">LUNA</span></a></li>
                    <li><a href="${ctx}/home#reviews">Đánh giá khách hàng</a></li>
                </ul>
            </div>
            <div class="col-sm-6 col-lg-4">
                <h2 class="pcx-footer-title">Liên hệ &amp; Lưu trú</h2>
                <ul class="list-unstyled small d-flex flex-column gap-2 mb-0">
                    <li><i class="bi bi-geo-alt me-2" aria-hidden="true"></i>Khu đồi thông ngoại ô, TP. Đà Lạt, Lâm Đồng</li>
                    <li><i class="bi bi-telephone me-2" aria-hidden="true"></i>Hotline đặt phòng: <a href="tel:0902845758" class="luna-tabular fw-semibold">0902 845 758</a></li>
                    <li><i class="bi bi-envelope me-2" aria-hidden="true"></i><a href="mailto:phuhmts02625@gmail.com">phuhmts02625@gmail.com</a></li>
                    <li><i class="bi bi-clock me-2" aria-hidden="true"></i>Nhận phòng <span class="luna-tabular">14:00</span> &middot; Trả phòng <span class="luna-tabular">12:00</span></li>
                </ul>
            </div>
        </div>
        <div class="pcx-footer-bottom pt-3 d-flex flex-column flex-sm-row justify-content-between align-items-center gap-2 small">
            <span>&copy; 2026 <span translate="no">LUNA</span> Homestay. Bảo lưu mọi quyền.</span>
            <span>Không gian nghỉ dưỡng sinh thái &amp; đặt phòng trực tuyến</span>
        </div>
    </div>
</footer>
<button type="button" id="lunaBackToTop" class="luna-back-to-top" aria-label="Lên đầu trang" title="Lên đầu trang" aria-hidden="true">
    <i class="bi bi-arrow-up" aria-hidden="true"></i>
</button>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script>
document.addEventListener('DOMContentLoaded', function () {
    var prefersReduced = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;

    document.querySelectorAll('a[href*="#"]').forEach(function (link) {
        link.addEventListener('click', function (e) {
            var href = link.getAttribute('href') || '';
            var hashIdx = href.indexOf('#');
            if (hashIdx === -1) return;
            var targetId = href.slice(hashIdx + 1);
            if (!targetId) return;
            var isSameUrl = href.startsWith('#') ||
                (link.pathname === window.location.pathname && link.search === window.location.search);
            var targetEl = isSameUrl ? document.getElementById(targetId) : null;
            if (targetEl) {
                e.preventDefault();
                targetEl.scrollIntoView({ behavior: prefersReduced ? 'auto' : 'smooth', block: 'start' });
                if (history.replaceState) history.replaceState(null, '', window.location.pathname + window.location.search + '#' + targetId);
            }
        });
    });

    var navbar = document.getElementById('lunaNavbar');
    var progressBar = document.getElementById('lunaScrollProgress');
    var backToTop = document.getElementById('lunaBackToTop');
    var scrollTicking = false;

    function updateScrollUI() {
        scrollTicking = false;
        var scrollTop = window.scrollY || document.documentElement.scrollTop || 0;
        var docHeight = document.documentElement.scrollHeight - window.innerHeight;
        var progress = docHeight > 0 ? Math.min(1, Math.max(0, scrollTop / docHeight)) : 0;

        if (navbar) navbar.classList.toggle('is-scrolled', scrollTop > 24);
        if (progressBar) progressBar.style.transform = 'scaleX(' + progress + ')';
        if (backToTop) {
            var showTop = scrollTop > 360;
            backToTop.classList.toggle('is-visible', showTop);
            backToTop.setAttribute('aria-hidden', showTop ? 'false' : 'true');
        }
    }

    window.addEventListener('scroll', function () {
        if (!scrollTicking) {
            scrollTicking = true;
            window.requestAnimationFrame(updateScrollUI);
        }
    }, { passive: true });
    updateScrollUI();

    if (backToTop) {
        backToTop.addEventListener('click', function () {
            window.scrollTo({ top: 0, behavior: prefersReduced ? 'auto' : 'smooth' });
        });
    }

    var revealEls = document.querySelectorAll('.luna-reveal, .luna-stagger');
    if (!prefersReduced && 'IntersectionObserver' in window && revealEls.length) {
        document.documentElement.classList.add('luna-anim-ready');
        var revealObserver = new IntersectionObserver(function (entries) {
            entries.forEach(function (entry) {
                if (entry.isIntersecting) {
                    entry.target.classList.add('is-visible');
                    revealObserver.unobserve(entry.target);
                }
            });
        }, { threshold: 0.12, rootMargin: '0px 0px -24px 0px' });
        revealEls.forEach(function (el) { revealObserver.observe(el); });
    }

    var countEls = document.querySelectorAll('[data-countup]');
    if (!prefersReduced && 'IntersectionObserver' in window && countEls.length) {
        function getCountConfig(el) {
            var targetVal = parseFloat(el.getAttribute('data-countup') || '0');
            var decimals = parseInt(el.getAttribute('data-decimals') || '0', 10);
            var suffix = el.getAttribute('data-suffix') || '';
            if (isNaN(targetVal) || targetVal <= 0) return null;
            return {
                targetVal: targetVal,
                decimals: decimals,
                suffix: suffix,
                fmt: new Intl.NumberFormat('vi-VN', {
                    minimumFractionDigits: decimals,
                    maximumFractionDigits: decimals
                })
            };
        }

        countEls.forEach(function (el) {
            var cfg = getCountConfig(el);
            if (cfg) el.textContent = cfg.fmt.format(0) + cfg.suffix;
        });

        var countObserver = new IntersectionObserver(function (entries) {
            entries.forEach(function (entry) {
                if (!entry.isIntersecting) return;
                var el = entry.target;
                countObserver.unobserve(el);
                var cfg = getCountConfig(el);
                if (!cfg) return;

                window.setTimeout(function () {
                    var duration = 1400;
                    var startTime = null;
                    function step(ts) {
                        if (!startTime) startTime = ts;
                        var ratio = Math.min(1, (ts - startTime) / duration);
                        var eased = 1 - Math.pow(1 - ratio, 2);
                        var current = cfg.decimals > 0 ? cfg.targetVal * eased : Math.round(cfg.targetVal * eased);
                        el.textContent = cfg.fmt.format(current) + cfg.suffix;
                        if (ratio < 1) {
                            window.requestAnimationFrame(step);
                        } else {
                            el.textContent = cfg.fmt.format(cfg.targetVal) + cfg.suffix;
                        }
                    }
                    window.requestAnimationFrame(step);
                }, 280);
            });
        }, { threshold: 0.6, rootMargin: '0px 0px -40px 0px' });
        countEls.forEach(function (el) { countObserver.observe(el); });
    }
});
</script>
</body>
</html>
