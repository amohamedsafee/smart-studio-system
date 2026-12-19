package com.smartstudio.modules.clients.dto;

import jakarta.validation.constraints.Size;

public record UpdateClientProfileRequest(
        @Size(max = 120) String fullName,
        @Size(max = 30) String phone,
        @Size(max = 255) String address,
        @Size(max = 50) String preferredContact,
        String notes
) {
}
