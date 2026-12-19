# Kiểm thử UC04 — Quản lý đơn hàng

Bộ Postman này dựa trên mục **Quản lý đơn hàng** trong `Testcase.xlsx` (TC70–TC112). Collection kiểm thử các API hiện có trong backend Torano-Shop; không giả định rằng các chức năng giao diện có endpoint riêng.

## Chuẩn bị

1. Khởi động backend và MySQL theo hướng dẫn trong `backend/README.md`.
2. Import `Torano_UC04_QuanLyDonHang.postman_collection.json` và `Ecommerce_Staging.postman_environment.json` vào Postman.
3. Chọn environment `Ecommerce_Staging`; base URL mặc định là `http://localhost:8080/api`.
4. Chạy request đăng nhập admin. Environment mẫu dùng `admin@torano.vn` / `123456` như seed hiện tại; nếu thông tin đăng nhập của bạn khác, sửa `admin_email` và `admin_password`.
5. Với các request khách hàng, chạy đăng nhập khách hàng trước. Token được lưu tự động.
6. Điền ID đơn vào các biến như `order_id`, `approved_order_id`, `deletable_order_id`, `existing_non_pending_order_id` và `customer_order_id` trước khi chạy request tương ứng. Các ID trong workbook (ví dụ #10, #18, #21, #29) chỉ dùng được nếu chính database của bạn có đúng các đơn đó.

## Phạm vi tự động hóa

| Testcase Excel | Request / kiểm chứng |
|---|---|
| TC70–TC73 | Danh sách Admin, lịch sử/chi tiết khách hàng; cần tài khoản có dữ liệu tương ứng |
| TC75 | Endpoint Admin từ chối khách hàng; auth guard được kiểm tra API |
| TC88–TC92, TC94, TC98–TC101, TC103 | API lọc trạng thái, ngày, tỉnh, từ khóa; gồm tìm kiếm rỗng và trim khoảng trắng |
| TC110 | Chi tiết đơn không tồn tại → 404 / code 1022 |
| TC111 | Duyệt đơn không ở trạng thái chờ xác nhận → 409 / code 1031 |
| TC112 | Duyệt và xóa ID không tồn tại → 404 / code 1022 |
| TC79, TC84, TC87 | Thao tác duyệt/xóa và kiểm tra trạng thái; cần ID ở đúng trạng thái. Xóa đơn là thao tác phá hủy và hoàn tồn kho |

TC74 (phân trang), TC76–TC78, TC80, TC82–TC83 (nút/hộp thoại), TC86 (xung đột giao diện), TC93, TC95–TC97, TC102, TC104 (lọc/sắp xếp giao diện) và TC105–TC109 (mất kết nối DB/UI) cần chạy trên UI hoặc môi trường DB được điều khiển. API hiện tại trả danh sách đầy đủ, không có tham số phân trang/sort. TC72 (không có đơn) cần tài khoản/dataset rỗng; TC73 (đơn đã hủy) cần ID phù hợp. TC78/TC83 hủy hộp thoại không gửi request API.

## Chạy an toàn

- Có thể chạy các folder **01 Đăng nhập**, **02 Danh sách & bộ lọc**, **03 Chi tiết đơn hàng**, **04 Kiểm tra quyền & lỗi** trên dữ liệu hiện có.
- Các request trong **05 Thao tác làm thay đổi dữ liệu** không tự chạy trong kiểm tra tổng quát. Duyệt sẽ đổi trạng thái đơn sang `DANG_XU_LY`; xóa chỉ thành công với đơn `CHO_XAC_NHAN`, xóa chi tiết đơn và hoàn tồn kho.
- Không có SQL reset tự động vì workbook tham chiếu các mã đơn/tồn kho cụ thể nhưng không cung cấp fixture độc lập để tái tạo an toàn trên mọi database. Hãy dùng DB kiểm thử và xác nhận trạng thái đơn trước khi chạy thao tác ghi.

Response API dùng wrapper `{ code, message, data }`. Script test trong collection kiểm tra HTTP status, `code` và một số trường phản hồi; mỗi request ghi testcase nguồn trong mô tả.
