# shop-springboot-4-1-1

Cần JDK 25 và Maven 3.6.3+.

1. Tạo database: `CREATE DATABASE webst3;`
2. Sửa file `.env` (SQL Server, Gmail App Password, Cloudinary).
3. Chạy tại thư mục chứa `pom.xml`: `mvn clean spring-boot:run`
4. Mở http://localhost:8080

Test (dùng H2 và mail giả, không cần cấu hình): `mvn clean test`

Role và tài khoản admin được tạo tự động: `admin` / `admin123` (đổi bằng ADMIN_PASSWORD trong .env trước lần chạy đầu).

Giới hạn: đổi role/khóa tài khoản chỉ có hiệu lực ở lần đăng nhập sau; tài khoản bị admin khóa vẫn có thể tự kích hoạt lại qua OTP đăng ký.
