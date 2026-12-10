# TEST PLAN – WEBSITE CELINE CLOSET

| Mục | Nội dung |
|---|---|
| Dự án | Celine Closet – website thời trang công sở (Java 17, Servlet/JSP, Hibernate/JPA, SQL Server, Tomcat 11) – mã nguồn `DuAnTotNghiep-main` |
| Môn | SOF309 – Kiểm thử nâng cao cùng AI |
| Người thực hiện | ............................ |
| Phiên bản | 2.0 – 10/12/2026 (làm lại theo đúng bản web DuAnTotNghiep-main) |
| Cách tạo | Bản nháp do Gen AI sinh bằng kỹ thuật RAG (xem `MinhChung_AI/01_ThietKeTC_TestPlan.md`), sau đó chỉnh sửa lại theo code thật |

## 1. Mục tiêu
- Kiểm tra các chức năng chính của khách hàng và quản trị chạy đúng business rule: đăng nhập theo 4 vai trò, đăng ký, cài đặt tài khoản, xem/tìm/lọc sản phẩm, giỏ hàng (AJAX), voucher, thanh toán COD, quản trị sản phẩm (CRUD).
- Tự động hóa ở 2 mức: **unit test** cho controller (JUnit 5 + Mockito) và quy tắc nhập liệu (TestNG + DataProvider); **UI test** bằng Selenium WebDriver.
- Tích hợp CI/CD: GitHub Actions tự chạy test khi push/pull request trên SQL Server thật, có nhóm **smoke**, xuất **Extent Report**.

## 2. Phạm vi
**Trong phạm vi**

| Module | Mức unit (UT/NG) | Mức UI (TC) |
|---|---|---|
| Đăng nhập / đăng xuất / phân quyền 4 vai trò | UT01, UT03–UT10 | TC01–TC10, TC58 |
| Đăng ký | UT02, UT11–UT16, NG01–NG03 | TC11–TC20 |
| Cài đặt tài khoản, đổi mật khẩu | UT23–UT26 | TC21–TC26 |
| Sản phẩm, tìm kiếm, lọc danh mục, chi tiết | UT17–UT19 | TC27–TC38 |
| Giỏ hàng, voucher, thanh toán | UT20–UT22 | TC39–TC50 |
| Admin – CRUD sản phẩm | – | TC51–TC57 |
| Mã hóa mật khẩu | UT27–UT29 | – |

**Ngoài phạm vi:** chat hỗ trợ AI (OpenRouter), thanh toán chuyển khoản SePay/VietQR, bản đồ giao hàng, đăng nhập Google, gửi email quên mật khẩu (phụ thuộc dịch vụ bên ngoài, cần khóa API); luồng giao hàng/đổi trả của STAFF, DELIVERY; báo cáo doanh thu; hiệu năng; giao diện mobile. Bảo mật chỉ thử XSS và SQL Injection cơ bản.

## 3. Chiến lược và kỹ thuật thiết kế test case
- **Phân vùng tương đương:** email hợp lệ / sai định dạng / chưa đăng ký; voucher đúng / sai; SĐT đúng / chứa chữ.
- **Giá trị biên:** mật khẩu 7–8 và 32–33 ký tự; SĐT 9–10–11 số; voucher CELINE10 chỉ áp cho đơn từ 500.000đ, giảm tối đa 100.000đ; số lượng từ 1.
- **Bảng quyết định:** đăng nhập theo vai trò CUSTOMER → `/home`, ADMIN → `/admin/dashboard`, STAFF → `/admin/orders`, DELIVERY → `/admin/order-tracking`; quy tắc mật khẩu mạnh (hoa, thường, số, ký tự đặc biệt).
- **Đoán lỗi:** họ tên / tên sản phẩm toàn khoảng trắng, SĐT chứa chữ, `cat=abc`, `id=999999`, chuỗi `<script>`, `' OR '1'='1`, lưu form không chọn ảnh.
- **Chuyển trạng thái:** sản phẩm Hiện → Ẩn → Xóa mềm (trangThai 1 → 0 → 2).

## 4. Môi trường
| Thành phần | Phiên bản |
|---|---|
| Máy cá nhân | Windows, Eclipse, Java 17+, Chrome mới nhất, Tomcat 11, SQL Server |
| CI | GitHub Actions `ubuntu-latest`, Java 17, Tomcat 11.0.30, SQL Server 2022 (service container) |
| Thư viện | JUnit 5.14, TestNG 7.12, Mockito 5.25, Selenium 4.54, ExtentReports 5.1 |
| Dữ liệu | `database/CELINE_CLOSET_DATABASE.sql` (15 tài khoản, 35 sản phẩm, 5 voucher) |

## 5. Tiêu chí
- **Bắt đầu:** web build được, DB đã chạy script, đăng nhập được `customer@demo.vn / Customer@123` và `admin@celineclosset.vn / Admin@123`.
- **Kết thúc:** 100% test case đã chạy; **Error = 0** (không lỗi script); mọi **Failure** đều được xác nhận là bug của web và ghi vào danh sách bug.
- **Tạm dừng:** web không khởi động được, DB không kết nối được (sai mật khẩu `sa`) hoặc thiếu dữ liệu mẫu.

## 6. Nhóm smoke
Các TC quan trọng nhất, chạy nhanh khi tạo pull request:
UT01, UT06, UT07, UT15, UT17, UT22, UT25, UT27, NG01, NG02, TC01, TC02, TC09, TC11, TC28, TC30, TC39, TC48, TC51.
Lệnh: `mvn test -Dgroups=smoke`

## 7. Rủi ro
| Rủi ro | Cách xử lý |
|---|---|
| Test UI phụ thuộc dữ liệu (giỏ hàng, sản phẩm) | Mỗi TC tự đăng nhập, xóa giỏ, tự tạo và tự dọn dữ liệu riêng |
| Giỏ hàng thêm bằng AJAX, thẻ sản phẩm có hiệu ứng hiện dần | Chờ thông báo "Đã thêm sản phẩm vào giỏ hàng." bằng `textContent`; cuộn phần tử ra giữa màn hình trước khi bấm |
| Locator đổi khi sửa giao diện | Locator lấy trực tiếp từ JSP (id, name); kiểm tra thông báo bằng chữ trên trang |
| Lỗi script bị tính là Error | Extension `KiemSoatTest` đổi mọi exception thành Failure có ghi rõ lý do |
| Dữ liệu mẫu hết hạn (voucher hết hạn 31/12/2026) | Ghi chú trong hướng dẫn; chạy lại script DB trước khi demo |
| Máy yếu | Chạy `-Dheadless=true`; chạy riêng TC bằng `CHAY_TC` |

## 8. Kết quả và danh sách bug (10/12/2026)
105 test – 95 Pass – 10 Failure – 0 Error. Bug: TC18/UT16 họ tên toàn khoảng trắng; TC20 XSS họ tên; TC22 lưu cài đặt không ảnh → 500; TC24 SĐT chứa chữ ở cài đặt; TC37/UT19 `cat=abc` → 500; TC38 `id=999999` → 500; TC50 người nhận toàn khoảng trắng; TC57 sản phẩm tên rỗng.

## 9. Sản phẩm bàn giao
Test Plan (file này), bộ test case `TestCase_CELINE.xlsx`, source test (`src/test/java`), workflow `.github/workflows/test.yml`, Extent Report + ảnh chụp, minh chứng AI (`docs/MinhChung_AI`).
