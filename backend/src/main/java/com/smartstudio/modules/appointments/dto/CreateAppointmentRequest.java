package com.smartstudio.modules.appointments.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record CreateAppointmentRequest(
        @NotNull Long enquiryId,
        @NotNull LocalDateTime startAt,
        @NotNull LocalDateTime endAt
) {
}
