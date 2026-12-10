package celine.tests;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;
import org.openqa.selenium.UnhandledAlertException;

import celine.base.BaseTest;

/** DANG KY TAI KHOAN: TC11 - TC20 (TC18, TC20 phat hien bug -> FAIL) */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class RegisterTest extends BaseTest {

    static final String OK = "Đăng ký thành công, bạn có thể đăng nhập.";

    @Test @Order(11) @Tag("smoke") @DisplayName("TC11 - Dang ky hop le")
    void TC11_dangKyHopLe() {
        register("Nguyen Thi Auto", newEmail(), "0901234567", NEW_PASS);
        assertTrue(pageHas(OK), "Khong thay thong bao: " + OK);
    }

    @Test @Order(12) @DisplayName("TC12 - Dang nhap duoc bang tai khoan vua dang ky")
    void TC12_dangNhapTaiKhoanMoi() {
        String email = newEmail();
        register("Nguyen Thi Moi", email, "0901234567", NEW_PASS);
        login(email, NEW_PASS);
        assertTrue(loggedIn(), "Tai khoan vua dang ky khong dang nhap duoc");
    }

    @Test @Order(13) @DisplayName("TC13 - Dang ky trung Email")
    void TC13_trungEmail() {
        register("Nguyen Thi Trung", CUSTOMER, "0901234567", NEW_PASS);
        assertTrue(pageHas("Email đã tồn tại."), "Khong thay thong bao: Email đã tồn tại.");
    }

    @Test @Order(14) @DisplayName("TC14 - Email sai dinh dang")
    void TC14_emailSaiDinhDang() {
        register("Nguyen Thi Sai", "email-sai", "0901234567", NEW_PASS);
        assertFalse(browserMsg(EMAIL).isEmpty(), "Khong bao Email sai dinh dang");
        assertFalse(registered());
    }

    @Test @Order(15) @DisplayName("TC15 - Bo trong Ho ten")
    void TC15_boTrongHoTen() {
        register("", newEmail(), "0901234567", NEW_PASS);
        assertFalse(browserMsg(HO_TEN).isEmpty(), "Khong bao thieu Ho ten");
        assertFalse(registered());
    }

    @Test @Order(16) @DisplayName("TC16 - Mat khau duoi 8 ky tu")
    void TC16_matKhauNgan() {
        register("Nguyen Thi Ngan", newEmail(), "0901234567", "Ab@1");
        assertFalse(browserMsg(PASSWORD).isEmpty(), "Mat khau 4 ky tu khong bi chan");
        assertFalse(registered());
    }

    @Test @Order(17) @DisplayName("TC17 - Mat khau yeu (khong co chu hoa, ky tu dac biet)")
    void TC17_matKhauYeu() {
        register("Nguyen Thi Yeu", newEmail(), "0901234567", "abcd1234");
        assertTrue(pageHas("Mật khẩu phải từ 8-32 ký tự"), "Khong bao mat khau chua du manh");
        assertFalse(registered());
    }

    @Test @Order(18) @DisplayName("TC18 - [BUG] Ho ten chi toan khoang trang")
    void TC18_hoTenToanKhoangTrang() {
        register("      ", newEmail(), "0901234567", NEW_PASS);
        assertFalse(registered(), "BUG: Ho ten toan khoang trang van dang ky thanh cong");
    }

    @Test @Order(19) @DisplayName("TC19 - Nhap lai mat khau khong khop")
    void TC19_nhapLaiKhongKhop() {
        register("Nguyen Thi Khop", newEmail(), "0901234567", NEW_PASS, "Test@9999");
        assertTrue(pageHas("Mật khẩu nhập lại không khớp."), "Khong thay thong bao: Mật khẩu nhập lại không khớp.");
        assertFalse(registered());
    }

    @Test @Order(20) @DisplayName("TC20 - [BUG] Ho ten chua ma script (XSS)")
    void TC20_xssHoTen() {
        String email = newEmail();
        register("<script>alert(1)</script>", email, "0901234567", NEW_PASS);
        boolean xss;
        try {
            login(email, NEW_PASS);
            xss = xssInjected();
        } catch (UnhandledAlertException hopThoaiBatLen) {   // script chay -> trinh duyet hien hop thoai "1"
            closeAlert();
            xss = true;
        }
        assertFalse(xss, "BUG XSS: Ho ten <script> bi chen nguyen van vao header trang (script chay duoc)");
    }
}
