package vn.iotstar.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.dto.RegisterDTO;
import vn.iotstar.entity.User;
import vn.iotstar.repository.*;
import vn.iotstar.service.*;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;

    @Override
    public void register(RegisterDTO dto) {
        if (userRepository.existsByUsername(dto.getUsername()))
            throw new IllegalArgumentException("Username đã tồn tại");
        if (userRepository.existsByEmail(dto.getEmail()))
            throw new IllegalArgumentException("Email đã tồn tại");
        if (!dto.getPassword().equals(dto.getConfirmPassword()))
            throw new IllegalArgumentException("Mật khẩu xác nhận không đúng");
        userRepository.save(User.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .fullName(dto.getFullName())
                .role(roleRepository.findByName("ROLE_USER")
                        .orElseThrow(() -> new IllegalStateException("Chưa có ROLE_USER")))
                .build());
        otpService.sendRegisterOtp(dto.getEmail());
    }

    @Override
    public boolean verifyRegister(String email, String otp) {
        if (!otpService.verifyRegisterOtp(email, otp)) return false;
        get(email).setEnabled(true);
        return true;
    }

    @Override
    public void resendRegisterOtp(String email) {
        if (get(email).isEnabled())
            throw new IllegalArgumentException("Tài khoản đã được xác thực");
        otpService.sendRegisterOtp(email);
    }

    @Override
    public void forgotPassword(String email) {
        get(email);
        otpService.sendResetPasswordOtp(email);
    }

    @Override
    public boolean verifyResetOtp(String email, String otp) {
        return otpService.verifyResetPasswordOtp(email, otp);
    }

    @Override
    public void resetPassword(String email, String password) {
        get(email).setPassword(passwordEncoder.encode(password));
    }

    private User get(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Email không tồn tại"));
    }
}
