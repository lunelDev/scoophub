package com.scoophub.backend.global.security;

import com.scoophub.backend.domain.user.Role;

public record AuthPrincipal(
        Long userId,
        String email,
        Role role
) {}
