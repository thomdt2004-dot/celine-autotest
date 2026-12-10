package celine.tests;

import static org.junit.jupiter.api.Assertions.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.Select;

import celine.base.BaseTest;

/** ADMIN - CRUD SAN PHAM (/admin/products): TC51 - TC57. Moi TC tu tao san pham rieng nen chay doc lap. */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AdminProductTest extends BaseTest {

    // Locator lay tu admin/products.jsp
    static final By SKU = By.id("maSKU"), TEN = By.id("tenSP"), GIA = By.id("donGia"), TON = By.id("soLuongTon"), DANH_MUC = By.id("tenDM"),
            MAU = By.id("mauSac"), SIZE = By.id("kichThuoc"), TRANG_THAI = By.id("trangThai"),
            LUU = By.cssSelector("#productForm button[value='save']"), FORM_TITLE = By.id("productFormTitle"),
            ROW = By.cssSelector("table.data-table tbody tr");

    /** Dang nhap admin roi mo trang quan ly san pham. */
    void moTrangAdmin() {
        login(ADMIN, ADMIN_PASS);
        open("admin/products");
    }

    /** Dien form va bam "Luu san pham". */
    void dienForm(String sku, String ten, String gia, String ton) {
        type(SKU, sku);
        type(TEN, ten);
        type(GIA, gia);
        type(TON, ton);
        type(DANH_MUC, "Đầm");
        type(MAU, "Đen");
        type(SIZE, "S,M,L");
        click(LUU);
    }

    /** Ten cac san pham test da tao -> xoa sau moi TC de khong anh huong TC khac. */
    final java.util.List<String> daTao = new java.util.ArrayList<>();

    /** Tao 1 san pham moi (ten duy nhat) va tra ve ten. */
    String taoSanPham() {
        String ten = "AUTO SP " + System.nanoTime();
        daTao.add(ten);
        open("admin/products");
        dienForm("AUTO-" + System.nanoTime() % 100000000, ten, "350000", "10");
        return ten;
    }

    /** Mo trang admin co loc theo ten -> tra ve dong <tr> cua san pham (null neu khong thay). */
    By dong(String ten) {
        return By.xpath("//table[contains(@class,'data-table')]/tbody/tr[td[3]/strong[normalize-space()='" + ten + "']]");
    }

    void timTrongAdmin(String ten) {
        open("admin/products?q=" + URLEncoder.encode(ten, StandardCharsets.UTF_8));
    }

    /** Don dep: xoa mem cac san pham test da tao (va san pham ten rong do bug TC57). */
    @AfterEach
    void donDep() {
        try {
            for (int i = 0; i < 10; i++) {
                open("admin/products");
                Object xong = ((JavascriptExecutor) driver).executeScript("""
                        const ten = arguments[0];
                        for (const tr of document.querySelectorAll('table.data-table tbody tr')) {
                          const t = (tr.cells[2].querySelector('strong') || tr.cells[2]).textContent.trim();
                          if (t === '' || ten.includes(t)) {
                            const f = [...tr.querySelectorAll('form')].find(f => f.querySelector("input[value='delete']"));
                            if (f) { f.submit(); return false; }
                          }
                        }
                        return true;""", daTao);
                if (Boolean.TRUE.equals(xong)) break;
                Thread.sleep(500);
            }
        } catch (Exception ignored) { /* don dep khong anh huong ket qua TC */ }
    }

    @Test @Order(51) @Tag("smoke") @DisplayName("TC51 - Admin them san pham moi (Create)")
    void TC51_themSanPham() {
        moTrangAdmin();
        String ten = taoSanPham();
        timTrongAdmin(ten);
        assertTrue(has(dong(ten)), "Khong thay san pham vua them trong bang: " + ten);
        assertEquals(350000, money(driver.findElement(dong(ten)).findElement(By.cssSelector("td:nth-child(5)")).getText()));
    }

    @Test @Order(52) @DisplayName("TC52 - Admin xem danh sach san pham (Read)")
    void TC52_xemDanhSach() {
        moTrangAdmin();
        assertTrue(urlHas("/admin/products"), "Khong vao duoc trang quan ly san pham");
        assertTrue(pageHas("Quản lý sản phẩm"));
        assertTrue(count(ROW) > 0, "Bang san pham trong");
    }

    @Test @Order(53) @DisplayName("TC53 - Admin sua gia va ton kho san pham (Update)")
    void TC53_suaSanPham() {
        moTrangAdmin();
        String ten = taoSanPham();
        timTrongAdmin(ten);
        click(driver.findElement(dong(ten)).findElement(By.linkText("Sửa")));
        assertTrue(pageHas("Sửa sản phẩm #"), "Form khong chuyen sang che do Sua: " + text(FORM_TITLE));
        assertEquals(ten, value(TEN), "Form khong nap dung ten san pham");
        type(GIA, "420000");
        type(TON, "7");
        click(LUU);
        timTrongAdmin(ten);
        var tr = driver.findElement(dong(ten));
        assertEquals(420000, money(tr.findElement(By.cssSelector("td:nth-child(5)")).getText()));
        assertEquals("7", tr.findElement(By.cssSelector("td:nth-child(6)")).getText().trim());
    }

    @Test @Order(54) @DisplayName("TC54 - Admin an san pham -> khach khong tim thay")
    void TC54_anSanPham() {
        moTrangAdmin();
        String ten = taoSanPham();
        timTrongAdmin(ten);
        click(driver.findElement(dong(ten)).findElement(By.xpath(".//button[normalize-space()='Ẩn']")));
        wait.until(d -> !d.getCurrentUrl().contains("q="));   // cho luu xong (web quay ve /admin/products)
        timTrongAdmin(ten);
        assertEquals("Ẩn", driver.findElement(dong(ten)).findElement(By.cssSelector(".badge")).getText().trim());
        search(ten);
        assertEquals(0, count(CARD), "San pham da an van hien tren trang khach");
    }

    @Test @Order(55) @DisplayName("TC55 - Admin xoa san pham (Delete)")
    void TC55_xoaSanPham() {
        moTrangAdmin();
        String ten = taoSanPham();
        timTrongAdmin(ten);
        ((JavascriptExecutor) driver).executeScript("window.confirm = () => true"); // tu bam OK hop thoai xac nhan
        click(driver.findElement(dong(ten)).findElement(By.xpath(".//button[normalize-space()='Xóa']")));
        wait.until(d -> !d.getCurrentUrl().contains("q="));   // cho xoa xong (web quay ve /admin/products)
        timTrongAdmin(ten);
        assertFalse(has(dong(ten)), "San pham da xoa van con trong bang");
    }

    @Test @Order(56) @DisplayName("TC56 - Them san pham bo trong ten va gia")
    void TC56_boTrongTenGia() {
        moTrangAdmin();
        int truoc = count(ROW);
        new Select(driver.findElement(TRANG_THAI)).selectByValue("1");
        click(LUU);
        assertFalse(browserMsg(TEN).isEmpty(), "Trinh duyet khong bao loi bo trong ten");
        assertEquals(truoc, count(ROW), "Van them duoc san pham rong");
    }

    @Test @Order(57) @DisplayName("TC57 - [BUG] Them san pham ten toan khoang trang")
    void TC57_tenToanKhoangTrang() {
        moTrangAdmin();
        int truoc = count(ROW);
        dienForm("AUTO-" + System.nanoTime() % 100000000, "     ", "100000", "5");
        open("admin/products");
        assertEquals(truoc, count(ROW), "He thong van luu san pham khong co ten (ten chi gom khoang trang)");
    }

    @Test @Order(58) @DisplayName("TC58 - Khach hang khong vao duoc trang admin (bi dua ve trang chu)")
    void TC58_khachKhongVaoAdmin() {
        login(CUSTOMER, PASS);
        open("admin/products");
        assertFalse(urlHas("/admin/products"), "Khach hang vao duoc trang quan tri");
        assertTrue(urlHas("/home"), "Khong bi chuyen ve trang chu");
    }
}
