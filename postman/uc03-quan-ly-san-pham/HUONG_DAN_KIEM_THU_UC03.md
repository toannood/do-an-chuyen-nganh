# Tài Liệu Đối Chiếu & Hướng Dẫn Kiểm Thử Postman — `UC03 - Quản lý sản phẩm` (`TC01` – `TC23`)

Bộ kiểm thử API cho **Use Case 03 - Quản lý sản phẩm** (Phụ trách: **Hồ Cảnh Quý**), bám sát các controller & quy tắc bảo mật thực tế trong `backend/`:
- `SanPhamController` (`/api/san-pham`)
- `ChiTietSanPhamController` (`/api/chi-tiet-san-pham`)
- `DanhMucController` (`/api/danh-muc`)
- `MauController` (`/api/mau`)
- `KichThuocController` (`/api/kich-thuoc`)
- `SecurityConfig` (các API ghi `POST`/`PUT`/`DELETE`/`PATCH` yêu cầu quyền `SCOPE_QUAN_TRI`)

---

## 1. Dữ Liệu Nền (`01_seed_product_test_data.sql`)

Chạy lệnh sau trước khi kiểm thử để nạp & reset dữ liệu test độc lập (không trùng ID với UC01):

```powershell
.\postman\uc03-quan-ly-san-pham\seed-test-data.ps1
```

| Đối tượng | Giá trị seed | Ghi chú |
| :--- | :--- | :--- |
| **Tài khoản Admin** | `admin@torano.vn` / `123456` | `ma_tai_khoan = 9300`, `loai_tai_khoan = QUAN_TRI` |
| **Tài khoản Khách hàng** | `hocq@gmail.com` / `123456` | `ma_tai_khoan = 9010`, `loai_tai_khoan = NGUOI_DUNG` (dùng kiểm tra `403`) |
| **Danh mục test** | `ma_danh_muc = 9301` | `Áo Polo UC03 Test` |
| **Màu sắc test** | `ma_mau = 9301` | `Đen UC03` |
| **Kích thước test** | `ma_kich_thuoc = 9301` | `XL-UC03` |
| **Sản phẩm seed** | `ma_san_pham = 9301` | `Áo Polo Basic Test [UC03-SEED]`, `DANG_BAN` |
| **Biến thể seed** | `id = 9301` | `so_luong_ton = 50`, `don_gia = 399.000đ`, `DANG_BAN` |

---

## 2. Danh Sách Test Case (`TC01` – `TC23`)

| Nhóm | Mã TC | Nội dung kiểm thử | Kỳ vọng trên API |
| :--- | :--- | :--- | :--- |
| **01. Xác thực & Phân quyền** | `TC01.1` | Đăng nhập Admin (`admin@torano.vn`) | `HTTP 200`, lưu `admin_token` |
| | `TC01.2` | Đăng nhập Khách hàng (`hocq@gmail.com`) | `HTTP 200`, lưu `token` |
| | `TC02` | `POST /san-pham` không gửi token | `HTTP 401` (`code: 1021`) |
| | `TC03` | `POST /san-pham` bằng token Khách hàng | `HTTP 403` (`code: 1030`) |
| | `TC04` | `DELETE /san-pham/9301` bằng token Khách hàng | `HTTP 403` (`code: 1030`) |
| **02. CRUD Sản phẩm** | `TC05` | `GET /san-pham` (Public) | `HTTP 200`, `code: 200`, mảng không rỗng |
| | `TC06` | `GET /san-pham/9301` (Public) | `HTTP 200`, trả đúng `maSanPham = 9301` |
| | `TC07` | `GET /san-pham/999999` | `HTTP 404` (`code: 1011`) |
| | `TC08` | `POST /san-pham` hợp lệ kèm 2 ảnh | `HTTP 200`, lưu `created_san_pham_id` |
| | `TC09` | `POST /san-pham` với `maDanhMuc = 999999` | `HTTP 404` (`code: 1001`) |
| | `TC10` | `PUT /san-pham/{{created_san_pham_id}}` | `HTTP 200`, cập nhật tên, thương hiệu, ảnh |
| | `TC11.1`–`TC11.2` | `DELETE /san-pham/{{created_san_pham_id}}` & verify | `HTTP 200`, `tinhTrang = NGUNG_KINH_DOANH` |
| | `TC12.1`–`TC12.2` | `PUT /san-pham/restore/{{created_san_pham_id}}` & verify | `HTTP 200`, `tinhTrang = DANG_BAN` |
| **03. Biến thể (CTSP)** | `TC13` | `GET /chi-tiet-san-pham/san-pham/9301` | `HTTP 200`, mảng không rỗng |
| | `TC14` | `GET /chi-tiet-san-pham/999999` | `HTTP 404` (`code: 1013`) |
| | `TC15` | `POST /chi-tiet-san-pham` hợp lệ | `HTTP 200`, lưu `created_ctsp_id` |
| | `TC16` | `POST /chi-tiet-san-pham` với `soLuongTon = -5` | `HTTP 400` (`@Min(0)`) |
| | `TC17` | `POST /chi-tiet-san-pham` với `donGia = 500` | `HTTP 400` (`@DecimalMin(1000.0)`) |
| | `TC18` | `POST /chi-tiet-san-pham` với `maSanPham = 999999` | `HTTP 404` (`code: 1011`) |
| | `TC19` | `PUT /chi-tiet-san-pham/{{created_ctsp_id}}` | `HTTP 200`, giá `459.000đ`, tồn `45` |
| | `TC20.1`–`TC20.2` | Xóa mềm & khôi phục biến thể | `HTTP 200` |
| **04. Thuộc tính** | `TC21` | `GET /danh-muc` | `HTTP 200`, mảng không rỗng |
| | `TC22` | `GET /mau` | `HTTP 200`, mảng không rỗng |
| | `TC23` | `GET /kich-thuoc` | `HTTP 200`, mảng không rỗng |

---

## 3. Chạy Tự Động Bằng Collection Runner (Data-Driven)

1. Reset dữ liệu test:
   ```powershell
   .\postman\uc03-quan-ly-san-pham\seed-test-data.ps1
   ```
2. Bật Environment **`Ecommerce_Staging`** trong Postman.
3. Mở thư mục **`05. Collection Runner Tự Động (CSV Data-Driven)`**:
   - Chạy **`RUN01`** với file `postman/uc03-quan-ly-san-pham/product_data.csv` (3 kịch bản tạo sản phẩm).
   - Chạy **`RUN02`** với file `postman/uc03-quan-ly-san-pham/variant_data.csv` (7 kịch bản tạo biến thể gồm biên `0`/`1000`, âm, dưới min và FK không tồn tại).

> **Lưu ý kiểm thử bổ sung:** Hai endpoint `POST /api/san-pham/import-excel` (dùng file mẫu `san_pham_mau_torano.xlsx` ở thư mục gốc) và `POST /api/hinh-anh/upload` (upload lên Cloudinary) yêu cầu gửi `multipart/form-data` trực tiếp trên máy có cấu hình Cloudinary/file cục bộ. Ngoài ra, `SanPhamRequest` hiện chưa gắn `@Valid`, nên có thể bổ sung validation DTO ở backend nếu cần chặn `tenSanPham` rỗng trả `HTTP 400`.
