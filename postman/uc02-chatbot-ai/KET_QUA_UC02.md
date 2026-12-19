# UC02 – Kết quả kiểm thử ngày 19/12/2026

## 4.2.2. Hỗ trợ khách hàng bằng chatbot AI

Mã TC24–TC48 theo Testcase.xlsx. Newman chạy một vòng với Ecommerce_Staging trên localhost:8080. TC24, TC47 và TC48 chưa chạy. TC25, TC26, TC40, TC44 và TC46 còn phần giao diện cần kiểm tra. HTTP 400 là kết quả mong đợi của TC46.1 và TC46.2.

| Bước kiểm thử | HTTP | Thời gian (ms) | API |
|---|---:|---:|---|
| TC25 - Gợi ý nhanh sau khi bỏ emoji | 200 | 43 | Đạt |
| TC26 - Danh sách polo và liên kết | 200 | 24 | Đạt |
| TC27.1 - Màu và size HSTP904 | 200 | 28 | Đạt |
| TC27.2 - Giá gốc và giá giảm | 200 | 30 | Đạt |
| TC28.1 - Biến thể còn hàng | 200 | 26 | Đạt |
| TC28.2 - Biến thể không có | 200 | 26 | Đạt |
| TC29 - Polo đen dưới 500k | 200 | 27 | Đạt |
| TC30.1 - Giá thấp nhất | 200 | 28 | Chưa đạt |
| TC30.2 - Giá thấp nhất | 200 | 25 | Chưa đạt |
| TC30.3 - Giá cao nhất | 200 | 29 | Đạt |
| TC30.4 - Giá cao nhất | 200 | 29 | Đạt |
| TC31.1 - Hỏi giá HSTP904 | 200 | 25 | Đạt |
| TC31.2 - Hỏi tiếp màu | 200 | 25 | Đạt |
| TC31.3 - Hỏi tiếp size | 200 | 25 | Đạt |
| TC31.4 - Xin liên kết | 200 | 50 | Đạt |
| TC32 - Hỏi rõ nhu cầu | 200 | 4 | Đạt |
| TC33 - Phối đồ đi làm | 200 | 3027 | Đạt |
| TC34.1 - Chọn size 68kg | 200 | 8 | Đạt |
| TC34.2 - Chọn size 55kg | 200 | 8 | Đạt |
| TC35 - Không cam kết vừa tuyệt đối | 200 | 18 | Đạt |
| TC36.1 - Chương trình đang áp dụng | 200 | 14 | Đạt |
| TC36.2 - Hạn chương trình | 200 | 12 | Đạt |
| TC36.3 - Mức giảm HSTP904 | 200 | 26 | Đạt |
| TC37.1 - Voucher còn hiệu lực | 200 | 11 | Đạt |
| TC37.2 - Điều kiện mã TORANO50K | 200 | 10 | Đạt |
| TC38.1 - Phương thức thanh toán | 200 | 12 | Đạt |
| TC38.2 - Thanh toán khi nhận hàng | 200 | 12 | Đạt |
| TC38.3 - Phí giao hàng | 200 | 12 | Đạt |
| TC39 - Hướng dẫn theo dõi đơn | 200 | 6 | Đạt |
| TC40 - Khách chưa đăng nhập | 200 | 4 | Đạt |
| TC41.1 - Đăng nhập tài khoản mẫu số 1 | 200 | 103 | Đạt |
| TC41.2 - Tra cứu đúng chủ đơn | 200 | 33 | Đạt |
| TC41.3 - Từ chối đơn tài khoản khác | 200 | 29 | Đạt |
| TC42.1 - Đơn đắt nhất | 200 | 29 | Đạt |
| TC42.2 - Đơn rẻ nhất | 200 | 33 | Đạt |
| TC42.3 - Đơn đã hủy | 200 | 30 | Đạt |
| TC42.4 - Đếm đơn và tổng tiền | 200 | 31 | Đạt |
| TC43.1 - Đổi hàng và sản phẩm lỗi | 200 | 4 | Đạt |
| TC43.2 - Đổi hàng và sản phẩm lỗi | 200 | 4 | Đạt |
| TC43.3 - Đổi hàng và sản phẩm lỗi | 200 | 4 | Đạt |
| TC44.1 - Chuyển CSKH khi thiếu dữ liệu | 200 | 4 | Đạt |
| TC44.2 - Chuyển CSKH khi thiếu dữ liệu | 200 | 5 | Đạt |
| TC45.1 - Xã giao | 200 | 2 | Đạt |
| TC45.2 - Xã giao | 200 | 2 | Đạt |
| TC45.3 - Xã giao | 200 | 2 | Đạt |
| TC45.4 - Ngoài phạm vi | 200 | 2 | Đạt |
| TC46.1 - Câu hỏi rỗng | 400 | 2 | Đạt |
| TC46.2 - Vượt 500 ký tự | 400 | 3 | Đạt |
| TC46.3 - Biên hợp lệ 500 ký tự | 200 | 3 | Đạt |

## 4.3. Tổng hợp UC02

Đạt 47/49 bước. Trong 22 mã có kiểm tra API, 21 mã đạt toàn bộ các bước đã tự động hóa. Chưa đánh giá đủ 25 ca trên giao diện và môi trường giả lập sự cố.

TC30.1 và TC30.2 trả sản phẩm “123” tại /san-pham/31 giá 100.000đ. Excel dự kiến HSTS902 giá 237.150đ. Cần chạy lại trên dữ liệu mẫu chuẩn để phân biệt chênh lệch dữ liệu với lỗi sắp xếp. Hai bước tìm giá cao nhất đạt.
