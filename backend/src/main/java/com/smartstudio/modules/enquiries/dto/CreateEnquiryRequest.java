package com.smartstudio.modules.enquiries.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CreateEnquiryRequest(
        Long clientId,
        @NotNull Long serviceTypeId,
        @NotNull LocalDate eventDate,
        @NotBlank @Size(max = 255) String venue,
        String details,
        @Size(max = 60) String source
) {
}
