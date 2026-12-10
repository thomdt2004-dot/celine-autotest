<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Đăng nhập | Celine Closset" scope="request" />
<%@ include file="common/header.jsp" %>
<section class="auth-page">
    <form class="auth-card" action="${ctx}/login" method="post">
        <p class="eyebrow">Tài khoản</p><h1>Đăng nhập</h1>
        <c:if test="${not empty error}"><div class="alert error">${error}</div></c:if>
        <c:if test="${not empty success}"><div class="alert success">${success}</div></c:if>
        <label>Email</label><input type="email" name="email" required placeholder="admin@celineclosset.vn">
        <label>Mật khẩu</label><input type="password" name="password" required placeholder="Nhập mật khẩu">
        <button class="btn btn-dark">Đăng nhập</button>
        <p>Chưa có tài khoản? <a href="${ctx}/register">Đăng ký ngay</a></p>
    </form>
</section>
<%@ include file="common/footer.jsp" %>
