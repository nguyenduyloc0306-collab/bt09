package vn.iotstar.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.entity.OtpToken;
import vn.iotstar.repository.OtpTokenRepository;
import vn.iotstar.service.*;
import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class OtpServiceImpl implements OtpService {
    private static final int MAX_ATTEMPTS = 5;
    private static final int OTP_MINUTES = 5;
    private static final int RESEND_SECONDS = 60;

    private final OtpTokenRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final SecureRandom random = new SecureRandom();

    @Override
    public void sendRegisterOtp(String email) {
        send(email, "REGISTER", "Shop - Xác nhận đăng ký tài khoản");
    }

    @Override
    public void sendResetPasswordOtp(String email) {
        send(email, "RESET_PASSWORD", "Shop - OTP đặt lại mật khẩu");
    }

    @Override
    public boolean verifyRegisterOtp(String email, String otp) { return verify(email, otp, "REGISTER"); }

    @Override
    public boolean verifyResetPasswordOtp(String email, String otp) { return verify(email, otp, "RESET_PASSWORD"); }

    private void send(String email, String type, String subject) {
        repository.findTopByEmailAndTypeOrderByCreatedAtDesc(email, type)
                .filter(t -> t.getCreatedAt().isAfter(LocalDateTime.now().minusSeconds(RESEND_SECONDS)))
                .ifPresent(t -> {
                    throw new IllegalArgumentException("Vui lòng chờ 60 giây trước khi gửi lại OTP");
                });
        repository.deleteByEmailAndType(email, type);
        String otp = "%06d".formatted(random.nextInt(1_000_000));
        repository.save(OtpToken.builder()
                .email(email).type(type)
                .otpHash(passwordEncoder.encode(otp))
                .expiresAt(LocalDateTime.now().plusMinutes(OTP_MINUTES))
                .createdAt(LocalDateTime.now())
                .build());
        emailService.sendOtp(email, otp, subject);
    }

    private boolean verify(String email, String otp, String type) {
        OtpToken token = repository
                .findTopByEmailAndTypeAndUsedFalseOrderByCreatedAtDesc(email, type)
                .orElse(null);
        if (token == null || token.getExpiresAt().isBefore(LocalDateTime.now())
                || token.getAttempts() >= MAX_ATTEMPTS) return false;
        token.setAttempts(token.getAttempts() + 1);
        boolean ok = passwordEncoder.matches(otp, token.getOtpHash());
        token.setUsed(ok);
        return ok;
    }
}
