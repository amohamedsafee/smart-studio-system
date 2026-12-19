package com.smartstudio.modules.enquiries.dto;

import com.smartstudio.modules.enquiries.ServiceType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ServiceTypeDto(
        Long serviceTypeId,
        @NotBlank @Size(max = 120) String title,
        String description,
        @NotNull @Min(15) Integer defaultDuration,
        boolean activeFlag
) {
    public static ServiceTypeDto from(ServiceType s) {
        return new ServiceTypeDto(s.getServiceTypeId(), s.getTitle(), s.getDescription(), s.getDefaultDuration(), s.isActiveFlag());
    }
}
