# Giai đoạn 1 – Thiết kế Test Case & Test Plan (Gen AI + RAG)

**Công cụ:** Claude (Gen AI). **Kỹ thuật:** RAG – đưa tài liệu `00_RAG_BusinessRules.md` vào prompt.

## 1. Prompt đã dùng
```
Bạn là Senior QA. Dưới đây là TÀI LIỆU NGHIỆP VỤ của website Celine Closset
(chỉ được dựa vào tài liệu này, không tự bịa chức năng):
<<< dán nội dung 00_RAG_BusinessRules.md >>>

Yêu cầu:
1. Viết Test Plan ngắn gọn (mục tiêu, phạm vi, kỹ thuật thiết kế, môi trường, tiêu chí kết thúc, rủi ro).
2. Viết bộ test case chi tiết cho các chức năng: đăng nhập, đăng ký, cài đặt, sản phẩm,
   giỏ hàng/voucher/đặt hàng, admin CRUD sản phẩm.
   Mỗi test case: Mã, Chức năng, Tiêu đề, Tiền điều kiện, Các bước, Dữ liệu, Kết quả mong đợi, Mức ưu tiên.
3. Áp dụng: phân vùng tương đương, giá trị biên, bảng quyết định, đoán lỗi.
4. Ghi rõ business rule (BRxx) mà mỗi test case kiểm tra.
5. Đánh dấu các test case nên đưa vào nhóm smoke.
Trả lời bằng tiếng Việt, dạng bảng.
```

## 2. Bản AI sinh ra (trích, phiên bản 1)
| Mã | Tiêu đề | Kết quả mong đợi (AI) | BR |
|---|---|---|---|
| TC01 | Đăng nhập hợp lệ | Chuyển trang chủ, hiện "Xin chào" | BR01 |
| TC02 | Sai mật khẩu | Hiện thông báo lỗi trong khung `.alert.error` | BR01 |
| TC07 | Email sai định dạng | Server trả về "Email không hợp lệ" | BR01 |
| TC16 | Mật khẩu < 6 ký tự | Server báo "Mật khẩu tối thiểu 6 ký tự" | BR03 |
| TC24 | Mật khẩu mới quá ngắn | Server báo lỗi | BR04 |
| TC35 | Lọc danh mục | Tên danh mục trên thẻ sản phẩm giống hệt option đã chọn | BR06 |
| TC46 | Voucher CELINE10 | Giảm 10% | BR09 |
| TC48 | Đặt hàng | Hiện trang "Cảm ơn" | BR10 |
| TC51 | Thêm sản phẩm | Sản phẩm xuất hiện đầu danh sách | BR11 |
| TC55 | Xóa sản phẩm | Xóa khỏi database | BR12 |
| (thiếu) | – | Không có test cho: họ tên toàn khoảng trắng, SĐT chứa chữ, XSS, `id=abc`, khách vào trang admin | – |

## 3. Bản em chỉnh sửa (phiên bản cuối – xem `TestCase_CELINE.xlsx`)
| Mã | Chỗ AI sai / thiếu | Em sửa thành | Lý do |
|---|---|---|---|
| TC01 | Web không có chữ "Xin chào" | Header có link [Đăng xuất], URL `/home` | Đối chiếu `header.jsp` |
| TC02 | Bám class CSS `.alert.error` dễ vỡ | Kiểm tra trang có chữ "Email hoặc mật khẩu không đúng." | Bản web khác nhau có thể đổi class |
| TC07, TC16, TC24 | Cho rằng server kiểm tra | Trình duyệt chặn bằng HTML5 (`type=email`, `minlength=6`), đọc `validationMessage` | Controller không kiểm tra, chỉ JSP có thuộc tính |
| TC35 | CSS `text-transform: uppercase` làm chữ khác | So sánh không phân biệt hoa thường | Chạy thử thì fail giả |
| TC46 | Thiếu giá trị biên | Thêm biên tối đa 100.000đ, không giảm quá tổng (NG01 – TestNG DataProvider) | BR09 |
| TC48 | Không có trang "Cảm ơn" | Chuyển `/orders?success=`, có thông báo đặt hàng thành công | `AppController` |
| TC51 | Không chắc vị trí | Tìm theo tên duy nhất `AUTO SP <thời gian>` | Test độc lập |
| TC55 | Xóa mềm, không xóa DB | Kiểm tra biến mất khỏi bảng quản lý | BR12 |
| Thêm mới | AI bỏ sót các ca đoán lỗi | Thêm TC18, TC19, TC20, TC37, TC50, TC57, TC58 và UT08, UT19 | Tìm được 7 bug thật |

## 4. Kết luận
AI giúp ra khung Test Plan và ~80% test case rất nhanh, nhưng **kết quả mong đợi phải đối chiếu lại với code/JSP thật**: AI hay giả định chức năng không có (trang "Cảm ơn", kiểm tra phía server). Các ca bắt được bug đều do em bổ sung bằng kỹ thuật đoán lỗi.
