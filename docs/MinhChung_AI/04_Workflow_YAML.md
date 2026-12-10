# Giai đoạn 4 – Viết workflow GitHub Actions (Gen AI)

## Prompt
```
Viết file GitHub Actions cho project Maven (Java 17) có JUnit 5 + TestNG + Selenium.
Web là Servlet/JSP chạy Tomcat 11, database SQL Server (script database/CELINE_CLOSET_DATABASE.sql).
Yêu cầu: chạy khi push và pull request vào main; PR chỉ chạy nhóm smoke; có nút chạy tay chọn nhóm
hoặc nhập mã TC; upload Extent Report + ảnh chụp lên Artifacts; Failure không làm dừng pipeline
nhưng Error (lỗi script) thì phải báo đỏ.
```

## Bản AI sinh (trích) và chỗ em sửa
| Chỗ | AI sinh | Em sửa | Lý do |
|---|---|---|---|
| Database | Dùng H2 chế độ MSSQL cho nhẹ (bản trước) | **SQL Server 2022 thật** bằng `services: mssql` | Bản web mới dùng Hibernate + câu lệnh T-SQL (`TOP`, `ISNULL`, `SYSDATETIME`, stored procedure) – H2 không chạy được hết |
| Tạo DB | `sqlcmd` cài trên máy runner | `docker exec <container> /opt/mssql-tools18/bin/sqlcmd -C -I` | Runner chưa chắc có sqlcmd; `-I` bật QUOTED_IDENTIFIER, thiếu thì tạo index lọc bị lỗi `Msg 1934` |
| Context root | `/Celine%20Closet/` | `/celine-closset-web/` | Theo `.settings/org.eclipse.wst.common.component` của bản mới |
| Kết quả test | `mvn test` (fail là dừng) | `-Dmaven.test.failure.ignore=true` + bước "Kiểm tra Error = 0" | Failure là bug cần có, vẫn phải upload báo cáo |
| Nhóm test | Không có | Bước "Chọn nhóm test": PR → smoke, push → all, chạy tay → chọn | Yêu cầu đề |
| Log | Chỉ in khi fail | Luôn in log Tomcat | Bug 500 không làm job đỏ nên vẫn cần log để xem nguyên nhân |

## Kết quả
Lần chạy cuối trên GitHub Actions: 105 test, 95 Pass, 10 Failure, 0 Error; artifact `extent-report` và `surefire-report`.
