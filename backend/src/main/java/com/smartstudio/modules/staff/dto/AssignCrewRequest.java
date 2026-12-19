package com.smartstudio.modules.staff.dto;

import com.smartstudio.modules.staff.BookingCrew;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record AssignCrewRequest(
        @NotNull Long staffId,
        @NotBlank String crewRole,
        @NotNull LocalDateTime startAt,
        @NotNull LocalDateTime endAt,
        LocalDateTime deadlineAt
) {
    public record CrewResponse(
            Long crewId,
            Long bookingId,
            Long staffId,
            String staffName,
            String crewRole,
            LocalDateTime startAt,
            LocalDateTime endAt,
            LocalDateTime deadlineAt
    ) {
        public static CrewResponse from(BookingCrew c) {
            return new CrewResponse(
                    c.getCrewId(),
                    c.getBooking().getBookingId(),
                    c.getStaff().getStaffId(),
                    c.getStaff().getAccount().getFullName(),
                    c.getCrewRole(),
                    c.getStartAt(),
                    c.getEndAt(),
                    c.getDeadlineAt()
            );
        }
    }
}
