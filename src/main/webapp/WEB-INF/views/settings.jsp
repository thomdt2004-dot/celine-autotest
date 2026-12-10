<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Cài đặt tài khoản | Celine Closset" scope="request" />
<%@ include file="common/header.jsp" %>
<section class="page-hero small">
    <h1>Cài đặt tài khoản</h1>
    <p>Cập nhật avatar, tên khách hàng, số điện thoại, địa chỉ mặc định và mật khẩu đăng nhập.</p>
</section>
<section class="section settings-grid customer-settings-grid">
    <div class="form-card profile-setting-card">
        <h2>Thông tin khách hàng</h2>
        <c:if test="${param.success == 'profile'}"><div class="alert success">Đã cập nhật thông tin tài khoản.</div></c:if>
        <c:if test="${param.error == 'email'}"><div class="alert danger">Email này đã được tài khoản khác sử dụng.</div></c:if>
        <form action="${ctx}/settings" method="post" enctype="multipart/form-data" class="checkout-form compact-form profile-form">
            <input type="hidden" name="action" value="profile">
            <div class="avatar-setting-box">
                <div class="avatar-preview">
                    <c:choose>
                        <c:when test="${not empty profile.hinhDaiDien}">
                            <img src="${ctx}/${profile.hinhDaiDien}?v=${profile.maTK}" alt="Avatar">
                        </c:when>
                        <c:otherwise>
                            <span>👤</span>
                        </c:otherwise>
                    </c:choose>
                </div>
                <label class="file-field avatar-file-field">
                    <span>Chọn avatar mới</span>
                    <input type="file" name="avatarFile" accept="image/*">
                    <small>Không chọn ảnh thì hệ thống giữ avatar hiện tại. Hỗ trợ JPG, PNG, WEBP, GIF, SVG.</small>
                </label>
            </div>

            <label>Tên khách hàng</label>
            <input name="hoTen" value="${profile.hoTen}" required>

            <label>Email đăng nhập</label>
            <input type="email" name="email" value="${profile.email}" required>

            <label>Số điện thoại</label>
            <input name="soDienThoai" value="${profile.soDienThoai}" maxlength="10" placeholder="Ví dụ: 0900000003">

            <label>Địa chỉ mặc định</label>
            <textarea name="diaChiMacDinh" rows="4" placeholder="Nhập địa chỉ nhận hàng mặc định">${profile.diaChiMacDinh}</textarea>

            <button class="btn btn-dark">Lưu cài đặt</button>
        </form>
    </div>

    <div class="form-card password-setting-card">
        <h2>Đổi mật khẩu</h2>
        <c:if test="${param.success == 'password'}"><div class="alert success">Đã đổi mật khẩu.</div></c:if>
        <c:if test="${param.error == 'password'}"><div class="alert danger">Mật khẩu xác nhận không khớp.</div></c:if>
        <form action="${ctx}/settings" method="post" class="checkout-form compact-form">
            <input type="hidden" name="action" value="password">
            <label>Mật khẩu mới</label>
            <input type="password" name="newPassword" minlength="6" required>
            <label>Nhập lại mật khẩu mới</label>
            <input type="password" name="confirmPassword" minlength="6" required>
            <button class="btn btn-dark">Đổi mật khẩu</button>
        </form>
        <div class="setting-note">
            <b>Lưu ý:</b> mật khẩu mới cần tối thiểu 6 ký tự. Sau khi đổi mật khẩu, bạn vẫn có thể tiếp tục dùng tài khoản hiện tại.
        </div>
    </div>
</section>
<%@ include file="common/footer.jsp" %>
