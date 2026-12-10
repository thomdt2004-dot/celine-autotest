<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Đăng ký | Celine Closset" scope="request" />
<%@ include file="common/header.jsp" %>
<section class="auth-page">
    <form class="auth-card" action="${ctx}/register" method="post">
        <p class="eyebrow">Thành viên mới</p><h1>Đăng ký</h1>
        <c:if test="${not empty error}"><div class="alert error">${error}</div></c:if>
        <label>Họ tên</label><input name="hoTen" required>
        <label>Email</label><input type="email" name="email" required>
        <label>Số điện thoại</label><input name="soDienThoai" maxlength="10">
        <label>Mật khẩu</label><input type="password" name="password" minlength="6" required>
        <button class="btn btn-dark">Tạo tài khoản</button>
        <p>Đã có tài khoản? <a href="${ctx}/login">Đăng nhập</a></p>
    </form>
</section>
<%@ include file="common/footer.jsp" %>
