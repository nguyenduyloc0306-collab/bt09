package vn.iotstar.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;
import java.math.BigDecimal;

@Data
public class LoginDTO {
    @NotBlank private String username;
    @NotBlank private String password;
}
