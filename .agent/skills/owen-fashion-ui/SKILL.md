---
name: owen-fashion-ui
description: Thiết kế và lập trình giao diện Frontend thương mại điện tử thời trang nam theo đúng phong cách Owen Fashion (owen.vn) kết hợp chuẩn Clean Code React (bulletproof-react, vercel-react-best-practices). Kích hoạt khi xây dựng trang chủ, danh mục, chi tiết sản phẩm, giỏ hàng, thanh toán hoặc trang quản trị của Torano-Shop.
---

# Owen Fashion UI/UX & React Clean Code Skill

Skill này cung cấp bộ thông số thiết kế trích xuất trực tiếp từ [Owen Fashion (`https://owen.vn/`)](https://owen.vn/) cùng các mẫu CSS/JSX chuẩn Clean Code để xây dựng giao diện **Torano-Shop**.

---

## 1. Bảng Thông Số Thiết Kế Thực Tế Từ `owen.vn` (Design Spec)

| Thành phần | Thuộc tính | Giá trị chuẩn từ `owen.vn` |
|---|---|---|
| **Body** | Font / Size / Color / Bg | `'SVN-Gilroy', 'Plus Jakarta Sans', 'Montserrat', sans-serif` / `14px` / `#323232` (`rgb(50,50,50)`) / `#FFFFFF` |
| **Header (`.page-header`)** | Height / Bg / Text | `72px` / `#000000` (`rgb(0,0,0)`) / `#FFFFFF` (`14px`, `font-weight: 600`) |
| **Mega Menu Link** | Font Size / Weight / Transform | `16px` / `400` / `capitalize` |
| **Product Grid** | Layout / Gap | Flex hoặc Grid 4 cột (Desktop), 2 cột (Mobile) / `gap: 20px` |
| **Product Card** | Width / Bg / Border / Shadow | `100%` (chuẩn `355px`) / Transparent / `none` / `none` (`border-radius: 0px`) |
| **Product Image** | Tỷ lệ / Hover | `1:1` (`355x355px`) hoặc `3:4` / Zoom nhẹ `scale(1.03)` trong khung `overflow: hidden` |
| **Product Card Title** | Font Size / Weight / Color / Case | `16px` / `600` / `#000000` / `uppercase` |
| **Product Card Price** | Font Size / Weight / Color | Giá bán: `16px`, `400`–`500`, `#656565` (hoặc `#000000`); Giá gốc/Sale: `#DB2C38` (`rgb(219,44,56)`) |
| **PDP Title (`h1`)** | Font Size / Weight / Color / Case | `24px` / `400`–`600` / `#000000` / `uppercase` |
| **PDP SKU** | Font Size / Weight / Color / Case | `14px` / `600` / `#656565` (`rgb(101,101,101)`) / `uppercase` |
| **Color Swatch** | Size / Radius / Active Border | `25px x 24px` / `border-radius: 6px` / `1px solid #000000` |
| **Size Swatch (Pill)** | Size / Radius / Bg / Text | `55px x 40px` / `border-radius: 6px` / Mặc định `#F3F3F3` chữ `#262626` (`12px`, `600`), Active: `#000000` chữ `#FFFFFF` |
| **Quantity Input** | Border / Radius / Font | Nút `-`/`+` viền `1px solid #BABABA`, bo góc `4px 0 0 4px` và `0 4px 4px 0`, chữ `16px` đậm `700` |
| **Primary CTA (`Thêm vào giỏ`)** | Height / Bg / Color / Radius / Font | `60px` (hoặc `52px`) / `#000000` / `#FFFAFA` / `border-radius: 8px` / `20px` (hoặc `16px`), `700` |
| **Secondary CTA (`Mua ngay`)** | Bg / Color / Radius / Font | `#000000` (hoặc outline `#000000`) / `#FFFFFF` / `border-radius: 5px` / `16px`, `700`, `uppercase` |
| **Neutral Button (`Tìm cửa hàng`)** | Bg / Color / Radius / Font | `#DADADA` (`rgb(218,218,218)`) / `#000000` / `border-radius: 5px` / `14px`, `400` |
| **Footer (`.page-footer`)** | Bg / Title / Link | `#000000` (hoặc `#121212`) / Title `14px` `600` `#FFFFFF` uppercase / Text `12px`–`14px` `#FFFFFF` |

---

## 2. Bộ CSS Variables Chuẩn (`index.css` / Component CSS)

Khi khởi tạo hoặc nâng cấp giao diện, đảm bảo các biến gốc sau có mặt trong `frontend/src/index.css`:

```css
@import url('https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap');

:root {
  --owen-font: 'SVN-Gilroy', 'Plus Jakarta Sans', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
  --owen-black: #000000;
  --owen-dark: #242424;
  --owen-charcoal: #121212;
  --owen-text: #323232;
  --owen-muted: #656565;
  --owen-light-gray: #878787;
  --owen-white: #FFFFFF;
  --owen-snow: #FFFAFA;
  --owen-surface: #F5F5F5;
  --owen-pill-bg: #F3F3F3;
  --owen-neutral-btn: #DADADA;
  --owen-red: #DB2C38;
  --owen-border: #E5E5E5;
  --owen-border-strong: #BABABA;
  --owen-radius-sm: 4px;
  --owen-radius-md: 6px;
  --owen-radius-lg: 8px;
  --owen-container: 1440px;
}

body {
  font-family: var(--owen-font);
  font-size: 14px;
  font-weight: 400;
  color: var(--owen-text);
  background-color: var(--owen-white);
  margin: 0;
  padding: 0;
  -webkit-font-smoothing: antialiased;
}
```

---

## 3. Quy Trình Thực Thi Clean Code Frontend (4 Bước)

1. **Bước 1 — Phân tích Layout & Chia nhỏ Component (Decomposition)**:
   - Tuyệt đối không viết 1 file JSX quá dài chứa cả Header, Filter, Grid, Modal.
   - Tách thành các khối độc lập có trách nhiệm đơn nhất (Single Responsibility).
2. **Bước 2 — Tách Biệt Logic Gọi API & Trạng Thái**:
   - Đặt hàm gọi `fetch`/`axios` trong `*Api.js`.
   - Trong component chỉ quản lý state thiết yếu; tính toán dữ liệu dẫn xuất (derived state) trực tiếp khi render thay vì lạm dụng `useEffect`.
3. **Bước 3 — Áp Dụng Chuẩn Giao Diện Owen.vn & 4 Trạng Thái UI**:
   - Đảm bảo đủ 4 trạng thái: `Loading`, `Error`, `Empty`, `Success`.
   - Sử dụng đúng bảng màu Monochrome (`#000000`, `#323232`, `#656565`, `#F3F3F3`, `#DB2C38`), tên sản phẩm in hoa `16px` `600`, card phẳng không bóng đổ.
4. **Bước 4 — Kiểm Tra Ràng Buộc Dự Án (Finish Gate)**:
   - Không có bất kỳ dòng comment nào trong `.js`, `.jsx`, `.css`.
   - Import đầy đủ ở đầu file, không dư biến thừa.
   - Chạy `npm run build` tại `frontend/` để xác nhận build thành công 100%.
