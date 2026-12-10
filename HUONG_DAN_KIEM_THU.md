# HƯỚNG DẪN KIỂM THỬ – CELINE CLOSSET (SOF309 Assignment)

Dự án web **Celine Closset** đã cài sẵn **JUnit 5, TestNG, Mockito, Selenium, ExtentReports** (xem `pom.xml`).
Kết quả chạy đầy đủ ngày 10/12/2026: **93 test, 85 Pass, 8 Failure (bug thật của web), 0 Error**.

## 1. Đối chiếu yêu cầu đề bài
| Yêu cầu | Ở đâu |
|---|---|
| Y1 – Ứng dụng chạy hoàn chỉnh | `src/main` (Servlet/JSP), `database/celine_closset_sqlserver.sql` |
| Y2 – Test Plan + Test Case bằng Gen AI + RAG, có prompt, bản AI, bản sửa | `docs/01_TestPlan.md`, `docs/TestCase_CELINE.xlsx`, `docs/MinhChung_AI/00_…`, `01_…` |
| Y3 – JUnit unit test cho controller | `src/test/java/vn/celineclosset/…` (UT01–UT25 JUnit + Mockito, NG01–NG03 TestNG) |
| Y4 – Selenium đăng ký, đăng nhập, CRUD | `src/test/java/celine/tests/…` (TC01–TC58; CRUD sản phẩm admin: TC51–TC57) |
| Y5 – GitHub + Actions (push/PR, smoke, upload report) | `.github/workflows/test.yml`, `ci/start-web.sh` |
| Y6 – Minh chứng AI 5 giai đoạn | `docs/MinhChung_AI/` (bản Word: `docs/MinhChung_AI.docx`) |

## 2. Cấu trúc phần test
```
src/test/java/
├── vn/celineclosset/controller/AppControllerTest.java   UT01–UT22  unit test doGet/doPost (Mockito, KHÔNG cần web)
├── vn/celineclosset/util/PasswordUtilTest.java          UT23–UT25
├── vn/celineclosset/dao/VoucherTestNG.java              NG01–NG03  TestNG + DataProvider
└── celine/
    ├── base/BaseTest.java        locator + hàm dùng chung + chụp hình + Extent Report + CHAY_TC
    ├── base/KiemSoatTest.java    chọn TC theo CHAY_TC + đổi lỗi script thành Failure (Error = 0)
    └── tests/  LoginTest (TC01–10), RegisterTest (TC11–20), SettingsTest (TC21–26),
                ProductTest (TC27–38), CartCheckoutTest (TC39–50), AdminProductTest (TC51–58)
testng.xml                         chạy riêng TestNG (nếu cài plugin TestNG cho Eclipse)
```

## 3. Chạy trong Eclipse
1. `File → Import → Maven → Existing Maven Projects` → chọn thư mục dự án. Nếu có X đỏ: `Alt + F5` → Force Update.
2. **Unit test (không cần mở web):** chuột phải package `vn.celineclosset` → `Run As → JUnit Test`.
3. **Selenium:** chạy web trên Tomcat như bình thường (`http://localhost:8080/Celine%20Closet/home`), rồi chuột phải package `celine.tests` → `Run As → JUnit Test`.
   Địa chỉ khác thì sửa `URL` trong `BaseTest.java` hoặc thêm VM argument `-Dbase.url=http://localhost:8080/TenKhac/`.
4. **Chạy TC thầy chỉ định:** mở `BaseTest.java`, sửa `CHAY_TC = "TC02, UT05, TC51";` → Ctrl+S → chuột phải `src/test/java` → `Run As → JUnit Test`. TC không được chọn hiện **Skipped**. Để `""` = chạy tất cả.
5. Máy yếu: thêm VM argument `-Dheadless=true` để Chrome chạy ẩn (vẫn chụp ảnh).
6. Xong → chuột phải project → Refresh: `reports/ExtentReport.html` (mở bằng Chrome) và `screenshots/`.

## 4. Chạy bằng Maven (giống CI)
```
mvn test -Dgroups=unit            # chỉ unit test (không cần web)
mvn test -Dgroups=smoke           # nhóm smoke (JUnit @Tag("smoke") + TestNG groups="smoke")
mvn test -Dtc=TC02,UT05           # chạy đúng mã TC
mvn test -Dheadless=true          # tất cả
```

## 5. Failure ≥ 1, Error = 0
- **Failure** = `assert` sai → bug của web. **Error** = script gặp exception.
- `KiemSoatTest` đổi mọi exception thành Failure kèm dòng `Khong thuc hien duoc buoc kiem thu: <loại lỗi>` → **Error luôn = 0**. Nếu thấy nhiều dòng này thì là lỗi môi trường (web chưa chạy, sai URL, thiếu dữ liệu mẫu), không phải bug.
- 8 Failure là bug thật: TC18/UT08 (họ tên toàn khoảng trắng), TC19 (SĐT chứa chữ), TC20 (XSS), TC37/UT19 (`id=abc` → 500), TC50 (SĐT đặt hàng chứa chữ), TC57 (tên sản phẩm rỗng).

## 6. GitHub Actions
- Push vào `main` → chạy tất cả; Pull request → chạy nhóm smoke; tab **Actions → Run workflow** → chọn `all`/`smoke` hoặc nhập mã TC.
- Máy CI tự dựng web bằng `ci/start-web.sh` (Tomcat 11 + H2 chế độ SQL Server, dữ liệu từ `ci/h2-schema.sql`).
- Báo cáo: mở lần chạy → mục **Artifacts** → tải `extent-report` (Extent Report + ảnh) và `surefire-report`.

## 7. Lưu ý dữ liệu
Test tạo dữ liệu thật trong DB: tài khoản `auto…@test.vn`, vài đơn hàng của `customer@demo.vn`; sản phẩm `AUTO SP …` được tự xóa mềm sau mỗi test admin. TC22 sửa địa chỉ mặc định của khách demo.
