package com.smartstudio.modules.bookings;

import com.smartstudio.core.security.AccountPrincipal;
import com.smartstudio.modules.bookings.dto.BookingResponse;
import com.smartstudio.modules.bookings.dto.BookingStatusRequest;
import com.smartstudio.modules.bookings.dto.ConvertEnquiryRequest;
import com.smartstudio.modules.bookings.dto.UpdateBookingRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/enquiries/{id}/convert")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public ResponseEntity<BookingResponse> convertEnquiry(
            @PathVariable Long id,
            @Valid @RequestBody ConvertEnquiryRequest request,
            @AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bookingService.convertEnquiry(id, request, principal.getAccountId()));
    }

    @GetMapping("/bookings")
    public ResponseEntity<List<BookingResponse>> list(
            @AuthenticationPrincipal AccountPrincipal principal,
            @RequestParam(required = false) BookingStatus status) {
        return ResponseEntity.ok(bookingService.list(principal, status));
    }

    @GetMapping("/bookings/{id}")
    public ResponseEntity<BookingResponse> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.ok(bookingService.getById(id, principal));
    }

    @PutMapping("/bookings/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public ResponseEntity<BookingResponse> updateDetails(
            @PathVariable Long id,
            @Valid @RequestBody UpdateBookingRequest request,
            @AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.ok(bookingService.updateDetails(id, request, principal.getAccountId()));
    }

    @PatchMapping("/bookings/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','PHOTOGRAPHER','VIDEOGRAPHER','EDITOR')")
    public ResponseEntity<BookingResponse> transitionStatus(
            @PathVariable Long id,
            @Valid @RequestBody BookingStatusRequest request,
            @AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.ok(bookingService.transitionStatus(id, request.status(), principal.getAccountId()));
    }

    @PostMapping("/bookings/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public ResponseEntity<BookingResponse> cancel(
            @PathVariable Long id,
            @AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.ok(bookingService.transitionStatus(id, BookingStatus.CANCELLED, principal.getAccountId()));
    }
}
