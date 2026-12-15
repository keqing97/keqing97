package com.aidrama.dto;

import com.aidrama.entity.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank(message = "用户名不能为空")
            @Size(min = 3, max = 30, message = "用户名长度需在 3-30 之间")
            @Pattern(regexp = "^[A-Za-z0-9_]+$", message = "用户名只能包含字母、数字、下划线")
            String username,
            @NotBlank(message = "密码不能为空")
            @Size(min = 6, max = 64, message = "密码长度需在 6-64 之间")
            String password,
            @Size(max = 30, message = "昵称最长 30 个字符")
            String nickname,
            @Email(message = "邮箱格式不正确")
            @Size(max = 100, message = "邮箱最长 100 个字符")
            String email) {
    }

    public record LoginRequest(
            @NotBlank(message = "用户名不能为空") String username,
            @NotBlank(message = "密码不能为空") String password) {
    }

    public record UserView(Long id, String username, String nickname, String email,
                           String role, boolean enabled, LocalDateTime createdAt) {
        public static UserView from(User user) {
            return new UserView(user.getId(), user.getUsername(), user.getNickname(), user.getEmail(),
                    user.getRole().name(), user.isEnabled(), user.getCreatedAt());
        }
    }

    public record AuthResponse(String token, UserView user) {
    }
}
