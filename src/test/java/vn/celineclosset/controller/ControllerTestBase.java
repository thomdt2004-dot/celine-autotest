package vn.celineclosset.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.mockito.ArgumentCaptor;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import vn.celineclosset.dao.AccountDAO;

/**
 * Lop cha cho UNIT TEST controller: KHONG can mo web, KHONG can SQL Server.
 * Dung Mockito gia lap request, response, session va TAT CA cac DAO/Service ben trong controller
 * -> chi kiem tra logic doGet/doPost cua controller.
 */
@Tag("unit")
abstract class ControllerTestBase<T extends BaseController> {

    protected T controller;
    /** DAO/Service gia (mock) theo kieu, vd dao(AccountDAO.class). */
    private final Map<Class<?>, Object> mocks = new HashMap<>();

    protected HttpServletRequest req = mock(HttpServletRequest.class);
    protected HttpServletResponse resp = mock(HttpServletResponse.class);
    protected HttpSession session = mock(HttpSession.class);
    protected RequestDispatcher dispatcher = mock(RequestDispatcher.class);

    /** Du lieu gia lap: tham so form, attribute cua request, attribute cua session. */
    protected Map<String, String> params = new HashMap<>();
    protected Map<String, Object> attrs = new HashMap<>();
    protected Map<String, Object> sessionAttrs = new HashMap<>();

    /** Lop con tra ve controller can test, vd new AuthController(). */
    protected abstract T createController();

    @BeforeEach
    void setUpMocks() throws Exception {
        controller = createController();
        // Thay moi field DAO / Service (ca field ke thua tu BaseController) bang mock
        for (Class<?> c = controller.getClass(); c != HttpServlet.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                String pkg = f.getType().getPackageName();
                if (Modifier.isStatic(f.getModifiers())
                        || !(pkg.equals("vn.celineclosset.dao") || pkg.equals("vn.celineclosset.service"))) continue;
                f.setAccessible(true);
                f.set(controller, mocks.computeIfAbsent(f.getType(), t -> mock(t)));
            }
        }

        when(req.getContextPath()).thenReturn("/cc");
        when(req.getSession()).thenReturn(session);
        when(req.getSession(anyBoolean())).thenAnswer(i -> sessionAttrs.isEmpty() ? null : session);
        when(req.getParameter(anyString())).thenAnswer(i -> params.get(i.getArgument(0, String.class)));
        doAnswer(i -> attrs.put(i.getArgument(0), i.getArgument(1))).when(req).setAttribute(anyString(), any());
        when(req.getAttribute(anyString())).thenAnswer(i -> attrs.get(i.getArgument(0, String.class)));
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        doAnswer(i -> sessionAttrs.put(i.getArgument(0), i.getArgument(1))).when(session).setAttribute(anyString(), any());
        when(session.getAttribute(anyString())).thenAnswer(i -> sessionAttrs.get(i.getArgument(0, String.class)));
        doAnswer(i -> { sessionAttrs.clear(); return null; }).when(session).invalidate();
    }

    @SuppressWarnings("unchecked")
    protected <D> D dao(Class<D> type) {
        return (D) mocks.computeIfAbsent(type, t -> mock(t));
    }

    /** Gia lap da dang nhap voi vai tro role (CUSTOMER, ADMIN, STAFF, DELIVERY), maTK = 5. */
    protected void loginAs(String role) throws Exception {
        Map<String, Object> user = new HashMap<>(Map.of("maTK", 5, "vaiTro", role, "hoTen", "Demo"));
        sessionAttrs.put("auth", user);
        when(dao(AccountDAO.class).accountById(5)).thenReturn(user);
    }

    protected void get(String path) throws Exception {
        when(req.getServletPath()).thenReturn(path);
        when(req.getMethod()).thenReturn("GET");
        controller.service((jakarta.servlet.ServletRequest) req, resp);   // HttpServlet tu goi doGet
    }

    protected void post(String path) throws Exception {
        when(req.getServletPath()).thenReturn(path);
        when(req.getMethod()).thenReturn("POST");
        controller.service((jakarta.servlet.ServletRequest) req, resp);   // HttpServlet tu goi doPost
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
