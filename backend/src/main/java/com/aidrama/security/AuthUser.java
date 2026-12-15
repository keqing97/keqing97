package com.aidrama.security;

import com.aidrama.entity.Role;

public record AuthUser(Long id, String username, Role role) {
}
