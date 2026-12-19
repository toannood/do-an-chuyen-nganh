# UC02 – Hỗ trợ khách hàng bằng Chatbot AI

UC01 kết thúc tại TC23. UC02 dùng TC24–TC48 theo Testcase.xlsx, gồm 25 ca. Các hậu tố .1, .2 chỉ bước hoặc biến thể trong cùng ca. Collection chạy phần API của TC25–TC46.

## Chuẩn bị

- Chạy backend local và xác nhận base_url của Ecommerce_Staging là http://localhost:8080/api trước khi đăng nhập bằng tài khoản mẫu.
- Dùng dữ liệu theo Excel, gồm HSTP904 đen size L tồn 413, HSTS902 thấp nhất, GWCP303 cao nhất và khuyến mãi còn hiệu lực đến 31/12/2026. TC41–TC42 cần tài khoản mẫu hoangnam.hn có đúng 5 đơn theo bảng tính. Token chỉ dùng trong lượt chạy.

## Chạy trên Postman

1. Mở collection UC02 trong Local View hoặc import `Torano_UC02_ChatbotAI.postman_collection.json` cùng `../shared/Ecommerce_Staging.postman_environment.json`.
2. Chọn Ecommerce_Staging rồi mở Collection Runner. Chạy một vòng theo đúng thứ tự mặc định. TC31 truyền lịch sử qua bốn lượt. TC41.1 đăng nhập để chạy các bước tiếp theo đến hết TC42.
3. Xem kết quả từng bước trong Test Results. Một ca chỉ đạt khi tất cả các bước cùng mã đều đạt.

Có thể chạy từ thư mục gốc dự án bằng Newman với Node.js và npm.

~~~sh
npx --yes newman@6 run postman/uc02-chatbot-ai/Torano_UC02_ChatbotAI.postman_collection.json -e postman/shared/Ecommerce_Staging.postman_environment.json
~~~

## Phạm vi đối chiếu

| Ca | Điều kiện chính |
|---|---|
| TC24 | Kiểm tra thủ công giao diện khởi tạo |
| TC25–TC31 | Gợi ý nhanh, danh sách polo, biến thể, giá và lịch sử hội thoại |
| TC32–TC35 | Làm rõ nhu cầu, phối đồ, chọn size và giới hạn tư vấn độ vừa |
| TC36–TC37 | Khuyến mãi và điều kiện voucher |
| TC38–TC42 | Thanh toán, vận chuyển, hướng dẫn, đăng nhập, quyền xem đơn và thống kê |
| TC43–TC45 | Đổi trả, thiếu dữ liệu, xã giao và ngoài phạm vi |
| TC46 | Khoảng trắng, 501 ký tự và kiểm tra bổ sung tại biên 500 ký tự |
| TC47–TC48 | Kiểm tra thủ công vòng đời chat và mô phỏng lỗi |

## Phần cần kiểm tra ngoài Collection Runner

- TC24 mở chat và kiểm tra tiêu đề, trạng thái, lời chào cùng 5 gợi ý.
- TC25–TC26 kiểm tra tự bỏ emoji, ẩn gợi ý, bố cục danh sách và mở đúng trang chi tiết. Đối chiếu thêm màu, chất liệu, giá và độ phù hợp của gợi ý với dữ liệu thật.
- TC40, TC44–TC46 kiểm tra thao tác đăng nhập, liên kết CSKH, nút Gửi và giới hạn nhập.
- TC47 theo Excel, làm mới phải xóa hội thoại, đóng rồi mở lại giữ hội thoại, tải lại trang xóa hội thoại. Final_Nhom3.docx mục 2.3.2 yêu cầu xóa khi đóng nên cần thống nhất trước khi nghiệm thu.
- TC48 trong môi trường cô lập, giả lập Gemini timeout và kiểm tra gợi ý từ CSDL theo Excel. Khi backend hoặc CSDL mất kết nối, kiểm tra giao diện ngừng tải, báo lỗi và hiện liên hệ CSKH. Mục 2.3.2 của báo cáo lại yêu cầu báo bận kèm liên kết khi AI timeout. Cần thống nhất hai kỳ vọng.
