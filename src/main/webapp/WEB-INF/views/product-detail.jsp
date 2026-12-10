<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="${product.tenSP} | Celine Closset" scope="request" />
<%@ include file="common/header.jsp" %>
<c:choose>
<c:when test="${empty product}"><section class="section"><div class="empty-box">Không tìm thấy sản phẩm.</div></section></c:when>
<c:otherwise>
<section class="section product-detail">
    <div class="detail-img"><img src="${ctx}/${product.hinhAnh}?v=fontfix-clean-svg" alt="${product.tenSP}"></div>
    <div class="detail-copy">
        <p class="eyebrow">${product.tenDM}</p><h1>${product.tenSP}</h1>
        <p class="price"><fmt:formatNumber value="${product.donGia}" type="number" groupingUsed="true" />đ</p>
        <p>${product.moTa}</p>
        <ul class="detail-list"><li>Màu sắc: ${product.mauSac}</li><li>Kích thước: ${product.kichThuoc}</li><li>Chất liệu: ${product.chatLieu}</li><li>Tồn kho: ${product.soLuongTon}</li></ul>
        <form action="${ctx}/cart" method="post" class="add-form">
            <input type="hidden" name="action" value="add"><input type="hidden" name="productId" value="${product.maSP}">
            <input type="number" name="quantity" min="1" value="1"><button class="btn btn-dark">Thêm vào giỏ hàng</button>
        </form>
    </div>
</section>
</c:otherwise>
</c:choose>
<%@ include file="common/footer.jsp" %>
