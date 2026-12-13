package vn.iotstar.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import vn.iotstar.entity.*;
import vn.iotstar.entity.Role;
import vn.iotstar.repository.*;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner init(RoleRepository roles, UserRepository users, PasswordEncoder encoder,
                           @Value("${app.admin.password}") String adminPassword) {
        return args -> {
            roles.findByName("ROLE_USER")
                    .orElseGet(() -> roles.save(Role.builder().name("ROLE_USER").build()));
            Role admin = roles.findByName("ROLE_ADMIN")
                    .orElseGet(() -> roles.save(Role.builder().name("ROLE_ADMIN").build()));
            if (!users.existsByUsername("admin") && !users.existsByEmail("admin@shop.local")) {
                users.save(User.builder().username("admin").email("admin@shop.local")
                        .fullName("Administrator").password(encoder.encode(adminPassword))
                        .enabled(true).role(admin).build());
            }
        };
    }
}
