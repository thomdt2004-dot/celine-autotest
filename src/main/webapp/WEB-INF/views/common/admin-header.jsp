<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Admin | Celine Closset</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="${ctx}/assets/css/styles.css">
</head>
<body class="admin-body">
<aside class="admin-sidebar">
    <a class="admin-brand" href="${ctx}/admin/products">C & C<br><span>ADMIN</span></a>
    <a href="${ctx}/admin/products">Quản lý sản phẩm</a>
    <a href="${ctx}/admin/categories">Quản lý danh mục</a>
    <a href="${ctx}/admin/orders">Quản lý đơn hàng</a>
    <a href="${ctx}/admin/order-tracking">Theo dõi đơn hàng</a>
    <a href="${ctx}/admin/customers">Quản lý khách hàng</a>
    <a href="${ctx}/admin/carts">Quản lý giỏ hàng</a>
    <a href="${ctx}/admin/accounts">Quản lý nhân viên</a>
    <c:if test="${sessionScope.auth['vaiTro'] == 'ADMIN'}">
        <a href="${ctx}/admin/revenue">Thống kê doanh thu</a>
    </c:if>
    <a href="${ctx}/home">Xem website</a>
    <a href="${ctx}/logout">Đăng xuất</a>
</aside>
<main class="admin-main">
