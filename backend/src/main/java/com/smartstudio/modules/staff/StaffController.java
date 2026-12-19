package com.smartstudio.modules.staff;

import com.smartstudio.core.security.AccountPrincipal;
import com.smartstudio.modules.staff.dto.StaffProfileResponse;
import com.smartstudio.modules.staff.dto.UpdateStaffProfileRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/staff")
@PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','PHOTOGRAPHER','VIDEOGRAPHER','EDITOR','ACCOUNTANT')")
public class StaffController {

    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    @GetMapping
    public ResponseEntity<List<StaffProfileResponse>> listStaff() {
        return ResponseEntity.ok(staffService.listActiveStaff());
    }

    @GetMapping("/me")
    public ResponseEntity<StaffProfileResponse> getMyProfile(@AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.ok(staffService.getByAccountId(principal.getAccountId()));
    }

    @PutMapping("/me")
    public ResponseEntity<StaffProfileResponse> updateMyProfile(
            @AuthenticationPrincipal AccountPrincipal principal,
            @Valid @RequestBody UpdateStaffProfileRequest request) {
        return ResponseEntity.ok(staffService.updateByAccountId(principal.getAccountId(), request));
    }
}
