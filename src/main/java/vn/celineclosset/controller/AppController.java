package vn.celineclosset.controller;

import vn.celineclosset.dao.AccountDAO;
import vn.celineclosset.dao.CartDAO;
import vn.celineclosset.dao.CategoryDAO;
import vn.celineclosset.dao.DashboardDAO;
import vn.celineclosset.dao.OrderDAO;
import vn.celineclosset.dao.ProductDAO;
import vn.celineclosset.dao.RevenueReportDAO;
import vn.celineclosset.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 5 * 1024 * 1024, maxRequestSize = 10 * 1024 * 1024)
@WebServlet({
        "/home", "/products", "/product-detail", "/login", "/register", "/logout",
        "/cart", "/checkout", "/orders", "/settings",
        "/admin", "/admin/dashboard", "/admin/products", "/admin/categories", "/admin/orders",
        "/admin/order-tracking", "/admin/customers", "/admin/carts", "/admin/accounts", "/admin/revenue"
})
public class AppController extends HttpServlet {
    private final AccountDAO accountDAO = new AccountDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final CartDAO cartDAO = new CartDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final DashboardDAO dashboardDAO = new DashboardDAO();
    private final RevenueReportDAO revenueReportDAO = new RevenueReportDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = path(req);
        try {
            switch (path) {
                case "":
                case "/":
                case "/home":
                    req.setAttribute("featuredProducts", productDAO.latestProducts());
                    req.setAttribute("categories", categoryDAO.categories(true));
                    view(req, resp, "home.jsp");
                    break;
                case "/products":
                    req.setAttribute("products", productDAO.products(req.getParameter("q"), req.getParameter("cat"), false));
                    req.setAttribute("categories", categoryDAO.categories(true));
                    String cat = req.getParameter("cat");
                    if (cat != null && !cat.isBlank()) {
                        req.setAttribute("selectedCategory", categoryDAO.category(Integer.parseInt(cat)));
                    }
                    view(req, resp, "products.jsp");
                    break;
                case "/product-detail":
                    req.setAttribute("product", productDAO.product(Integer.parseInt(req.getParameter("id"))));
                    view(req, resp, "product-detail.jsp");
                    break;
                case "/login":
                    view(req, resp, "login.jsp");
                    break;
                case "/register":
                    view(req, resp, "register.jsp");
                    break;
                case "/logout":
                    req.getSession().invalidate();
                    resp.sendRedirect(req.getContextPath() + "/home");
                    break;
                case "/cart":
                    if (!requireLogin(req, resp)) return;
                    req.setAttribute("items", cartDAO.cartItems(authId(req)));
                    req.setAttribute("total", cartDAO.cartTotal(authId(req)));
                    view(req, resp, "cart.jsp");
                    break;
                case "/checkout":
                    if (!requireLogin(req, resp)) return;
                    String[] selectedItemIds = req.getParameterValues("selectedItemId");
                    String voucherCode = req.getParameter("voucherCode");
                    var checkoutItems = cartDAO.cartItems(authId(req), selectedItemIds);
                    BigDecimal checkoutTotal = cartDAO.cartTotal(authId(req), selectedItemIds);
                    BigDecimal voucherDiscount = orderDAO.voucherDiscount(voucherCode, checkoutTotal);
                    req.setAttribute("items", checkoutItems);
                    req.setAttribute("total", checkoutTotal);
                    req.setAttribute("profile", accountDAO.accountById(authId(req)));
                    req.setAttribute("voucherCode", voucherCode == null ? "" : voucherCode.trim().toUpperCase());
                    req.setAttribute("voucherValid", orderDAO.validVoucher(voucherCode));
                    req.setAttribute("voucherDiscount", voucherDiscount);
                    req.setAttribute("payableTotal", checkoutTotal.subtract(voucherDiscount).max(BigDecimal.ZERO));
                    req.setAttribute("selectedItemIds", selectedItemIds);
                    view(req, resp, "checkout.jsp");
                    break;
                case "/orders":
                    if (!requireLogin(req, resp)) return;
                    req.setAttribute("orders", orderDAO.myOrders(authId(req)));
                    String myOrderId = req.getParameter("id");
                    if (myOrderId != null && !myOrderId.isBlank()) {
                        int maDH = Integer.parseInt(myOrderId);
                        Map<String, Object> myOrder = orderDAO.myOrderById(authId(req), maDH);
                        if (myOrder != null) {
                            req.setAttribute("selectedOrder", myOrder);
                            req.setAttribute("items", orderDAO.orderItems(maDH));
                        }
                    }
                    view(req, resp, "orders.jsp");
                    break;
                case "/settings":
                    if (!requireLogin(req, resp)) return;
                    req.setAttribute("profile", accountDAO.accountById(authId(req)));
                    view(req, resp, "settings.jsp");
                    break;
                case "/admin":
                    if (!requireAdmin(req, resp)) return;
                    resp.sendRedirect(req.getContextPath() + "/admin/products");
                    break;
                case "/admin/dashboard":
                    if (!requireAdmin(req, resp)) return;
                    req.setAttribute("stats", dashboardDAO.stats());
                    req.setAttribute("orders", orderDAO.allOrders());
                    view(req, resp, "admin/dashboard.jsp");
                    break;
                case "/admin/products":
                    if (!requireAdmin(req, resp)) return;
                    req.setAttribute("products", productDAO.products(req.getParameter("q"), null, true));
                    String editProductId = req.getParameter("edit");
                    if (editProductId != null && !editProductId.isBlank()) {
                        req.setAttribute("editProduct", productDAO.product(Integer.parseInt(editProductId)));
                    }
                    view(req, resp, "admin/products.jsp");
                    break;
                case "/admin/categories":
                    if (!requireAdmin(req, resp)) return;
                    req.setAttribute("categories", categoryDAO.categories(false));
                    String editCategoryId = req.getParameter("edit");
                    if (editCategoryId != null && !editCategoryId.isBlank()) {
                        req.setAttribute("editCategory", categoryDAO.category(Integer.parseInt(editCategoryId)));
                    }
                    view(req, resp, "admin/categories.jsp");
                    break;
                case "/admin/orders":
                    if (!requireAdmin(req, resp)) return;
                    req.setAttribute("orders", orderDAO.adminOrders(
                            req.getParameter("q"),
                            req.getParameter("orderStatus"),
                            req.getParameter("paymentStatus")));
                    String id = req.getParameter("id");
                    if (id != null && !id.isBlank()) {
                        int maDH = Integer.parseInt(id);
                        req.setAttribute("selectedOrder", orderDAO.orderById(maDH));
                        req.setAttribute("items", orderDAO.orderItems(maDH));
                    }
                    view(req, resp, "admin/orders.jsp");
                    break;
                case "/admin/order-tracking":
                    if (!requireAdmin(req, resp)) return;
                    req.setAttribute("orders", orderDAO.ordersForTracking(req.getParameter("q"), req.getParameter("status")));
                    String orderId = req.getParameter("id");
                    if (orderId != null && !orderId.isBlank()) {
                        int maDH = Integer.parseInt(orderId);
                        req.setAttribute("selectedOrder", orderDAO.orderById(maDH));
                        req.setAttribute("items", orderDAO.orderItems(maDH));
                    }
                    view(req, resp, "admin/order-tracking.jsp");
                    break;
                case "/admin/customers":
                    if (!requireAdmin(req, resp)) return;
                    req.setAttribute("customers", accountDAO.customers(req.getParameter("q")));
                    String customerId = req.getParameter("id");
                    if (customerId != null && !customerId.isBlank()) {
                        int maTK = Integer.parseInt(customerId);
                        req.setAttribute("customer", accountDAO.customer(maTK));
                        req.setAttribute("orders", orderDAO.customerOrders(maTK));
                    }
                    view(req, resp, "admin/customers.jsp");
                    break;
                case "/admin/carts":
                    if (!requireAdmin(req, resp)) return;
                    req.setAttribute("carts", cartDAO.allCarts(req.getParameter("q")));
                    String cartId = req.getParameter("id");
                    if (cartId != null && !cartId.isBlank()) {
                        int maGH = Integer.parseInt(cartId);
                        req.setAttribute("cart", cartDAO.cartById(maGH));
                        req.setAttribute("items", cartDAO.cartItemsByCartId(maGH));
                    }
                    view(req, resp, "admin/carts.jsp");
                    break;
                case "/admin/accounts":
                    if (!requireAdmin(req, resp)) return;
                    req.setAttribute("accounts", accountDAO.staff());
                    String editAccountId = req.getParameter("edit");
                    if (editAccountId != null && !editAccountId.isBlank()) {
                        req.setAttribute("editAccount", accountDAO.staffById(Integer.parseInt(editAccountId)));
                    }
                    view(req, resp, "admin/accounts.jsp");
                    break;
                case "/admin/revenue":
                    if (!requireAdminRole(req, resp)) return;
                    String fromDate = req.getParameter("fromDate");
                    String toDate = req.getParameter("toDate");
                    req.setAttribute("summary", revenueReportDAO.summary(fromDate, toDate));
                    req.setAttribute("revenueByDate", revenueReportDAO.revenueByDate(fromDate, toDate));
                    req.setAttribute("revenueByCategory", revenueReportDAO.revenueByCategory(fromDate, toDate));
                    req.setAttribute("topProducts", revenueReportDAO.topProducts(fromDate, toDate));
                    req.setAttribute("paymentStatusStats", revenueReportDAO.paymentStatusStats(fromDate, toDate));
                    req.setAttribute("orderStatusStats", revenueReportDAO.orderStatusStats(fromDate, toDate));
                    req.setAttribute("recentOrders", revenueReportDAO.recentPaidOrders(fromDate, toDate));
                    view(req, resp, "admin/revenue.jsp");
                    break;
                default:
                    resp.sendRedirect(req.getContextPath() + "/home");
                    break;
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = path(req);
        try {
            switch (path) {
                case "/login":
                    Map<String, Object> user = accountDAO.login(req.getParameter("email"), PasswordUtil.hash(req.getParameter("password")));
                    if (user == null) {
                        req.setAttribute("error", "Email hoặc mật khẩu không đúng.");
                        view(req, resp, "login.jsp");
                        return;
                    }
                    req.getSession().setAttribute("auth", user);
                    if (isAdmin(user)) {
                        resp.sendRedirect(req.getContextPath() + "/admin/products");
                    } else {
                        resp.sendRedirect(req.getContextPath() + "/home");
                    }
                    break;
                case "/register":
                    if (accountDAO.emailExists(req.getParameter("email"))) {
                        req.setAttribute("error", "Email đã tồn tại.");
                        view(req, resp, "register.jsp");
                        return;
                    }
                    accountDAO.register(req.getParameter("hoTen"), req.getParameter("email"),
                            PasswordUtil.hash(req.getParameter("password")), req.getParameter("soDienThoai"));
                    req.setAttribute("success", "Đăng ký thành công, bạn có thể đăng nhập.");
                    view(req, resp, "login.jsp");
                    break;
                case "/cart":
                    if (!requireLogin(req, resp)) return;
                    String action = req.getParameter("action");
                    if ("add".equals(action)) {
                        int qty = req.getParameter("quantity") == null ? 1 : Integer.parseInt(req.getParameter("quantity"));
                        cartDAO.addCart(authId(req), Integer.parseInt(req.getParameter("productId")), qty);
                    } else if ("update".equals(action)) {
                        cartDAO.updateCart(authId(req), Integer.parseInt(req.getParameter("itemId")), Integer.parseInt(req.getParameter("quantity")));
                    } else if ("plus".equals(action)) {
                        cartDAO.changeQuantity(authId(req), Integer.parseInt(req.getParameter("itemId")), 1);
                    } else if ("minus".equals(action)) {
                        cartDAO.changeQuantity(authId(req), Integer.parseInt(req.getParameter("itemId")), -1);
                    } else if ("remove".equals(action)) {
                        cartDAO.removeCartItem(authId(req), Integer.parseInt(req.getParameter("itemId")));
                    }
                    resp.sendRedirect(req.getContextPath() + "/cart");
                    break;
                case "/checkout":
                    if (!requireLogin(req, resp)) return;
                    if (!orderDAO.validVoucher(req.getParameter("voucherCode"))) {
                        req.setAttribute("error", "Mã voucher không hợp lệ.");
                        String[] selectedItemIds = req.getParameterValues("selectedItemId");
                        BigDecimal checkoutTotal = cartDAO.cartTotal(authId(req), selectedItemIds);
                        req.setAttribute("items", cartDAO.cartItems(authId(req), selectedItemIds));
                        req.setAttribute("total", checkoutTotal);
                        req.setAttribute("voucherCode", req.getParameter("voucherCode"));
                        req.setAttribute("voucherValid", false);
                        req.setAttribute("voucherDiscount", BigDecimal.ZERO);
                        req.setAttribute("payableTotal", checkoutTotal);
                        req.setAttribute("selectedItemIds", selectedItemIds);
                        view(req, resp, "checkout.jsp");
                        return;
                    }
                    int orderId = orderDAO.createOrder(authId(req), req.getParameter("hoTenNhan"), req.getParameter("phone"),
                            req.getParameter("address"), req.getParameter("note"), req.getParameter("payment"),
                            req.getParameterValues("selectedItemId"), req.getParameter("voucherCode"));
                    resp.sendRedirect(req.getContextPath() + "/orders?success=" + orderId);
                    break;
                case "/settings":
                    if (!requireLogin(req, resp)) return;
                    String settingsAction = req.getParameter("action");
                    if ("password".equals(settingsAction)) {
                        String newPassword = req.getParameter("newPassword");
                        String confirmPassword = req.getParameter("confirmPassword");
                        if (newPassword == null || newPassword.isBlank() || !newPassword.equals(confirmPassword)) {
                            resp.sendRedirect(req.getContextPath() + "/settings?error=password");
                            return;
                        }
                        accountDAO.updatePassword(authId(req), PasswordUtil.hash(newPassword));
                        resp.sendRedirect(req.getContextPath() + "/settings?success=password");
                    } else {
                        String profileId = String.valueOf(authId(req));
                        if (accountDAO.emailExistsForOtherAccount(req.getParameter("email"), profileId)) {
                            resp.sendRedirect(req.getContextPath() + "/settings?error=email");
                            return;
                        }
                        String avatarPath = uploadAvatarImage(req);
                        accountDAO.updateProfile(authId(req),
                                req.getParameter("hoTen"),
                                req.getParameter("email"),
                                req.getParameter("soDienThoai"),
                                req.getParameter("diaChiMacDinh"),
                                avatarPath);
                        Map<String, Object> updated = accountDAO.accountById(authId(req));
                        req.getSession().setAttribute("auth", updated);
                        resp.sendRedirect(req.getContextPath() + "/settings?success=profile");
                    }
                    break;
                case "/admin/products":
                    if (!requireAdmin(req, resp)) return;
                    String productAction = req.getParameter("action");
                    if ("hide".equals(productAction)) {
                        productDAO.setProductStatus(Integer.parseInt(req.getParameter("id")), 0);
                    } else if ("show".equals(productAction)) {
                        productDAO.setProductStatus(Integer.parseInt(req.getParameter("id")), 1);
                    } else if ("delete".equals(productAction)) {
                        productDAO.deleteProduct(Integer.parseInt(req.getParameter("id")));
                    } else {
                        String imagePath = uploadProductImage(req);
                        if (imagePath == null || imagePath.isBlank()) {
                            imagePath = req.getParameter("currentHinhAnh");
                        }
                        productDAO.saveProduct(
                                req.getParameter("maSP"),
                                req.getParameter("tenSP"),
                                req.getParameter("moTa"),
                                req.getParameter("donGia"),
                                req.getParameter("soLuongTon"),
                                req.getParameter("trangThai"),
                                req.getParameter("tenDM"),
                                imagePath,
                                req.getParameter("mauSac"),
                                req.getParameter("kichThuoc"),
                                req.getParameter("chatLieu")
                        );
                    }
                    resp.sendRedirect(req.getContextPath() + "/admin/products");
                    break;
                case "/admin/categories":
                    if (!requireAdmin(req, resp)) return;
                    String categoryAction = req.getParameter("action");
                    if ("hide".equals(categoryAction)) {
                        categoryDAO.setCategoryStatus(Integer.parseInt(req.getParameter("id")), 0);
                    } else if ("show".equals(categoryAction)) {
                        categoryDAO.setCategoryStatus(Integer.parseInt(req.getParameter("id")), 1);
                    } else if ("delete".equals(categoryAction)) {
                        categoryDAO.deleteCategory(Integer.parseInt(req.getParameter("id")));
                    } else {
                        categoryDAO.saveCategory(req.getParameterMap());
                    }
                    resp.sendRedirect(req.getContextPath() + "/admin/categories");
                    break;
                case "/admin/orders":
                    if (!requireAdmin(req, resp)) return;
                    int orderAdminId = Integer.parseInt(req.getParameter("maDH"));
                    String orderAction = req.getParameter("action");
                    if ("payment".equals(orderAction)) {
                        orderDAO.updatePaymentStatus(orderAdminId, req.getParameter("paymentStatus"));
                    } else if ("cancel".equals(orderAction)) {
                        orderDAO.cancelOrder(orderAdminId, req.getParameter("cancelReason"));
                    } else if ("error".equals(orderAction)) {
                        orderDAO.reportOrderError(orderAdminId, req.getParameter("errorNote"));
                    } else if ("orderStatus".equals(orderAction)) {
                        orderDAO.updateOrderStatus(orderAdminId, req.getParameter("trangThai"));
                    }
                    resp.sendRedirect(req.getContextPath() + "/admin/orders?id=" + orderAdminId);
                    break;
                case "/admin/order-tracking":
                    if (!requireAdmin(req, resp)) return;
                    orderDAO.updateOrderStatus(Integer.parseInt(req.getParameter("maDH")), req.getParameter("trangThai"));
                    resp.sendRedirect(req.getContextPath() + "/admin/order-tracking?id=" + req.getParameter("maDH"));
                    break;
                case "/admin/customers":
                    if (!requireAdmin(req, resp)) return;
                    if ("status".equals(req.getParameter("action"))) {
                        accountDAO.toggleCustomer(Integer.parseInt(req.getParameter("id")), Integer.parseInt(req.getParameter("status")));
                        resp.sendRedirect(req.getContextPath() + "/admin/customers?success=status");
                    } else {
                        if (accountDAO.emailExists(req.getParameter("email"))) {
                            resp.sendRedirect(req.getContextPath() + "/admin/customers?error=duplicateEmail");
                            return;
                        }
                        String password = req.getParameter("password");
                        if (password == null || password.isBlank()) {
                            password = "123456";
                        }
                        accountDAO.saveCustomer(req.getParameter("hoTen"), req.getParameter("email"),
                                PasswordUtil.hash(password), req.getParameter("soDienThoai"));
                        resp.sendRedirect(req.getContextPath() + "/admin/customers?success=add");
                    }
                    break;
                case "/admin/carts":
                    if (!requireAdmin(req, resp)) return;
                    String cartAction = req.getParameter("action");
                    String maGH = req.getParameter("maGH");
                    if ("update".equals(cartAction)) {
                        cartDAO.updateCartItemAdmin(Integer.parseInt(req.getParameter("maCTGH")), Integer.parseInt(req.getParameter("quantity")));
                    } else if ("delete".equals(cartAction)) {
                        cartDAO.removeCartItemAdmin(Integer.parseInt(req.getParameter("maCTGH")));
                    } else if ("clear".equals(cartAction)) {
                        cartDAO.clearCartAdmin(Integer.parseInt(maGH));
                    } else if ("status".equals(cartAction)) {
                        cartDAO.toggleCartStatus(Integer.parseInt(maGH), Integer.parseInt(req.getParameter("status")));
                    }
                    resp.sendRedirect(req.getContextPath() + "/admin/carts" + (maGH == null || maGH.isBlank() ? "" : "?id=" + maGH));
                    break;
                case "/admin/accounts":
                    if (!requireAdmin(req, resp)) return;
                    if ("status".equals(req.getParameter("action"))) {
                        accountDAO.toggleStaff(Integer.parseInt(req.getParameter("id")), Integer.parseInt(req.getParameter("status")));
                        resp.sendRedirect(req.getContextPath() + "/admin/accounts?success=status");
                    } else {
                        String staffId = req.getParameter("maTK");
                        String password = req.getParameter("password");
                        String hash = password == null || password.isBlank() ? null : PasswordUtil.hash(password);

                        if ((staffId == null || staffId.isBlank()) && (password == null || password.isBlank())) {
                            resp.sendRedirect(req.getContextPath() + "/admin/accounts?error=missingPassword");
                            return;
                        }
                        if (accountDAO.emailExistsForOtherAccount(req.getParameter("email"), staffId)) {
                            String editQuery = staffId == null || staffId.isBlank() ? "" : "&edit=" + staffId;
                            resp.sendRedirect(req.getContextPath() + "/admin/accounts?error=duplicateEmail" + editQuery);
                            return;
                        }

                        accountDAO.saveStaff(staffId, req.getParameter("hoTen"), req.getParameter("email"),
                                hash, req.getParameter("soDienThoai"), req.getParameter("vaiTro"));
                        resp.sendRedirect(req.getContextPath() + "/admin/accounts?success=" + (staffId == null || staffId.isBlank() ? "add" : "edit"));
                    }
                    break;
                default:
                    resp.sendRedirect(req.getContextPath() + "/home");
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private String uploadAvatarImage(HttpServletRequest req) throws IOException, ServletException {
        Part part = req.getPart("avatarFile");
        if (part == null || part.getSize() <= 0 || part.getSubmittedFileName() == null || part.getSubmittedFileName().isBlank()) {
            return null;
        }

        String originalName = Paths.get(part.getSubmittedFileName()).getFileName().toString();
        String extension = extensionOf(originalName);
        if (!isAllowedImage(extension)) {
            throw new ServletException("Chỉ cho phép tải ảnh .jpg, .jpeg, .png, .gif, .webp hoặc .svg");
        }

        String fileName = "avatar-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8) + extension;
        String uploadFolder = "/assets/uploads/avatars";
        String realPath = req.getServletContext().getRealPath(uploadFolder);
        if (realPath == null) {
            throw new ServletException("Không xác định được thư mục lưu avatar trên Tomcat.");
        }

        Path folder = Path.of(realPath);
        Files.createDirectories(folder);
        Path target = folder.resolve(fileName);
        try (InputStream inputStream = part.getInputStream()) {
            Files.copy(inputStream, target, StandardCopyOption.REPLACE_EXISTING);
        }
        return "assets/uploads/avatars/" + fileName;
    }

    private String uploadProductImage(HttpServletRequest req) throws IOException, ServletException {
        Part part = req.getPart("imageFile");
        if (part == null || part.getSize() <= 0 || part.getSubmittedFileName() == null || part.getSubmittedFileName().isBlank()) {
            return null;
        }

        String originalName = Paths.get(part.getSubmittedFileName()).getFileName().toString();
        String extension = extensionOf(originalName);
        if (!isAllowedImage(extension)) {
            throw new ServletException("Chỉ cho phép tải ảnh .jpg, .jpeg, .png, .gif, .webp hoặc .svg");
        }

        String fileName = "product-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8) + extension;
        String uploadFolder = "/assets/uploads/products";
        String realPath = req.getServletContext().getRealPath(uploadFolder);
        if (realPath == null) {
            throw new ServletException("Không xác định được thư mục lưu ảnh trên Tomcat.");
        }

        Path folder = Path.of(realPath);
        Files.createDirectories(folder);
        Path target = folder.resolve(fileName);
        try (InputStream inputStream = part.getInputStream()) {
            Files.copy(inputStream, target, StandardCopyOption.REPLACE_EXISTING);
        }
        return "assets/uploads/products/" + fileName;
    }

    private String extensionOf(String fileName) {
        int dot = fileName.lastIndexOf('.');
        if (dot < 0) {
            return "";
        }
        return fileName.substring(dot).toLowerCase(Locale.ROOT);
    }

    private boolean isAllowedImage(String extension) {
        return extension.equals(".jpg") || extension.equals(".jpeg") || extension.equals(".png")
                || extension.equals(".gif") || extension.equals(".webp") || extension.equals(".svg");
    }

    private String path(HttpServletRequest req) {
        return req.getServletPath() == null ? "" : req.getServletPath();
    }

    private void view(HttpServletRequest req, HttpServletResponse resp, String jsp) throws ServletException, IOException {
        setCommonAttributes(req);
        req.getRequestDispatcher("/WEB-INF/views/" + jsp).forward(req, resp);
    }

    private void setCommonAttributes(HttpServletRequest req) throws ServletException {
        try {
            Map<String, Object> auth = auth(req);
            int cartCount = 0;
            if (auth != null && "CUSTOMER".equals(String.valueOf(auth.get("vaiTro")))) {
                cartCount = cartDAO.cartItemCount(((Number) auth.get("maTK")).intValue());
            }
            req.setAttribute("cartCount", cartCount);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> auth(HttpServletRequest req) {
        Object auth = req.getSession().getAttribute("auth");
        return auth instanceof Map ? (Map<String, Object>) auth : null;
    }

    private int authId(HttpServletRequest req) {
        return ((Number) auth(req).get("maTK")).intValue();
    }

    private boolean requireLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (auth(req) == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        return true;
    }

    private boolean requireAdmin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> auth = auth(req);
        if (auth == null || !isAdmin(auth)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        return true;
    }

    private boolean requireAdminRole(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> auth = auth(req);
        if (auth == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        if (!"ADMIN".equals(String.valueOf(auth.get("vaiTro")))) {
            resp.sendRedirect(req.getContextPath() + "/admin/products");
            return false;
        }
        return true;
    }

    private boolean isAdmin(Map<String, Object> auth) {
        String role = String.valueOf(auth.get("vaiTro"));
        return "ADMIN".equals(role) || "MANAGER".equals(role) || "STAFF".equals(role);
    }
}
