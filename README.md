# Celine Closset Web - bản cấu trúc lại sạch

Project đã được làm lại theo mô hình Servlet/JSP + DAO, tách rõ package và không còn package `config` cũ.

## Cấu trúc chính

```text
src/main/java/vn/celineclosset/
├── controller/
│   └── AppController.java
├── dao/
│   ├── CrudDAO.java
│   ├── AccountDAO.java
│   ├── ProductDAO.java
│   ├── CategoryDAO.java
│   ├── CartDAO.java
│   ├── OrderDAO.java
│   └── DashboardDAO.java
├── filter/
│   └── EncodingFilter.java
├── model/
│   ├── Account.java
│   ├── Category.java
│   ├── Product.java
│   └── Order.java
└── util/
    ├── DBUtil.java
    └── PasswordUtil.java
```

## Nguyên tắc tổ chức

- `util.DBUtil`: chỉ phụ trách kết nối SQL Server.
- `dao.CrudDAO`: lớp DAO nền, chứa hàm dùng chung cho CRUD như `query`, `queryOne`, `executeUpdate`, `insertAndReturnId`.
- Các DAO nghiệp vụ kế thừa `CrudDAO`:
  - `AccountDAO`: đăng nhập, đăng ký, nhân viên, khách hàng.
  - `ProductDAO`: sản phẩm.
  - `CategoryDAO`: danh mục.
  - `CartDAO`: giỏ hàng người dùng và quản lý giỏ hàng Admin.
  - `OrderDAO`: đơn hàng, theo dõi đơn hàng, chi tiết đơn hàng.
  - `DashboardDAO`: thống kê Admin.
- Không còn `vn.celineclosset.config.DBConnection`.
- Không còn `ShopDAO` gom tất cả chức năng vào một file lớn.

## Cấu hình database

Mặc định project dùng:

```text
DB_URL=jdbc:sqlserver://localhost:1433;databaseName=CelineClossetDB;encrypt=true;trustServerCertificate=true;
DB_USER=sa
DB_PASSWORD=
```

Có thể đổi bằng biến môi trường hoặc VM arguments trong Eclipse/Tomcat:

```text
-DDB_URL=jdbc:sqlserver://localhost:1433;databaseName=CelineClossetDB;encrypt=true;trustServerCertificate=true;
-DDB_USER=sa
-DDB_PASSWORD=mat_khau_cua_ban
```

## Chức năng Admin đã có

- Quản lý sản phẩm.
- Quản lý danh mục.
- Quản lý đơn hàng.
- Theo dõi trạng thái đơn hàng.
- Quản lý khách hàng.
- Quản lý giỏ hàng.
- Quản lý tài khoản nhân viên.
- Dashboard thống kê.

## Tài khoản mẫu

Sau khi chạy file `database/celine_closset_sqlserver.sql`:

```text
Admin: admin@celineclosset.vn / admin123
Staff: staff@celineclosset.vn / staff123
Customer: customer@demo.vn / 123456
```

## Cập nhật Admin sản phẩm

Bản này đã sửa lại trang `/admin/products`:

- Nút **Sửa** sẽ nạp đúng dữ liệu sản phẩm có sẵn lên form.
- Nút **Ẩn/Hiện** đổi trực tiếp trạng thái `SAN_PHAM.trangThai`.
- Phần hình ảnh dùng `<input type="file">`, admin có thể chọn ảnh từ máy tính.
- Ảnh upload được lưu vào `assets/uploads/products/` và đường dẫn được ghi vào cột `hinhAnh`.
- Khi sửa sản phẩm, nếu không chọn ảnh mới thì hệ thống giữ ảnh cũ.
- Phần **Loại sản phẩm** đổi từ combobox sang ô nhập tự do. Nếu admin nhập loại sản phẩm chưa có, hệ thống tự tạo mới trong bảng `DANH_MUC`.

## Cập nhật Admin - xóa và sửa danh mục/sản phẩm

- Trang `admin/products` có thêm nút **Xóa** cạnh **Sửa** và **Ẩn/Hiện**.
- Xóa sản phẩm dùng cơ chế xóa mềm: cập nhật `SAN_PHAM.trangThai = 2`, sản phẩm sẽ biến mất khỏi trang quản lý và website nhưng không làm lỗi lịch sử đơn hàng/giỏ hàng.
- Trang `admin/categories` đã sửa lại giống trang quản lý sản phẩm:
  - Bấm **Sửa** mở `admin/categories?edit=<maDM>` và đổ dữ liệu lên form.
  - Có nút **Ẩn/Hiện**.
  - Có nút **Xóa**.
- Xóa danh mục dùng cơ chế xóa mềm: cập nhật `DANH_MUC.trangThai = 2`, danh mục sẽ biến mất khỏi danh sách nhưng không làm lỗi dữ liệu sản phẩm/đơn hàng đang tham chiếu.

## Cập nhật quản lý đơn hàng

Trang `/admin/orders` đã được chỉnh lại theo nghiệp vụ quản lý đơn hàng:

- Kiểm tra khách đã chuyển khoản / đã thanh toán hay chưa.
- Lọc đơn theo tình trạng đơn và tình trạng thanh toán.
- Cập nhật trạng thái thanh toán: chờ kiểm tra, đã thanh toán, thanh toán lỗi, đã hủy.
- Ghi nhận báo cáo lỗi cho đơn hàng.
- Hủy đơn và lưu lý do hủy vào ghi chú đơn hàng.
- Trang `/admin/order-tracking` vẫn dùng để theo dõi tiến trình giao hàng riêng.

## Cập nhật báo cáo doanh thu

Thêm trang `/admin/revenue` dành riêng cho tài khoản có vai trò `ADMIN`:

- Lọc báo cáo theo khoảng ngày.
- Xem doanh thu đã thanh toán, tiền chờ kiểm tra, đơn đã thanh toán, tổng đơn, đơn hủy, đơn báo lỗi.
- Xem doanh thu theo ngày.
- Xem doanh thu theo loại sản phẩm.
- Xem top sản phẩm bán chạy.
- Xem thống kê theo trạng thái thanh toán và trạng thái đơn hàng.
- Xem danh sách đơn gần đây để mở nhanh sang trang xử lý đơn.

Doanh thu chính được tính từ các đơn có `THANH_TOAN.trangThai = 'PAID'` và đơn hàng chưa bị hủy.


## Cập nhật ClickableCategory
- Cột Danh mục trong quản lý sản phẩm có thể bấm vào để mở nhanh trang sửa danh mục.
- Báo cáo doanh thu có link danh mục và link sản phẩm.
- Chi tiết đơn hàng, theo dõi đơn hàng và chi tiết giỏ hàng có thêm cột Danh mục để admin bấm vào.


## Lưu ý tài khoản khách hàng demo
Nếu bạn đã tạo database từ bản cũ và đăng nhập `customer@demo.vn / 123456` không được, hãy chạy thêm file:

```sql
/database/fix_customer_login.sql
```

File này cập nhật lại mật khẩu khách hàng demo về `123456`.

## Bản sửa CustomerFeatures

Đã chỉnh phần khách hàng:

- Bỏ thanh "Miễn phí vận chuyển mọi đơn hàng" khỏi header chung.
- Giỏ hàng đổi sang icon 🛒 và hiển thị số lượng sản phẩm trong giỏ.
- Trang giỏ hàng có nút cộng/trừ số lượng, nút bỏ sản phẩm khỏi giỏ.
- Cho khách hàng chọn một hoặc nhiều sản phẩm trong giỏ trước khi thanh toán.
- Thêm ô nhập voucher ở giỏ hàng và trang thanh toán.
- Voucher mẫu đang hỗ trợ trong code: `CELINE10`, `FREESHIP`, `WELCOME50`.
- Tên khách hàng trên header chuyển sang trang cài đặt, không còn tự mở trang đơn hàng.
- Thêm trang `/settings` để cập nhật thông tin cá nhân và đổi mật khẩu.
- Trang `/orders` có nút xem chi tiết đơn hàng và hiển thị sản phẩm trong đơn.
- Trang danh mục sản phẩm hiển thị rõ tên danh mục đang xem, ví dụ Phụ kiện.

## Cập nhật font chữ

Toàn bộ website và trang Admin đã được chuyển sang font `Be Vietnam Pro`, có fallback `Segoe UI`, `Roboto`, `Arial`, `sans-serif` để hỗ trợ tiếng Việt tốt và tránh lỗi dấu khi máy không tải được font online.


## Bản sửa lỗi font ảnh sản phẩm

- Đã bỏ chữ tiếng Việt được nhúng trực tiếp trong các file SVG sản phẩm mẫu vì trình duyệt có thể render sai dấu trong ảnh SVG.
- Tên sản phẩm vẫn hiển thị đầy đủ bằng HTML bên dưới ảnh, dùng UTF-8 và font hệ thống hỗ trợ tiếng Việt.
- Đã thêm version vào đường dẫn ảnh để trình duyệt không giữ cache ảnh cũ.

## Cập nhật mới: Cài đặt tài khoản khách hàng

Trang `/settings` đã được mở rộng để khách hàng có thể:

- đổi avatar cá nhân;
- sửa tên khách hàng;
- sửa số điện thoại;
- nhập địa chỉ mặc định;
- đổi mật khẩu.

Ảnh avatar tải lên sẽ được lưu tại:

```text
src/main/webapp/assets/uploads/avatars
```

Nếu đã tạo database từ bản cũ, chạy thêm file sau trong SQL Server:

```text
database/add_customer_settings.sql
```

File này sẽ bổ sung hai cột mới cho bảng `TAI_KHOAN`:

- `diaChiMacDinh`
- `hinhDaiDien`
