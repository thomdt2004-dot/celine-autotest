package celine.base;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

/** Lop cha: cau hinh + locator (lay tu ma nguon JSP cua web) + ham dung chung + chup hinh + bao cao. */
@Tag("ui")
public class BaseTest {

    // ===================== CHON TEST CASE THAY CHI DINH =====================
    // Go ma TC can chay, cach nhau dau phay, vd "TC02, TC39". De trong "" = chay tat ca.
    // Dung duoc cho ca unit test (UT..) va Selenium (TC..). Sau do chuot phai thu muc src/test/java -> Run As -> JUnit Test.
    public static final String CHAY_TC = "";

    // ===================== CAU HINH (doi khi chay: -Dbase.url=...) =====================
    // Context root cua web la "celine-closset-web" (xem .settings/org.eclipse.wst.common.component)
    // Doi dia chi: -Dbase.url=... hoac -DbaseUrl=... (co hay khong co dau / cuoi deu duoc)
    protected static final String URL = slash(cfg("baseUrl", cfg("base.url", "http://localhost:8080/celine-closset-web/")));
    // Nghi giua cac buoc (mili giay) de xem/demo cho ro, vd -DstepDelayMs=500. Mac dinh 0 = chay nhanh.
    protected static final long STEP_DELAY = Long.parseLong(cfg("stepDelayMs", "0"));
    // Thu nho giao dien Chrome de thay tron trang (1 = 100%), vd -Dzoom=0.8. Chi ap dung khi KHONG chay headless.
    protected static final String ZOOM = cfg("zoom", "0.8");
    // Tai khoan mau trong database/CELINE_CLOSET_DATABASE.sql
    protected static final String CUSTOMER = cfg("customer.email", "customer@demo.vn"), PASS = cfg("customer.pass", "Customer@123");
    protected static final String ADMIN = "admin@celineclosset.vn", ADMIN_PASS = "Admin@123";
    protected static final String NEW_PASS = "Test@1234";            // mat khau hop le: 8-32 ky tu, hoa, thuong, so, ky tu dac biet

    // ===================== LOCATOR (theo login.jsp, register.jsp, header.jsp, products.jsp, cart.jsp, checkout.jsp) =====================
    protected static final By
        EMAIL = By.name("email"), PASSWORD = By.name("password"), CONFIRM_PASS = By.name("confirmPassword"),
        HO_TEN = By.name("hoTen"), SDT = By.name("soDienThoai"),
        AUTH_BTN = By.cssSelector("form.auth-card button[type='submit']"),
        ALERT_ERROR = By.cssSelector(".alert.error, .alert.danger"), ALERT_SUCCESS = By.cssSelector(".alert.success"),
        LOGOUT_LINK = By.cssSelector("a.account-logout-link"), LOGIN_LINK = By.cssSelector(".kk-nav-right a.header-account-link[href$='/login']"),
        CART_BADGE = By.cssSelector(".header-cart-link b"), CART_TOAST = By.cssSelector("[data-cart-toast].show"),
        CARD = By.cssSelector("article.fashion-product-card"), CARD_NAME = By.cssSelector("h3 a"),
        CARD_PRICE = By.cssSelector(".fashion-price b"), CARD_CATEGORY = By.cssSelector(".fashion-product-info > small"),
        CARD_ADD = By.cssSelector("button.fashion-add-btn"),
        SEARCH = By.id("filterKeyword"), CATEGORY_SELECT = By.id("filterCategory"),
        FILTER_BTN = By.cssSelector("button.filter-submit"), EMPTY_BOX = By.cssSelector(".empty-box"), H1 = By.tagName("h1"),
        DETAIL_PRICE = By.cssSelector(".detail-price-row strong"), DETAIL_SIZE = By.cssSelector("[data-size-options] button[data-size]"),
        DETAIL_PLUS = By.cssSelector("[data-qty-plus]"), DETAIL_QTY = By.cssSelector("form[data-product-form] input[name='quantity']"),
        DETAIL_ADD = By.cssSelector("button.add-to-cart-primary"),
        CART_ROW = By.cssSelector("table.cart-table tbody tr"), CART_QTY = By.cssSelector(".qty-stepper > input"),
        PLUS = By.cssSelector(".qty-stepper form:last-of-type button"), REMOVE = By.cssSelector("button.link-danger"),
        CART_TOTAL = By.cssSelector(".cart-toolbar b"), CART_VOUCHER = By.cssSelector("#checkoutForm input[name='voucherCode']"),
        BUY_BTN = By.cssSelector("#checkoutForm button"),
        RECEIVER = By.name("hoTenNhan"), PHONE = By.name("phone"),
        AREA = By.name("addressArea"), ADDRESS = By.name("addressDetail"),
        ORDER_BTN = By.cssSelector("button.checkout-submit"), PAYABLE = By.id("payableTotalValue");

    // ===================== Phan duoi KHONG can sua =====================
    static final ExtentReports extent = new ExtentReports();
    static { extent.attachReporter(new ExtentSparkReporter("reports/ExtentReport.html")); }

    protected WebDriver driver;
    protected WebDriverWait wait;
    ExtentTest test;

    @BeforeEach
    void setUp(TestInfo info) {
        test = extent.createTest(info.getDisplayName());
        ChromeOptions op = new ChromeOptions().addArguments("--lang=vi", "--incognito"); // an danh: tat trinh quan ly mat khau
        op.setUnhandledPromptBehaviour(UnexpectedAlertBehaviour.ACCEPT);   // tu bam OK hop thoai alert/confirm
        boolean headless = Boolean.getBoolean("headless");
        if (headless) op.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--window-size=1366,1300");
        else op.addArguments("--start-maximized", "--force-device-scale-factor=" + ZOOM);   // to het man hinh + thu nho noi dung vua man hinh
        if (!cfg("chrome.bin", "").isBlank()) op.setBinary(cfg("chrome.bin", ""));
        driver = new ChromeDriver(op);                                       // Selenium Manager tu tai ChromeDriver
        if (!headless) driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // Chay NGAY khi test xong (Chrome con mo): chup hinh, ghi PASS/FAIL vao bao cao
    @RegisterExtension
    AfterTestExecutionCallback screenshot = ctx -> {
        if (driver == null) return;
        try { chupHinh(ctx.getRequiredTestMethod().getName(), ctx.getExecutionException().orElse(null)); }
        catch (Exception e) { test.warning("Khong chup duoc man hinh: " + e.getMessage()); }
    };

    void chupHinh(String method, Throwable err) throws Exception {
        closeAlert();
        String name = method + (err == null ? "_PASS" : "_FAIL");
        File png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        // Chia anh theo ket qua: screenshots/pass/... va screenshots/fail/...
        String folder = err == null ? "pass" : "fail", other = err == null ? "fail" : "pass";
        new File("screenshots/" + folder).mkdirs();
        Files.copy(png.toPath(), new File("screenshots/" + folder + "/" + name + ".png").toPath(), StandardCopyOption.REPLACE_EXISTING);
        // xoa anh cu cua lan chay truoc o folder con lai (vd truoc Fail, nay Pass)
        new File("screenshots/" + other + "/" + method + (err == null ? "_FAIL" : "_PASS") + ".png").delete();
        var img = MediaEntityBuilder.createScreenCaptureFromPath("../screenshots/" + folder + "/" + name + ".png").build();
        if (err == null) test.pass("PASS", img); else test.fail(err.getMessage(), img);
    }

    @AfterEach
    void tearDown() { try { if (driver != null) driver.quit(); } catch (Exception ignored) { } }

    @AfterAll
    static void report() { extent.flush(); }

    // ===================== Ham dung chung =====================
    static String cfg(String key, String def) { return System.getProperty(key, def); }

    static String slash(String url) { return url.endsWith("/") ? url : url + "/"; }

    protected void open(String path) { driver.get(URL + path); pause(); }

    /** Nghi STEP_DELAY mili giay (neu co) de nguoi xem thay ro tung buoc. */
    protected void pause() {
        if (STEP_DELAY > 0) try { Thread.sleep(STEP_DELAY); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
    }

    /** Cuon phan tu ra giua man hinh de thay ro (va tranh bi header co dinh che). */
    protected void scrollTo(WebElement e) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'})", e);
    }

    protected void type(By by, String s) {
        WebElement e = wait.until(ExpectedConditions.visibilityOfElementLocated(by));
        scrollTo(e);
        e.clear();
        e.sendKeys(s);
        pause();
    }

    /** Bam va cho trang moi tai xong (neu nut lam chuyen trang). */
    protected void click(By by) { click(wait.until(ExpectedConditions.elementToBeClickable(by))); }

    protected void click(WebElement e) {
        WebElement html = driver.findElement(By.tagName("html"));
        // cuon phan tu ra giua man hinh (tranh bi header co dinh / nut chat noi che mat)
        scrollTo(e);
        try { e.click(); }
        catch (ElementClickInterceptedException biChe) { ((JavascriptExecutor) driver).executeScript("arguments[0].click()", e); }
        try { new WebDriverWait(driver, Duration.ofSeconds(3)).until(ExpectedConditions.stalenessOf(html)); }
        catch (RuntimeException noNavigation) { /* nut khong chuyen trang (vd form bi trinh duyet chan) */ }
        closeAlert();
        wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
        pause();
    }

    /** Dong hop thoai alert (neu co), vd alert do lo hong XSS bat len. */
    protected void closeAlert() {
        try { driver.switchTo().alert().accept(); } catch (WebDriverException ignored) { }
    }

    protected boolean has(By by) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3)).until(ExpectedConditions.visibilityOfElementLocated(by));
            return true;
        } catch (TimeoutException e) { return false; }
    }

    /** Trang co chua doan chu nay khong (cho toi da 5 giay). Khong phu thuoc class CSS. */
    protected boolean pageHas(String text) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(d -> d.findElement(By.tagName("body")).getText().contains(text));
            return true;
        } catch (RuntimeException e) { return false; }
    }

    protected int count(By by) { return driver.findElements(by).size(); }

    protected String text(By by) { return wait.until(ExpectedConditions.visibilityOfElementLocated(by)).getText().trim(); }

    protected String value(By by) { return driver.findElement(by).getDomProperty("value"); }

    /** Thong bao kiem tra cua trinh duyet (required, type=email, minlength...), rong neu hop le. */
    protected String browserMsg(By by) {
        String m = driver.findElement(by).getDomProperty("validationMessage");
        return m == null ? "" : m;
    }

    /** "1.250.000đ" -> 1250000 */
    protected static long money(String s) {
        String d = s == null ? "" : s.replaceAll("[^0-9]", "");
        return d.isEmpty() ? 0 : Long.parseLong(d);
    }

    protected boolean urlHas(String part) { return driver.getCurrentUrl().contains(part); }

    protected boolean serverError() {
        String b = driver.findElement(By.tagName("body")).getText().toLowerCase();
        return b.contains("http status 500") || b.contains("internal server error") || b.contains("exception");
    }

    /** Trang co the <script> chua alert(1) do nguoi dung nhap vao khong (lo hong XSS)? */
    protected boolean xssInjected() {
        closeAlert();
        return Boolean.TRUE.equals(((JavascriptExecutor) driver).executeScript(
                "return [...document.scripts].some(s => s.textContent.includes('alert(1)'))"));
    }

    protected static String newEmail() { return "auto" + System.nanoTime() + "@test.vn"; }

    // ----- Nghiep vu dung lai nhieu lan -----
    protected void login(String email, String pass) {
        open("login");
        type(EMAIL, email);
        type(PASSWORD, pass);
        click(AUTH_BTN);
    }

    /** Da dang nhap = header co link "Dang xuat" (nam trong menu tai khoan). */
    protected boolean loggedIn() { return count(LOGOUT_LINK) > 0; }

    protected void logout() { open("logout"); }

    protected void register(String name, String email, String phone, String pass) { register(name, email, phone, pass, pass); }

    protected void register(String name, String email, String phone, String pass, String confirm) {
        open("register");
        type(HO_TEN, name);
        type(EMAIL, email);
        type(SDT, phone);
        type(PASSWORD, pass);
        type(CONFIRM_PASS, confirm);
        click(AUTH_BTN);
    }

    protected boolean registered() { return pageHas("Đăng ký thành công"); }

    protected void search(String keyword) {
        open("products");
        type(SEARCH, keyword);
        click(FILTER_BTN);
    }

    /** Dang nhap khach hang demo va xoa sach gio hang. */
    protected void loginWithEmptyCart() {
        login(CUSTOMER, PASS);
        open("cart");
        for (int i = 0; i < 15 && count(REMOVE) > 0; i++) {
            ((JavascriptExecutor) driver).executeScript("window.confirm = () => true");
            click(REMOVE);
        }
    }

    /** Trang chi tiet: chon size dau tien, bam + de dat so luong qty, bam "Them vao gio" (AJAX) va cho thong bao. */
    protected void addToCart(int productId, int qty) {
        open("product-detail?id=" + productId);
        click(DETAIL_SIZE);
        for (int i = 1; i < qty; i++) click(DETAIL_PLUS);
        click(DETAIL_ADD);
        waitCartToast();
    }

    /** Cho thong bao "Da them san pham vao gio hang." (gio hang them bang AJAX, khong tai lai trang). */
    protected void waitCartToast() {
        // doc textContent (thong bao tu an sau 2,6 giay nen khong dung getText)
        Object msg = wait.until(d -> (Object) ((JavascriptExecutor) d).executeScript(
                "const t = document.querySelector('[data-cart-toast]'); return t && t.textContent.trim() ? t.textContent.trim() : null;"));
        if (!String.valueOf(msg).startsWith("Đã thêm")) throw new AssertionError("Them vao gio that bai: " + msg);
    }

    protected List<WebElement> cells(int column) {
        return driver.findElements(By.cssSelector("table.cart-table tbody tr td:nth-child(" + column + ")"));
    }

    /** Tu gio hang: nhap voucher (neu co) va bam "Mua san pham da chon" -> sang trang Thanh toan. */
    protected void goCheckout(String voucher) {
        open("cart");
        if (voucher != null) type(CART_VOUCHER, voucher);
        click(BUY_BTN);
    }

    /** Dien thong tin giao hang hop le o trang Thanh toan. */
    protected void fillShipping(String receiver, String phone) {
        type(RECEIVER, receiver);
        type(PHONE, phone);
        type(AREA, "Phường Phú Thủy, Phan Thiết, Bình Thuận");
        type(ADDRESS, "12 Nguyễn Tất Thành");
    }

    /** So tien trong khung "Don hang cua ban": label = "Tạm tính", "Voucher" hoac "Tổng thanh toán". */
    protected long summary(String label) {
        if (label.startsWith("Tổng")) return money(text(PAYABLE));
        return money(text(By.xpath("//div[contains(@class,'summary-totals')]/p[span[normalize-space()='" + label + "']]/b")));
    }
}
