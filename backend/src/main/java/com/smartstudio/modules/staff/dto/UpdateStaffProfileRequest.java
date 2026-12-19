package com.smartstudio.modules.staff.dto;

import com.smartstudio.modules.staff.AvailabilityStatus;
import jakarta.validation.constraints.Size;

public record UpdateStaffProfileRequest(
        @Size(max = 100) String jobTitle,
        @Size(max = 150) String skillArea,
        AvailabilityStatus availabilityStatus
) {
}
