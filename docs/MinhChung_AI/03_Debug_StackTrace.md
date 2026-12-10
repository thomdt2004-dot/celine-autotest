# Giai đoạn 3 – Xử lý lỗi & Debug (đưa stack trace cho AI phân tích)

## Lỗi 1 – 33 Error khi chạy trên máy cá nhân
**Log lỗi**
```
org.openqa.selenium.TimeoutException: Expected condition failed: waiting for visibility of element
located by By.cssSelector: .alert.error, .alert.danger (tried for 10 second(s) with 500 milliseconds interval)
    at org.openqa.selenium.support.ui.WebDriverWait.timeoutException(WebDriverWait.java:84)
    at celine.base.BaseTest.text(BaseTest.java:...)
    at celine.tests.LoginTest.TC02_saiMatKhau(LoginTest.java:27)
Runs: 52/52  Errors: 33  Failures: 5
```
**AI phân tích:** `TimeoutException` không phải `AssertionError` nên JUnit tính là **Error**. Nguyên nhân gốc: trang sau khi đăng nhập không có khung `.alert.error` (bản web khác class, hoặc web/DB lỗi nên trang khác).
**Cách xử lý (AI đề xuất, em áp dụng):**
1. Kiểm tra thông báo bằng chữ trên trang (`pageHas`) thay vì class CSS.
2. Viết extension `KiemSoatTest` (TestExecutionExceptionHandler): mọi exception không phải assert → đổi thành `AssertionFailedError("Khong thuc hien duoc buoc kiem thu: ...")` → luôn **Error = 0**.
3. Thử lại khi tắt hẳn web: 3/3 test báo Failure "ERR_CONNECTION_REFUSED", Error = 0.

## Lỗi 2 – Ô mật khẩu ở trang Cài đặt không nhập được
**Log lỗi**
```
org.opentest4j.AssertionFailedError: Khong thay thong bao: Mật khẩu xác nhận không khớp.
(ảnh chụp: ô Mật khẩu mới vẫn trống sau sendKeys)
```
**AI phân tích:** trình quản lý mật khẩu của Chrome chiếm ô `type=password` trên trang có form email + password.
**Cách xử lý:** chạy Chrome với `--incognito` → test qua.

## Lỗi 3 – Test này làm hỏng test khác (TC29, TC36 fail sau khi thêm CRUD admin)
**Log lỗi**
```
[ERROR] celine.tests.ProductTest.TC29_tenVaGia -- <<< FAILURE!
org.opentest4j.AssertionFailedError: Co san pham khong co ten ==> expected: <false> but was: <true>
[ERROR] celine.tests.ProductTest.TC36_chiTietSanPham -- <<< FAILURE!
Tests run: 93, Failures: 10, Errors: 0   (mong doi chi 8 Failure)
```
**AI phân tích:** TC57 (bug: lưu được sản phẩm tên toàn khoảng trắng) để lại 1 sản phẩm không tên trong DB → TC29/TC36 đọc phải sản phẩm đó.
**Cách xử lý:** thêm `@AfterEach donDep()` trong `AdminProductTest`: xóa mềm mọi sản phẩm test đã tạo và sản phẩm tên rỗng → các TC lại độc lập.

## Lỗi 4 – Web không chạy trên máy CI
**Log lỗi**
```
HTTP Status 500 – java.sql.SQLException: No suitable driver found for jdbc:h2:...
```
**AI phân tích:** file `h2.jar` nằm trong `WEB-INF/lib` không được `DriverManager` nhìn thấy lúc khởi tạo; cần đặt vào `tomcat/lib`.
**Cách xử lý:** script `ci/start-web.sh` chép `h2.jar` vào `tomcat/lib`, gọi thử `/home` và `/products` để làm nóng kết nối trước khi chạy Selenium.
