package com.smartstudio.modules.bookings.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ConvertEnquiryRequest(
        @NotNull LocalDate eventDate,
        @NotBlank @Size(max = 255) String venue,
        @NotNull @DecimalMin("0.00") BigDecimal agreedAmount
) {
}
