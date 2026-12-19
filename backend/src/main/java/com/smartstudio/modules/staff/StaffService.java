package com.smartstudio.modules.staff;

import com.smartstudio.core.exception.ResourceNotFoundException;
import com.smartstudio.modules.staff.dto.StaffProfileResponse;
import com.smartstudio.modules.staff.dto.UpdateStaffProfileRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StaffService {

    private final StaffProfileRepository staffProfileRepository;

    public StaffService(StaffProfileRepository staffProfileRepository) {
        this.staffProfileRepository = staffProfileRepository;
    }

    @Transactional(readOnly = true)
    public List<StaffProfileResponse> listActiveStaff() {
        return staffProfileRepository.findAllActiveStaff().stream()
                .map(StaffProfileResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public StaffProfileResponse getByAccountId(Long accountId) {
        StaffProfile profile = staffProfileRepository.findByAccountAccountId(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff profile not found"));
        return StaffProfileResponse.from(profile);
    }

    @Transactional
    public StaffProfileResponse updateByAccountId(Long accountId, UpdateStaffProfileRequest req) {
        StaffProfile profile = staffProfileRepository.findByAccountAccountId(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff profile not found"));
        if (req.jobTitle() != null && !req.jobTitle().isBlank()) {
            profile.setJobTitle(req.jobTitle().trim());
        }
        if (req.skillArea() != null) {
            profile.setSkillArea(req.skillArea().trim());
        }
        if (req.availabilityStatus() != null) {
            profile.setAvailabilityStatus(req.availabilityStatus());
        }
        return StaffProfileResponse.from(staffProfileRepository.save(profile));
    }
}
