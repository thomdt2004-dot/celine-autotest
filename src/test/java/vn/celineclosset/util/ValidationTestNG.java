package vn.celineclosset.util;

import static org.testng.Assert.*;

import java.lang.reflect.Method;

import org.testng.SkipException;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * TESTNG: kiem thu cac quy tac nhap lieu trong ValidationUtil (khong can web, DB). NG01 - NG03.
 * groups = "smoke"/"unit" -> chay duoc bang mvn test -Dgroups=smoke (cung nhom voi JUnit @Tag).
 * Eclipse: chuot phai testng.xml -> Run As -> TestNG Suite (can plugin TestNG).
 */
public class ValidationTestNG {

    /** Theo CHAY_TC trong BaseTest: NG khong duoc chon thi bo qua (khong hien trong bao cao). */
    @BeforeMethod(alwaysRun = true)
    public void chonTC(Method m) {
        if (!celine.base.KiemSoatTest.duocChon(m.getName().split("_")[0]))
            throw new SkipException("khong nam trong danh sach TC duoc chon");
    }

    @DataProvider(name = "sdt")
    Object[][] sdt() {
        return new Object[][] {
            // so dien thoai, hop le?
            {"0901234567", true},
            {" 0355122472 ", true},     // khoang trang 2 dau duoc bo qua
            {"090123456", false},       // 9 so
            {"09012345678", false},     // 11 so
            {"1901234567", false},      // khong bat dau bang 0
            {"abcdefghij", false},      // chu cai
            {"", false},
            {null, false},
        };
    }

    @Test(groups = {"unit", "smoke"}, dataProvider = "sdt", description = "NG01 - Kiem tra So dien thoai Viet Nam")
    public void NG01_soDienThoai(String sdt, boolean hopLe) {
        assertEquals(ValidationUtil.isValidVietnamPhone(sdt), hopLe, "Sai ket qua voi SDT '" + sdt + "'");
    }

    @DataProvider(name = "matKhau")
    Object[][] matKhau() {
        return new Object[][] {
            {"Test@1234", true},
            {"Customer@123", true},
            {"Ab@1", false},                                // duoi 8 ky tu
            {"abcd1234", false},                            // thieu chu hoa, ky tu dac biet
            {"ABCD@1234", false},                           // thieu chu thuong
            {"Test@abcd", false},                           // thieu so
            {"Test 1234@", false},                          // co khoang trang (ky tu khong cho phep)
            {"Aa@1" + "x".repeat(29), false},               // 33 ky tu > 32
            {null, false},
        };
    }

    @Test(groups = {"unit", "smoke"}, dataProvider = "matKhau", description = "NG02 - Kiem tra quy tac mat khau manh")
    public void NG02_matKhau(String mk, boolean hopLe) {
        assertEquals(ValidationUtil.isValidPassword(mk), hopLe, "Sai ket qua voi mat khau '" + mk + "'");
    }

    @Test(groups = "unit", description = "NG03 - Kiem tra Email va Dia chi giao hang")
    public void NG03_emailVaDiaChi() {
        assertTrue(ValidationUtil.isValidEmail(" Customer@Demo.vn "), "Email hoa/thuong + khoang trang phai hop le");
        assertFalse(ValidationUtil.isValidEmail("customer.demo.vn"), "Thieu @");
        assertFalse(ValidationUtil.isValidEmail("a@b@c.vn"), "Hai dau @");
        assertFalse(ValidationUtil.isValidEmail("ten@gmail."), "Ket thuc bang dau cham");
        assertEquals(ValidationUtil.normalizeEmail(" ABC@Gmail.COM "), "abc@gmail.com");
        assertTrue(ValidationUtil.isValidAddress("12 Nguyễn Tất Thành"), "Dia chi co so nha + ten duong");
        assertFalse(ValidationUtil.isValidAddress("Nguyễn Tất Thành"), "Thieu so nha");
        assertFalse(ValidationUtil.isValidAddress("12 ABC"), "Qua ngan (< 10 ky tu)");
    }
}
