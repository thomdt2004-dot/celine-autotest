package vn.celineclosset.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;

import vn.celineclosset.dao.AccountDAO;
import vn.celineclosset.util.PasswordUtil;

/** UNIT TEST SettingsController (/settings - doi mat khau, doi email): UT23 - UT26 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SettingsControllerTest extends ControllerTestBase<SettingsController> {

    @Override
    protected SettingsController createController() { return new SettingsController(); }

    @BeforeEach
    void dangNhap() throws Exception { loginAs("CUSTOMER"); }

    void doiMatKhau(String moi, String nhapLai) throws Exception {
        params.put("action", "password");
        params.put("newPassword", moi);
        params.put("confirmPassword", nhapLai);
        post("/settings");
    }

    @Test @Order(23) @DisplayName("UT23 - Doi mat khau yeu -> error=passwordRule, khong luu")
    void UT23_matKhauYeu() throws Exception {
        doiMatKhau("12345678", "12345678");
        assertEquals("/cc/settings?error=passwordRule", redirectedTo());
        verify(dao(AccountDAO.class), never()).updatePassword(anyInt(), anyString());
    }

    @Test @Order(24) @DisplayName("UT24 - Doi mat khau nhap lai khong khop -> error=password")
    void UT24_khongKhop() throws Exception {
        doiMatKhau("Test@1234", "Test@4321");
        assertEquals("/cc/settings?error=password", redirectedTo());
    }

    @Test @Order(25) @Tag("smoke") @DisplayName("UT25 - Doi mat khau hop le -> luu mat khau da ma hoa")
    void UT25_doiThanhCong() throws Exception {
        doiMatKhau("Test@1234", "Test@1234");
        verify(dao(AccountDAO.class)).updatePassword(5, PasswordUtil.hash("Test@1234"));
        assertEquals("/cc/settings?success=password", redirectedTo());
    }

    @Test @Order(26) @DisplayName("UT26 - Doi Email trung tai khoan khac -> error=email, khong cap nhat")
    void UT26_emailTrung() throws Exception {
        when(dao(AccountDAO.class).emailExistsForOtherAccount("admin@celineclosset.vn", "5")).thenReturn(true);
        params.put("email", "admin@celineclosset.vn");
        post("/settings");
        assertEquals("/cc/settings?error=email", redirectedTo());
        verify(dao(AccountDAO.class), never()).updateProfile(anyInt(), any(), any(), any(), any(), any());
    }
}
