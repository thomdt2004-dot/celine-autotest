package celine.tests;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;

import celine.base.BaseTest;

/** CAI DAT TAI KHOAN (/settings): TC21 - TC26 (TC22, TC24 phat hien bug -> FAIL) */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class SettingsTest extends BaseTest {

    // Locator lay tu settings.jsp
    static final By PROFILE_BTN = By.cssSelector("form.profile-form button.btn");
    static final By NEW_PASSWORD = By.name("newPassword"), CONFIRM = By.cssSelector("#settingsConfirmPassword");
    static final By PASS_BTN = By.xpath("//form[input[@name='action' and @value='password']]//button[contains(@class,'btn')]");
    static final By DIA_CHI = By.name("diaChiMacDinh"), AVATAR = By.name("avatarFile");

    /** Duong dan tuyet doi file anh test (src/test/resources/avatar-test.png) de chon anh dai dien. */
    static String anhTest() {
        try { return java.nio.file.Paths.get(SettingsTest.class.getResource("/avatar-test.png").toURI()).toString(); }
        catch (Exception e) { throw new IllegalStateException("Thieu file avatar-test.png", e); }
    }

    void moCaiDat() {
        login(CUSTOMER, PASS);
        open("settings");
    }

    void changePassword(String p1, String p2) {
        moCaiDat();
        type(NEW_PASSWORD, p1);
        type(CONFIRM, p2);
        click(PASS_BTN);
    }

    @Test @Order(21) @DisplayName("TC21 - Trang cai dat hien dung Email dang nhap")
    void TC21_hienThiThongTin() {
        moCaiDat();
        assertEquals("Cài đặt tài khoản", text(H1));
        assertEquals(CUSTOMER, value(EMAIL));
    }

    @Test @Order(22) @DisplayName("TC22 - [BUG] Cap nhat dia chi mac dinh (khong doi anh dai dien)")
    void TC22_capNhatDiaChi() {
        moCaiDat();
        String diaChi = "25 Nguyễn Văn Lượng, Phường Gò Vấp, TP.HCM";
        type(DIA_CHI, diaChi);
        click(PROFILE_BTN);
        assertFalse(serverError(), "BUG: Luu cai dat ma khong chon anh dai dien -> HTTP 500 (SQLServerException: parameter @P4 cannot be deduced)");
        assertTrue(pageHas("Đã cập nhật thông tin tài khoản."), "Khong thay thong bao: Đã cập nhật thông tin tài khoản.");
        assertEquals(diaChi, value(DIA_CHI));
    }

    @Test @Order(23) @DisplayName("TC23 - Doi mat khau, nhap lai khong khop")
    void TC23_matKhauKhongKhop() {
        changePassword(NEW_PASS, "Test@5678");
        assertTrue(pageHas("Mật khẩu xác nhận không khớp."), "Khong thay thong bao: Mật khẩu xác nhận không khớp.");
    }

    @Test @Order(24) @DisplayName("TC24 - [BUG] Cap nhat So dien thoai chua chu cai")
    void TC24_sdtChuaChu() {
        moCaiDat();
        String cu = value(SDT);
        type(SDT, "abcdefghij");
        driver.findElement(AVATAR).sendKeys(anhTest());   // chon anh dai dien de tranh bug TC22 (luu khong co anh -> 500)
        click(PROFILE_BTN);
        open("settings");
        String sau = value(SDT);
        if (!sau.equals(cu)) {                    // tra lai SDT cu de khong anh huong TC khac
            type(SDT, cu);
            driver.findElement(AVATAR).sendKeys(anhTest());
            click(PROFILE_BTN);
        }
        assertNotEquals("abcdefghij", sau, "BUG: He thong luu So dien thoai 'abcdefghij' (khong kiem tra dinh dang)");
    }

    @Test @Order(25) @DisplayName("TC25 - Doi mat khau thanh cong")
    void TC25_doiMatKhauThanhCong() {
        changePassword(PASS, PASS);              // doi thanh chinh mat khau cu de khong anh huong test khac
        assertTrue(pageHas("Đã đổi mật khẩu."), "Khong thay thong bao: Đã đổi mật khẩu.");
    }

    @Test @Order(26) @DisplayName("TC26 - Doi Email trung tai khoan khac")
    void TC26_emailTrung() {
        moCaiDat();
        type(EMAIL, ADMIN);
        click(PROFILE_BTN);
        assertTrue(pageHas("Email này đã được tài khoản khác sử dụng."), "Khong thay thong bao: Email này đã được tài khoản khác sử dụng.");
    }
}
