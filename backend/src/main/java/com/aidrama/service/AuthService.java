package com.aidrama.service;

import com.aidrama.common.PageView;
import com.aidrama.dto.AuthDtos.AuthResponse;
import com.aidrama.dto.AuthDtos.LoginRequest;
import com.aidrama.dto.AuthDtos.RegisterRequest;
import com.aidrama.dto.AuthDtos.UserView;
import com.aidrama.entity.Role;
import com.aidrama.entity.User;
import com.aidrama.exception.ApiException;
import com.aidrama.repository.UserRepository;
import com.aidrama.security.AuthUser;
import com.aidrama.security.JwtService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String username = request.username().trim();
        if (userRepository.existsByUsername(username)) {
            throw new ApiException(HttpStatus.CONFLICT, "用户名已存在");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setNickname(StringUtils.hasText(request.nickname()) ? request.nickname().trim() : username);
        user.setEmail(StringUtils.hasText(request.email()) ? request.email().trim() : null);
        user.setRole(Role.USER);
        user.setEnabled(true);
        userRepository.save(user);
        return issueToken(user);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "用户名或密码错误"));
        if (!user.isEnabled()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "账号已被禁用");
        }
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
        }
        return issueToken(user);
    }

    public UserView me(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "用户不存在"));
        return UserView.from(user);
    }

    public PageView<UserView> listUsers(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        Page<User> result = userRepository.findAll(PageRequest.of(safePage, safeSize, Sort.by(Sort.Order.desc("id"))));
        List<UserView> content = result.getContent().stream().map(UserView::from).toList();
        return PageView.of(result, content);
    }

    private AuthResponse issueToken(User user) {
        AuthUser authUser = new AuthUser(user.getId(), user.getUsername(), user.getRole());
        return new AuthResponse(jwtService.generate(authUser), UserView.from(user));
    }
}
