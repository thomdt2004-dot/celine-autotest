package celine.tests;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;

import celine.base.BaseTest;

/** DANG NHAP - DANG XUAT: TC01 - TC10 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class LoginTest extends BaseTest {

    static final String SAI_MK = "Mật khẩu không đúng hoặc tài khoản đang bị khóa.";
    static final String CHUA_CO = "Email này chưa có trong hệ thống.";

    @Test @Order(1) @Tag("smoke") @DisplayName("TC01 - Khach hang dang nhap hop le")
    void TC01_dangNhapHopLe() {
        login(CUSTOMER, PASS);
        assertTrue(loggedIn(), "Khong thay nut Dang xuat sau khi dang nhap");
        assertTrue(urlHas("/home"), "Khong chuyen ve trang chu");
    }

    @Test @Order(2) @Tag("smoke") @DisplayName("TC02 - Dang nhap sai mat khau")
    void TC02_saiMatKhau() {
        login(CUSTOMER, "Sai@12345");
        assertFalse(loggedIn());
        assertTrue(pageHas(SAI_MK), "Khong thay thong bao: " + SAI_MK);
    }

    @Test @Order(3) @DisplayName("TC03 - Dang nhap Email chua dang ky")
    void TC03_emailChuaDangKy() {
        login("khongtontai@test.vn", PASS);
        assertFalse(loggedIn());
        assertTrue(pageHas(CHUA_CO), "Khong thay thong bao: " + CHUA_CO);
    }

    @Test @Order(4) @DisplayName("TC04 - Bo trong Email va Mat khau")
    void TC04_boTrongTatCa() {
        login("", "");
        assertFalse(loggedIn());
        assertFalse(browserMsg(EMAIL).isEmpty(), "Trinh duyet khong bao truong bat buoc");
    }

    @Test @Order(5) @DisplayName("TC05 - Bo trong Email")
    void TC05_boTrongEmail() {
        login("", PASS);
        assertFalse(loggedIn());
        assertFalse(browserMsg(EMAIL).isEmpty());
    }

    @Test @Order(6) @DisplayName("TC06 - Bo trong Mat khau")
    void TC06_boTrongMatKhau() {
        login(CUSTOMER, "");
        assertFalse(loggedIn());
        assertFalse(browserMsg(PASSWORD).isEmpty());
    }

    @Test @Order(7) @DisplayName("TC07 - Email sai dinh dang")
    void TC07_emailSaiDinhDang() {
        login("customer.demo.vn", PASS);
        assertFalse(loggedIn());
        assertFalse(browserMsg(EMAIL).isEmpty(), "Khong bao Email sai dinh dang");
    }

    @Test @Order(8) @DisplayName("TC08 - Chan SQL Injection o o mat khau")
    void TC08_sqlInjection() {
        login(CUSTOMER, "' OR '1'='1' --");
        assertFalse(loggedIn(), "LO HONG: dang nhap duoc bang SQL Injection");
        assertTrue(pageHas(SAI_MK), "Khong thay thong bao: " + SAI_MK);
    }

    @Test @Order(9) @Tag("smoke") @DisplayName("TC09 - Admin dang nhap vao trang quan tri")
    void TC09_adminDangNhap() {
        login(ADMIN, ADMIN_PASS);
        assertTrue(urlHas("/admin/dashboard"), "Admin khong duoc chuyen den trang Dashboard quan tri");
    }

    @Test @Order(10) @DisplayName("TC10 - Dang xuat va khong vao lai duoc gio hang")
    void TC10_dangXuat() {
        login(CUSTOMER, PASS);
        logout();
        assertTrue(has(LOGIN_LINK), "Khong hien lai link Dang nhap");
        open("cart");
        assertTrue(urlHas("/login"), "Da dang xuat nhung van vao duoc gio hang");
    }
}
