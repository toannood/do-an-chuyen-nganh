# 🛍️ Torano-Shop (Đồ Án Chuyên Ngành)

Hệ thống Backend / Web Application thương mại điện tử thời trang **Torano-Shop**, được xây dựng bằng **Java 17**, **Spring Boot**, và **MySQL 8.0**.
---

## 🛠️ 1. Yêu cầu cài đặt trên máy

1. **Java 17 (JDK 17)**: Kiểm tra bằng lệnh `java -version`
2. **Docker Desktop**: Dùng để chạy MySQL 8.0 và phpMyAdmin.

---

## 🚀 2. Hướng dẫn chạy dự án (Chỉ 2 bước sau khi Clone)

### Bước 1: Khởi động Database (MySQL + phpMyAdmin) bằng Docker
Mở Terminal / PowerShell tại thư mục gốc của dự án và chạy:

```bash
docker compose up -d
```

Lệnh này sẽ tự động tải và chạy ngầm:
- **MySQL 8.0** tại cổng **`3307`**.
- **phpMyAdmin** tại địa chỉ: 👉 **[http://localhost:8082](http://localhost:8082)** *(Tự động đăng nhập thẳng vào Database, không cần nhập mật khẩu)*.

### Bước 2: Chạy ứng dụng Spring Boot
- **Cách 1 (Trên IntelliJ IDEA)**: Mở file `src/main/java/com/quy/toranoshop/ToranoShopApplication.java` và bấm nút **Run (▶️)**.
- **Cách 2 (Bằng dòng lệnh Terminal)**:
  - Trên Windows:
    ```powershell
    .\mvnw.cmd spring-boot:run
    ```
  - Trên macOS / Linux:
    ```bash
    ./mvnw spring-boot:run
    ```

Ứng dụng sẽ chạy tại: 👉 **[http://localhost:8080](http://localhost:8080)**

---

## 🗄️ 3. Thông tin kết nối Database (Dành cho DataGrip / DBeaver / MySQL Workbench)

Nếu bạn muốn kết nối bằng phần mềm quản lý DB bên ngoài hoặc tab Database của IntelliJ, sử dụng thông tin mặc định sau:

| Thông số | Giá trị mặc định | Ghi chú |
| :--- | :--- | :--- |
| **Host** | `localhost` | |
| **Port** | `3307` | Tránh trùng cổng 3306 của máy cá nhân |
| **Database** | `torano_shop` | Tự động tạo khi khởi chạy |
| **Username (App)** | `torano_user` | Dùng trong `application.yaml` |
| **Password (App)** | `torano_pass` | Dùng trong `application.yaml` |
| **Root Username** | `root` | Quyền quản trị cao nhất |
| **Root Password** | `rootpassword` | |

> 💡 **Quản lý nhanh trên trình duyệt**: Chỉ cần mở **[http://localhost:8082](http://localhost:8082)** là vào thẳng giao diện **phpMyAdmin**.

---

## ⚙️ 4. Xử lý khi máy bị trùng cổng (Port 3307, 8080, 8082)

Dự án đã mặc định dùng cổng **`3307`** cho MySQL Docker và **`8082`** cho phpMyAdmin để tránh trùng với cổng `3306` / `8081` trên máy cá nhân. Nếu cổng `3307`, `8080` hoặc `8082` trên máy bạn vẫn bị trùng, bạn **không được sửa trực tiếp file `docker-compose.yml`** (để tránh ảnh hưởng các thành viên khác khi push code). Thay vào đó:

1. Copy file `.env.example` thành file `.env` (File `.env` đã được đưa vào `.gitignore` nên chỉ có tác dụng trên máy của riêng bạn):
   ```bash
   cp .env.example .env
   ```
2. Mở file `.env` và đổi cổng theo ý muốn (ví dụ đổi `MYSQL_PORT=3308`), sau đó chạy lại `docker compose up -d`.

---

## 🐳 5. Các lệnh Docker hữu ích cho nhóm

- **Bật MySQL + phpMyAdmin**:
  ```bash
  docker compose up -d
  ```
- **Tắt các container (Dữ liệu trong DB vẫn được giữ nguyên)**:
  ```bash
  docker compose stop
  ```
- **Xóa sạch Database để làm mới từ đầu (Reset DB)**:
  ```bash
  docker compose down -v
  docker compose up -d
  ```
- **Chạy toàn bộ cả Backend Java lẫn MySQL bên trong Docker**:
  ```bash
  docker compose --profile full up -d --build
  ```
