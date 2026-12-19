package com.smartstudio.modules.auth.dto;

import com.smartstudio.modules.accounts.Role;

public record AuthResponse(
        String token,
        Long accountId,
        String fullName,
        String email,
        Role role
) {
}
