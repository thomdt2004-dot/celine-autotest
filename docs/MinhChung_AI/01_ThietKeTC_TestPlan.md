# Giai đoạn 1 – Thiết kế Test Case & Test Plan (Gen AI + RAG)

**Công cụ:** Claude (Gen AI). **Kỹ thuật:** RAG – đưa tài liệu `00_RAG_BusinessRules.md` (trích từ code thật của bản DuAnTotNghiep-main) vào prompt.

## 1. Prompt đã dùng
```
Bạn là Senior QA. Dưới đây là TÀI LIỆU NGHIỆP VỤ của website Celine Closet
(chỉ được dựa vào tài liệu này, không tự bịa chức năng):
<<< dán nội dung 00_RAG_BusinessRules.md >>>

Yêu cầu:
1. Viết Test Plan ngắn gọn (mục tiêu, phạm vi, kỹ thuật thiết kế, môi trường, tiêu chí kết thúc, rủi ro).
2. Viết bộ test case chi tiết cho: đăng nhập (4 vai trò), đăng ký, cài đặt, sản phẩm,
   giỏ hàng/voucher/thanh toán, admin CRUD sản phẩm.
   Mỗi test case: Mã, Chức năng, Tiêu đề, Tiền điều kiện, Các bước, Dữ liệu, Kết quả mong đợi.
3. Áp dụng: phân vùng tương đương, giá trị biên, bảng quyết định, đoán lỗi.
4. Ghi rõ business rule (BRxx) mà mỗi test case kiểm tra; đánh dấu nhóm smoke.
Trả lời bằng tiếng Việt, dạng bảng.
```

## 2. Bản AI sinh ra (trích, phiên bản 1)
| Mã | Tiêu đề | Kết quả mong đợi (AI) | BR |
|---|---|---|---|
| TC02 | Sai mật khẩu | "Email hoặc mật khẩu không đúng." | BR01 |
| TC09 | Admin đăng nhập | Vào `/admin/products` | BR02 |
| TC16 | Mật khẩu < 6 ký tự | Server báo "Mật khẩu tối thiểu 6 ký tự" | BR03 |
| TC19 | SĐT chứa chữ khi đăng ký | Đăng ký bị từ chối | BR03 |
| TC37 | `product-detail?id=abc` | Không lỗi 500 | BR07 |
| TC40 | Thêm giỏ SL 3 | Nhập 3 vào ô số lượng rồi bấm thêm | BR08 |
| TC46 | Voucher CELINE10 | Giảm 10% cho mọi đơn | BR09 |
| TC48 | Đặt hàng COD | Nhập SĐT và địa chỉ rồi đặt | BR10 |
| TC51 | Thêm sản phẩm | Nhập tên, giá, tồn rồi lưu | BR11 |
| TC58 | Khách vào trang admin | Chuyển về `/login` | BR05 |

## 3. Bản em chỉnh sửa (phiên bản cuối – xem `TestCase_CELINE.xlsx`)
| Mã | Chỗ AI sai / thiếu | Em sửa thành | Lý do (đối chiếu code) |
|---|---|---|---|
| TC02, TC03 | Dùng thông báo của bản web cũ | Tách 2 thông báo: "Email này chưa có trong hệ thống." và "Mật khẩu không đúng hoặc tài khoản đang bị khóa." | `AuthController.login()` kiểm tra email tồn tại trước |
| TC09 | Admin vào `/admin/products` | ADMIN → `/admin/dashboard` | `BaseController.adminStartPath()` |
| TC16, TC17 | Quy tắc mật khẩu 6 ký tự | Biên 8 ký tự (trình duyệt chặn `minlength`), thêm TC17 mật khẩu yếu bị server từ chối | `ValidationUtil.isValidPassword()` |
| TC19 | SĐT chứa chữ – bản mới đã chặn cả 2 phía | Đổi thành "Nhập lại mật khẩu không khớp" | `pattern="0[0-9]{9}"` + `isValidVietnamPhone()` |
| TC37 | `id=abc` – bản mới đã redirect | Đổi thành `products?cat=abc` (vẫn lỗi 500) | `ProductController.showProductList()` gọi `Integer.parseInt(cat)` |
| TC38 | AI cho rằng hiện "Không tìm thấy sản phẩm." | Giữ kết quả mong đợi, chạy thật thì ra **lỗi 500** → bug | `FeedbackDAO` tự thêm đánh giá mẫu cho sản phẩm không tồn tại |
| TC40 | Ô số lượng là `readonly` | Chọn size, bấm nút + 2 lần | `product-detail.jsp` |
| TC46 | Thiếu điều kiện đơn tối thiểu | Dùng SP 749.000đ (≥ 500.000đ), giảm = min(10%, 100.000đ) | Bảng `VOUCHER.donToiThieu` |
| TC48 | Thiếu ô bắt buộc | Thêm Họ tên người nhận, Khu vực giao hàng, Địa chỉ chi tiết | `checkout.jsp`, `CheckoutController` |
| TC51 | Thiếu Mã SKU (bắt buộc, duy nhất) | Mã SKU `AUTO-<thời gian>` | `admin/products.jsp`, index `UX_SAN_PHAM_SKU` |
| TC58 | Khách bị đưa về `/login` | Khách bị đưa về `/home` | `requireOwnerRole()` → `adminStartUrl()` |
| Thêm mới | AI bỏ sót ca đoán lỗi | TC22 (lưu cài đặt không chọn ảnh), TC24 (SĐT chữ ở cài đặt), TC50 (người nhận toàn khoảng trắng), TC57, UT16, UT19 | Tìm được 8 bug thật |

## 4. Kết luận
AI giúp ra khung Test Plan và phần lớn test case rất nhanh. Nhưng khi đổi sang bản web DuAnTotNghiep-main, nhiều kết quả mong đợi AI viết theo "trí nhớ" bản cũ đã sai, nên **mỗi kết quả mong đợi phải đối chiếu lại với controller/JSP thật**. Các ca bắt được bug chủ yếu do em bổ sung bằng kỹ thuật đoán lỗi.
