package vn.celineclosset.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Map;

import org.junit.jupiter.api.*;

import vn.celineclosset.dao.AccountDAO;
import vn.celineclosset.util.PasswordUtil;
import vn.celineclosset.util.ValidationUtil;

/**
 * UNIT TEST AuthController (/login, /register, /logout): UT01 - UT16.
 * Chay ngay trong Eclipse, khong can Tomcat/SQL Server: chuot phai file -> Run As -> JUnit Test.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AuthControllerTest extends ControllerTestBase<AuthController> {

    static final String MK = "Test@1234";
    AccountDAO accounts;

    @Override
    protected AuthController createController() { return new AuthController(); }

    @BeforeEach
    void setUp() { accounts = dao(AccountDAO.class); }

    void dangNhap(String email, String pass, Map<String, Object> user) throws Exception {
        params.put("email", email);
        params.put("password", pass);
        when(accounts.emailExists(anyString())).thenReturn(true);
        when(accounts.login(anyString(), anyString())).thenReturn(user);
        post("/login");
    }

    void dangKy(String hoTen, String email, String sdt, String mk, String nhapLai) throws Exception {
        params.putAll(Map.of("hoTen", hoTen, "email", email, "soDienThoai", sdt, "password", mk, "confirmPassword", nhapLai));
        post("/register");
    }

    // ---------------- MO TRANG ----------------
    @Test @Order(1) @Tag("smoke") @DisplayName("UT01 - GET /login hien trang dang nhap")
    void UT01_moTrangLogin() throws Exception {
        get("/login");
        assertEquals("login.jsp", forwardedTo());
    }

    @Test @Order(2) @DisplayName("UT02 - GET /register hien trang dang ky")
    void UT02_moTrangDangKy() throws Exception {
        get("/register");
        assertEquals("register.jsp", forwardedTo());
    }

    @Test @Order(3) @DisplayName("UT03 - GET /logout xoa phien dang nhap, ve trang chu")
    void UT03_dangXuat() throws Exception {
        loginAs("CUSTOMER");
        get("/logout");
        verify(session).invalidate();
        assertEquals("/cc/home", redirectedTo());
    }

    // ---------------- DANG NHAP ----------------
    @Test @Order(4) @DisplayName("UT04 - POST /login Email sai dinh dang -> bao loi, khong truy van DB")
    void UT04_emailSaiDinhDang() throws Exception {
        params.put("email", "customer.demo.vn");
        params.put("password", MK);
        post("/login");
        assertEquals("Email không đúng định dạng. Ví dụ: ten@gmail.com.", attrs.get("error"));
        assertEquals("login.jsp", forwardedTo());
        verify(accounts, never()).login(anyString(), anyString());
    }

    @Test @Order(5) @DisplayName("UT05 - POST /login Email chua dang ky")
    void UT05_emailChuaCo() throws Exception {
        params.put("email", "khongco@test.vn");
        params.put("password", MK);
        when(accounts.emailExists("khongco@test.vn")).thenReturn(false);
        post("/login");
        assertEquals("Email này chưa có trong hệ thống.", attrs.get("error"));
    }

    @Test @Order(6) @Tag("smoke") @DisplayName("UT06 - POST /login sai mat khau -> bao loi, khong luu dang nhap")
    void UT06_saiMatKhau() throws Exception {
        dangNhap("customer@demo.vn", "Sai@12345", null);
        assertEquals("Mật khẩu không đúng hoặc tài khoản đang bị khóa.", attrs.get("error"));
        assertEquals("login.jsp", forwardedTo());
        assertNull(sessionAttrs.get("auth"), "Khong duoc luu dang nhap khi sai mat khau");
    }

    @Test @Order(7) @Tag("smoke") @DisplayName("UT07 - POST /login khach hang dung -> luu session, ve trang chu, mat khau duoc ma hoa")
    void UT07_dangNhapKhachHang() throws Exception {
        Map<String, Object> user = Map.of("maTK", 6, "vaiTro", "CUSTOMER");
        dangNhap(" Customer@Demo.vn ", "Customer@123", user);
        verify(accounts).login("customer@demo.vn", PasswordUtil.hash("Customer@123"));   // email duoc trim + chu thuong
        assertSame(user, sessionAttrs.get("auth"));
        assertEquals("/cc/home", redirectedTo());
    }

    @Test @Order(8) @DisplayName("UT08 - POST /login voi next=wishlist -> ve trang yeu thich")
    void UT08_nextWishlist() throws Exception {
        params.put("next", "wishlist");
        dangNhap("customer@demo.vn", "Customer@123", Map.of("maTK", 6, "vaiTro", "CUSTOMER"));
        assertEquals("/cc/wishlist", redirectedTo());
    }

    @Test @Order(9) @DisplayName("UT09 - POST /login ADMIN -> vao Dashboard quan tri")
    void UT09_dangNhapAdmin() throws Exception {
        dangNhap("admin@celineclosset.vn", "Admin@123", Map.of("maTK", 1, "vaiTro", "ADMIN"));
        assertEquals("/cc/admin/dashboard", redirectedTo());
    }

    @Test @Order(10) @DisplayName("UT10 - POST /login STAFF -> quan ly don hang; DELIVERY -> theo doi giao hang")
    void UT10_dangNhapNhanVien() throws Exception {
        dangNhap("staff@celineclosset.vn", "Staff@123", Map.of("maTK", 3, "vaiTro", "STAFF"));
        assertEquals("/cc/admin/orders", redirectedTo());
        dangNhap("staff2@celineclosset.vn", "Delivery@123", Map.of("maTK", 4, "vaiTro", "DELIVERY"));
        assertEquals("/cc/admin/order-tracking", redirectedTo());
    }

    // ---------------- DANG KY ----------------
    @Test @Order(11) @DisplayName("UT11 - POST /register trung Email -> bao loi, khong tao tai khoan")
    void UT11_trungEmail() throws Exception {
        when(accounts.emailExists("customer@demo.vn")).thenReturn(true);
        dangKy("Le Minh Anh", "customer@demo.vn", "0901234567", MK, MK);
        assertEquals("Email đã tồn tại.", attrs.get("error"));
        verify(accounts, never()).register(any(), any(), any(), any());
    }

    @Test @Order(12) @DisplayName("UT12 - POST /register So dien thoai sai -> bao loi")
    void UT12_sdtSai() throws Exception {
        dangKy("Le Minh Anh", "moi@test.vn", "12345", MK, MK);
        assertEquals(ValidationUtil.phoneRuleMessage(), attrs.get("error"));
        assertEquals("register.jsp", forwardedTo());
    }

    @Test @Order(13) @DisplayName("UT13 - POST /register mat khau yeu -> bao loi quy tac mat khau")
    void UT13_matKhauYeu() throws Exception {
        dangKy("Le Minh Anh", "moi@test.vn", "0901234567", "abcd1234", "abcd1234");
        assertEquals(ValidationUtil.passwordRuleMessage(), attrs.get("error"));
    }

    @Test @Order(14) @DisplayName("UT14 - POST /register nhap lai mat khau khong khop")
    void UT14_nhapLaiKhongKhop() throws Exception {
        dangKy("Le Minh Anh", "moi@test.vn", "0901234567", MK, "Test@9999");
        assertEquals("Mật khẩu nhập lại không khớp.", attrs.get("error"));
        verify(accounts, never()).register(any(), any(), any(), any());
    }

    @Test @Order(15) @Tag("smoke") @DisplayName("UT15 - POST /register hop le -> luu tai khoan (mat khau ma hoa), ve trang dang nhap")
    void UT15_dangKyHopLe() throws Exception {
        dangKy("Le Minh Anh", "Moi@Test.vn", "0901234567", MK, MK);
        verify(accounts).register("Le Minh Anh", "moi@test.vn", PasswordUtil.hash(MK), "0901234567");
        assertEquals("Đăng ký thành công, bạn có thể đăng nhập.", attrs.get("success"));
        assertEquals("login.jsp", forwardedTo());
    }

    @Test @Order(16) @DisplayName("UT16 - [BUG] POST /register Ho ten toan khoang trang phai bi tu choi")
    void UT16_hoTenRong() throws Exception {
        dangKy("     ", "moi@test.vn", "0901234567", MK, MK);
        verify(accounts, never().description("BUG: Controller van luu tai khoan co Ho ten toan khoang trang"))
                .register(any(), any(), any(), any());
    }
}
