<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Thanh toán | Celine Closset" scope="request" />
<%@ include file="common/header.jsp" %>
<section class="page-hero small"><h1>Đặt hàng</h1><p>Kiểm tra sản phẩm đã chọn, nhập voucher và hoàn tất thông tin nhận hàng.</p></section>
<section class="section">
<c:choose>
<c:when test="${empty items}">
    <div class="empty-box">Bạn chưa chọn sản phẩm nào để thanh toán. <a href="${ctx}/cart">Quay lại giỏ hàng</a></div>
</c:when>
<c:otherwise>
<c:if test="${not empty error}"><div class="alert danger">${error}</div></c:if>
<div class="checkout-layout">
<form class="checkout-form" action="${ctx}/checkout" method="post">
    <c:forEach var="sid" items="${selectedItemIds}"><input type="hidden" name="selectedItemId" value="${sid}"></c:forEach>
    <input type="hidden" name="voucherCode" value="${voucherCode}">
    <label>Họ tên người nhận</label><input name="hoTenNhan" value="${sessionScope.auth.hoTen}" required>
    <label>Số điện thoại</label><input name="phone" value="${sessionScope.auth.soDienThoai}" required>
    <label>Địa chỉ nhận hàng</label><input name="address" value="${profile.diaChiMacDinh}" required>
    <label>Phương thức thanh toán</label>
    <select name="payment">
        <option value="COD">Thanh toán khi nhận hàng</option>
        <option value="BANK">Chuyển khoản</option>
    </select>
    <label>Ghi chú</label><textarea name="note" rows="4"></textarea>
    <button class="btn btn-dark">Xác nhận đặt hàng</button>
</form>
<aside class="order-summary">
    <h3>Đơn hàng của bạn</h3>
    <form class="voucher-apply" action="${ctx}/checkout" method="get">
        <c:forEach var="sid" items="${selectedItemIds}"><input type="hidden" name="selectedItemId" value="${sid}"></c:forEach>
        <label>Nhập voucher</label>
        <div class="voucher-inline"><input name="voucherCode" value="${voucherCode}" placeholder="CELINE10"><button type="submit">Áp dụng</button></div>
        <small>Mã có sẵn: CELINE10, FREESHIP, WELCOME50</small>
        <c:if test="${voucherValid == false}"><p class="danger-text">Mã voucher không hợp lệ.</p></c:if>
    </form>
    <c:forEach var="i" items="${items}"><p><span>${i.tenSP} x ${i.soLuong}</span><b><fmt:formatNumber value="${i.thanhTien}" type="number" groupingUsed="true" />đ</b></p></c:forEach>
    <hr>
    <p><span>Tạm tính</span><b><fmt:formatNumber value="${total}" type="number" groupingUsed="true" />đ</b></p>
    <p><span>Giảm giá</span><b>-<fmt:formatNumber value="${voucherDiscount}" type="number" groupingUsed="true" />đ</b></p>
    <h3>Tổng thanh toán: <fmt:formatNumber value="${payableTotal}" type="number" groupingUsed="true" />đ</h3>
</aside>
</div>
</c:otherwise>
</c:choose>
</section>
<%@ include file="common/footer.jsp" %>
