# HƯỚNG DẪN KIỂM THỬ – CELINE CLOSET (SOF309 Assignment)

Web được kiểm thử: bản **DuAnTotNghiep-main** (Java 17, Servlet 6.1, JSP/JSTL, Hibernate/JPA, SQL Server, Tomcat 11).
Phần test đã gắn vào chính project: **JUnit 5, TestNG, Mockito, Selenium, ExtentReports** (xem `pom.xml`).

Kết quả chạy đầy đủ trên GitHub Actions (SQL Server 2022 thật) ngày 10/12/2026:
**105 test – 95 Pass – 10 Failure (bug thật của web) – 0 Error.**
(105 = 58 TC Selenium + 29 UT JUnit + 18 lượt TestNG, vì NG01/NG02 dùng DataProvider chạy 8 và 9 bộ dữ liệu.)

## 1. Đối chiếu yêu cầu đề bài
| Yêu cầu | Ở đâu |
|---|---|
| Y1 – Ứng dụng chạy hoàn chỉnh | `src/main` (web), `database/CELINE_CLOSET_DATABASE.sql` |
| Y2 – Test Plan + Test Case bằng Gen AI + RAG, có prompt, bản AI, bản sửa | `docs/01_TestPlan.md` (+ .docx), `docs/TestCase_CELINE.xlsx`, `docs/MinhChung_AI/00_…`, `01_…` |
| Y3 – JUnit unit test cho controller | `src/test/java/vn/celineclosset/…` (UT01–UT29 JUnit + Mockito, NG01–NG03 TestNG) |
| Y4 – Selenium đăng ký, đăng nhập, CRUD | `src/test/java/celine/tests/…` (TC01–TC58; CRUD sản phẩm admin: TC51–TC57) |
| Y5 – GitHub + Actions (push/PR, smoke, upload report) | `.github/workflows/test.yml`, `ci/start-web.sh` |
| Y6 – Minh chứng AI 5 giai đoạn | `docs/MinhChung_AI/` (bản Word: `docs/MinhChung_AI.docx`) |

## 2. Cấu trúc phần test
```
src/test/java/
├── vn/celineclosset/controller/
│   ├── ControllerTestBase.java        giả lập request/response/session, tự thay mọi DAO bằng mock
│   ├── AuthControllerTest.java        UT01–UT16  /login, /register, /logout
│   ├── ShopControllerTest.java        UT17–UT22  /product-detail, /products, /cart
│   └── SettingsControllerTest.java    UT23–UT26  /settings (đổi mật khẩu, email)
├── vn/celineclosset/util/PasswordUtilTest.java     UT27–UT29
├── vn/celineclosset/util/ValidationTestNG.java     NG01–NG03  TestNG + DataProvider
└── celine/
    ├── base/BaseTest.java        locator + hàm dùng chung + chụp hình + Extent Report + CHAY_TC
    ├── base/KiemSoatTest.java    chọn TC theo CHAY_TC + đổi lỗi script thành Failure (Error = 0)
    └── tests/  LoginTest (TC01–10), RegisterTest (TC11–20), SettingsTest (TC21–26),
                ProductTest (TC27–38), CartCheckoutTest (TC39–50), AdminProductTest (TC51–58)
src/test/resources/avatar-test.png     ảnh nhỏ dùng cho TC24 (chọn ảnh đại diện)
testng.xml                             chạy riêng TestNG (nếu cài plugin TestNG cho Eclipse)
```

## 3. Chuẩn bị web trên máy (Eclipse + Tomcat 11 + SQL Server)
1. Mở SSMS, chạy **một lần** file `database/CELINE_CLOSET_DATABASE.sql` (tạo lại DB `CelineClossetDB` + dữ liệu mẫu).
2. Mật khẩu SQL Server: sửa `jakarta.persistence.jdbc.password` trong `src/main/resources/META-INF/persistence.xml`
   (hoặc thêm VM argument cho Tomcat: `-DDB_PASSWORD=mat_khau_cua_sep`). Lỗi *Login failed for user 'sa'* là do sai mật khẩu ở đây.
3. Chạy web trên Tomcat 11 trong Eclipse → mở `http://localhost:8080/celine-closset-web/home`.
4. Tài khoản mẫu: khách `customer@demo.vn / Customer@123`, admin `admin@celineclosset.vn / Admin@123`.
5. `app.properties` trong repo đã **xóa mật khẩu SMTP và khóa SePay** (không cần cho test). Chức năng gửi mail quên mật khẩu cần điền lại nếu muốn dùng.

## 4. Chạy test trong Eclipse
1. `File → Import → Maven → Existing Maven Projects` → chọn thư mục dự án. Nếu có X đỏ: `Alt + F5` → Force Update.
2. **Unit test (không cần mở web):** chuột phải package `vn.celineclosset` → `Run As → JUnit Test`.
3. **Selenium:** bật web trên Tomcat, rồi chuột phải package `celine.tests` → `Run As → JUnit Test`.
   Web ở địa chỉ khác thì sửa `URL` trong `BaseTest.java` hoặc thêm VM argument `-Dbase.url=http://localhost:8080/TenKhac/`.
4. **Chạy TC thầy chỉ định:** mở `BaseTest.java`, sửa `CHAY_TC = "TC02, UT05, TC51";` → Ctrl+S → chuột phải `src/test/java` → `Run As → JUnit Test`. Gõ `TC2` hay `TC02` đều được. TC không được chọn sẽ **không chạy và không có trong báo cáo** (Console, Extent, ảnh chụp); TestNG (NG01–NG03) cũng theo `CHAY_TC`. Để `""` = chạy tất cả.
5. Máy yếu: thêm VM argument `-Dheadless=true` để Chrome chạy ẩn (vẫn chụp ảnh).
   Khi chạy có giao diện, Chrome tự phóng to cửa sổ, thu nhỏ nội dung còn 80% cho thấy trọn trang (`-Dzoom=0.9` để to hơn) và cuộn tới ô đang nhập.
   Muốn xem chậm từng bước để demo: `-DstepDelayMs=500` (nghỉ 0,5 giây sau mỗi bước).
6. Xong → chuột phải project → Refresh: `reports/ExtentReport.html` (mở bằng Chrome) và ảnh chụp chia 2 folder:
   `screenshots/pass/` (TC đạt, tên `..._PASS.png`) và `screenshots/fail/` (TC phát hiện bug, tên `..._FAIL.png`).
7. **Báo cáo ra Console:** mỗi test in 1 dòng `[PASS]` / `[FAIL] … -> lý do`, cuối cùng in **1 dòng** `TONG KET: … | Pass … | Fail …` cho cả lần chạy (chỉ tính test được chọn) và danh sách bug.

## 5. Chạy bằng Maven (giống CI)
```
mvn test -Dgroups=unit            # chỉ unit test (không cần web)
mvn test -Dgroups=smoke           # nhóm smoke (JUnit @Tag("smoke") + TestNG groups="smoke")
mvn test -Dtc=TC02,UT05           # chạy đúng mã TC
mvn test -Dheadless=true          # tất cả
mvn verify -Pui -DbaseUrl=http://localhost:8080/celine-closset-web/ -DstepDelayMs=500   # chỉ Selenium, chạy chậm để xem
mvn test -Punit                   # chỉ unit test (giống -Dgroups=unit)
```
**Trong Eclipse (Run As → Maven build… → ô Goals, KHÔNG gõ chữ `mvn`):**
`verify -Pui -DbaseUrl=http://localhost:8080/celine-closset-web/ -DstepDelayMs=500`
(Không cần `-Dtestng.suite=…`: phần Selenium viết bằng JUnit 5, dự án không có file `testng-frontend.xml`.)

## 6. Failure ≥ 1, Error = 0
- **Failure** = `assert` sai → bug của web. **Error** = script gặp exception.
- `KiemSoatTest` đổi mọi exception thành Failure kèm dòng `Khong thuc hien duoc buoc kiem thu: <loại lỗi>` → **Error luôn = 0**. Nếu thấy nhiều dòng này thì là lỗi môi trường (web chưa chạy, sai URL, sai mật khẩu DB), không phải bug.
- 10 Failure là bug thật (chi tiết trong cột *Kết quả thực tế* của file Excel):

| Mã | Bug |
|---|---|
| TC18, UT16 | Đăng ký với họ tên toàn khoảng trắng vẫn thành công |
| TC20 | XSS: họ tên `<script>` chạy trên header (`header.jsp` không escape `hoTen`) |
| TC22 | Lưu cài đặt mà không chọn ảnh đại diện → HTTP 500 (`COALESCE(?, hinhDaiDien)` với tham số null) |
| TC24 | Cài đặt lưu số điện thoại `abcdefghij` (không kiểm tra định dạng) |
| TC37, UT19 | `/products?cat=abc` → HTTP 500 (NumberFormatException) |
| TC38 | `/product-detail?id=999999` → HTTP 500 (lỗi khóa ngoại khi tự tạo đánh giá mẫu) thay vì "Không tìm thấy sản phẩm." |
| TC50 | Đặt hàng với họ tên người nhận toàn khoảng trắng vẫn thành công |
| TC57 | Admin lưu được sản phẩm tên toàn khoảng trắng |

## 7. GitHub Actions
- Push vào `main` → chạy tất cả; Pull request → chạy nhóm smoke; tab **Actions → Run workflow** → chọn `all`/`smoke` hoặc nhập mã TC.
- Máy CI dựng **SQL Server 2022 thật** (service container), chạy `database/CELINE_CLOSET_DATABASE.sql`, rồi `ci/start-web.sh` build war và chạy Tomcat 11.
- Báo cáo: tab Summary có bảng tổng kết; log bước "Chay test" có từng dòng `[PASS]`/`[FAIL]`; mục **Artifacts** → tải `extent-report` (Extent Report + ảnh) và `surefire-report`.

## 8. Lưu ý dữ liệu
- Test tạo dữ liệu thật trong DB: tài khoản `auto…@test.vn`, vài đơn hàng của `customer@demo.vn`; sản phẩm `AUTO SP …` được tự xóa mềm sau mỗi test admin. TC24 đổi SĐT rồi tự trả lại.
- Muốn làm sạch: chạy lại `database/CELINE_CLOSET_DATABASE.sql`.
- Voucher mẫu `CELINE10` hết hạn **31/12/2026** (theo dữ liệu mẫu). Sau ngày này TC46 sẽ fail, cần sửa `ngayKetThuc` trong DB.
