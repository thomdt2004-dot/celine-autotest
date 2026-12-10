<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Shop online | Celine Closset" scope="request" />
<%@ include file="common/header.jsp" %>
<section class="page-hero small">
    <h1><c:choose><c:when test="${not empty selectedCategory}">${selectedCategory.tenDM}</c:when><c:otherwise>Shop Online</c:otherwise></c:choose></h1>
    <p>Tìm sản phẩm theo danh mục, màu sắc hoặc tên sản phẩm.</p>
</section>
<section class="section shop-layout">
    <aside class="filter-box">
        <form action="${ctx}/products" method="get">
            <label>Tìm kiếm</label><input name="q" value="${param.q}" placeholder="Đầm, áo kiểu, màu xanh...">
            <label>Danh mục</label>
            <select name="cat">
                <option value="">Tất cả</option>
                <c:forEach var="c" items="${categories}"><option value="${c.maDM}" ${param.cat == c.maDM ? 'selected' : ''}>${c.tenDM}</option></c:forEach>
            </select>
            <button class="btn btn-dark">Lọc sản phẩm</button>
        </form>
        <div class="category-quick-links">
            <a href="${ctx}/products">Tất cả</a>
            <c:forEach var="c" items="${categories}">
                <a href="${ctx}/products?cat=${c.maDM}" class="${param.cat == c.maDM ? 'active' : ''}">${c.tenDM}</a>
            </c:forEach>
        </div>
    </aside>
    <div class="product-grid shop-products">
        <c:choose>
        <c:when test="${empty products}"><div class="empty-box wide">Chưa có sản phẩm trong danh mục này.</div></c:when>
        <c:otherwise>
        <c:forEach var="p" items="${products}">
            <article class="product-card">
                <a class="product-img" href="${ctx}/product-detail?id=${p.maSP}"><img src="${ctx}/${p.hinhAnh}?v=fontfix-clean-svg" alt="${p.tenSP}"></a>
                <div class="product-info">
                    <span>${p.tenDM}</span><h3><a href="${ctx}/product-detail?id=${p.maSP}">${p.tenSP}</a></h3>
                    <small>Màu: ${p.mauSac} | Size: ${p.kichThuoc}</small>
                    <p><fmt:formatNumber value="${p.donGia}" type="number" groupingUsed="true" />đ</p>
                    <form action="${ctx}/cart" method="post"><input type="hidden" name="action" value="add"><input type="hidden" name="productId" value="${p.maSP}"><input type="hidden" name="quantity" value="1"><button class="btn btn-dark">Thêm vào giỏ</button></form>
                </div>
            </article>
        </c:forEach>
        </c:otherwise>
        </c:choose>
    </div>
</section>
<%@ include file="common/footer.jsp" %>
