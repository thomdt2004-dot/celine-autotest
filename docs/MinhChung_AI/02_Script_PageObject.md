# Giai đoạn 2 – Viết Test Script (Gen AI)

**Công cụ:** Claude (Gen AI). Mỗi mục dưới đây có: prompt → code AI sinh → code cuối cùng → lý do sửa.

## 2.1 Prompt
```
Dựa vào các file JSP sau (login.jsp, register.jsp, header.jsp, products.jsp, product-detail.jsp,
cart.jsp, checkout.jsp, settings.jsp, admin/products.jsp ... dán nội dung) và main.js,
viết test Selenium WebDriver + JUnit 5 (Java) cho bộ test case đính kèm.
Yêu cầu: mỗi test case 1 phương thức @Test, có assert, mở Chrome mới cho mỗi test (độc lập),
chụp màn hình sau mỗi test, xuất Extent Report, locator lấy đúng từ JSP.
Gom locator và hàm dùng chung vào lớp BaseTest. Code ngắn gọn, không cần Page Object nhiều lớp.
```
> Em chọn **BaseTest gom locator + hàm nghiệp vụ** (`login()`, `register()`, `addToCart()`, `goCheckout()`, `fillShipping()`...) thay cho nhiều lớp Page Object, vì thầy yêu cầu code ngắn gọn. Mỗi hàm trong BaseTest đóng vai trò như một "page action".

## 2.2 Code AI sinh vs code cuối

### a) Kiểm tra đã đăng nhập
```java
// AI sinh
assertTrue(driver.findElement(By.linkText("Đăng xuất")).isDisplayed());
// Cuối cùng
protected boolean loggedIn() { return count(By.cssSelector("a.account-logout-link")) > 0; }
```
Lý do: link Đăng xuất nằm trong menu tài khoản (popover) chỉ hiện khi rê chuột → `isDisplayed()` = false. Chỉ cần kiểm tra phần tử có trong trang.

### b) Thêm vào giỏ từ trang chi tiết
```java
// AI sinh
driver.findElement(By.name("quantity")).sendKeys("3");
driver.findElement(By.cssSelector(".add-to-cart-primary")).click();
driver.get(URL + "cart");
// Cuối cùng
click(DETAIL_SIZE);                                   // bắt buộc chọn size (main.js chặn submit)
for (int i = 1; i < qty; i++) click(DETAIL_PLUS);     // ô số lượng readonly → bấm +
click(DETAIL_ADD);
waitCartToast();                                      // chờ AJAX xong: "Đã thêm sản phẩm vào giỏ hàng."
```
Lý do: ô số lượng `readonly`, form chặn khi chưa chọn size, và giỏ hàng thêm bằng **AJAX** (không tải lại trang) nên mở `/cart` ngay sẽ chưa có hàng.

### c) Unit test controller (Mockito) cho nhiều controller
```java
// AI sinh
@InjectMocks AuthController controller;
@Mock AccountDAO accountDAO;
// Cuối cùng: ControllerTestBase tự quét mọi field DAO/Service (kể cả kế thừa từ BaseController)
for (Class<?> c = controller.getClass(); c != HttpServlet.class; c = c.getSuperclass())
    for (Field f : c.getDeclaredFields())
        if (f.getType().getPackageName().equals("vn.celineclosset.dao")) { f.setAccessible(true); f.set(controller, mock(f.getType())); }
```
Lý do: DAO là field `protected final` khởi tạo sẵn trong `BaseController` → `@InjectMocks` **bỏ qua field final**, test sẽ gọi SQL Server thật. `ProductController` còn có field `categoryDAO` trùng tên với lớp cha → phải duyệt từng lớp.

### d) Gọi doGet/doPost
AI gọi thẳng `controller.doGet(req, resp)` → lỗi biên dịch *has protected access* khi dùng kiểu generic. Em đổi thành `controller.service(req, resp)` (public) và giả lập `req.getMethod()` = "GET"/"POST" để HttpServlet tự gọi doGet/doPost.

### e) Chọn test case thầy chỉ định
Giữ cách 1 dòng `CHAY_TC = "TC02, TC39"` trong `BaseTest` + extension `KiemSoatTest` (ExecutionCondition) tự bỏ qua các TC còn lại; chạy được cả UT và TC.
