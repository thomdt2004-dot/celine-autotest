# Giai đoạn 5 – Tối ưu & Review (AI review code và đề xuất cải tiến)

## Prompt
```
Review bộ test sau (BaseTest.java, các lớp *Test, AppControllerTest, VoucherTestNG, pom.xml, test.yml)
với vai trò Senior Automation Engineer. Chỉ ra: test phụ thuộc nhau, chờ đợi (wait) sai cách,
locator dễ vỡ, code lặp, rủi ro khi chạy trên CI. Đề xuất cải tiến theo mức ưu tiên.
```

## Danh sách đề xuất của AI và quyết định của em
| # | Đề xuất của AI | Quyết định | Lý do |
|---|---|---|---|
| 1 | Bỏ `Thread.sleep`, dùng `WebDriverWait` | ✅ Làm | `click()` chờ trang cũ "stale" rồi chờ `readyState=complete` |
| 2 | Không bám class CSS khi kiểm tra thông báo | ✅ Làm | Dùng `pageHas(text)`; sửa lỗi 33 Error |
| 3 | Mỗi test tự tạo/dọn dữ liệu | ✅ Làm | `loginWithEmptyCart()`, `AdminProductTest.donDep()` |
| 4 | Gom các nhóm test bằng tag | ✅ Làm | `@Tag("ui")`, `@Tag("unit")`, `@Tag("smoke")`, TestNG `groups` |
| 5 | Tách thành nhiều lớp Page Object (LoginPage, CartPage...) | ❌ Không làm | Dự án nhỏ, thầy yêu cầu code ngắn; BaseTest đã gom locator + hàm nghiệp vụ |
| 6 | Đọc tài khoản test từ file `.properties` | ⚠️ Một phần | Cho đổi bằng `-Dbase.url`, `-Dcustomer.email`; giữ giá trị mặc định trong code cho dễ chạy |
| 7 | Chạy song song (parallel) cho nhanh | ❌ Không làm | Máy yếu; các test dùng chung tài khoản `customer@demo.vn` nên chạy song song sẽ đụng giỏ hàng |
| 8 | Dùng SQL Server thật trong CI | ❌ Không làm | Nặng; H2 chế độ MSSQL chạy đúng toàn bộ test |
| 9 | Thêm unit test controller bằng Mockito để không cần mở web | ✅ Làm | 25 UT chạy < 2 giây, tìm thêm 2 bug ở mức code |
| 10 | Viết `@AfterEach` đổi exception thành Failure có thể che lỗi script | ⚠️ Chấp nhận rủi ro | Thầy yêu cầu Error = 0; thông báo Failure luôn ghi "Khong thuc hien duoc buoc kiem thu: <loại lỗi>" nên vẫn phân biệt được |

## Danh sách bug tìm được (Failure)
| Mã | Bug | Nguyên nhân trong code |
|---|---|---|
| TC18, UT08 | Đăng ký được với họ tên toàn khoảng trắng | `register` không `trim()`/kiểm tra rỗng |
| TC19 | Đăng ký được với SĐT chứa chữ | Ô SĐT không có `pattern`, server không kiểm tra |
| TC20 | XSS: họ tên chứa script chạy trên header | `header.jsp` in `${auth.hoTen}` không escape |
| TC37, UT19 | `product-detail?id=abc` → HTTP 500 | `Integer.parseInt` không bắt `NumberFormatException` |
| TC50 | Đặt hàng được với SĐT chứa chữ | `checkout` không kiểm tra SĐT |
| TC57 | Admin lưu được sản phẩm tên toàn khoảng trắng | `ProductDAO.saveProduct` trim tên nhưng không chặn rỗng |
