---
trigger: always_on
description: Quy chuẩn thiết kế UI/UX theo phong cách Owen Fashion (owen.vn) và Clean Code React cho Frontend dự án Torano-Shop.
---

# Torano-Shop Frontend Rule: Owen Fashion UI/UX & Clean Code Standards

Khi xây dựng hoặc chỉnh sửa bất kỳ trang hay component nào trong `frontend/`, Agent BẮT BUỘC tuân thủ bộ quy chuẩn thiết kế **Owen Fashion (`owen.vn`)** và kiến trúc **Clean Code React** dưới đây.

---

## 1. Triết lý Thẩm mỹ & Nhận diện (Owen Menswear Aesthetic)
- **Phong cách chủ đạo**: Nam tính, lịch lãm, tối giản hiện đại (*Minimalist Menswear Luxury*).
- **Tương phản cao (Monochrome Contrast)**: Sử dụng nền trắng tinh khiết (`#FFFFFF`), khối xám nhạt (`#F5F5F5`, `#F3F3F3`), thanh điều hướng và nút hành động chính màu đen tuyền (`#000000`), chữ xám đậm (`#323232`) và điểm nhấn giảm giá màu đỏ (`#DB2C38`).
- **Không lạm dụng đổ bóng & bo góc tròn trịa kiểu AI**:
  - Product Card phẳng hoàn toàn (`box-shadow: none`, `border: none`, `border-radius: 0px`).
  - Nút bấm, ô chọn size, ô màu sắc dùng bo góc nhỏ gọn, sắc nét (`4px` – `8px`).
  - Tuyệt đối KHÔNG dùng dải màu tím/indigo hay gradient lòe loẹt.

---

## 2. Hệ thống Màu sắc Chuẩn (Color Tokens từ `owen.vn`)

Khai báo và sử dụng thống nhất qua CSS Variables trong `:root`:

```css
:root {
  --owen-black: #000000;
  --owen-dark: #242424;
  --owen-charcoal: #121212;
  --owen-text-main: #323232;
  --owen-text-heading: #000000;
  --owen-text-muted: #656565;
  --owen-text-light: #878787;
  --owen-white: #FFFFFF;
  --owen-snow: #FFFAFA;
  --owen-bg-subtle: #F5F5F5;
  --owen-bg-pill: #F3F3F3;
  --owen-bg-neutral-btn: #DADADA;
  --owen-sale-red: #DB2C38;
  --owen-sale-red-alt: #DA3833;
  --owen-border-light: #E5E5E5;
  --owen-border-input: #BABABA;
  --owen-border-divider: #CFD3CB;
  --owen-border-active: #000000;
}
```

### Quy tắc phối màu bắt buộc:
1. **Header chính (`.page-header`)**: Nền `#000000`, chữ & icon `#FFFFFF`, chiều cao `72px`.
2. **Nền trang (Body & Main)**: `#FFFFFF`, khối phụ hoặc vùng lọc/banner phụ dùng `#F5F5F5`.
3. **Văn bản (Typography Colors)**:
   - Tiêu đề sản phẩm, tiêu đề trang, giá bán thực tế (khi đang xem chi tiết): `#000000`.
   - Nội dung chính, mô tả, breadcrumb: `#323232`.
   - Mã sản phẩm (SKU), giá thường trên danh mục, chú thích phụ: `#656565` hoặc `#878787`.
   - Giá gốc bị gạch ngang (`.old-price`) hoặc nhãn phần trăm giảm giá (`-18%`): `#DB2C38`.
4. **Footer (`.page-footer`)**: Nền `#000000` (hoặc `#121212`), tiêu đề cột `#FFFFFF` in hoa đậm, link chữ `#FFFFFF` / `#878787`.

---

## 3. Hệ thống Chữ viết (Typography Scale)

- **Font-family**: `'SVN-Gilroy', 'Plus Jakarta Sans', 'Montserrat', -apple-system, BlinkMacSystemFont, sans-serif`.
- **Kích thước & Độ đậm chuẩn `owen.vn`**:
  - **Body mặc định**: `14px`, `font-weight: 400`, `line-height: 1.5`, `color: #323232`.
  - **Menu điều hướng cấp 1 (Header Nav)**: `14px`, `font-weight: 600`, `color: #FFFFFF`.
  - **Menu cấp 2 (Mega Menu / Dropdown)**: `16px`, `font-weight: 400`, `text-transform: capitalize`.
  - **Tên sản phẩm trên Card (`.product-item-link`)**: `16px`, `font-weight: 600`, `color: #000000`, `text-transform: uppercase`, cắt 1 dòng (`text-overflow: ellipsis`).
  - **Giá sản phẩm trên Card (`.price`)**: `16px`, `font-weight: 400` (hoặc `500`), `color: #656565` (giá khuyến mãi `#000000`, giá cũ gạch ngang `#DB2C38`).
  - **Tiêu đề trang Chi tiết sản phẩm (`h1.page-title`)**: `24px`, `font-weight: 400` – `600`, `color: #000000`, `text-transform: uppercase`.
  - **Mã SP (SKU)**: `14px`, `font-weight: 600`, `color: #656565`, `text-transform: uppercase`.
  - **Nút CTA chính (`Thêm vào giỏ hàng`)**: `20px` (hoặc `16px`–`18px` trên màn nhỏ), `font-weight: 700`, `color: #FFFAFA`.

---

## 4. Quy chuẩn Component Đặc trưng của Owen.vn

### 4.1. Header & Thanh điều hướng
- **Top Bar phụ (tùy chọn)**: Nền `#FFFFFF`, chữ `#323232`, `14px`, chứa link nhanh (*Tài khoản, Yêu thích, Đăng nhập*).
- **Main Header**: Nền `#000000`, cao `72px`, căn giữa theo trục dọc (`display: flex; align-items: center; justify-content: space-between`), sticky khi cuộn trang.
- **Ô tìm kiếm trên Header**: Tối giản, nền trong suốt hoặc trắng mờ `rgba(255, 255, 255, 0.1)`, chữ trắng, viền mảnh.

### 4.2. Lưới sản phẩm & Product Card (`.product-item-info`)
- **Grid**: `display: grid; grid-template-columns: repeat(4, 1fr); gap: 20px;` (Tablet: 2–3 cột, Mobile: 2 cột `gap: 12px`).
- **Ảnh sản phẩm**: Khung vuông `1:1` (`355x355px`) hoặc dọc `3:4`, `border-radius: 0px`, hiệu ứng zoom nhẹ `transform: scale(1.03)` khi hover.
- **Swatches màu dưới ảnh**: Các ô màu kích thước `25px x 24px`, `border-radius: 6px`, ô đang chọn có `border: 1px solid #000000`.
- **Tên & Giá**: Xếp dọc ngay ngắn bên dưới swatch màu, tên in hoa `16px` đậm `600`, dòng giá bên dưới kèm badge phần trăm giảm (nếu có).

### 4.3. Trang Chi tiết Sản phẩm (PDP) & Chọn Biến thể
- **Swatches Kích thước (Size Pill)**: Kích thước `55px x 40px`, `font-size: 12px`, `font-weight: 600`, `border-radius: 6px`, nền mặc định `#F3F3F3`, chữ `#262626`. Khi được chọn (active): nền `#000000`, chữ `#FFFFFF`. Khi hết hàng: làm mờ `opacity: 0.4` và gạch chéo.
- **Bộ chọn số lượng (Quantity Box)**: Hai nút `-` và `+` viền `1px solid #BABABA`, bo góc trái/phải `4px`, ô nhập số ở giữa `font-size: 16px`, `font-weight: 700`.
- **Nút hành động (CTA Buttons)**:
  - **Thêm vào giỏ hàng**: Nền `#000000`, chữ `#FFFAFA`, cao `52px`–`60px`, `border-radius: 8px`, `font-weight: 700`, hover chuyển sang `#242424`.
  - **Mua ngay**: Nền `#000000` hoặc viền `#000000` chữ in hoa `16px`, `font-weight: 700`, `border-radius: 5px`.
  - **Nút phụ (Tìm cửa hàng / So sánh / Hủy)**: Nền `#DADADA` hoặc `#F3F3F3`, chữ `#000000`, `border-radius: 5px`, `font-size: 14px`.

### 4.4. Giao diện Quản trị (Admin / Quản lý Sản phẩm, Danh mục, Đơn hàng)
- Đồng bộ ngôn ngữ thiết kế Monochrome của Owen:
  - Sidebar / Topbar màu `#000000` hoặc `#121212`, chữ `#FFFFFF`.
  - Bảng dữ liệu (Table) nền `#FFFFFF`, header bảng nền `#F5F5F5` chữ in hoa `12px`–`13px` đậm `600` màu `#323232`, đường kẻ ngang `#E5E5E5`.
  - Nút chính (Lưu / Thêm mới) màu `#000000` chữ `#FFFFFF` bo góc `6px`; nút xóa/cảnh báo dùng `#DB2C38`.

---

## 5. Quy chuẩn Clean Code React & Kiến trúc Frontend (GitHub Best Practices)

Tổng hợp từ `bulletproof-react`, `vercel-react-best-practices`, `awesome-cursorrules` và quy tắc nội bộ của dự án:

1. **Kiến trúc Feature-based (`frontend/src/features/<ten_module>/`)**:
   - Mỗi module giữ riêng `*Page.jsx`, `*Page.css`, `*Api.js` và các sub-components trong thư mục của mình để nhóm 5 thành viên làm việc độc lập không xung đột Git.
2. **Single Responsibility & Giới hạn độ dài Component**:
   - Chia nhỏ giao diện phức tạp thành các component con rõ ràng (ví dụ: `ProductCard`, `VariantMatrix`, `QuickAddModal`, `FilterSidebar`).
   - Không nhồi nhét logic gọi API phức tạp vào JSX; tách toàn bộ hàm gọi HTTP sang `*Api.js` hoặc custom hook.
3. **Bắt buộc xử lý đủ 4 trạng thái UI (4-State UI Discipline)**:
   - Mọi màn hình tải dữ liệu phải xử lý tường minh: `Loading` (skeleton/spinner gọn gàng), `Error` (thông báo lỗi rõ ràng), `Empty` (trạng thái trống có hướng dẫn hành động), và `Success` (hiển thị dữ liệu).
   - Sử dụng **Early Return** (`if (loading) return ...;`) để tránh lồng khối `if/else` hoặc toán tử 3 ngôi nhiều tầng trong JSX.
4. **Trạng thái Dẫn xuất (Derived State)**:
   - Không dùng `useEffect` + `useState` dư thừa cho dữ liệu có thể tính trực tiếp trong lúc render (ví dụ: tổng số biến thể đang được tích chọn, lọc danh sách theo từ khóa).
5. **Accessibility (WCAG AA) & Tương tác**:
   - Dùng thẻ HTML ngữ nghĩa (`<header>`, `<nav>`, `<main>`, `<section>`, `<footer>`, `<button>`).
   - Mọi phần tử tương tác phải có trạng thái `:hover`, `:focus-visible`, và `:disabled` rõ ràng.
6. **Quy tắc Tối thượng của Dự án Torano-Shop**:
   - **TUYỆT ĐỐI KHÔNG VIẾT COMMENT** (`//`, `/* ... */`, `{/* ... */}`) trong bất kỳ file code nào (`.js`, `.jsx`, `.css`, `.java`). Tên biến và tên hàm phải tự mô tả ý nghĩa (Self-Documenting Code).
   - **Import đầy đủ ở đầu file**, xóa toàn bộ biến và import thừa trước khi hoàn tất.
   - Luôn chạy `npm run build` trong thư mục `frontend` để kiểm chứng không có lỗi cú pháp hay lỗi bundle trước khi bàn giao.
