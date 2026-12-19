package com.smartstudio.modules.deliveries;

import com.smartstudio.core.exception.ResourceNotFoundException;
import com.smartstudio.core.security.AccountPrincipal;
import com.smartstudio.modules.accounts.Role;
import com.smartstudio.modules.bookings.Booking;
import com.smartstudio.modules.bookings.BookingRepository;
import com.smartstudio.modules.notifications.NotificationService;
import com.smartstudio.modules.staff.StaffProfile;
import com.smartstudio.modules.staff.StaffProfileRepository;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

enum DeliveryStatus { UPLOADED, DELIVERED, EXPIRED, REVOKED }

@Entity
@Table(name = "deliveries")
class Delivery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "delivery_id")
    private Long deliveryId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @Column(name = "storage_url", nullable = false, length = 500)
    private String storageUrl;

    @Column(name = "access_expires_at", nullable = false)
    private LocalDateTime accessExpiresAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uploaded_by", nullable = false)
    private StaffProfile uploadedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_status", nullable = false, length = 20)
    private DeliveryStatus deliveryStatus = DeliveryStatus.DELIVERED;

    public Long getDeliveryId() { return deliveryId; }
    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }
    public String getStorageUrl() { return storageUrl; }
    public void setStorageUrl(String storageUrl) { this.storageUrl = storageUrl; }
    public LocalDateTime getAccessExpiresAt() { return accessExpiresAt; }
    public void setAccessExpiresAt(LocalDateTime accessExpiresAt) { this.accessExpiresAt = accessExpiresAt; }
    public StaffProfile getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(StaffProfile uploadedBy) { this.uploadedBy = uploadedBy; }
    public DeliveryStatus getDeliveryStatus() { return deliveryStatus; }
    public void setDeliveryStatus(DeliveryStatus deliveryStatus) { this.deliveryStatus = deliveryStatus; }
}

interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    List<Delivery> findByBookingBookingId(Long bookingId);
}

@Service
class DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final BookingRepository bookingRepository;
    private final StaffProfileRepository staffRepository;
    private final NotificationService notificationService;

    DeliveryService(
            DeliveryRepository deliveryRepository,
            BookingRepository bookingRepository,
            StaffProfileRepository staffRepository,
            NotificationService notificationService) {
        this.deliveryRepository = deliveryRepository;
        this.bookingRepository = bookingRepository;
        this.staffRepository = staffRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public DeliveryDto create(Long bookingId, CreateDeliveryRequest req, Long staffAccountId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        StaffProfile staff = staffRepository.findByAccountAccountId(staffAccountId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff profile not found"));

        Delivery d = new Delivery();
        d.setBooking(booking);
        d.setStorageUrl(req.storageUrl().trim());
        d.setAccessExpiresAt(req.accessExpiresAt());
        d.setUploadedBy(staff);
        d.setDeliveryStatus(DeliveryStatus.DELIVERED);
        Delivery saved = deliveryRepository.save(d);

        Long clientAccountId = booking.getEnquiry().getClient().getAccount().getAccountId();
        notificationService.notifyInApp(clientAccountId, "Media delivered for booking " + booking.getReferenceCode());
        return DeliveryDto.from(saved);
    }

    @Transactional(readOnly = true)
    public List<DeliveryDto> listForBooking(Long bookingId, AccountPrincipal principal) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        enforceReadAccess(booking, principal);
        return deliveryRepository.findByBookingBookingId(bookingId).stream().map(DeliveryDto::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, String> getSignedAccessUrl(Long deliveryId, AccountPrincipal principal) {
        Delivery d = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery not found"));
        enforceReadAccess(d.getBooking(), principal);

        if (d.getDeliveryStatus() == DeliveryStatus.REVOKED
                || d.getDeliveryStatus() == DeliveryStatus.EXPIRED
                || d.getAccessExpiresAt().isBefore(LocalDateTime.now())) {
            throw new AccessDeniedException("Media delivery link has expired or been revoked");
        }
        String signedUrl = d.getStorageUrl() + "?sig=" + UUID.randomUUID().toString().substring(0, 12);
        return Map.of("signedUrl", signedUrl, "expiresAt", d.getAccessExpiresAt().toString());
    }

    @Transactional
    public DeliveryDto updateExpiry(Long deliveryId, UpdateExpiryRequest req) {
        Delivery d = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery not found"));
        if (req.revoke() != null && req.revoke()) {
            d.setDeliveryStatus(DeliveryStatus.REVOKED);
        } else if (req.accessExpiresAt() != null) {
            d.setAccessExpiresAt(req.accessExpiresAt());
            d.setDeliveryStatus(DeliveryStatus.DELIVERED);
        }
        return DeliveryDto.from(deliveryRepository.save(d));
    }

    private void enforceReadAccess(Booking booking, AccountPrincipal principal) {
        if (principal.getRole() == Role.CLIENT
                && !booking.getEnquiry().getClient().getAccount().getAccountId().equals(principal.getAccountId())) {
            throw new AccessDeniedException("Cannot access another client's media delivery");
        }
    }

    record CreateDeliveryRequest(@NotBlank String storageUrl, @NotNull LocalDateTime accessExpiresAt) {}
    record UpdateExpiryRequest(LocalDateTime accessExpiresAt, Boolean revoke) {}

    record DeliveryDto(Long deliveryId, Long bookingId, String storageUrl, LocalDateTime accessExpiresAt, DeliveryStatus deliveryStatus) {
        static DeliveryDto from(Delivery d) {
            return new DeliveryDto(d.getDeliveryId(), d.getBooking().getBookingId(), d.getStorageUrl(), d.getAccessExpiresAt(), d.getDeliveryStatus());
        }
    }
}

@RestController
@RequestMapping("/api")
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @PostMapping("/bookings/{bookingId}/deliveries")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','PHOTOGRAPHER','VIDEOGRAPHER','EDITOR')")
    public ResponseEntity<DeliveryService.DeliveryDto> create(
            @PathVariable Long bookingId,
            @Valid @RequestBody DeliveryService.CreateDeliveryRequest request,
            @AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(deliveryService.create(bookingId, request, principal.getAccountId()));
    }

    @GetMapping("/bookings/{bookingId}/deliveries")
    public ResponseEntity<List<DeliveryService.DeliveryDto>> list(
            @PathVariable Long bookingId,
            @AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.ok(deliveryService.listForBooking(bookingId, principal));
    }

    @GetMapping("/deliveries/{id}/access")
    public ResponseEntity<Map<String, String>> access(
            @PathVariable Long id,
            @AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.ok(deliveryService.getSignedAccessUrl(id, principal));
    }

    @PatchMapping("/deliveries/{id}/expiry")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','EDITOR')")
    public ResponseEntity<DeliveryService.DeliveryDto> updateExpiry(
            @PathVariable Long id,
            @RequestBody DeliveryService.UpdateExpiryRequest request) {
        return ResponseEntity.ok(deliveryService.updateExpiry(id, request));
    }
}
