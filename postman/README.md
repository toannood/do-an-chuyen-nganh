# Bộ Kiểm Thử API Postman — Hệ Thống Torano-Shop (5 Use Cases)

Thư mục `postman/` được phân bổ cho **5 Use Case kiểm thử** của dự án, tương thích với **Postman Desktop Local View**.

## Phân Bổ 5 Use Case

| Mã UC | Chức năng kiểm thử | Phụ trách | Collection (Postman Local View) | Thư mục tài nguyên | Trạng thái |
| :---: | :--- | :--- | :--- | :--- | :---: |
| **UC01** | Mua hàng | Phan Trường Giang | `collections/UC01 - Mua hàng/` | `uc01-mua-hang/` | **Đã hoàn thiện (TC01–TC23)** |
| **UC02** | Hỗ trợ khách hàng bằng Chatbot AI | Hồ Công Huy | `collections/UC02 - Hỗ trợ khách hàng bằng Chatbot AI/` | `uc02-chatbot-ai/` | [Đạt 25/25 ca sau kiểm tra lại (TC24–TC48)](uc02-chatbot-ai/HUONG_DAN_KIEM_THU_UC02.md) · [Kết quả](uc02-chatbot-ai/KET_QUA_UC02.md) |
| **UC03** | Quản lý sản phẩm | Hồ Cảnh Quý | `collections/UC03 - Quản lý sản phẩm/` | `uc03-quan-ly-san-pham/` | **Đã hoàn thiện (TC01–TC23)** |
| **UC04** | Quản lý đơn hàng | Nguyễn Thị Thanh | `collections/UC04 - Quản lý đơn hàng/` | `uc04-quan-ly-don-hang/` | Đã tạo API collection theo `Testcase.xlsx` (TC70–TC112) |
| **UC05** | Quản lý giỏ hàng | Nguyễn Văn Toàn | `collections/UC05 - Quản lý giỏ hàng/` | `uc05-quan-ly-gio-hang/` | Trống |

## Biến Môi Trường Dùng Chung (`Ecommerce_Staging`)

- **Postman Local View**: `environments/Ecommerce_Staging.environment.yaml`
- **Import rời**: `shared/Ecommerce_Staging.postman_environment.json`
