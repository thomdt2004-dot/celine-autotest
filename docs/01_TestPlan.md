# TEST PLAN – WEBSITE CELINE CLOSSET

| Mục | Nội dung |
|---|---|
| Dự án | Celine Closset – website bán quần áo (Servlet/JSP, Tomcat 11, SQL Server) |
| Môn | SOF309 – Kiểm thử nâng cao cùng AI |
| Người thực hiện | ............................ |
| Phiên bản | 1.0 – 10/12/2026 |
| Cách tạo | Bản nháp do Gen AI sinh bằng kỹ thuật RAG (xem `MinhChung_AI/01_ThietKeTC_TestPlan.md`), sau đó chỉnh sửa lại |

## 1. Mục tiêu
- Kiểm tra các chức năng chính chạy đúng business rule: đăng nhập, đăng ký, cài đặt tài khoản, xem/tìm sản phẩm, giỏ hàng, voucher, đặt hàng, quản trị sản phẩm (CRUD).
- Tự động hóa kiểm thử ở 2 mức: **unit test** cho controller (JUnit 5 + Mockito, TestNG) và **UI test** (Selenium WebDriver).
- Tích hợp CI/CD: GitHub Actions tự chạy test khi push/pull request, có nhóm **smoke**, xuất **Extent Report**.

## 2. Phạm vi
**Trong phạm vi**

| Module | Mức unit (UT/NG) | Mức UI (TC) |
|---|---|---|
| Đăng nhập / đăng xuất / phân quyền | UT01–UT05, UT09–UT12 | TC01–TC10, TC58 |
| Đăng ký | UT06–UT08 | TC11–TC20 |
| Cài đặt tài khoản, đổi mật khẩu | UT17, UT18, UT23–UT25 | TC21–TC26 |
| Sản phẩm, tìm kiếm, danh mục, chi tiết | UT19, UT20 | TC27–TC38 |
| Giỏ hàng, voucher, đặt hàng | UT13–UT16, NG01–NG03 | TC39–TC50 |
| Admin – CRUD sản phẩm | UT21, UT22 | TC51–TC57 |

**Ngoài phạm vi:** báo cáo doanh thu, upload ảnh, hiệu năng (performance), bảo mật chuyên sâu (chỉ thử XSS và SQL Injection cơ bản), giao diện mobile.

## 3. Chiến lược và kỹ thuật thiết kế test case
- **Phân vùng tương đương (Equivalence Partitioning):** email hợp lệ / sai định dạng / chưa đăng ký; voucher đúng / sai / bỏ trống.
- **Giá trị biên (Boundary Value):** mật khẩu 5–6 ký tự; SĐT 10 số; voucher CELINE10 giảm tối đa 100.000đ (tổng 1.000.000đ là biên); voucher không giảm quá tổng tiền.
- **Bảng quyết định (Decision Table):** đăng nhập theo vai trò CUSTOMER / STAFF / ADMIN → trang đích; quyền xem doanh thu chỉ ADMIN.
- **Đoán lỗi (Error Guessing):** họ tên toàn khoảng trắng, SĐT chứa chữ, `id=abc`, chuỗi `<script>`, `' OR '1'='1`.
- **Kiểm thử chuyển trạng thái:** sản phẩm Hiện → Ẩn → Xóa mềm.

## 4. Môi trường
| Thành phần | Phiên bản |
|---|---|
| Máy cá nhân | Windows 11, Eclipse, Java 17+, Chrome mới nhất, Tomcat 11, SQL Server |
| CI | GitHub Actions `ubuntu-latest`, Java 17, Tomcat 11 + H2 (chế độ MSSQL) |
| Thư viện | JUnit 5.14, TestNG 7.12, Mockito 5, Selenium 4.54, ExtentReports 5.1 |

## 5. Tiêu chí
- **Bắt đầu:** web build được, dữ liệu mẫu đã nạp (`customer@demo.vn`, `admin@celineclosset.vn`, sản phẩm mã 1–3).
- **Kết thúc:** 100% test case đã chạy; **Error = 0** (không lỗi script); mọi **Failure** đều được xác nhận là bug của web và ghi vào danh sách bug.
- **Tạm dừng:** web không khởi động được hoặc DB không có dữ liệu mẫu.

## 6. Nhóm smoke
Các TC quan trọng nhất, chạy nhanh khi tạo pull request:
UT01, UT02, UT03, UT07, UT09, UT16, UT23, NG01, TC01, TC02, TC09, TC11, TC28, TC30, TC39, TC48, TC51.
Lệnh: `mvn test -Dgroups=smoke`

## 7. Rủi ro
| Rủi ro | Cách xử lý |
|---|---|
| Test UI phụ thuộc dữ liệu (giỏ hàng, sản phẩm) | Mỗi TC tự đăng nhập, xóa giỏ, tự tạo và tự dọn dữ liệu riêng |
| Locator đổi khi sửa giao diện | Locator lấy trực tiếp từ JSP; kiểm tra thông báo bằng chữ trên trang thay vì class CSS |
| Lỗi script bị tính là Error | Extension `KiemSoatTest` đổi mọi exception thành Failure có ghi rõ lý do |
| Máy yếu | Chạy `-Dheadless=true`; chạy riêng TC bằng `CHAY_TC` |

## 8. Sản phẩm bàn giao
Test Plan (file này), bộ test case `TestCase_CELINE.xlsx`, source test (`src/test/java`), workflow `.github/workflows/test.yml`, Extent Report + ảnh chụp, minh chứng AI (`docs/MinhChung_AI`).
