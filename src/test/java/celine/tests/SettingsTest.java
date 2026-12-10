package celine.tests;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;

import celine.base.BaseTest;

/** CAI DAT TAI KHOAN: TC21 - TC26 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class SettingsTest extends BaseTest {

    static final By PROFILE_BTN = By.cssSelector("form.profile-form button");
    static final By NEW_PASS = By.name("newPassword"), CONFIRM = By.name("confirmPassword");
    static final By PASS_BTN = By.cssSelector(".password-setting-card form button");

    void changePassword(String p1, String p2) {
        login(CUSTOMER, PASS);
        open("settings");
        type(NEW_PASS, p1);
        type(CONFIRM, p2);
        click(PASS_BTN);
    }

    @Test @Order(21) @DisplayName("TC21 - Trang cai dat hien dung Email dang nhap")
    void TC21_hienThiThongTin() {
        login(CUSTOMER, PASS);
        open("settings");
        assertEquals(CUSTOMER, value(EMAIL));
    }

    @Test @Order(22) @DisplayName("TC22 - Cap nhat dia chi mac dinh")
    void TC22_capNhatDiaChi() {
        login(CUSTOMER, PASS);
        open("settings");
        type(By.name("diaChiMacDinh"), "12 Nguyen Tat Thanh, Phan Thiet");
        click(PROFILE_BTN);
        assertTrue(pageHas("Đã cập nhật thông tin tài khoản."), "Khong thay thong bao: " + "Đã cập nhật thông tin tài khoản.");
        assertEquals("12 Nguyen Tat Thanh, Phan Thiet", value(By.name("diaChiMacDinh")));
    }

    @Test @Order(23) @DisplayName("TC23 - Doi mat khau, nhap lai khong khop")
    void TC23_matKhauKhongKhop() {
        changePassword("123456", "654321");
        assertTrue(pageHas("Mật khẩu xác nhận không khớp."), "Khong thay thong bao: " + "Mật khẩu xác nhận không khớp.");
    }

    @Test @Order(24) @DisplayName("TC24 - Doi mat khau duoi 6 ky tu")
    void TC24_matKhauMoiQuaNgan() {
        changePassword("123", "123");
        assertFalse(browserMsg(NEW_PASS).isEmpty(), "Mat khau 3 ky tu khong bi chan");
    }

    @Test @Order(25) @DisplayName("TC25 - Doi mat khau thanh cong")
    void TC25_doiMatKhauThanhCong() {
        changePassword(PASS, PASS);              // doi thanh chinh mat khau cu de khong anh huong test khac
        assertTrue(pageHas("Đã đổi mật khẩu."), "Khong thay thong bao: " + "Đã đổi mật khẩu.");
    }

    @Test @Order(26) @DisplayName("TC26 - Doi Email trung tai khoan khac")
    void TC26_emailTrung() {
        login(CUSTOMER, PASS);
        open("settings");
        type(EMAIL, ADMIN);
        click(PROFILE_BTN);
        assertTrue(pageHas("Email này đã được tài khoản khác sử dụng."), "Khong thay thong bao: " + "Email này đã được tài khoản khác sử dụng.");
    }
}
