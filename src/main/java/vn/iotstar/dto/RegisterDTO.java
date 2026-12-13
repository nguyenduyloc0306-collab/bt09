package vn.iotstar.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;
import java.math.BigDecimal;

@Data
public class RegisterDTO {
    @NotBlank(message = "Username không được để trống") @Size(max = 50)
    private String username;
    @NotBlank(message = "Email không được để trống") @Email(message = "Email không hợp lệ") @Size(max = 150)
    private String email;
    @NotBlank(message = "Mật khẩu không được để trống") @Size(min = 6, message = "Mật khẩu tối thiểu 6 ký tự")
    private String password;
    @NotBlank(message = "Xác nhận mật khẩu")
    private String confirmPassword;
    @NotBlank(message = "Họ tên không được để trống") @Size(max = 500)
    private String fullName;
}
