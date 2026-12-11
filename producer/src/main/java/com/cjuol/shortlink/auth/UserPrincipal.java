package com.cjuol.shortlink.auth;

import com.cjuol.shortlink.user.UserRole;

public record UserPrincipal(Long id, String email, UserRole role) {
}
