package com.smartstudio.modules.payments;

import com.smartstudio.core.exception.ResourceNotFoundException;
import com.smartstudio.core.security.AccountPrincipal;
import com.smartstudio.modules.accounts.Role;
import com.smartstudio.modules.bookings.Booking;
import com.smartstudio.modules.bookings.BookingRepository;
import com.smartstudio.modules.reports.AuditLogService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final AuditLogService auditLogService;

    PaymentService(PaymentRepository paymentRepository, BookingRepository bookingRepository, AuditLogService auditLogService) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public PaymentSummaryDto getSummary(Long bookingId, AccountPrincipal principal) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        if (principal.getRole() == Role.CLIENT
                && !booking.getEnquiry().getClient().getAccount().getAccountId().equals(principal.getAccountId())) {
            throw new AccessDeniedException("Cannot view another client's payments");
        }
        List<PaymentDto> list = paymentRepository.findByBookingBookingIdOrderByPaymentDateDesc(bookingId)
                .stream().map(PaymentDto::from).toList();
        BigDecimal totalPaid = paymentRepository.sumPaidByBookingId(bookingId);
        BigDecimal outstanding = booking.getAgreedAmount().subtract(totalPaid);
        return new PaymentSummaryDto(booking.getBookingId(), booking.getAgreedAmount(), totalPaid, outstanding, list);
    }

    @Transactional
    public PaymentDto recordPayment(Long bookingId, CreatePaymentRequest req, Long actorAccountId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setAmount(req.amount());
        payment.setMethod(req.method());
        payment.setReferenceNo(req.referenceNo());
        payment.setPaymentStatus(req.paymentStatus() != null ? req.paymentStatus() : PaymentStatus.PAID);
        Payment saved = paymentRepository.save(payment);
        auditLogService.record(actorAccountId, "PAYMENT", saved.getPaymentId(), "RECORD_PAYMENT",
                null, saved.getAmount() + " (" + saved.getPaymentStatus() + ")");
        return PaymentDto.from(saved);
    }

    @Transactional
    public PaymentDto updateStatus(Long paymentId, PaymentStatus status, Long actorAccountId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
        String oldStatus = payment.getPaymentStatus().name();
        payment.setPaymentStatus(status);
        Payment saved = paymentRepository.save(payment);
        auditLogService.record(actorAccountId, "PAYMENT", saved.getPaymentId(), "UPDATE_PAYMENT_STATUS",
                oldStatus, status.name());
        return PaymentDto.from(saved);
    }

    record CreatePaymentRequest(@NotNull @DecimalMin("0.01") BigDecimal amount, @NotNull PaymentMethod method, String referenceNo, PaymentStatus paymentStatus) {}
    record UpdatePaymentStatusRequest(@NotNull PaymentStatus paymentStatus) {}

    record PaymentDto(Long paymentId, Long bookingId, BigDecimal amount, LocalDateTime paymentDate, PaymentMethod method, String referenceNo, PaymentStatus paymentStatus) {
        static PaymentDto from(Payment p) {
            return new PaymentDto(p.getPaymentId(), p.getBooking().getBookingId(), p.getAmount(), p.getPaymentDate(), p.getMethod(), p.getReferenceNo(), p.getPaymentStatus());
        }
    }

    record PaymentSummaryDto(Long bookingId, BigDecimal agreedAmount, BigDecimal totalPaid, BigDecimal outstandingBalance, List<PaymentDto> payments) {}
}

@RestController
@RequestMapping("/api")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/bookings/{bookingId}/payments")
    public ResponseEntity<PaymentService.PaymentSummaryDto> getPayments(
            @PathVariable Long bookingId,
            @AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.ok(paymentService.getSummary(bookingId, principal));
    }

    @PostMapping("/bookings/{bookingId}/payments")
    @PreAuthorize("hasAnyRole('ADMIN','ACCOUNTANT')")
    public ResponseEntity<PaymentService.PaymentDto> recordPayment(
            @PathVariable Long bookingId,
            @Valid @RequestBody PaymentService.CreatePaymentRequest request,
            @AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentService.recordPayment(bookingId, request, principal.getAccountId()));
    }

    @PatchMapping("/payments/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ACCOUNTANT')")
    public ResponseEntity<PaymentService.PaymentDto> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody PaymentService.UpdatePaymentStatusRequest request,
            @AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.ok(paymentService.updateStatus(id, request.paymentStatus(), principal.getAccountId()));
    }
}
