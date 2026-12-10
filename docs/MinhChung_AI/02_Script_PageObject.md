# Giai đoạn 2 – Viết Test Script (Gen AI)

**Công cụ:** Claude (Gen AI). Mỗi mục dưới đây có: prompt → code AI sinh → code cuối cùng → lý do sửa.

## 2.1 Prompt
```
Dựa vào các file JSP sau (login.jsp, register.jsp, cart.jsp, admin/products.jsp ... dán nội dung),
viết test Selenium WebDriver + JUnit 5 (Java) cho bộ test case đính kèm.
Yêu cầu: mỗi test case 1 phương thức @Test, có assert, mở Chrome mới cho mỗi test (độc lập),
chụp màn hình sau mỗi test, xuất Extent Report, locator lấy đúng từ JSP.
Gom locator và hàm dùng chung vào lớp BaseTest. Code ngắn gọn, không cần Page Object nhiều lớp.
```
> Em chọn **BaseTest gom locator + hàm nghiệp vụ** (`login()`, `register()`, `addToCart()`...) thay cho nhiều lớp Page Object, vì dự án nhỏ và thầy yêu cầu code ngắn gọn. Mỗi hàm trong BaseTest đóng vai trò như một "page action".

## 2.2 Code AI sinh vs code cuối

### a) Nút submit form đăng nhập
```java
// AI sinh
By SUBMIT = By.xpath("//button[@type='submit']");
// Cuối cùng
By AUTH_BTN = By.cssSelector("form.auth-card button");
```
Lý do: nút trong `login.jsp` không ghi `type="submit"` → AI đoán sai, test không bấm được nút.

### b) Kiểm tra thông báo lỗi
```java
// AI sinh
assertEquals("Email hoặc mật khẩu không đúng.", driver.findElement(By.cssSelector(".alert.error")).getText());
// Cuối cùng
assertTrue(pageHas("Email hoặc mật khẩu không đúng."), "Khong thay thong bao: ...");
```
Lý do: nếu không có phần tử thì `findElement` ném `NoSuchElementException` → bị tính **Error**. `pageHas` chờ 5 giây rồi trả về true/false → nếu sai chỉ là **Failure**.

### c) Ô số lượng trong giỏ hàng
```java
// AI sinh
By CART_QTY = By.cssSelector(".qty-stepper input");
// Cuối cùng
By CART_QTY = By.cssSelector(".qty-stepper > input");
```
Lý do: bên trong nút +/− có `input type=hidden` → AI chọn nhầm ô ẩn.

### d) Unit test controller (Mockito)
```java
// AI sinh
@InjectMocks AppController controller;
@Mock AccountDAO accountDAO;
// Cuối cùng: tự gán DAO giả bằng reflection
Field f = AppController.class.getDeclaredField("accountDAO");
f.setAccessible(true);
f.set(controller, accountDAO);
```
Lý do: các DAO trong `AppController` là field `private final` khởi tạo sẵn → `@InjectMocks` của Mockito **bỏ qua field final**, nên test vẫn gọi DB thật.

### e) Chọn test case thầy chỉ định
AI đề xuất `@Suite @SelectMethod("celine.tests.LoginTest#TC02_saiMatKhau")` → khó gõ. Em đổi thành 1 dòng `CHAY_TC = "TC02, TC39"` trong `BaseTest` + extension `KiemSoatTest` (ExecutionCondition) tự bỏ qua các TC còn lại.
