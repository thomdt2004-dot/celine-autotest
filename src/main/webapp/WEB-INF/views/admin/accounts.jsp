<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="../common/admin-header.jsp" %>
<div class="admin-top">
    <h1>Quản lý nhân viên</h1>
    <p>Thêm nhân viên, sửa thông tin và khóa/mở tài khoản.</p>
</div>

<c:if test="${param.error == 'duplicateEmail'}">
    <div class="alert error">Email này đã tồn tại trong hệ thống. Vui lòng dùng email khác hoặc bấm Sửa tài khoản đang có.</div>
</c:if>
<c:if test="${param.error == 'missingPassword'}">
    <div class="alert error">Khi thêm nhân viên mới, vui lòng nhập mật khẩu.</div>
</c:if>
<c:if test="${param.success == 'add'}">
    <div class="alert success">Đã thêm nhân viên thành công.</div>
</c:if>
<c:if test="${param.success == 'edit'}">
    <div class="alert success">Đã cập nhật nhân viên thành công.</div>
</c:if>
<c:if test="${param.success == 'status'}">
    <div class="alert success">Đã cập nhật trạng thái tài khoản.</div>
</c:if>

<section class="admin-card form-card">
    <h2>${empty editAccount ? 'Thêm tài khoản nhân viên' : 'Sửa tài khoản nhân viên'}</h2>
    <form action="${ctx}/admin/accounts" method="post" class="admin-form grid-form">
        <input type="hidden" name="maTK" value="${editAccount.maTK}">
        <input name="hoTen" placeholder="Họ tên" value="${editAccount.hoTen}" required>
        <input type="email" name="email" placeholder="Email" value="${editAccount.email}" required>
        <input type="password" name="password" placeholder="${empty editAccount ? 'Mật khẩu' : 'Mật khẩu mới, bỏ trống nếu không đổi'}" ${empty editAccount ? 'required' : ''}>
        <input name="soDienThoai" placeholder="Số điện thoại" value="${editAccount.soDienThoai}">
        <select name="vaiTro">
            <option value="STAFF" ${editAccount.vaiTro == 'STAFF' || empty editAccount ? 'selected' : ''}>Nhân viên</option>
            <option value="MANAGER" ${editAccount.vaiTro == 'MANAGER' ? 'selected' : ''}>Quản lý</option>
            <option value="ADMIN" ${editAccount.vaiTro == 'ADMIN' ? 'selected' : ''}>Admin</option>
        </select>
        <button class="btn btn-dark">${empty editAccount ? 'Thêm tài khoản' : 'Lưu thay đổi'}</button>
        <c:if test="${not empty editAccount}">
            <a class="btn" href="${ctx}/admin/accounts">Thêm mới</a>
        </c:if>
    </form>
</section>

<section class="admin-card">
<table class="data-table">
<thead>
<tr>
    <th>ID</th>
    <th>Họ tên</th>
    <th>Email</th>
    <th>Vai trò</th>
    <th>Trạng thái</th>
    <th>Thao tác</th>
</tr>
</thead>
<tbody>
<c:forEach var="a" items="${accounts}">
<tr>
    <td>${a.maTK}</td>
    <td>${a.hoTen}</td>
    <td>${a.email}</td>
    <td>${a.vaiTro}</td>
    <td>${a.trangThai == 1 ? 'Hoạt động' : 'Khóa'}</td>
    <td class="table-actions">
        <a class="link-btn" href="${ctx}/admin/accounts?edit=${a.maTK}">Sửa</a>
        <form action="${ctx}/admin/accounts" method="post" style="display:inline">
            <input type="hidden" name="action" value="status">
            <input type="hidden" name="id" value="${a.maTK}">
            <input type="hidden" name="status" value="${a.trangThai == 1 ? 0 : 1}">
            <button class="link-btn">${a.trangThai == 1 ? 'Khóa' : 'Mở'}</button>
        </form>
    </td>
</tr>
</c:forEach>
</tbody>
</table>
</section>
<%@ include file="../common/admin-footer.jsp" %>
