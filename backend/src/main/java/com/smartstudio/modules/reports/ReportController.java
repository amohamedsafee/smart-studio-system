package com.smartstudio.modules.reports;

import com.smartstudio.modules.bookings.Booking;
import com.smartstudio.modules.bookings.BookingRepository;
import com.smartstudio.modules.bookings.BookingStatus;
import com.smartstudio.modules.enquiries.EnquiryRepository;
import com.smartstudio.modules.equipment.EquipmentRepository;
import com.smartstudio.modules.payments.PaymentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
class ReportService {

    private final BookingRepository bookingRepository;
    private final EnquiryRepository enquiryRepository;
    private final PaymentRepository paymentRepository;
    private final EquipmentRepository equipmentRepository;
    private final AuditLogRepository auditLogRepository;

    ReportService(
            BookingRepository bookingRepository,
            EnquiryRepository enquiryRepository,
            PaymentRepository paymentRepository,
            EquipmentRepository equipmentRepository,
            AuditLogRepository auditLogRepository) {
        this.bookingRepository = bookingRepository;
        this.enquiryRepository = enquiryRepository;
        this.paymentRepository = paymentRepository;
        this.equipmentRepository = equipmentRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> summary() {
        List<Booking> allBookings = bookingRepository.findAll();
        BigDecimal totalAgreed = allBookings.stream()
                .filter(b -> b.getStatus() != BookingStatus.CANCELLED)
                .map(Booking::getAgreedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCollected = allBookings.stream()
                .map(b -> paymentRepository.sumPaidByBookingId(b.getBookingId()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return Map.of(
                "totalEnquiries", enquiryRepository.count(),
                "totalBookings", allBookings.size(),
                "completedBookings", allBookings.stream().filter(b -> b.getStatus() == BookingStatus.COMPLETED).count(),
                "totalEquipment", equipmentRepository.count(),
                "totalAgreedAmount", totalAgreed,
                "totalCollectedRevenue", totalCollected,
                "totalOutstandingBalance", totalAgreed.subtract(totalCollected)
        );
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> outstandingBalances() {
        return bookingRepository.findAllWithDetails(null).stream()
                .filter(b -> b.getStatus() != BookingStatus.CANCELLED)
                .map(b -> {
                    BigDecimal paid = paymentRepository.sumPaidByBookingId(b.getBookingId());
                    BigDecimal outstanding = b.getAgreedAmount().subtract(paid);
                    return Map.<String, Object>of(
                            "bookingId", b.getBookingId(),
                            "referenceCode", b.getReferenceCode(),
                            "clientName", b.getEnquiry().getClient().getAccount().getFullName(),
                            "agreedAmount", b.getAgreedAmount(),
                            "totalPaid", paid,
                            "outstandingBalance", outstanding
                    );
                })
                .filter(m -> ((BigDecimal) m.get("outstandingBalance")).compareTo(BigDecimal.ZERO) > 0)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AuditLogDto> auditLogs() {
        return auditLogRepository.findAll().stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .map(AuditLogDto::from)
                .toList();
    }

    record AuditLogDto(Long auditId, String actorEmail, String entityName, Long entityId, String action, String oldValue, String newValue, LocalDateTime createdAt) {
        static AuditLogDto from(AuditLog l) {
            return new AuditLogDto(
                    l.getAuditId(),
                    l.getAccount() != null ? l.getAccount().getEmail() : "SYSTEM",
                    l.getEntityName(),
                    l.getEntityId(),
                    l.getAction(),
                    l.getOldValue(),
                    l.getNewValue(),
                    l.getCreatedAt()
            );
        }
    }
}

@RestController
@RequestMapping("/api")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/reports/summary")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> summary() {
        return ResponseEntity.ok(reportService.summary());
    }

    @GetMapping("/reports/revenue")
    @PreAuthorize("hasAnyRole('ADMIN','ACCOUNTANT')")
    public ResponseEntity<Map<String, Object>> revenue() {
        return ResponseEntity.ok(reportService.summary());
    }

    @GetMapping("/reports/outstanding")
    @PreAuthorize("hasAnyRole('ADMIN','ACCOUNTANT')")
    public ResponseEntity<List<Map<String, Object>>> outstanding() {
        return ResponseEntity.ok(reportService.outstandingBalances());
    }

    @GetMapping("/audit-logs")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ReportService.AuditLogDto>> auditLogs() {
        return ResponseEntity.ok(reportService.auditLogs());
    }
}
