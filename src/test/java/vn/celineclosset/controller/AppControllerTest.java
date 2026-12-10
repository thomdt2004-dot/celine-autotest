package vn.celineclosset.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.*;

import vn.celineclosset.util.PasswordUtil;

/**
 * UNIT TEST cho cac phuong thuc doGet/doPost cua AppController (UT01 - UT22).
 * Chay ngay trong Eclipse, khong can Tomcat/SQL Server: chuot phai file -> Run As -> JUnit Test.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AppControllerTest extends ControllerTestBase {

    // ---------------- DANG NHAP ----------------
    @Test @Order(1) @Tag("smoke") @DisplayName("UT01 - GET /login hien trang dang nhap")
    void UT01_moTrangLogin() throws Exception {
        get("/login");
        assertEquals("login.jsp", forwardedTo());
    }

    @Test @Order(2) @Tag("smoke") @DisplayName("UT02 - POST /login sai mat khau -> bao loi, o lai trang login")
    void UT02_loginSai() throws Exception {
        params.put("email", "customer@demo.vn");
        params.put("password", "sai");
        when(accountDAO.login(anyString(), anyString())).thenReturn(null);
        post("/login");
        assertEquals("Email hoặc mật khẩu không đúng.", attrs.get("error"));
        assertEquals("login.jsp", forwardedTo());
        assertNull(sessionAttrs.get("auth"), "Khong duoc luu dang nhap khi sai mat khau");
    }

    @Test @Order(3) @Tag("smoke") @DisplayName("UT03 - POST /login khach hang dung -> luu session, ve trang chu")
    void UT03_loginKhachHang() throws Exception {
        params.put("email", "customer@demo.vn");
        params.put("password", "123456");
        Map<String, Object> user = Map.of("maTK", 5, "vaiTro", "CUSTOMER");
        when(accountDAO.login("customer@demo.vn", PasswordUtil.hash("123456"))).thenReturn(user);
        post("/login");
        assertSame(user, sessionAttrs.get("auth"));
        assertEquals("/cc/home", redirectedTo());
    }

    @Test @Order(4) @DisplayName("UT04 - POST /login ADMIN -> vao trang quan ly san pham")
    void UT04_loginAdmin() throws Exception {
        params.put("email", "admin@celineclosset.vn");
        params.put("password", "admin123");
        when(accountDAO.login(anyString(), anyString())).thenReturn(Map.of("maTK", 1, "vaiTro", "ADMIN"));
        post("/login");
        assertEquals("/cc/admin/products", redirectedTo());
    }

    @Test @Order(5) @DisplayName("UT05 - POST /login STAFF -> cung vao trang quan tri")
    void UT05_loginStaff() throws Exception {
        params.put("email", "staff@celineclosset.vn");
        params.put("password", "staff123");
        when(accountDAO.login(anyString(), anyString())).thenReturn(Map.of("maTK", 2, "vaiTro", "STAFF"));
        post("/login");
        assertEquals("/cc/admin/products", redirectedTo());
    }

    // ---------------- DANG KY ----------------
    @Test @Order(6) @DisplayName("UT06 - POST /register email da ton tai -> bao loi, khong tao tai khoan")
    void UT06_dangKyTrungEmail() throws Exception {
        params.put("email", "customer@demo.vn");
        when(accountDAO.emailExists("customer@demo.vn")).thenReturn(true);
        post("/register");
        assertEquals("Email đã tồn tại.", attrs.get("error"));
        assertEquals("register.jsp", forwardedTo());
        verify(accountDAO, never()).register(any(), any(), any(), any());
    }

    @Test @Order(7) @Tag("smoke") @DisplayName("UT07 - POST /register hop le -> luu mat khau da ma hoa")
    void UT07_dangKyHopLe() throws Exception {
        params.putAll(Map.of("hoTen", "Nguyen Van A", "email", "a@test.vn", "password", "123456", "soDienThoai", "0901234567"));
        post("/register");
        verify(accountDAO).register("Nguyen Van A", "a@test.vn", PasswordUtil.hash("123456"), "0901234567");
        assertEquals("Đăng ký thành công, bạn có thể đăng nhập.", attrs.get("success"));
        assertEquals("login.jsp", forwardedTo());
    }

    @Test @Order(8) @DisplayName("UT08 - [BUG] POST /register ho ten toan khoang trang phai bi tu choi")
    void UT08_dangKyHoTenRong() throws Exception {
        params.putAll(Map.of("hoTen", "     ", "email", "b@test.vn", "password", "123456", "soDienThoai", "0901234567"));
        post("/register");
        verify(accountDAO, never().description("Controller van luu tai khoan co ho ten rong"))
                .register(any(), any(), any(), any());
    }

    // ---------------- PHAN QUYEN ----------------
    @Test @Order(9) @Tag("smoke") @DisplayName("UT09 - GET /cart chua dang nhap -> chuyen ve /login")
    void UT09_gioHangCanDangNhap() throws Exception {
        get("/cart");
        assertEquals("/cc/login", redirectedTo());
        verify(cartDAO, never()).cartItems(anyInt());
    }

    @Test @Order(10) @DisplayName("UT10 - Khach hang vao /admin/products -> bi chan")
    void UT10_khachVaoAdmin() throws Exception {
        loginAs("CUSTOMER");
        get("/admin/products");
        assertEquals("/cc/login", redirectedTo());
        assertNull(forwardedTo());
    }

    @Test @Order(11) @DisplayName("UT11 - STAFF vao /admin/revenue -> chi ADMIN duoc xem doanh thu")
    void UT11_staffXemDoanhThu() throws Exception {
        loginAs("STAFF");
        get("/admin/revenue");
        assertEquals("/cc/admin/products", redirectedTo());
    }

    @Test @Order(12) @DisplayName("UT12 - GET /logout -> huy session, ve trang chu")
    void UT12_dangXuat() throws Exception {
        loginAs("CUSTOMER");
        get("/logout");
        verify(session).invalidate();
        assertEquals("/cc/home", redirectedTo());
    }

    // ---------------- GIO HANG - DAT HANG ----------------
    @Test @Order(13) @DisplayName("UT13 - POST /cart action=add -> them dung san pham va so luong")
    void UT13_themVaoGio() throws Exception {
        loginAs("CUSTOMER");
        params.putAll(Map.of("action", "add", "productId", "3", "quantity", "2"));
        post("/cart");
        verify(cartDAO).addCart(5, 3, 2);
        assertEquals("/cc/cart", redirectedTo());
    }

    @Test @Order(14) @DisplayName("UT14 - POST /cart add khong gui so luong -> mac dinh 1")
    void UT14_soLuongMacDinh() throws Exception {
        loginAs("CUSTOMER");
        params.putAll(Map.of("action", "add", "productId", "3"));
        post("/cart");
        verify(cartDAO).addCart(5, 3, 1);
    }

    @Test @Order(15) @DisplayName("UT15 - POST /checkout voucher sai -> bao loi, khong tao don")
    void UT15_voucherSai() throws Exception {
        loginAs("CUSTOMER");
        params.put("voucherCode", "SAIMA");
        when(orderDAO.validVoucher("SAIMA")).thenReturn(false);
        when(cartDAO.cartTotal(eq(5), any())).thenReturn(new BigDecimal("500000"));
        when(cartDAO.cartItems(eq(5), any(String[].class))).thenReturn(List.of());
        post("/checkout");
        assertEquals("Mã voucher không hợp lệ.", attrs.get("error"));
        assertEquals("checkout.jsp", forwardedTo());
        verify(orderDAO, never()).createOrder(anyInt(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test @Order(16) @Tag("smoke") @DisplayName("UT16 - POST /checkout hop le -> tao don, chuyen sang /orders")
    void UT16_datHang() throws Exception {
        loginAs("CUSTOMER");
        params.putAll(Map.of("hoTenNhan", "A", "phone", "0901234567", "address", "HCM", "payment", "COD"));
        when(orderDAO.validVoucher(any())).thenReturn(true);
        when(orderDAO.createOrder(eq(5), eq("A"), eq("0901234567"), eq("HCM"), any(), eq("COD"), any(), any())).thenReturn(99);
        post("/checkout");
        assertEquals("/cc/orders?success=99", redirectedTo());
    }

    // ---------------- CAI DAT TAI KHOAN ----------------
    @Test @Order(17) @DisplayName("UT17 - Doi mat khau xac nhan khong khop -> bao loi")
    void UT17_matKhauKhongKhop() throws Exception {
        loginAs("CUSTOMER");
        params.putAll(Map.of("action", "password", "newPassword", "abcdef", "confirmPassword", "abcxyz"));
        post("/settings");
        assertEquals("/cc/settings?error=password", redirectedTo());
        verify(accountDAO, never()).updatePassword(anyInt(), any());
    }

    @Test @Order(18) @DisplayName("UT18 - Doi mat khau hop le -> luu mat khau da ma hoa")
    void UT18_doiMatKhau() throws Exception {
        loginAs("CUSTOMER");
        params.putAll(Map.of("action", "password", "newPassword", "abcdef", "confirmPassword", "abcdef"));
        post("/settings");
        verify(accountDAO).updatePassword(5, PasswordUtil.hash("abcdef"));
        assertEquals("/cc/settings?success=password", redirectedTo());
    }

    // ---------------- SAN PHAM ----------------
    @Test @Order(19) @DisplayName("UT19 - [BUG] /product-detail?id=abc khong duoc gay loi he thong")
    void UT19_idKhongHopLe() {
        params.put("id", "abc");
        assertDoesNotThrow(() -> get("/product-detail"),
                "Controller nem exception (HTTP 500) thay vi bao 'khong tim thay san pham'");
    }

    @Test @Order(20) @DisplayName("UT20 - Duong dan khong ton tai -> ve trang chu")
    void UT20_duongDanLa() throws Exception {
        get("/khong-ton-tai");
        assertEquals("/cc/home", redirectedTo());
    }

    @Test @Order(21) @DisplayName("UT21 - Admin xoa san pham -> goi xoa mem dung ma")
    void UT21_adminXoaSanPham() throws Exception {
        loginAs("ADMIN");
        params.putAll(Map.of("action", "delete", "id", "7"));
        post("/admin/products");
        verify(productDAO).deleteProduct(7);
        assertEquals("/cc/admin/products", redirectedTo());
    }

    @Test @Order(22) @DisplayName("UT22 - Admin an san pham -> trang thai 0")
    void UT22_adminAnSanPham() throws Exception {
        loginAs("ADMIN");
        params.putAll(Map.of("action", "hide", "id", "7"));
        post("/admin/products");
        verify(productDAO).setProductStatus(7, 0);
    }
}
