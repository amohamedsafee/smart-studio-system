package com.smartstudio.modules.bookings.dto;

import com.smartstudio.modules.bookings.Booking;
import com.smartstudio.modules.bookings.BookingStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record BookingResponse(
        Long bookingId,
        Long enquiryId,
        String enquiryReferenceCode,
        String referenceCode,
        String clientName,
        String serviceTypeTitle,
        LocalDateTime confirmedAt,
        LocalDate eventDate,
        String venue,
        BigDecimal agreedAmount,
        BookingStatus status
) {
    public static BookingResponse from(Booking b) {
        return new BookingResponse(
                b.getBookingId(),
                b.getEnquiry().getEnquiryId(),
                b.getEnquiry().getReferenceCode(),
                b.getReferenceCode(),
                b.getEnquiry().getClient().getAccount().getFullName(),
                b.getEnquiry().getServiceType().getTitle(),
                b.getConfirmedAt(),
                b.getEventDate(),
                b.getVenue(),
                b.getAgreedAmount(),
                b.getStatus()
        );
    }
}
