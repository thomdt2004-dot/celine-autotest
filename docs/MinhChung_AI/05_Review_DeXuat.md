# Giai đoạn 5 – Tối ưu & Review (AI review code và đề xuất cải tiến)

## Prompt
```
Review bộ test sau (BaseTest.java, các lớp *Test, ControllerTestBase, ValidationTestNG, pom.xml, test.yml)
với vai trò Senior Automation Engineer. Chỉ ra: test phụ thuộc nhau, chờ đợi (wait) sai cách,
locator dễ vỡ, code lặp, rủi ro khi chạy trên CI. Đề xuất cải tiến theo mức ưu tiên.
```

## Danh sách đề xuất của AI và quyết định của em
| # | Đề xuất của AI | Quyết định | Lý do |
|---|---|---|---|
| 1 | Bỏ `Thread.sleep`, dùng `WebDriverWait` | ✅ Làm | `click()` chờ trang cũ "stale" rồi chờ `readyState=complete`; AJAX thì chờ thông báo |
| 2 | Không bám class CSS khi kiểm tra thông báo | ✅ Làm | Dùng `pageHas(text)` |
| 3 | Mỗi test tự tạo/dọn dữ liệu | ✅ Làm | `loginWithEmptyCart()`, `AdminProductTest.donDep()`, TC24 tự trả lại SĐT |
| 4 | Gom nhóm test bằng tag | ✅ Làm | `@Tag("ui")`, `@Tag("unit")`, `@Tag("smoke")`, TestNG `groups` |
| 5 | ControllerTestBase dùng chung cho mọi controller | ✅ Làm | Tự mock mọi DAO/Service bằng reflection, thêm controller mới chỉ cần 1 dòng `createController()` |
| 6 | Không đưa mật khẩu SMTP, khóa SePay lên GitHub | ✅ Làm | Đã xóa giá trị trong `app.properties`; mật khẩu SQL Server CI chỉ là mật khẩu tạm của container |
| 7 | Tách thành nhiều lớp Page Object | ❌ Không làm | Thầy yêu cầu code ngắn; BaseTest đã gom locator + hàm nghiệp vụ |
| 8 | Chạy song song (parallel) | ❌ Không làm | Máy yếu; các test dùng chung `customer@demo.vn` nên chạy song song sẽ đụng giỏ hàng |
| 9 | Đọc dữ liệu test từ file Excel/CSV | ⚠️ Một phần | Dùng TestNG `@DataProvider` cho NG01/NG02; Selenium giữ dữ liệu trong code cho dễ đọc |

## Kết quả sau tối ưu
- 105 test, 0 Error; thời gian chạy cả bộ trên CI khoảng 5–6 phút.
- 10 Failure đều là bug thật, có ảnh chụp `_FAIL.png` và log Tomcat làm bằng chứng.
