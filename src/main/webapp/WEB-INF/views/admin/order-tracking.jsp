<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ include file="../common/admin-header.jsp" %>
<div class="admin-top"><h1>Theo dõi đơn hàng</h1><p>Tìm kiếm đơn hàng, lọc theo trạng thái và xem tiến trình xử lý từng đơn.</p></div>

<section class="admin-card">
<form action="${ctx}/admin/order-tracking" method="get" class="admin-filter-form">
    <input name="q" value="${param.q}" placeholder="Tìm mã đơn, tên, điện thoại, email">
    <select name="status">
        <option value="">Tất cả trạng thái</option>
        <option value="Chờ xác nhận" ${param.status == 'Chờ xác nhận' ? 'selected' : ''}>Chờ xác nhận</option>
        <option value="Đang chuẩn bị" ${param.status == 'Đang chuẩn bị' ? 'selected' : ''}>Đang chuẩn bị</option>
        <option value="Đang giao" ${param.status == 'Đang giao' ? 'selected' : ''}>Đang giao</option>
        <option value="Hoàn thành" ${param.status == 'Hoàn thành' ? 'selected' : ''}>Hoàn thành</option>
        <option value="Đã hủy" ${param.status == 'Đã hủy' ? 'selected' : ''}>Đã hủy</option>
        <option value="Báo lỗi" ${param.status == 'Báo lỗi' ? 'selected' : ''}>Báo lỗi</option>
    </select>
    <button class="btn btn-dark">Lọc đơn</button>
</form>
</section>

<section class="admin-card">
<table class="data-table">
<thead><tr><th>Mã</th><th>Khách hàng</th><th>Người nhận</th><th>Điện thoại</th><th>Tổng tiền</th><th>Trạng thái</th><th>Tiến trình</th></tr></thead>
<tbody>
<c:forEach var="o" items="${orders}">
<c:set var="step" value="1" />
<c:if test="${o.trangThai == 'Đang chuẩn bị'}"><c:set var="step" value="2" /></c:if>
<c:if test="${o.trangThai == 'Đang giao'}"><c:set var="step" value="3" /></c:if>
<c:if test="${o.trangThai == 'Hoàn thành'}"><c:set var="step" value="4" /></c:if>
<c:if test="${o.trangThai == 'Đã hủy'}"><c:set var="step" value="0" /></c:if>
<c:if test="${o.trangThai == 'Báo lỗi'}"><c:set var="step" value="0" /></c:if>
<tr>
    <td><a href="${ctx}/admin/order-tracking?id=${o.maDH}">#${o.maDH}</a></td>
    <td>${o.tenTaiKhoan}</td>
    <td>${o.hoTenNhan}</td>
    <td>${o.soDienThoaiNhan}</td>
    <td><fmt:formatNumber value="${o.tongTien}" type="number" groupingUsed="true" />đ</td>
    <td><span class="badge">${o.trangThai}</span></td>
    <td><div class="mini-progress step-${step}"><span></span><span></span><span></span><span></span></div></td>
</tr>
</c:forEach>
</tbody>
</table>
</section>

<c:if test="${not empty selectedOrder}">
<c:set var="step" value="1" />
<c:if test="${selectedOrder.trangThai == 'Đang chuẩn bị'}"><c:set var="step" value="2" /></c:if>
<c:if test="${selectedOrder.trangThai == 'Đang giao'}"><c:set var="step" value="3" /></c:if>
<c:if test="${selectedOrder.trangThai == 'Hoàn thành'}"><c:set var="step" value="4" /></c:if>
<c:if test="${selectedOrder.trangThai == 'Đã hủy'}"><c:set var="step" value="0" /></c:if>
<c:if test="${selectedOrder.trangThai == 'Báo lỗi'}"><c:set var="step" value="0" /></c:if>
<section class="admin-card tracking-detail">
    <div class="admin-toolbar">
        <div>
            <h2>Tiến trình đơn #${selectedOrder.maDH}</h2>
            <p>Khách hàng: <b>${selectedOrder.tenTaiKhoan}</b> - ${selectedOrder.email}</p>
        </div>
        <form action="${ctx}/admin/order-tracking" method="post" class="inline-form">
            <input type="hidden" name="maDH" value="${selectedOrder.maDH}">
            <select name="trangThai">
                <option ${selectedOrder.trangThai == 'Chờ xác nhận' ? 'selected' : ''}>Chờ xác nhận</option>
                <option ${selectedOrder.trangThai == 'Đang chuẩn bị' ? 'selected' : ''}>Đang chuẩn bị</option>
                <option ${selectedOrder.trangThai == 'Đang giao' ? 'selected' : ''}>Đang giao</option>
                <option ${selectedOrder.trangThai == 'Hoàn thành' ? 'selected' : ''}>Hoàn thành</option>
                <option ${selectedOrder.trangThai == 'Đã hủy' ? 'selected' : ''}>Đã hủy</option>
                <option ${selectedOrder.trangThai == 'Báo lỗi' ? 'selected' : ''}>Báo lỗi</option>
            </select>
            <button class="btn btn-dark">Cập nhật</button>
        </form>
    </div>

    <div class="order-progress step-${step}">
        <span>Chờ xác nhận</span>
        <span>Đang chuẩn bị</span>
        <span>Đang giao</span>
        <span>Hoàn thành</span>
    </div>
    <c:if test="${step == 0}"><div class="alert error">Đơn hàng đã hủy hoặc đang có báo lỗi. Tiến trình giao hàng đã dừng.</div></c:if>

    <div class="detail-grid">
        <p><b>Ngày đặt:</b> ${selectedOrder.ngayDat}</p>
        <p><b>Người nhận:</b> ${selectedOrder.hoTenNhan}</p>
        <p><b>Điện thoại:</b> ${selectedOrder.soDienThoaiNhan}</p>
        <p><b>Thanh toán:</b> ${selectedOrder.phuongThucThanhToan}</p>
        <p class="span-2"><b>Địa chỉ:</b> ${selectedOrder.diaChiNhan}</p>
        <p class="span-2"><b>Ghi chú:</b> ${selectedOrder.ghiChu}</p>
    </div>

    <h3>Sản phẩm trong đơn</h3>
    <table class="data-table"><thead><tr><th>Sản phẩm</th><th>Danh mục</th><th>SL</th><th>Đơn giá</th><th>Thành tiền</th></tr></thead><tbody>
    <c:forEach var="i" items="${items}">
        <tr>
            <td><a class="link-btn" href="${ctx}/admin/products?edit=${i.maSP}#productFormBox">${i.tenSP}</a></td>
            <td><a class="link-btn" href="${ctx}/admin/categories?edit=${i.maDM}#categoryFormBox">${i.tenDM}</a></td>
            <td>${i.soLuong}</td>
            <td><fmt:formatNumber value="${i.donGia}" type="number" groupingUsed="true" />đ</td>
            <td><fmt:formatNumber value="${i.thanhTien}" type="number" groupingUsed="true" />đ</td>
        </tr>
    </c:forEach>
    </tbody></table>
</section>
</c:if>

<%@ include file="../common/admin-footer.jsp" %>
