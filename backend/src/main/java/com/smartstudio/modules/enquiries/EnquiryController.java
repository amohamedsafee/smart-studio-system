package com.smartstudio.modules.enquiries;

import com.smartstudio.core.exception.BadRequestException;
import com.smartstudio.core.security.AccountPrincipal;
import com.smartstudio.modules.enquiries.dto.CreateEnquiryRequest;
import com.smartstudio.modules.enquiries.dto.EnquiryResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/enquiries")
public class EnquiryController {

    private final EnquiryService enquiryService;

    public EnquiryController(EnquiryService enquiryService) {
        this.enquiryService = enquiryService;
    }

    @PostMapping
    public ResponseEntity<EnquiryResponse> create(
            @Valid @RequestBody CreateEnquiryRequest request,
            @AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(enquiryService.create(request, principal));
    }

    @GetMapping
    public ResponseEntity<List<EnquiryResponse>> list(
            @AuthenticationPrincipal AccountPrincipal principal,
            @RequestParam(required = false) EnquiryStatus status) {
        return ResponseEntity.ok(enquiryService.list(principal, status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EnquiryResponse> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.ok(enquiryService.getById(id, principal));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public ResponseEntity<EnquiryResponse> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, EnquiryStatus> body) {
        if (body == null || body.get("status") == null) {
            throw new BadRequestException("status is required");
        }
        return ResponseEntity.ok(enquiryService.updateStatus(id, body.get("status")));
    }
}
