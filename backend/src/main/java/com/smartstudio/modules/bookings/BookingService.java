package com.smartstudio.modules.bookings;

import com.smartstudio.core.exception.BadRequestException;
import com.smartstudio.core.exception.ConflictException;
import com.smartstudio.core.exception.ResourceNotFoundException;
import com.smartstudio.core.security.AccountPrincipal;
import com.smartstudio.core.util.ReferenceCodeGenerator;
import com.smartstudio.modules.accounts.Role;
import com.smartstudio.modules.bookings.dto.BookingResponse;
import com.smartstudio.modules.bookings.dto.ConvertEnquiryRequest;
import com.smartstudio.modules.bookings.dto.UpdateBookingRequest;
import com.smartstudio.modules.enquiries.Enquiry;
import com.smartstudio.modules.enquiries.EnquiryRepository;
import com.smartstudio.modules.enquiries.EnquiryStatus;
import com.smartstudio.modules.reports.AuditLogService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class BookingService {

    private static final Map<BookingStatus, Set<BookingStatus>> ALLOWED_TRANSITIONS = Map.of(
            BookingStatus.CONFIRMED, Set.of(BookingStatus.PRODUCTION, BookingStatus.CANCELLED),
            BookingStatus.PRODUCTION, Set.of(BookingStatus.EDITING, BookingStatus.CANCELLED),
            BookingStatus.EDITING, Set.of(BookingStatus.READY_FOR_REVIEW, BookingStatus.CANCELLED),
            BookingStatus.READY_FOR_REVIEW, Set.of(BookingStatus.COMPLETED, BookingStatus.CANCELLED),
            BookingStatus.COMPLETED, Set.of(),
            BookingStatus.CANCELLED, Set.of()
    );

    private final BookingRepository bookingRepository;
    private final EnquiryRepository enquiryRepository;
    private final AuditLogService auditLogService;

    public BookingService(
            BookingRepository bookingRepository,
            EnquiryRepository enquiryRepository,
            AuditLogService auditLogService) {
        this.bookingRepository = bookingRepository;
        this.enquiryRepository = enquiryRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public BookingResponse convertEnquiry(Long enquiryId, ConvertEnquiryRequest req, Long actorAccountId) {
        Enquiry enquiry = enquiryRepository.findById(enquiryId)
                .orElseThrow(() -> new ResourceNotFoundException("Enquiry not found"));
        if (enquiry.getStatus() == EnquiryStatus.REJECTED || enquiry.getStatus() == EnquiryStatus.CLOSED) {
            throw new BadRequestException("Cannot convert a rejected or closed enquiry");
        }
        if (bookingRepository.existsByEnquiryEnquiryId(enquiryId)) {
            throw new ConflictException("Enquiry has already been converted to a booking");
        }

        enquiry.setStatus(EnquiryStatus.ACCEPTED);
        enquiryRepository.save(enquiry);

        String refCode;
        do {
            refCode = ReferenceCodeGenerator.generate("BK");
        } while (bookingRepository.existsByReferenceCode(refCode));

        Booking booking = new Booking();
        booking.setEnquiry(enquiry);
        booking.setReferenceCode(refCode);
        booking.setConfirmedAt(LocalDateTime.now());
        booking.setEventDate(req.eventDate());
        booking.setVenue(req.venue().trim());
        booking.setAgreedAmount(req.agreedAmount());
        booking.setStatus(BookingStatus.CONFIRMED);

        Booking saved = bookingRepository.save(booking);
        auditLogService.record(actorAccountId, "BOOKING", saved.getBookingId(), "CONVERT_ENQUIRY",
                enquiry.getReferenceCode(), BookingStatus.CONFIRMED.name());
        return BookingResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> list(AccountPrincipal principal, BookingStatus status) {
        if (principal.getRole() == Role.CLIENT) {
            return bookingRepository.findByClientAccountId(principal.getAccountId()).stream()
                    .map(BookingResponse::from)
                    .toList();
        }
        return bookingRepository.findAllWithDetails(status).stream()
                .map(BookingResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public BookingResponse getById(Long id, AccountPrincipal principal) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        if (principal.getRole() == Role.CLIENT
                && !booking.getEnquiry().getClient().getAccount().getAccountId().equals(principal.getAccountId())) {
            throw new AccessDeniedException("Cannot view another client's booking");
        }
        return BookingResponse.from(booking);
    }

    @Transactional
    public BookingResponse updateDetails(Long id, UpdateBookingRequest req, Long actorAccountId) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        String oldSummary = booking.getEventDate() + " | " + booking.getVenue() + " | " + booking.getAgreedAmount();
        booking.setEventDate(req.eventDate());
        booking.setVenue(req.venue().trim());
        booking.setAgreedAmount(req.agreedAmount());
        Booking saved = bookingRepository.save(booking);
        String newSummary = saved.getEventDate() + " | " + saved.getVenue() + " | " + saved.getAgreedAmount();
        auditLogService.record(actorAccountId, "BOOKING", saved.getBookingId(), "UPDATE_DETAILS", oldSummary, newSummary);
        return BookingResponse.from(saved);
    }

    @Transactional
    public BookingResponse transitionStatus(Long id, BookingStatus nextStatus, Long actorAccountId) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        BookingStatus current = booking.getStatus();
        Set<BookingStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(current, Set.of());
        if (!allowed.contains(nextStatus)) {
            throw new BadRequestException("Invalid booking status transition: " + current + " -> " + nextStatus);
        }
        booking.setStatus(nextStatus);
        Booking saved = bookingRepository.save(booking);
        auditLogService.record(actorAccountId, "BOOKING", saved.getBookingId(), "STATUS_CHANGE",
                current.name(), nextStatus.name());
        return BookingResponse.from(saved);
    }
}
