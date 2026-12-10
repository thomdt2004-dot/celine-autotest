<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ include file="../common/admin-header.jsp" %>

<div class="admin-top">
    <h1>Quản lý đơn hàng</h1>
    <p>Kiểm tra chuyển khoản, xác nhận thanh toán, xử lý báo lỗi và hủy đơn.</p>
</div>

<section class="admin-card">
    <form action="${ctx}/admin/orders" method="get" class="admin-filter-form">
        <input name="q" value="${param.q}" placeholder="Tìm mã đơn, tên khách, điện thoại, email">
        <select name="orderStatus">
            <option value="">Tất cả tình trạng đơn</option>
            <option value="Chờ xác nhận" ${param.orderStatus == 'Chờ xác nhận' ? 'selected' : ''}>Chờ xác nhận</option>
            <option value="Đã xác nhận" ${param.orderStatus == 'Đã xác nhận' ? 'selected' : ''}>Đã xác nhận</option>
            <option value="Báo lỗi" ${param.orderStatus == 'Báo lỗi' ? 'selected' : ''}>Báo lỗi</option>
            <option value="Đã hủy" ${param.orderStatus == 'Đã hủy' ? 'selected' : ''}>Đã hủy</option>
        </select>
        <select name="paymentStatus">
            <option value="">Tất cả thanh toán</option>
            <option value="PENDING" ${param.paymentStatus == 'PENDING' ? 'selected' : ''}>Chưa thanh toán / chờ kiểm tra</option>
            <option value="PAID" ${param.paymentStatus == 'PAID' ? 'selected' : ''}>Đã chuyển khoản / đã thanh toán</option>
            <option value="FAILED" ${param.paymentStatus == 'FAILED' ? 'selected' : ''}>Thanh toán lỗi</option>
            <option value="CANCELLED" ${param.paymentStatus == 'CANCELLED' ? 'selected' : ''}>Đã hủy</option>
        </select>
        <button class="btn btn-dark">Lọc</button>
    </form>
</section>

<section class="admin-card">
    <table class="data-table">
        <thead>
        <tr>
            <th>Mã</th>
            <th>Ngày đặt</th>
            <th>Khách hàng</th>
            <th>Tổng tiền</th>
            <th>Phương thức</th>
            <th>Thanh toán</th>
            <th>Tình trạng đơn</th>
            <th>Thao tác</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="o" items="${orders}">
            <tr>
                <td><a href="${ctx}/admin/orders?id=${o.maDH}">#${o.maDH}</a></td>
                <td>${o.ngayDat}</td>
                <td>
                    <b>${o.hoTenNhan}</b><br>
                    <small>${o.soDienThoaiNhan}</small><br>
                    <small>${o.email}</small>
                </td>
                <td><fmt:formatNumber value="${o.tongTien}" type="number" groupingUsed="true" />đ</td>
                <td>
                    <c:choose>
                        <c:when test="${o.phuongThucThanhToan == 'BANK'}">Chuyển khoản</c:when>
                        <c:otherwise>COD</c:otherwise>
                    </c:choose>
                </td>
                <td>
                    <c:choose>
                        <c:when test="${o.trangThaiThanhToan == 'PAID'}"><span class="badge success-badge">Đã thanh toán</span></c:when>
                        <c:when test="${o.trangThaiThanhToan == 'FAILED'}"><span class="badge error-badge">Thanh toán lỗi</span></c:when>
                        <c:when test="${o.trangThaiThanhToan == 'CANCELLED'}"><span class="badge error-badge">Đã hủy</span></c:when>
                        <c:otherwise><span class="badge warning-badge">Chờ kiểm tra</span></c:otherwise>
                    </c:choose>
                </td>
                <td><span class="badge">${o.trangThai}</span></td>
                <td><a class="link-btn" href="${ctx}/admin/orders?id=${o.maDH}">Xử lý</a></td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</section>

<c:if test="${not empty selectedOrder}">
<section class="admin-card order-admin-detail">
    <div class="admin-toolbar">
        <div>
            <h2>Xử lý đơn #${selectedOrder.maDH}</h2>
            <p>Khách hàng: <b>${selectedOrder.tenTaiKhoan}</b> - ${selectedOrder.email}</p>
        </div>
        <a class="btn btn-light" href="${ctx}/admin/order-tracking?id=${selectedOrder.maDH}">Xem tiến trình giao hàng</a>
    </div>

    <div class="detail-grid">
        <p><b>Ngày đặt:</b> ${selectedOrder.ngayDat}</p>
        <p><b>Tổng tiền:</b> <fmt:formatNumber value="${selectedOrder.tongTien}" type="number" groupingUsed="true" />đ</p>
        <p><b>Người nhận:</b> ${selectedOrder.hoTenNhan}</p>
        <p><b>Điện thoại:</b> ${selectedOrder.soDienThoaiNhan}</p>
        <p><b>Phương thức:</b>
            <c:choose>
                <c:when test="${selectedOrder.phuongThucThanhToan == 'BANK'}">Chuyển khoản ngân hàng</c:when>
                <c:otherwise>Thanh toán khi nhận hàng</c:otherwise>
            </c:choose>
        </p>
        <p><b>Tình trạng đơn:</b> ${selectedOrder.trangThai}</p>
        <p class="span-2"><b>Địa chỉ:</b> ${selectedOrder.diaChiNhan}</p>
        <p class="span-2"><b>Ghi chú:</b> ${selectedOrder.ghiChu}</p>
    </div>

    <div class="admin-action-grid">
        <form action="${ctx}/admin/orders" method="post" class="admin-action-box">
            <input type="hidden" name="action" value="payment">
            <input type="hidden" name="maDH" value="${selectedOrder.maDH}">
            <h3>Kiểm tra thanh toán</h3>
            <p>Admin dùng phần này để xác nhận khách đã chuyển khoản hay chưa.</p>
            <select name="paymentStatus">
                <option value="PENDING" ${selectedOrder.trangThaiThanhToan == 'PENDING' ? 'selected' : ''}>Chưa thanh toán / chờ kiểm tra</option>
                <option value="PAID" ${selectedOrder.trangThaiThanhToan == 'PAID' ? 'selected' : ''}>Đã chuyển khoản / đã thanh toán</option>
                <option value="FAILED" ${selectedOrder.trangThaiThanhToan == 'FAILED' ? 'selected' : ''}>Thanh toán lỗi</option>
                <option value="CANCELLED" ${selectedOrder.trangThaiThanhToan == 'CANCELLED' ? 'selected' : ''}>Đã hủy thanh toán</option>
            </select>
            <button class="btn btn-dark">Lưu thanh toán</button>
        </form>

        <form action="${ctx}/admin/orders" method="post" class="admin-action-box">
            <input type="hidden" name="action" value="orderStatus">
            <input type="hidden" name="maDH" value="${selectedOrder.maDH}">
            <h3>Tình trạng xử lý</h3>
            <p>Chỉ dùng cho xử lý nghiệp vụ đơn, không phải tiến trình giao hàng.</p>
            <select name="trangThai">
                <option value="Chờ xác nhận" ${selectedOrder.trangThai == 'Chờ xác nhận' ? 'selected' : ''}>Chờ xác nhận</option>
                <option value="Đã xác nhận" ${selectedOrder.trangThai == 'Đã xác nhận' ? 'selected' : ''}>Đã xác nhận</option>
                <option value="Báo lỗi" ${selectedOrder.trangThai == 'Báo lỗi' ? 'selected' : ''}>Báo lỗi</option>
                <option value="Đã hủy" ${selectedOrder.trangThai == 'Đã hủy' ? 'selected' : ''}>Đã hủy</option>
            </select>
            <button class="btn btn-dark">Lưu tình trạng</button>
        </form>

        <form action="${ctx}/admin/orders" method="post" class="admin-action-box">
            <input type="hidden" name="action" value="error">
            <input type="hidden" name="maDH" value="${selectedOrder.maDH}">
            <h3>Báo cáo lỗi</h3>
            <p>Ghi nhận lỗi chuyển khoản, sai thông tin, lỗi sản phẩm hoặc vấn đề từ khách.</p>
            <textarea name="errorNote" rows="3" placeholder="Nhập nội dung lỗi..." required></textarea>
            <button class="btn btn-dark">Báo lỗi đơn</button>
        </form>

        <form action="${ctx}/admin/orders" method="post" class="admin-action-box danger-box">
            <input type="hidden" name="action" value="cancel">
            <input type="hidden" name="maDH" value="${selectedOrder.maDH}">
            <h3>Hủy đơn</h3>
            <p>Hủy khi khách yêu cầu, không chuyển khoản, chuyển khoản lỗi hoặc đặt nhầm.</p>
            <textarea name="cancelReason" rows="3" placeholder="Nhập lý do hủy..." required></textarea>
            <button class="btn btn-dark">Hủy đơn</button>
        </form>
    </div>

    <h3>Sản phẩm trong đơn</h3>
    <table class="data-table">
        <thead><tr><th>Sản phẩm</th><th>Danh mục</th><th>Số lượng</th><th>Đơn giá</th><th>Thành tiền</th></tr></thead>
        <tbody>
        <c:forEach var="i" items="${items}">
            <tr>
                <td><a class="link-btn" href="${ctx}/admin/products?edit=${i.maSP}#productFormBox">${i.tenSP}</a></td>
                <td><a class="link-btn" href="${ctx}/admin/categories?edit=${i.maDM}#categoryFormBox">${i.tenDM}</a></td>
                <td>${i.soLuong}</td>
                <td><fmt:formatNumber value="${i.donGia}" type="number" groupingUsed="true" />đ</td>
                <td><fmt:formatNumber value="${i.thanhTien}" type="number" groupingUsed="true" />đ</td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</section>
</c:if>

<%@ include file="../common/admin-footer.jsp" %>
