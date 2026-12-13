package vn.iotstar.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;
import java.math.BigDecimal;

@Data
public class VerifyOtpDTO {
    @NotBlank @Email private String email;
    @NotBlank @Size(min = 6, max = 6) private String otp;
}
