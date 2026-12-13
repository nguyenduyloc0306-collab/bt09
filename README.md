# springboot1-9: Custom Login (Spring Boot 4 + Spring Security 7 + MapStruct + Thymeleaf)


## Chạy với SQL Server
1. CREATE DATABASE springboot1-9;
2. Sửa tài khoản trong `src/main/resources/application.properties`.
3. `mvn spring-boot:run`

## Chạy thử không cần SQL Server
    mvn spring-boot:run -Dspring-boot.run.profiles=h2

## Kiểm thử
    mvn test

Mở http://localhost:8081, đăng nhập `user01` hoặc `user01@gmail.com`, mật khẩu `123456`.
