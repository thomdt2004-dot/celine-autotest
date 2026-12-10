<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Celine Closset | Trang chủ" scope="request" />
<%@ include file="common/header.jsp" %>

<section class="hero-section dynamic-hero" data-dynamic-hero data-active-slide="1">
    <div class="hero-slides" aria-hidden="true">
        <div class="hero-slide hero-slide-01" data-hero-slide="1"></div>
        <div class="hero-slide hero-slide-02" data-hero-slide="2"></div>
        <div class="hero-slide hero-slide-03" data-hero-slide="3"></div>
        <div class="hero-slide hero-slide-04" data-hero-slide="4"></div>
    </div>

    <div class="hero-copy-wrap" data-hero-copy-wrap>
        <div class="hero-copy hero-copy-01" data-hero-copy="1">
            <span>BST mới</span>
            <h1>Celine Closset</h1>
            <p>Thời trang nữ thanh lịch, mềm mại và dễ ứng dụng mỗi ngày.</p>
            <a class="btn btn-light" href="${ctx}/products">Mua sắm ngay</a>
        </div>
        <div class="hero-copy hero-copy-02" data-hero-copy="2">
            <span>Office Chic</span>
            <h1>Thanh lịch công sở</h1>
            <p>Áo kiểu, chân váy và đầm công sở dành cho những ngày cần thật chỉn chu.</p>
            <a class="btn btn-light" href="${ctx}/products">Xem đồ công sở</a>
        </div>
        <div class="hero-copy hero-copy-03" data-hero-copy="3">
            <span>Accessories</span>
            <h1>Phụ kiện tinh tế</h1>
            <p>Túi mini, phụ kiện và điểm nhấn nhỏ giúp bộ trang phục nổi bật hơn.</p>
            <a class="btn btn-light" href="${ctx}/products?cat=5">Xem phụ kiện</a>
        </div>
        <div class="hero-copy hero-copy-04" data-hero-copy="4">
            <span>Daily Look</span>
            <h1>Mặc đẹp mỗi ngày</h1>
            <p>Những set đồ nhẹ nhàng, dễ phối và phù hợp với nhiều phong cách khác nhau.</p>
            <a class="btn btn-light" href="${ctx}/products">Mua sắm ngay</a>
        </div>
    </div>

    <div class="hero-index" aria-label="Chọn banner trang chủ">
        <button class="active" type="button" data-hero-button data-slide="1">01</button>
        <button type="button" data-hero-button data-slide="2">02</button>
        <button type="button" data-hero-button data-slide="3">03</button>
        <button type="button" data-hero-button data-slide="4">04</button>
    </div>
</section>

<script>
(function () {
    function initDynamicHero() {
        var hero = document.querySelector('[data-dynamic-hero]');
        if (!hero) return;

        var buttons = hero.querySelectorAll('[data-hero-button]');
        function activate(slideNo) {
            hero.setAttribute('data-active-slide', slideNo);
            buttons.forEach(function (button) {
                button.classList.toggle('active', button.getAttribute('data-slide') === slideNo);
            });
        }

        buttons.forEach(function (button) {
            var slideNo = button.getAttribute('data-slide');
            button.addEventListener('mouseenter', function () { activate(slideNo); });
            button.addEventListener('mouseover', function () { activate(slideNo); });
            button.addEventListener('focus', function () { activate(slideNo); });
            button.addEventListener('click', function () { activate(slideNo); });
            button.addEventListener('touchstart', function () { activate(slideNo); }, { passive: true });
        });
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', initDynamicHero);
    } else {
        initDynamicHero();
    }
})();
</script>

<section class="section intro-grid">
    <div><p class="eyebrow">Celine Closset</p><h2>Trang bán hàng gọn gàng, tập trung vào sản phẩm, giỏ hàng và đơn hàng.</h2></div>
    <p>Giao diện đã lược bớt các trang nội dung phụ để website tập trung đúng chức năng thương mại điện tử: xem sản phẩm, thêm giỏ hàng, đặt hàng và theo dõi trạng thái đơn.</p>
</section>

<section class="section category-strip">
    <c:forEach var="cat" items="${categories}">
        <a class="category-card" href="${ctx}/products?cat=${cat.maDM}">
            <span>${cat.tenDM}</span><small>${cat.moTa}</small>
        </a>
    </c:forEach>
</section>

<section class="section">
    <div class="section-head"><div><p class="eyebrow">Shop online</p><h2>Sản phẩm nổi bật</h2></div><a href="${ctx}/products">Xem tất cả</a></div>
    <div class="product-grid">
        <c:forEach var="p" items="${featuredProducts}">
            <article class="product-card">
                <a class="product-img" href="${ctx}/product-detail?id=${p.maSP}"><img src="${ctx}/${p.hinhAnh}?v=fontfix-clean-svg" alt="${p.tenSP}"></a>
                <div class="product-info">
                    <span>${p.tenDM}</span>
                    <h3><a href="${ctx}/product-detail?id=${p.maSP}">${p.tenSP}</a></h3>
                    <p><fmt:formatNumber value="${p.donGia}" type="number" groupingUsed="true" />đ</p>
                    <form action="${ctx}/cart" method="post">
                        <input type="hidden" name="action" value="add"><input type="hidden" name="productId" value="${p.maSP}"><input type="hidden" name="quantity" value="1">
                        <button class="btn btn-dark" type="submit">Thêm vào giỏ</button>
                    </form>
                </div>
            </article>
        </c:forEach>
    </div>
</section>

<section class="section lookbook-banner">
    <div><p class="eyebrow">Đặt hàng nhanh</p><h2>Chọn sản phẩm yêu thích, thêm vào giỏ và theo dõi đơn ngay trên tài khoản.</h2><a class="btn btn-light" href="${ctx}/products">Tiếp tục mua sắm</a></div>
</section>

<%@ include file="common/footer.jsp" %>
