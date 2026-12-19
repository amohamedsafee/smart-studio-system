package com.smartstudio.modules.staff;

import com.smartstudio.modules.staff.dto.AssignCrewRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings/{bookingId}/crew")
@PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','PHOTOGRAPHER','VIDEOGRAPHER','EDITOR','ACCOUNTANT')")
public class CrewController {

    private final CrewService crewService;

    public CrewController(CrewService crewService) {
        this.crewService = crewService;
    }

    @GetMapping
    public ResponseEntity<List<AssignCrewRequest.CrewResponse>> list(@PathVariable Long bookingId) {
        return ResponseEntity.ok(crewService.listForBooking(bookingId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public ResponseEntity<AssignCrewRequest.CrewResponse> assign(
            @PathVariable Long bookingId,
            @Valid @RequestBody AssignCrewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(crewService.assign(bookingId, request));
    }

    @DeleteMapping("/{crewId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> remove(@PathVariable Long bookingId, @PathVariable Long crewId) {
        crewService.remove(crewId);
        return ResponseEntity.noContent().build();
    }
}
