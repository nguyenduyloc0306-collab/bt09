package vn.iotstar.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import vn.iotstar.dto.UserDTO;
import vn.iotstar.entity.User;
import vn.iotstar.mapper.UserMapper;
import vn.iotstar.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        User user = userRepository.findByUsernameOrEmail(login, login)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Không tìm thấy username/email: " + login));

        // MapStruct chuyển entity -> DTO; password không nằm trong DTO nên lấy từ entity
        UserDTO dto = userMapper.toDTO(user);

        return new CustomUserDetails(
                dto.getId(),
                dto.getUsername(),
                dto.getEmail(),
                user.getPassword(),
                dto.getFullName(),
                dto.getImages(),
                dto.getRoleName(),
                dto.isEnabled());
    }
}
