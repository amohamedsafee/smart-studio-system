package com.smartstudio.modules.accounts.dto;

import com.smartstudio.modules.accounts.Account;
import com.smartstudio.modules.accounts.Role;
import java.time.LocalDateTime;

public record AccountResponse(
        Long accountId,
        String fullName,
        String email,
        String phone,
        Role role,
        boolean active,
        LocalDateTime createdAt
) {
    public static AccountResponse from(Account a) {
        return new AccountResponse(
                a.getAccountId(),
                a.getFullName(),
                a.getEmail(),
                a.getPhone(),
                a.getRole(),
                a.isActive(),
                a.getCreatedAt()
        );
    }
}
