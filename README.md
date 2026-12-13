# Ví dụ 1 — Login với Spring Boot 4 + Spring Security 7

Project minh họa nội dung **Ví dụ 1** trong PDF: đăng nhập bằng email/password, BCrypt, bảng `users` và `roles`, phân quyền USER/ADMIN, hiển thị thông tin tài khoản tại `header.html`, MapStruct và Thymeleaf (không dùng Layout Dialect).

## 1. Công nghệ

- Java 17+
- Spring Boot 4.1.1 (quản lý Spring Security 7 qua dependency management)
- Spring Data JPA / Hibernate
- Spring Security form login
- Thymeleaf, không cài Thymeleaf Layout Dialect
- MapStruct 1.6.3
- SQL Server + Microsoft JDBC Driver

## 2. Chuẩn bị SQL Server

Tạo database trước khi chạy:

```sql
CREATE DATABASE webst4;
GO
```

Nếu SQL Server của bạn dùng instance/port khác, cập nhật `DB_URL` trong `.env`.

## 3. Cấu hình kết nối

1. Sao chép `.env.example` thành `.env` ở cùng cấp `pom.xml`.
2. Sửa `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` theo SQL Server trên máy bạn.
3. Đổi `ADMIN_PASSWORD` và `USER_PASSWORD` nếu muốn.
4. Không commit `.env` lên GitHub (`.gitignore` đã loại trừ file này).

Ví dụ URL cho SQL Server local TCP 1433:

```properties
DB_URL=jdbc:sqlserver://localhost:1433;databaseName=webst4;encrypt=true;trustServerCertificate=true
```

`spring.jpa.hibernate.ddl-auto=update` sẽ tự tạo/cập nhật bảng `roles` và `users` khi ứng dụng khởi động lần đầu.

## 4. Chạy ứng dụng

Mở terminal tại thư mục chứa `pom.xml`:

```bash
mvn clean spring-boot:run
```

Hoặc đóng gói:

```bash
mvn clean package
java -jar target/spring-security-login-example1-1.0.0.jar
```

Mở: http://localhost:8088

## 5. Tài khoản demo

Mặc định lấy từ `.env.example` (có thể thay đổi trong `.env`):

| Vai trò | Email | Mật khẩu |
|---|---|---|
| ADMIN | admin@example.com | ChangeMe123! |
| USER | user@example.com | ChangeMe123! |

`DataInitializer` chỉ tạo tài khoản nếu email chưa tồn tại. Mật khẩu được mã hóa bằng BCrypt trước khi lưu; không lưu mật khẩu dạng rõ.

## 6. Kiểm tra chức năng

1. Vào `/login`, đăng nhập bằng một email demo.
2. Sau đăng nhập, header hiển thị họ tên, email và vai trò.
3. Đăng nhập ADMIN rồi mở `/dashboard`: truy cập thành công.
4. Đăng nhập USER rồi mở `/dashboard`: bị từ chối và chuyển đến trang 403.
5. Nhấn Đăng xuất: phiên đăng nhập bị hủy và chuyển về `/login?logout=true`.
6. Kiểm tra database: `users.password` chứa chuỗi BCrypt, `users.full_name` là NVARCHAR để lưu tiếng Việt.

## 7. Luồng xác thực

`POST /login` do Spring Security xử lý, không cần tự viết phương thức POST trong `AuthController`.

- `usernameParameter("email")`: tên input đăng nhập là `email`.
- `passwordParameter("password")`: tên input mật khẩu là `password`.
- `CustomUserDetailsService`: tìm user theo email và nạp role.
- `.roles(user.getRole().getName())`: role trong DB lưu `ADMIN` hoặc `USER`; Spring Security tự thêm tiền tố `ROLE_`.
- `PasswordEncoder`: kiểm tra mật khẩu bằng BCrypt.
- `GlobalModelAdvice` gọi `UserService` và MapStruct để đưa `UserDTO` vào model toàn cục, giúp header hiển thị thông tin người dùng.

## 8. Lưu ý

- Ví dụ dùng cấu hình mặc định cho môi trường học tập. Không sử dụng mật khẩu demo trong production.
- Bản thân máy chạy project cần truy cập được SQL Server qua TCP/IP; bật TCP/IP và kiểm tra port trong SQL Server Configuration Manager nếu kết nối thất bại.
- Nếu database đã có dữ liệu cũ, `DataInitializer` không ghi đè tài khoản đã tồn tại.
