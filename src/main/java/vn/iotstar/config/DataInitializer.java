package vn.iotstar.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner initData(RoleRepository roles, UserRepository users, PasswordEncoder encoder,
            @Value("${app.demo.admin-email}") String adminEmail,
            @Value("${app.demo.admin-password}") String adminPassword,
            @Value("${app.demo.user-email}") String userEmail,
            @Value("${app.demo.user-password}") String userPassword) {
        return args -> {
            Role userRole = roles.findByNameIgnoreCase("USER")
                .orElseGet(() -> roles.save(new Role("USER")));
            Role adminRole = roles.findByNameIgnoreCase("ADMIN")
                .orElseGet(() -> roles.save(new Role("ADMIN")));

            if (!users.existsByEmailIgnoreCase(adminEmail)) {
                users.save(new User(adminEmail.toLowerCase(), encoder.encode(adminPassword),
                        "Quản trị viên hệ thống", adminRole));
            }
            if (!users.existsByEmailIgnoreCase(userEmail)) {
                users.save(new User(userEmail.toLowerCase(), encoder.encode(userPassword),
                        "Người dùng thử nghiệm", userRole));
            }
        };
    }
}
