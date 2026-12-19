package com.smartstudio.modules.accounts.dto;

import com.smartstudio.modules.accounts.Role;
import jakarta.validation.constraints.NotNull;

public record UpdateAccountRoleRequest(
        @NotNull Role role,
        @NotNull Boolean active
) {
}
