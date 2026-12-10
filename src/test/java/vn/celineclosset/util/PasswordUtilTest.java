package vn.celineclosset.util;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;

/** UNIT TEST PasswordUtil.hash (UT27 - UT29) */
@Tag("unit")
class PasswordUtilTest {

    @Test @Tag("smoke") @DisplayName("UT27 - Ma hoa SHA-256 dung gia tri chuan")
    void UT27_sha256() {
        assertEquals("8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92", PasswordUtil.hash("123456"));
    }

    @Test @DisplayName("UT28 - Hai mat khau khac nhau cho ma hoa khac nhau, dai 64 ky tu")
    void UT28_khacNhau() {
        assertNotEquals(PasswordUtil.hash("123456"), PasswordUtil.hash("1234567"));
        assertEquals(64, PasswordUtil.hash("abc").length());
    }

    @Test @DisplayName("UT29 - Mat khau null duoc xu ly nhu chuoi rong, khong loi")
    void UT29_null() {
        assertEquals(PasswordUtil.hash(""), PasswordUtil.hash(null));
    }
}
