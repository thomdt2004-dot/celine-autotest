<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ include file="../common/admin-header.jsp" %>
<div class="admin-top"><h1>Dashboard</h1><p>Thống kê doanh thu, bán hàng và hoạt động kinh doanh.</p></div>
<div class="stats-grid">
    <div><span>Doanh thu</span><b><fmt:formatNumber value="${stats.doanhThu}" type="number" groupingUsed="true" />đ</b></div>
    <div><span>Đơn hàng</span><b>${stats.donHang}</b></div>
    <div><span>Sản phẩm</span><b>${stats.sanPham}</b></div>
    <div><span>Khách hàng</span><b>${stats.khachHang}</b></div>
    <div><span>Giỏ hàng mở</span><b>${stats.gioHang}</b></div>
</div>
<section class="admin-card"><h2>Đơn hàng gần đây</h2>
<table class="data-table"><thead><tr><th>Mã</th><th>Khách hàng</th><th>Tổng tiền</th><th>Trạng thái</th><th>Theo dõi</th></tr></thead>
<tbody><c:forEach var="o" items="${orders}"><tr><td>#${o.maDH}</td><td>${o.hoTenNhan}</td><td><fmt:formatNumber value="${o.tongTien}" type="number" groupingUsed="true" />đ</td><td><span class="badge">${o.trangThai}</span></td><td><a class="link-btn" href="${ctx}/admin/order-tracking?id=${o.maDH}">Xem</a></td></tr></c:forEach></tbody>
</table></section>
<%@ include file="../common/admin-footer.jsp" %>
