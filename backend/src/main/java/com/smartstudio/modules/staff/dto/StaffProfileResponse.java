package com.smartstudio.modules.staff.dto;

import com.smartstudio.modules.accounts.Role;
import com.smartstudio.modules.staff.AvailabilityStatus;
import com.smartstudio.modules.staff.StaffProfile;

public record StaffProfileResponse(
        Long staffId,
        Long accountId,
        String fullName,
        String email,
        String phone,
        Role role,
        String jobTitle,
        String skillArea,
        AvailabilityStatus availabilityStatus
) {
    public static StaffProfileResponse from(StaffProfile s) {
        return new StaffProfileResponse(
                s.getStaffId(),
                s.getAccount().getAccountId(),
                s.getAccount().getFullName(),
                s.getAccount().getEmail(),
                s.getAccount().getPhone(),
                s.getAccount().getRole(),
                s.getJobTitle(),
                s.getSkillArea(),
                s.getAvailabilityStatus()
        );
    }
}
