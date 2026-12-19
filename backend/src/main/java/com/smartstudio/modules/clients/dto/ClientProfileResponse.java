package com.smartstudio.modules.clients.dto;

import com.smartstudio.modules.clients.Client;

public record ClientProfileResponse(
        Long clientId,
        Long accountId,
        String fullName,
        String email,
        String phone,
        String address,
        String preferredContact,
        String notes
) {
    public static ClientProfileResponse from(Client c) {
        return new ClientProfileResponse(
                c.getClientId(),
                c.getAccount().getAccountId(),
                c.getAccount().getFullName(),
                c.getAccount().getEmail(),
                c.getAccount().getPhone(),
                c.getAddress(),
                c.getPreferredContact(),
                c.getNotes()
        );
    }
}
