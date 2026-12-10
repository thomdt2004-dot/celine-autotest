# Giai đoạn 4 – Viết GitHub Actions workflow (AI sinh + giải thích)

**File:** `.github/workflows/test.yml`

## Prompt
```
Viết GitHub Actions workflow cho dự án Maven Java 17 (web Servlet/JSP chạy Tomcat 11) có test JUnit 5,
TestNG, Selenium. Yêu cầu: tự chạy khi push và pull request vào main; hỗ trợ chạy nhóm smoke
(JUnit @Tag("smoke"), TestNG groups="smoke"); upload Extent Report và ảnh chụp lên Artifacts.
Selenium cần web đang chạy. Giải thích từng bước bằng tiếng Việt.
```

## Giải thích từng bước
| Bước | Làm gì | Tại sao |
|---|---|---|
| `on: push / pull_request` | Tự chạy khi push hoặc tạo PR vào `main` | Yêu cầu Y5 |
| `workflow_dispatch` | Nút **Run workflow** trên tab Actions, chọn `all`/`smoke` hoặc nhập mã TC | Chạy tay theo chỉ định |
| `actions/checkout` | Lấy code về máy ảo Ubuntu | |
| `actions/setup-java` + `cache: maven` | Cài Java 17, lưu cache thư viện | Lần sau chạy nhanh hơn |
| Chọn nhóm test | PR → `smoke`; push → tất cả | PR cần phản hồi nhanh |
| `ci/start-web.sh` | Tải Tomcat 11 + H2, tạo DB từ script SQL, build war, deploy, chờ web lên | Selenium cần web thật |
| `mvn test -Dheadless=true -Dgroups=...` | Chạy JUnit + TestNG + Selenium (Chrome có sẵn trên runner, chạy ẩn) | `testng-engine` cho TestNG chạy chung, group TestNG được hiểu như tag JUnit |
| `-Dmaven.test.failure.ignore=true` | Failure (bug web) không dừng pipeline | Vẫn upload báo cáo |
| Tổng kết | Ghi bảng Tests/Pass/Failures/Errors vào trang Summary | Xem nhanh |
| Kiểm tra Error = 0 | Nếu có Error → job đỏ | Bám yêu cầu thầy |
| `upload-artifact` | Upload `reports/`, `screenshots/`, `target/surefire-reports/` | Tải Extent Report về xem |

## Chỗ AI sinh sai và em sửa
- AI ban đầu dùng service container **SQL Server** (`mcr.microsoft.com/mssql/server`) → nặng (~1.5 GB), phải chờ lâu và cần `sqlcmd`. Em đổi sang **H2 chế độ MSSQL**, đã chạy thử thành công trên chính mã nguồn.
- AI để `mvn test` thường → có Failure là job dừng, không upload báo cáo. Em thêm `failure.ignore` + `if: always()`.
