package vn.celineclosset.dao;

import static org.testng.Assert.*;

import java.math.BigDecimal;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * TESTNG: kiem thu quy tac voucher trong OrderDAO (khong can DB). NG01 - NG03.
 * groups = "smoke"/"unit" -> chay duoc bang mvn test -Dgroups=smoke (cung nhom voi JUnit @Tag).
 */
public class VoucherTestNG {

    final OrderDAO dao = new OrderDAO();

    @DataProvider(name = "voucher")
    Object[][] voucher() {
        return new Object[][] {
            // ma, tong tien, giam gia mong doi
            {"CELINE10", "500000", "50000.00"},     // giam 10%
            {"CELINE10", "3000000", "100000.00"},   // 10% = 300k nhung toi da 100k
            {"celine10 ", "200000", "20000.00"},    // chu thuong + khoang trang van nhan
            {"FREESHIP", "500000", "30000.00"},
            {"WELCOME50", "500000", "50000.00"},
            {"WELCOME50", "20000", "20000.00"},     // khong giam qua tong tien
            {"SAIMA", "500000", "0.00"},
            {"", "500000", "0"},
        };
    }

    @Test(groups = {"unit", "smoke"}, dataProvider = "voucher", description = "NG01 - Tinh tien giam theo voucher")
    public void NG01_tinhGiamGia(String ma, String tong, String mongDoi) {
        assertEquals(dao.voucherDiscount(ma, new BigDecimal(tong)).compareTo(new BigDecimal(mongDoi)), 0,
                "Sai tien giam cho voucher '" + ma + "' voi tong " + tong);
    }

    @Test(groups = "unit", description = "NG02 - Kiem tra ma voucher hop le")
    public void NG02_voucherHopLe() {
        assertTrue(dao.validVoucher("CELINE10"));
        assertTrue(dao.validVoucher(" freeship "));
        assertTrue(dao.validVoucher(""), "Bo trong voucher la hop le (khong dung voucher)");
        assertFalse(dao.validVoucher("GIAM100"));
    }

    @Test(groups = "unit", description = "NG03 - Tong tien bang 0 hoac null thi khong giam")
    public void NG03_tongTienKhongHopLe() {
        assertEquals(dao.voucherDiscount("CELINE10", BigDecimal.ZERO), BigDecimal.ZERO);
        assertEquals(dao.voucherDiscount("CELINE10", null), BigDecimal.ZERO);
    }
}
