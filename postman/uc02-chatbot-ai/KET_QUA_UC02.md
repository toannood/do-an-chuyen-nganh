# UC02 – Kết quả kiểm thử ngày 20/12/2026

**Đạt 25/25 ca từ TC24 đến TC48 sau khi kiểm tra lại.** [Hướng dẫn chạy lại](HUONG_DAN_KIEM_THU_UC02.md)

## 4.2.2. Hỗ trợ khách hàng bằng chatbot AI

Newman chạy 50 bước trên backend thử nghiệm tại localhost:18083 với MySQL demo. Lượt đầy đủ gần nhất đạt 47/50 bước. TC33 gặp giới hạn tần suất Gemini (HTTP 429), sau đó đạt khi chạy lại bằng Newman và Chrome. Sau khi xóa sản phẩm thử mã 31, cả bốn bước TC30 đều đạt khi chạy lại trên localhost:8080. Bảng dưới ghi thời gian của lượt chạy lại đối với TC30. HTTP 400 là kết quả đúng của TC46.1 và TC46.2.

| Bước kiểm thử | HTTP | Thời gian (ms) | API |
|---|---:|---:|---|
| TC25 - Gợi ý nhanh sau khi bỏ emoji | 200 | 1310 | Đạt |
| TC26 - Danh sách polo và liên kết | 200 | 718 | Đạt |
| TC27.1 - Màu và size HSTP904 | 200 | 695 | Đạt |
| TC27.2 - Giá gốc và giá giảm | 200 | 566 | Đạt |
| TC28.1 - Biến thể còn hàng | 200 | 553 | Đạt |
| TC28.2 - Biến thể không có | 200 | 564 | Đạt |
| TC29 - Polo đen dưới 500k | 200 | 583 | Đạt |
| TC30.1 - Giá thấp nhất | 200 | 638 | Đạt khi chạy lại |
| TC30.2 - Giá thấp nhất | 200 | 558 | Đạt khi chạy lại |
| TC30.3 - Giá cao nhất | 200 | 671 | Đạt khi chạy lại |
| TC30.4 - Giá cao nhất | 200 | 648 | Đạt khi chạy lại |
| TC31.1 - Hỏi giá HSTP904 | 200 | 675 | Đạt |
| TC31.2 - Hỏi tiếp màu | 200 | 523 | Đạt |
| TC31.3 - Hỏi tiếp size | 200 | 614 | Đạt |
| TC31.4 - Xin liên kết | 200 | 787 | Đạt |
| TC32 - Hỏi rõ nhu cầu | 200 | 7 | Đạt |
| TC33 - Phối đồ đi làm | 200 | 208 | Đạt khi chạy lại |
| TC34.1 - Chọn size 68kg | 200 | 8 | Đạt |
| TC34.2 - Chọn size 55kg | 200 | 6 | Đạt |
| TC35 - Không cam kết vừa tuyệt đối | 200 | 7 | Đạt |
| TC36.1 - Chương trình đang áp dụng | 200 | 23 | Đạt |
| TC36.2 - Hạn chương trình | 200 | 35 | Đạt |
| TC36.3 - Mức giảm HSTP904 | 200 | 583 | Đạt |
| TC37.1 - Voucher còn hiệu lực | 200 | 35 | Đạt |
| TC37.2 - Điều kiện mã TORANO50K | 200 | 19 | Đạt |
| TC37.3 - Điều kiện mã TORANOGIAMGIA50 | 200 | 18 | Đạt |
| TC38.1 - Phương thức thanh toán | 200 | 36 | Đạt |
| TC38.2 - Thanh toán khi nhận hàng | 200 | 27 | Đạt |
| TC38.3 - Phí giao hàng | 200 | 14 | Đạt |
| TC39 - Hướng dẫn theo dõi đơn | 200 | 4 | Đạt |
| TC40 - Khách chưa đăng nhập | 200 | 13 | Đạt |
| TC41.1 - Đăng nhập tài khoản mẫu số 1 | 200 | 268 | Đạt |
| TC41.2 - Tra cứu đúng chủ đơn | 200 | 122 | Đạt |
| TC41.3 - Từ chối đơn tài khoản khác | 200 | 78 | Đạt |
| TC42.1 - Đơn đắt nhất | 200 | 53 | Đạt |
| TC42.2 - Đơn rẻ nhất | 200 | 75 | Đạt |
| TC42.3 - Đơn đã hủy | 200 | 139 | Đạt |
| TC42.4 - Đếm đơn và tổng tiền | 200 | 53 | Đạt |
| TC43.1 - Đổi hàng và sản phẩm lỗi | 200 | 4 | Đạt |
| TC43.2 - Đổi hàng và sản phẩm lỗi | 200 | 11 | Đạt |
| TC43.3 - Đổi hàng và sản phẩm lỗi | 200 | 6 | Đạt |
| TC44.1 - Chuyển CSKH khi thiếu dữ liệu | 200 | 10 | Đạt |
| TC44.2 - Chuyển CSKH khi thiếu dữ liệu | 200 | 6 | Đạt |
| TC45.1 - Xã giao | 200 | 5 | Đạt |
| TC45.2 - Xã giao | 200 | 7 | Đạt |
| TC45.3 - Xã giao | 200 | 6 | Đạt |
| TC45.4 - Ngoài phạm vi | 200 | 13 | Đạt |
| TC46.1 - Câu hỏi rỗng | 400 | 19 | Đạt |
| TC46.2 - Vượt 500 ký tự | 400 | 8 | Đạt |
| TC46.3 - Biên hợp lệ 500 ký tự | 200 | 10 | Đạt |

## Giao diện và xử lý lỗi

| Ca | Kết quả quan sát | Đánh giá |
|---|---|---|
| TC24 | Đúng tiêu đề, trạng thái, lời chào, 5 gợi ý, ô nhập và nút đóng. Có thể bấm Gửi khi ô trống. | Đạt |
| TC25 | Bỏ emoji trước khi gửi, ẩn gợi ý, hiện Làm mới và “Chatbot đang trả lời…” rồi trả danh sách polo còn hàng. | Đạt |
| TC26 | HSTP904 và HSTP391 đều hiện 359.200đ, còn hàng. Liên kết đầu mở đúng HSTP904 tại /san-pham/1. | Đạt |
| TC30 | Sau khi hỏi HSTP904, câu hỏi giá thấp nhất trả HSTS902 giá 237.150đ. | Đạt |
| TC31 | Giữ đúng mẫu qua 4 lượt hỏi giá, màu, size và liên kết /san-pham/1. | Đạt |
| TC33 | Hiện hai bộ đồ đi làm với liên kết đến sản phẩm 1, 11, 2 và 12. | Đạt |
| TC40 | Khách bấm nút đăng nhập và đến /dang-nhap. | Đạt |
| TC44 | Cả câu hỏi về bảo hành và thời gian nhận hàng đều hiện mailto:cskh@torano.vn. | Đạt |
| TC45 | Ba lời xã giao không hiện liên hệ. Câu hỏi thời tiết hiện đúng liên hệ CSKH. | Đạt |
| TC46 | Enter và nút Gửi đều hiện toast “Vui lòng nhập nội dung câu hỏi hợp lệ” khi nhập sai. Không gọi API và giữ nguyên nội dung. Đúng 500 ký tự gửi được một lần. | Đạt |
| TC47 | Làm mới khôi phục lời chào và 5 gợi ý. Đóng rồi mở giữ lịch sử. Tải lại trang xóa lịch sử. | Đạt |
| TC48 | Khi thiếu khóa hoặc Gemini lỗi, chỉ hiện “Chatbot đang bận, vui lòng thử lại sau” và liên hệ CSKH. Chrome mô phỏng HTTP 500 và lỗi kết nối, giao diện báo gián đoạn và cho nhập lại. | Đạt |

## 4.3. Tổng hợp UC02

Chrome kiểm tra 12 ca, gồm TC24, TC47 và TC48 ngoài bộ API. Bộ kiểm thử backend chatbot đạt 51/51 bài. Tổng hợp theo mã duy nhất, 25 ca đạt sau khi kiểm tra lại (100%).

TC30 xác nhận HSTS902 giá 237.150đ là mẫu rẻ nhất và GWCP303 giá 1.399.000đ là mẫu đắt nhất. Tiêu chí kiểm thử được giữ nguyên.
