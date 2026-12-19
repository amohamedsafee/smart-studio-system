package com.smartstudio.modules.appointments;

import com.smartstudio.core.security.AccountPrincipal;
import com.smartstudio.modules.appointments.dto.AppointmentResponse;
import com.smartstudio.modules.appointments.dto.CreateAppointmentRequest;
import com.smartstudio.modules.appointments.dto.SuggestAppointmentRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<AppointmentResponse> request(
            @Valid @RequestBody CreateAppointmentRequest request,
            @AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(appointmentService.request(request, principal));
    }

    @GetMapping
    public ResponseEntity<List<AppointmentResponse>> list(@AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.ok(appointmentService.list(principal));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public ResponseEntity<AppointmentResponse> approve(
            @PathVariable Long id,
            @AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.ok(appointmentService.approve(id, principal));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public ResponseEntity<AppointmentResponse> reject(
            @PathVariable Long id,
            @AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.ok(appointmentService.reject(id, principal));
    }

    @PostMapping("/{id}/suggest")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public ResponseEntity<AppointmentResponse> suggest(
            @PathVariable Long id,
            @Valid @RequestBody SuggestAppointmentRequest request,
            @AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.ok(appointmentService.suggest(id, request, principal));
    }
}
