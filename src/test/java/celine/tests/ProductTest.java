package celine.tests;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import celine.base.BaseTest;

/** SAN PHAM - TIM KIEM - DANH MUC - CHI TIET: TC27 - TC38 (TC37, TC38 phat hien bug -> FAIL) */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ProductTest extends BaseTest {

    @Test @Order(27) @DisplayName("TC27 - Trang chu hien san pham noi bat")
    void TC27_trangChu() {
        open("home");
        assertTrue(count(CARD) > 0, "Trang chu khong co san pham noi bat");
    }

    @Test @Order(28) @Tag("smoke") @DisplayName("TC28 - Trang san pham hien danh sach")
    void TC28_danhSachSanPham() {
        open("products");
        assertEquals("THỜI TRANG CÔNG SỞ", text(H1).toUpperCase());
        assertTrue(count(CARD) > 0, "Khong co san pham nao");
    }

    @Test @Order(29) @DisplayName("TC29 - Moi san pham co ten va gia > 0")
    void TC29_tenVaGia() {
        open("products");
        for (WebElement c : driver.findElements(CARD)) {
            assertFalse(c.findElement(CARD_NAME).getDomProperty("textContent").isBlank(), "Co san pham khong co ten");
            assertTrue(money(c.findElement(CARD_PRICE).getDomProperty("textContent")) > 0, "Co san pham gia <= 0");
        }
    }

    @Test @Order(30) @Tag("smoke") @DisplayName("TC30 - Tim kiem theo ten co ket qua")
    void TC30_timKiemCoKetQua() {
        search("Đầm");
        assertTrue(count(CARD) > 0, "Tim 'Đầm' khong ra san pham");
        assertEquals("Đầm", value(SEARCH), "O tim kiem khong giu lai tu khoa");
    }

    @Test @Order(31) @DisplayName("TC31 - Tim kiem khong co ket qua")
    void TC31_timKiemKhongCo() {
        search("zzzkhongco123");
        assertEquals(0, count(CARD));
        assertTrue(has(EMPTY_BOX), "Thieu thong bao khong co san pham");
    }

    @Test @Order(32) @DisplayName("TC32 - Tim kiem khong phan biet hoa thuong")
    void TC32_hoaThuong() {
        search("đầm");
        int thuong = count(CARD);
        search("ĐẦM");
        assertEquals(thuong, count(CARD));
    }

    @Test @Order(33) @DisplayName("TC33 - Tim kiem bo qua khoang trang 2 dau")
    void TC33_khoangTrangThua() {
        search("Đầm");
        int chuan = count(CARD);
        search("   Đầm   ");
        assertEquals(chuan, count(CARD));
    }

    @Test @Order(34) @DisplayName("TC34 - Tim kiem ky tu dac biet khong loi he thong")
    void TC34_kyTuDacBiet() {
        search("' OR 1=1 -- <b>");
        assertFalse(serverError(), "Ky tu dac biet lam web loi 500");
        assertEquals(0, count(CARD), "SQL Injection tra ve toan bo san pham");
    }

    @Test @Order(35) @DisplayName("TC35 - Loc theo danh muc")
    void TC35_locDanhMuc() {
        open("products");
        Select cat = new Select(driver.findElement(CATEGORY_SELECT));
        cat.selectByIndex(1);
        String ten = cat.getFirstSelectedOption().getText().trim();
        click(FILTER_BTN);
        assertEquals(ten.toUpperCase(), text(H1).toUpperCase(), "Tieu de khong doi theo danh muc");
        assertTrue(count(CARD) > 0, "Danh muc khong co san pham nao");
        for (WebElement c : driver.findElements(CARD))
            assertEquals(ten.toUpperCase(), c.findElement(CARD_CATEGORY).getDomProperty("textContent").trim().toUpperCase(), "Co san pham sai danh muc");
    }

    @Test @Order(36) @DisplayName("TC36 - Xem chi tiet san pham")
    void TC36_chiTietSanPham() {
        open("products");
        WebElement first = driver.findElement(CARD).findElement(CARD_NAME);
        String ten = first.getDomProperty("textContent").trim();   // the co hieu ung hien dan nen doc textContent
        click(first);
        assertEquals(ten, text(H1), "Mo sai san pham");
        assertTrue(money(text(DETAIL_PRICE)) > 0, "Thieu gia");
        assertTrue(count(DETAIL_SIZE) > 0, "Thieu lua chon size");
        assertTrue(has(DETAIL_ADD), "Thieu nut Them vao gio");
    }

    @Test @Order(37) @DisplayName("TC37 - [BUG] Ma danh muc khong hop le tren URL")
    void TC37_danhMucKhongHopLe() {
        open("products?cat=abc");
        assertFalse(serverError(), "BUG: products?cat=abc lam web loi HTTP 500 (NumberFormatException)");
    }

    @Test @Order(38) @DisplayName("TC38 - [BUG] San pham khong ton tai")
    void TC38_sanPhamKhongTonTai() {
        open("product-detail?id=999999");
        assertFalse(serverError(), "BUG: product-detail?id=999999 lam web loi HTTP 500 thay vi bao khong tim thay");
        assertTrue(pageHas("Không tìm thấy sản phẩm."), "Khong thay thong bao: Không tìm thấy sản phẩm.");
    }
}
