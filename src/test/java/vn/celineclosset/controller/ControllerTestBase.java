package vn.celineclosset.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.mockito.ArgumentCaptor;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import vn.celineclosset.dao.*;

/**
 * Lop cha cho UNIT TEST controller: KHONG can mo web, KHONG can SQL Server.
 * Dung Mockito gia lap request, response, session va cac DAO -> chi kiem tra logic trong AppController.
 */
@Tag("unit")
abstract class ControllerTestBase {

    protected AppController controller = new AppController();
    protected AccountDAO accountDAO = mock(AccountDAO.class);
    protected ProductDAO productDAO = mock(ProductDAO.class);
    protected CategoryDAO categoryDAO = mock(CategoryDAO.class);
    protected CartDAO cartDAO = mock(CartDAO.class);
    protected OrderDAO orderDAO = mock(OrderDAO.class);

    protected HttpServletRequest req = mock(HttpServletRequest.class);
    protected HttpServletResponse resp = mock(HttpServletResponse.class);
    protected HttpSession session = mock(HttpSession.class);
    protected RequestDispatcher dispatcher = mock(RequestDispatcher.class);

    /** Du lieu gia lap: tham so form, attribute cua request, attribute cua session. */
    protected Map<String, String> params = new HashMap<>();
    protected Map<String, Object> attrs = new HashMap<>();
    protected Map<String, Object> sessionAttrs = new HashMap<>();

    @BeforeEach
    void setUpMocks() throws Exception {
        inject("accountDAO", accountDAO);
        inject("productDAO", productDAO);
        inject("categoryDAO", categoryDAO);
        inject("cartDAO", cartDAO);
        inject("orderDAO", orderDAO);
        inject("dashboardDAO", mock(DashboardDAO.class));
        inject("revenueReportDAO", mock(RevenueReportDAO.class));

        when(req.getContextPath()).thenReturn("/cc");
        when(req.getSession()).thenReturn(session);
        when(req.getParameter(anyString())).thenAnswer(i -> params.get(i.getArgument(0, String.class)));
        doAnswer(i -> attrs.put(i.getArgument(0), i.getArgument(1))).when(req).setAttribute(anyString(), any());
        when(req.getAttribute(anyString())).thenAnswer(i -> attrs.get(i.getArgument(0, String.class)));
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        doAnswer(i -> sessionAttrs.put(i.getArgument(0), i.getArgument(1))).when(session).setAttribute(anyString(), any());
        when(session.getAttribute(anyString())).thenAnswer(i -> sessionAttrs.get(i.getArgument(0, String.class)));
    }

    /** Gan DAO gia vao field private cua controller. */
    private void inject(String field, Object value) throws Exception {
        Field f = AppController.class.getDeclaredField(field);
        f.setAccessible(true);
        f.set(controller, value);
    }

    /** Gia lap da dang nhap voi vai tro role (CUSTOMER, ADMIN, STAFF...), maTK = 5. */
    protected void loginAs(String role) {
        sessionAttrs.put("auth", new HashMap<>(Map.of("maTK", 5, "vaiTro", role, "hoTen", "Demo")));
    }

    protected void get(String path) throws Exception {
        when(req.getServletPath()).thenReturn(path);
        controller.doGet(req, resp);
    }

    protected void post(String path) throws Exception {
        when(req.getServletPath()).thenReturn(path);
        controller.doPost(req, resp);
    }

    /** Ten trang JSP ma controller forward toi, vd "login.jsp" (null neu khong forward). */
    protected String forwardedTo() {
        ArgumentCaptor<String> cap = ArgumentCaptor.forClass(String.class);
        verify(req, atLeast(0)).getRequestDispatcher(cap.capture());
        return cap.getAllValues().isEmpty() ? null : cap.getValue().replace("/WEB-INF/views/", "");
    }

    /** Duong dan ma controller redirect toi, vd "/cc/home" (null neu khong redirect). */
    protected String redirectedTo() throws Exception {
        ArgumentCaptor<String> cap = ArgumentCaptor.forClass(String.class);
        verify(resp, atLeast(0)).sendRedirect(cap.capture());
        return cap.getAllValues().isEmpty() ? null : cap.getValue();
    }
}
