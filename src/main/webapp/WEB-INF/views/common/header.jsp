<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>${empty pageTitle ? 'Celine Closset' : pageTitle}</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="${ctx}/assets/css/styles.css">
</head>
<body>
<div class="promo-top">CELINE CLOSSET | Thời trang nữ thanh lịch</div>
<header class="site-header compact-header">
    <nav class="nav-left">
        <a href="${ctx}/home">Trang chủ</a>
        <a href="${ctx}/products">Sản phẩm</a>
        <c:if test="${not empty sessionScope.auth}"><a href="${ctx}/orders">Đơn hàng của tôi</a></c:if>
        <c:if test="${not empty sessionScope.auth && sessionScope.auth.vaiTro == 'CUSTOMER'}"><a href="${ctx}/settings">Cài đặt</a></c:if>
    </nav>
    <a class="brand" href="${ctx}/home"><b>C & C</b><span>CELINE CLOSSET</span></a>
    <nav class="nav-right">
        <c:choose>
            <c:when test="${not empty sessionScope.auth}">
                <a class="user-link" href="${ctx}/settings">
                    <c:choose>
                        <c:when test="${not empty sessionScope.auth.hinhDaiDien}"><img class="nav-avatar" src="${ctx}/${sessionScope.auth.hinhDaiDien}" alt="Avatar"></c:when>
                        <c:otherwise><span class="nav-avatar nav-avatar-fallback">👤</span></c:otherwise>
                    </c:choose>
                    <span>${sessionScope.auth.hoTen}</span>
                </a>
                <c:if test="${sessionScope.auth.vaiTro != 'CUSTOMER'}"><a href="${ctx}/admin/products">Admin</a></c:if>
                <a href="${ctx}/logout">Đăng xuất</a>
            </c:when>
            <c:otherwise><a href="${ctx}/login">Đăng nhập</a></c:otherwise>
        </c:choose>
        <a class="cart-link cart-icon-link" href="${ctx}/cart" aria-label="Giỏ hàng">
            <span class="cart-emoji">🛒</span>
            <span>Giỏ hàng</span>
            <c:if test="${cartCount > 0}"><b class="cart-badge">${cartCount}</b></c:if>
        </a>
    </nav>
</header>
