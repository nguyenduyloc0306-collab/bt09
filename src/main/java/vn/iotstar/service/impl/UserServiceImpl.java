package vn.iotstar.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.dto.UserDTO;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.mapper.UserMapper;
import vn.iotstar.repository.*;
import vn.iotstar.service.UserService;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final ProductRepository productRepository;
    private final UserMapper mapper;
    private final PasswordEncoder passwordEncoder;

    @Override @Transactional(readOnly = true)
    public Page<UserDTO> findAll(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1),
                Sort.by(Sort.Direction.DESC, "id"));
        Page<User> users = userRepository.search(keyword == null ? "" : keyword, pageable);

        // Đếm product cho cả trang bằng 1 query (tránh N+1)
        Map<Long, Long> counts = new HashMap<>();
        if (users.hasContent()) {
            userRepository.countProductsForUsers(users.map(User::getId).getContent())
                    .forEach(row -> counts.put((Long) row[0], (Long) row[1]));
        }
        return users.map(user -> {
            UserDTO dto = mapper.toDTO(user);
            dto.setProductCount(counts.getOrDefault(user.getId(), 0L));
            return dto;
        });
    }

    @Override @Transactional(readOnly = true)
    public UserDTO findById(Long id) {
        UserDTO dto = mapper.toDTO(get(id));
        dto.setProductCount(productRepository.countByUserId(id));
        return dto;
    }

    @Override
    public UserDTO create(UserDTO dto) {
        if (userRepository.existsByUsername(dto.getUsername()))
            throw new IllegalArgumentException("Username đã tồn tại");
        if (userRepository.existsByEmail(dto.getEmail()))
            throw new IllegalArgumentException("Email đã tồn tại");
        User user = mapper.toEntity(dto);
        user.setRole(role(dto.getRoleName()));
        user.setPassword(passwordEncoder.encode("123456"));
        return mapper.toDTO(userRepository.save(user));
    }

    @Override
    public UserDTO update(Long id, UserDTO dto) {
        User user = get(id);
        if (!user.getUsername().equalsIgnoreCase(dto.getUsername())
                && userRepository.existsByUsername(dto.getUsername()))
            throw new IllegalArgumentException("Username đã tồn tại");
        if (!user.getEmail().equalsIgnoreCase(dto.getEmail())
                && userRepository.existsByEmail(dto.getEmail()))
            throw new IllegalArgumentException("Email đã tồn tại");
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setFullName(dto.getFullName());
        user.setEnabled(dto.isEnabled());
        user.setRole(role(dto.getRoleName()));
        return mapper.toDTO(userRepository.save(user));
    }

    @Override
    public void delete(Long id) {
        User user = get(id);
        if (productRepository.countByUserId(id) > 0)
            throw new IllegalArgumentException("User còn sản phẩm, hãy xóa sản phẩm trước");
        userRepository.delete(user);
    }

    @Override @Transactional(readOnly = true)
    public long countUsers() { return userRepository.count(); }

    @Override @Transactional(readOnly = true)
    public long countProducts(Long userId) { return productRepository.countByUserId(userId); }

    private User get(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User không tồn tại"));
    }

    private Role role(String name) {
        return roleRepository.findByName(name == null || name.isBlank() ? "ROLE_USER" : name)
                .orElseThrow(() -> new IllegalArgumentException("Role không tồn tại"));
    }
}
