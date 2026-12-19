package com.smartstudio.modules.enquiries.dto;

import com.smartstudio.modules.enquiries.Enquiry;
import com.smartstudio.modules.enquiries.EnquiryStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record EnquiryResponse(
        Long enquiryId,
        String referenceCode,
        Long clientId,
        String clientName,
        Long serviceTypeId,
        String serviceTypeTitle,
        LocalDate eventDate,
        String venue,
        String details,
        String source,
        EnquiryStatus status,
        LocalDateTime createdAt
) {
    public static EnquiryResponse from(Enquiry e) {
        return new EnquiryResponse(
                e.getEnquiryId(),
                e.getReferenceCode(),
                e.getClient().getClientId(),
                e.getClient().getAccount().getFullName(),
                e.getServiceType().getServiceTypeId(),
                e.getServiceType().getTitle(),
                e.getEventDate(),
                e.getVenue(),
                e.getDetails(),
                e.getSource(),
                e.getStatus(),
                e.getCreatedAt()
        );
    }
}
