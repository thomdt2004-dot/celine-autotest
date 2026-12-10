package celine.tests;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import celine.base.BaseTest;

/** GIO HANG - DAT HANG: TC39 - TC50 (TC50 phat hien bug -> FAIL) */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CartCheckoutTest extends BaseTest {

    @Test @Order(39) @Tag("smoke") @DisplayName("TC39 - Them san pham tu trang danh sach")
    void TC39_themTuDanhSach() {
        loginWithEmptyCart();
        open("products");
        click(driver.findElement(CARD).findElement(By.cssSelector("form button")));
        assertEquals("1", text(CART_BADGE), "Icon gio hang khong hien so 1");
        open("cart");
        assertEquals(1, count(CART_ROW));
    }

    @Test @Order(40) @DisplayName("TC40 - Them tu trang chi tiet voi so luong 3")
    void TC40_themSoLuong3() {
        loginWithEmptyCart();
        addToCart(2, 3);
        open("cart");
        assertEquals("3", value(CART_QTY));
        assertEquals(money(cells(3).get(0).getText()) * 3, money(cells(5).get(0).getText()), "Thanh tien != don gia x 3");
    }

    @Test @Order(41) @DisplayName("TC41 - Them trung san pham thi cong don so luong")
    void TC41_themTrung() {
        loginWithEmptyCart();
        addToCart(1, 1);
        addToCart(1, 1);
        open("cart");
        assertEquals(1, count(CART_ROW), "San pham trung bi tach dong");
        assertEquals("2", value(CART_QTY));
    }

    @Test @Order(42) @DisplayName("TC42 - Tang so luong bang nut +")
    void TC42_nutCong() {
        loginWithEmptyCart();
        addToCart(3, 1);
        open("cart");
        click(PLUS);
        assertEquals("2", value(CART_QTY));
    }

    @Test @Order(43) @DisplayName("TC43 - Bo san pham khoi gio")
    void TC43_xoaKhoiGio() {
        loginWithEmptyCart();
        addToCart(1, 1);
        open("cart");
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("window.confirm = () => true");
        click(REMOVE);
        assertEquals(0, count(CART_ROW));
        assertTrue(pageHas("Giỏ hàng đang trống"), "Khong thay thong bao gio trong");
    }

    @Test @Order(44) @DisplayName("TC44 - Tong gio hang = tong thanh tien")
    void TC44_tongGioHang() {
        loginWithEmptyCart();
        addToCart(1, 2);
        addToCart(2, 1);
        open("cart");
        long tong = cells(5).stream().mapToLong(c -> money(c.getText())).sum();
        assertEquals(tong, money(text(CART_TOTAL)));
    }

    @Test @Order(45) @DisplayName("TC45 - Chua dang nhap thi khong vao duoc gio hang")
    void TC45_gioHangCanDangNhap() {
        open("cart");
        assertTrue(urlHas("/login"), "Chua dang nhap van vao duoc gio hang");
    }

    @Test @Order(46) @DisplayName("TC46 - Ap dung voucher CELINE10 (giam 10%, toi da 100.000d)")
    void TC46_voucherHopLe() {
        loginWithEmptyCart();
        addToCart(2, 1);
        goCheckout("CELINE10");
        long tamTinh = summary("Tạm tính");
        long giam = Math.min(tamTinh / 10, 100000);
        assertEquals(giam, summary("Giảm giá"));
        assertEquals(tamTinh - giam, summary("Tổng thanh toán"));
    }

    @Test @Order(47) @DisplayName("TC47 - Voucher khong hop le")
    void TC47_voucherSai() {
        loginWithEmptyCart();
        addToCart(2, 1);
        goCheckout("SAIMA123");
        assertTrue(pageHas("Mã voucher không hợp lệ."), "Khong thay thong bao: " + "Mã voucher không hợp lệ.");
        assertEquals(summary("Tạm tính"), summary("Tổng thanh toán"), "Voucher sai nhung van giam tien");
    }

    @Test @Order(48) @Tag("smoke") @DisplayName("TC48 - Dat hang COD thanh cong")
    void TC48_datHangThanhCong() {
        loginWithEmptyCart();
        addToCart(3, 1);
        goCheckout(null);
        type(PHONE, "0900000003");
        type(ADDRESS, "12 Nguyen Tat Thanh, Phan Thiet");
        click(ORDER_BTN);
        assertTrue(urlHas("orders?success="), "Khong chuyen sang trang Don hang");
        assertTrue(pageHas("Đặt hàng thành công"), "Khong thay thong bao dat hang thanh cong");
    }

    @Test @Order(49) @DisplayName("TC49 - Dat hang bo trong So dien thoai")
    void TC49_thieuSdt() {
        loginWithEmptyCart();
        addToCart(3, 1);
        goCheckout(null);
        type(PHONE, "");
        click(ORDER_BTN);
        assertTrue(urlHas("/checkout"), "Thieu SDT van dat hang duoc");
        assertFalse(browserMsg(PHONE).isEmpty());
    }

    @Test @Order(50) @DisplayName("TC50 - [BUG] Dat hang voi So dien thoai chua chu")
    void TC50_sdtChuaChu() {
        loginWithEmptyCart();
        addToCart(3, 1);
        goCheckout(null);
        type(PHONE, "abcxyz");
        type(ADDRESS, "12 Nguyen Tat Thanh, Phan Thiet");
        click(ORDER_BTN);
        assertTrue(urlHas("/checkout"), "BUG: SDT 'abcxyz' van dat hang thanh cong");
    }
}
