# Tài liệu tri thức (RAG context) đưa cho AI

**RAG (Retrieval-Augmented Generation)** = trước khi hỏi, mình "nhét" tài liệu thật của dự án vào prompt để AI trả lời dựa trên đó, thay vì đoán. Tài liệu dưới đây được trích từ `README.md`, file SQL và mã nguồn `AppController.java`, `OrderDAO.java`, các JSP.

## BR – Business rules của Celine Closset
**Tài khoản**
- BR01. Đăng nhập bằng email + mật khẩu; mật khẩu lưu dạng SHA-256. Sai → "Email hoặc mật khẩu không đúng."
- BR02. Vai trò: CUSTOMER → về `/home`; ADMIN, MANAGER, STAFF → về `/admin/products`.
- BR03. Đăng ký: họ tên, email (bắt buộc, đúng định dạng, không trùng → "Email đã tồn tại."), SĐT tối đa 10 số, mật khẩu ≥ 6 ký tự. Thành công → "Đăng ký thành công, bạn có thể đăng nhập."
- BR04. Trang `/settings`: sửa họ tên, email (không trùng tài khoản khác), SĐT, địa chỉ mặc định; đổi mật khẩu cần nhập lại khớp.
- BR05. Chưa đăng nhập vào `/cart`, `/checkout`, `/orders`, `/settings` → chuyển `/login`. Khách vào `/admin/*` → `/login`. Chỉ ADMIN xem `/admin/revenue`.

**Sản phẩm**
- BR06. Trang `/products` tìm theo tên (không phân biệt hoa thường), lọc theo danh mục; chỉ hiện sản phẩm và danh mục đang bán (trangThai = 1).
- BR07. `/product-detail?id=` hiện tên, giá, màu, size, chất liệu, tồn kho; id không tồn tại → "Không tìm thấy sản phẩm."

**Giỏ hàng – đặt hàng**
- BR08. Thêm sản phẩm đã có trong giỏ → cộng dồn số lượng; nút +/− đổi số lượng; có thể bỏ sản phẩm.
- BR09. Voucher: CELINE10 giảm 10% tối đa 100.000đ; FREESHIP giảm 30.000đ; WELCOME50 giảm 50.000đ; giảm không vượt tổng tiền; mã sai → "Mã voucher không hợp lệ."; bỏ trống = không dùng voucher.
- BR10. Đặt hàng cần họ tên người nhận, SĐT, địa chỉ; thành công chuyển `/orders?success=<mã đơn>`.

**Admin sản phẩm**
- BR11. Thêm/sửa sản phẩm: tên, đơn giá ≥ 0, tồn kho ≥ 0, loại sản phẩm (tự tạo danh mục nếu chưa có).
- BR12. Ẩn/Hiện đổi trạng thái; Xóa là xóa mềm (trangThai = 2), sản phẩm biến mất khỏi trang quản lý và trang khách.
