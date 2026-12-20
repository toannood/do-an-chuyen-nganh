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

## Kiểm thử giao diện và xử lý lỗi

Chạy frontend bằng `npm run dev` trong `frontend/` tại http://localhost:5173. Cần khóa Gemini còn hạn mức cho các ca tư vấn thành công. Để thử TC48 khi thiếu khóa, khởi động một backend thử nghiệm với `--gemini.api-key=` và gửi yêu cầu phối đồ cụ thể. Có thể dùng `UC02_API_ORIGIN` để trỏ riêng các yêu cầu chat của bài kiểm thử Chrome tới backend thử nghiệm.

TC37 dùng bảy mã còn hiệu lực trong MySQL demo ngày 20/12/2026. Danh sách chung hiển thị tối đa sáu mã. TC37.3 hỏi riêng TORANOGIAMGIA50 (giảm 50% từ 600.000đ). Kiểm tra lại dữ liệu nếu dùng tệp seed vì tên và điều kiện voucher khác bản demo.

Từ thư mục gốc, dùng Node.js 22 trở lên và Google Chrome. Các lệnh sau cài Playwright vào thư mục tạm và chạy trên macOS hoặc Linux.

~~~sh
deps=$(mktemp -d)
npm install --prefix "$deps" playwright-core@1.66.1
NODE_PATH="$deps/node_modules" node postman/uc02-chatbot-ai/ui.cjs
(cd backend && sh mvnw -Dtest='com.quy.toranoshop.chatbot.service.*Test' test)
~~~

- Chrome kiểm tra TC24–TC26, TC30–TC31, TC33, TC40 và TC44–TC48. Luồng TC31 chạy trước TC30 để kiểm tra chuyển từ một mẫu cụ thể sang tìm giá thấp nhất toàn danh mục.
- TC46 kiểm tra cả Enter và nút Gửi, gồm chuỗi rỗng, khoảng trắng, 501 ký tự và biên 500 ký tự. Khi dữ liệu sai, toast hiện sau thao tác gửi và nội dung được giữ nguyên.
- TC48 dùng `GeminiAdviceClientTest` và `ChatbotGroundingTest` để kiểm tra lỗi dịch vụ, phản hồi rỗng, quá thời gian chờ và thiếu khóa. Chrome mô phỏng phản hồi bận, HTTP 500 và mất kết nối.
- Đối chiếu với [kết quả kiểm thử](KET_QUA_UC02.md). Các bước trùng mã chỉ tính một ca. Sau 31/12/2026 cần kiểm tra lại thời hạn khuyến mãi.

## Tiêu chí nghiệm thu

Theo UC02, đóng rồi mở lại giữ hội thoại trong phiên. Tải lại trang xóa hội thoại. Khi Gemini không khả dụng, chatbot chỉ hiển thị “Chatbot đang bận, vui lòng thử lại sau” và liên kết CSKH. Khi mất kết nối backend, giao diện báo gián đoạn và hiện liên hệ CSKH.
