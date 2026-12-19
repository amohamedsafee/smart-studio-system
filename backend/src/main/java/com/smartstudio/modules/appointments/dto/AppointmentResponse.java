package com.smartstudio.modules.appointments.dto;

import com.smartstudio.modules.appointments.Appointment;
import com.smartstudio.modules.appointments.AppointmentStatus;
import java.time.LocalDateTime;

public record AppointmentResponse(
        Long appointmentId,
        Long enquiryId,
        String enquiryReferenceCode,
        Long staffId,
        LocalDateTime startAt,
        LocalDateTime endAt,
        AppointmentStatus status
) {
    public static AppointmentResponse from(Appointment a) {
        return new AppointmentResponse(
                a.getAppointmentId(),
                a.getEnquiry().getEnquiryId(),
                a.getEnquiry().getReferenceCode(),
                a.getStaff() != null ? a.getStaff().getStaffId() : null,
                a.getStartAt(),
                a.getEndAt(),
                a.getStatus()
        );
    }
}
