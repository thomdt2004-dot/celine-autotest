# Tài liệu tri thức (RAG context) đưa cho AI

**RAG (Retrieval-Augmented Generation)** = trước khi hỏi, mình "nhét" tài liệu thật của dự án vào prompt để AI trả lời dựa trên đó, thay vì đoán. Tài liệu dưới đây được trích từ `README.md`, `database/CELINE_CLOSET_DATABASE.sql` và mã nguồn bản `DuAnTotNghiep-main`: `AuthController`, `BaseController`, `ValidationUtil`, `ProductController`, `CartController`, `CheckoutController`, `SettingsController`, `AdminProductController`, `OrderDAO`, các JSP.

## BR – Business rules của Celine Closet
**Tài khoản**
- BR01. Đăng nhập bằng email + mật khẩu (SHA-256). Email sai định dạng → "Email không đúng định dạng. Ví dụ: ten@gmail.com."; email chưa có → "Email này chưa có trong hệ thống."; sai mật khẩu hoặc bị khóa → "Mật khẩu không đúng hoặc tài khoản đang bị khóa."
- BR02. 4 vai trò: CUSTOMER → `/home` (hoặc `/wishlist` nếu `next=wishlist`); ADMIN → `/admin/dashboard`; STAFF → `/admin/orders`; DELIVERY → `/admin/order-tracking`.
- BR03. Đăng ký: họ tên, SĐT (đúng 10 số, bắt đầu 0), email (đúng định dạng, không trùng → "Email đã tồn tại."), mật khẩu 8–32 ký tự có chữ hoa, chữ thường, số, ký tự đặc biệt `!@#$%^&*`, nhập lại phải khớp ("Mật khẩu nhập lại không khớp."). Thành công → "Đăng ký thành công, bạn có thể đăng nhập."
- BR04. `/settings`: sửa họ tên, email (không trùng → "Email này đã được tài khoản khác sử dụng."), SĐT, địa chỉ mặc định, ảnh đại diện; đổi mật khẩu theo quy tắc BR03, nhập lại khớp ("Mật khẩu xác nhận không khớp."), thành công "Đã đổi mật khẩu."
- BR05. Chưa đăng nhập vào `/cart`, `/checkout`, `/settings` → `/login`. Trang `/admin/products` chỉ ADMIN; vai trò khác bị đưa về trang bắt đầu của mình (khách → `/home`).

**Sản phẩm**
- BR06. `/products`: tìm theo từ khóa (tên, màu, chất liệu), lọc danh mục, khoảng giá, size, sắp xếp; chỉ hiện sản phẩm đang bán (trangThai = 1).
- BR07. `/product-detail?id=`: tên, giá, màu theo ảnh, size, số lượng (nút + / −), [Thêm vào giỏ] (AJAX), [Mua ngay]. Không có sản phẩm → "Không tìm thấy sản phẩm."; id không phải số → về `/products`.

**Giỏ hàng – Thanh toán**
- BR08. Thêm giỏ bằng AJAX, phải chọn size; cùng sản phẩm + màu + size thì cộng dồn số lượng; không vượt tồn kho. Giỏ có nút +/−, [Bỏ khỏi giỏ] (hỏi xác nhận), tổng giỏ hàng.
- BR09. Voucher mẫu: CELINE10 giảm 10% tối đa 100.000đ cho đơn từ 500.000đ; FREESHIP 30.000đ (đơn từ 300.000đ); WELCOME50 50.000đ (đơn từ 399.000đ); hạn đến 31/12/2026. Mã sai → "Mã không hợp lệ, hết hạn, hết lượt hoặc đơn hàng chưa đủ điều kiện."
- BR10. Thanh toán: họ tên người nhận, SĐT (10 số), khu vực giao hàng, địa chỉ chi tiết (≥ 10 ký tự, có số và chữ), COD hoặc chuyển khoản. COD thành công → `/orders?success=<mã>` "Đặt hàng thành công…".

**Quản trị**
- BR11. `/admin/products`: thêm/sửa sản phẩm (Mã SKU, tên, giá ≥ 0, tồn ≥ 0, loại, màu, size, chất liệu, trạng thái, ảnh); [Ẩn]/[Hiện]; [Xóa] là xóa mềm (trangThai = 2), có hỏi xác nhận.
- BR12. Tài khoản mẫu: `admin@celineclosset.vn / Admin@123`, `staff@celineclosset.vn / Staff@123`, `staff2@celineclosset.vn / Delivery@123`, `customer@demo.vn / Customer@123`.
