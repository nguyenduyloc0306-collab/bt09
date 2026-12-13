package vn.iotstar.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;
import java.math.BigDecimal;

@Data
public class ResetPasswordDTO {
    @NotBlank @Email private String email;
    @NotBlank @Size(min = 6, message = "Mật khẩu tối thiểu 6 ký tự") private String password;
    @NotBlank private String confirmPassword;
}
