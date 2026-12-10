<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Đơn hàng của tôi | Celine Closset" scope="request" />
<%@ include file="common/header.jsp" %>
<section class="page-hero small"><h1>Đơn hàng của tôi</h1><p>Theo dõi trạng thái thanh toán, chi tiết sản phẩm và tiến trình giao hàng.</p></section>
<section class="section">
<c:if test="${not empty param.success}"><div class="alert success">Đặt hàng thành công. Mã đơn hàng: #${param.success}</div></c:if>
<c:choose>
<c:when test="${empty orders}"><div class="empty-box">Bạn chưa có đơn hàng nào. <a href="${ctx}/products">Mua sắm ngay</a></div></c:when>
<c:otherwise>
<div class="table-wrap"><table class="data-table">
<thead><tr><th>Mã đơn</th><th>Ngày đặt</th><th>Tổng tiền</th><th>Thanh toán</th><th>Tình trạng thanh toán</th><th>Trạng thái</th><th>Tiến trình</th><th>Chi tiết</th></tr></thead>
<tbody>
<c:forEach var="o" items="${orders}">
<c:set var="step" value="1" />
<c:if test="${o.trangThai == 'Đang chuẩn bị'}"><c:set var="step" value="2" /></c:if>
<c:if test="${o.trangThai == 'Đang giao'}"><c:set var="step" value="3" /></c:if>
<c:if test="${o.trangThai == 'Hoàn thành'}"><c:set var="step" value="4" /></c:if>
<c:if test="${o.trangThai == 'Đã hủy' || o.trangThai == 'Báo lỗi'}"><c:set var="step" value="0" /></c:if>
<tr>
    <td>#${o.maDH}</td>
    <td>${o.ngayDat}</td>
    <td><fmt:formatNumber value="${o.tongTien}" type="number" groupingUsed="true" />đ</td>
    <td>${o.phuongThucThanhToan}</td>
    <td><span class="badge">${o.trangThaiThanhToan}</span></td>
    <td><span class="badge">${o.trangThai}</span></td>
    <td>
        <div class="order-progress compact step-${step}">
            <span>Chờ xác nhận</span>
            <span>Chuẩn bị</span>
            <span>Đang giao</span>
            <span>Hoàn thành</span>
        </div>
        <c:if test="${step == 0}"><small class="danger-text">Đơn đã hủy hoặc báo lỗi</small></c:if>
    </td>
    <td><a class="btn mini" href="${ctx}/orders?id=${o.maDH}">Xem</a></td>
</tr>
</c:forEach>
</tbody>
</table></div>
</c:otherwise>
</c:choose>

<c:if test="${not empty selectedOrder}">
<div class="detail-panel order-detail-panel">
    <div class="section-head"><div><p class="eyebrow">Chi tiết đơn hàng</p><h2>Đơn #${selectedOrder.maDH}</h2></div><a href="${ctx}/orders">Đóng chi tiết</a></div>
    <div class="order-meta-grid">
        <p><b>Người nhận:</b> ${selectedOrder.hoTenNhan}</p>
        <p><b>Số điện thoại:</b> ${selectedOrder.soDienThoaiNhan}</p>
        <p><b>Địa chỉ:</b> ${selectedOrder.diaChiNhan}</p>
        <p><b>Thanh toán:</b> ${selectedOrder.phuongThucThanhToan} - ${selectedOrder.trangThaiThanhToan}</p>
        <p><b>Trạng thái:</b> ${selectedOrder.trangThai}</p>
        <p><b>Ghi chú:</b> ${selectedOrder.ghiChu}</p>
    </div>
    <div class="table-wrap"><table class="data-table">
        <thead><tr><th>Sản phẩm</th><th>Danh mục</th><th>Đơn giá</th><th>Số lượng</th><th>Thành tiền</th></tr></thead>
        <tbody>
        <c:forEach var="i" items="${items}">
            <tr>
                <td class="cart-product"><img src="${ctx}/${i.hinhAnh}?v=fontfix-clean-svg" alt="${i.tenSP}"><span>${i.tenSP}</span></td>
                <td><a href="${ctx}/products?cat=${i.maDM}">${i.tenDM}</a></td>
                <td><fmt:formatNumber value="${i.donGia}" type="number" groupingUsed="true" />đ</td>
                <td>${i.soLuong}</td>
                <td><fmt:formatNumber value="${i.thanhTien}" type="number" groupingUsed="true" />đ</td>
            </tr>
        </c:forEach>
        </tbody>
    </table></div>
    <div class="cart-summary"><h3>Tổng thanh toán: <fmt:formatNumber value="${selectedOrder.tongTien}" type="number" groupingUsed="true" />đ</h3></div>
</div>
</c:if>
</section>
<%@ include file="common/footer.jsp" %>
