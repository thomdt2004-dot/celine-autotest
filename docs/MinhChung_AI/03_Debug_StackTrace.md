# Giai đoạn 3 – Xử lý lỗi & Debug (đưa stack trace cho AI phân tích)

## Lỗi 1 – Chrome báo "element click intercepted" (CI lần 1: 23 Failure)
**Log lỗi**
```
Khong thuc hien duoc buoc kiem thu: ElementClickInterceptedException - element click intercepted:
Element is not clickable at point (213, 1452)
    at celine.base.BaseTest.click(BaseTest.java:...)
    at celine.tests.CartCheckoutTest.TC39_themTuDanhSach(CartCheckoutTest.java:18)
```
**AI phân tích:** phần tử nằm dưới màn hình và bị header cố định / nút nổi che. Selenium bấm vào toạ độ giữa phần tử nên trúng phần tử khác.
**Cách xử lý:** trong `click()` cuộn phần tử ra giữa (`scrollIntoView({block:'center'})`); nếu vẫn bị che thì bấm bằng JavaScript.

## Lỗi 2 – Chờ thông báo giỏ hàng bị Timeout (11 TC giỏ hàng)
**Log lỗi**
```
TimeoutException: Expected condition failed: waiting for celine.base.BaseTest$$Lambda$1341 (tried for 10 second(s))
    at celine.base.BaseTest.waitCartToast(BaseTest.java:...)
```
**AI phân tích:** `click()` chờ 3 giây để xem trang có chuyển không; AJAX không chuyển trang nên sau 3 giây thông báo (tự ẩn sau 2,6 giây) đã ẩn → `getText()` trả chuỗi rỗng.
**Cách xử lý:** đọc `textContent` bằng JavaScript (không phụ thuộc hiển thị) và báo rõ nếu thông báo là lỗi.

## Lỗi 3 – "Có sản phẩm không có tên" (TC29, TC36 fail giả)
**Log lỗi**
```
ProductTest.TC36_chiTietSanPham: Mo sai san pham ==> expected: <> but was: <[TEST] Sản phẩm thanh toán ngân hàng 10.000đ>
```
**AI phân tích:** thẻ sản phẩm có hiệu ứng hiện dần khi cuộn tới; phần tử chưa hiện thì `getText()` của Selenium trả `""`.
**Cách xử lý:** đọc tên/giá bằng `getDomProperty("textContent")`.

## Lỗi 4 – TC22 "Không thấy thông báo Đã cập nhật thông tin tài khoản" → hóa ra là BUG
**Log lỗi (Tomcat)**
```
SEVERE Servlet.service() for servlet [vn.celineclosset.controller.SettingsController] threw exception
[com.microsoft.sqlserver.jdbc.SQLServerException: The type for parameter '@P4' cannot be deduced in this context.]
```
**AI phân tích:** `AccountDAO.updateProfile()` dùng `hinhDaiDien=COALESCE(?, hinhDaiDien)`; khi không chọn ảnh, tham số là `null` nên SQL Server không suy ra được kiểu → HTTP 500. Đây là **bug của web**, không phải lỗi script.
**Cách xử lý:** TC22 thành test bug (assert không lỗi 500 + có thông báo). TC24 chọn file `avatar-test.png` để đi qua bug này và kiểm tra tiếp việc lưu SĐT chứa chữ.

## Lỗi 5 – TC20 lúc Failure lúc "UnhandledAlertException"
**AI phân tích:** script `<script>alert(1)</script>` chạy thật nên Chrome mở hộp thoại; nếu hộp thoại mở đúng lúc Selenium đang chờ trang thì ném `UnhandledAlertException`.
**Cách xử lý:** bắt `UnhandledAlertException` và coi đó là bằng chứng XSS → assert ra Failure với thông báo rõ ràng.

## Lỗi 6 – Không chạy được Chrome trên máy CI cũ (SessionNotCreated)
```
session not created: This version of ChromeDriver only supports Chrome version 147. Current browser version is 158
```
**Cách xử lý:** không cài cứng ChromeDriver; trên GitHub Actions dùng Chrome + Selenium Manager có sẵn của `ubuntu-latest`.
