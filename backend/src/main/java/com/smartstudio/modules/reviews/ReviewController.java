package com.smartstudio.modules.reviews;

import com.smartstudio.core.exception.BadRequestException;
import com.smartstudio.core.exception.ConflictException;
import com.smartstudio.core.exception.ResourceNotFoundException;
import com.smartstudio.core.security.AccountPrincipal;
import com.smartstudio.modules.bookings.Booking;
import com.smartstudio.modules.bookings.BookingRepository;
import com.smartstudio.modules.bookings.BookingStatus;
import com.smartstudio.modules.clients.Client;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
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

@Entity
@Table(name = "reviews")
class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "review_id")
    private Long reviewId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @JdbcTypeCode(SqlTypes.TINYINT)
    @Column(nullable = false)
    private Integer rating;

    @Column(columnDefinition = "TEXT")
    private String comments;

    @Column(name = "submitted_at", nullable = false, updatable = false)
    private LocalDateTime submittedAt;

    @PrePersist
    void onCreate() {
        this.submittedAt = LocalDateTime.now();
    }

    public Long getReviewId() { return reviewId; }
    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
}

interface ReviewRepository extends JpaRepository<Review, Long> {
    boolean existsByBookingBookingId(Long bookingId);

    @Query("SELECT r FROM Review r JOIN FETCH r.booking b JOIN FETCH r.client c JOIN FETCH c.account ORDER BY r.submittedAt DESC")
    List<Review> findAllWithDetails();
}

@Service
class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;

    ReviewService(ReviewRepository reviewRepository, BookingRepository bookingRepository) {
        this.reviewRepository = reviewRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional
    public ReviewDto submit(Long bookingId, CreateReviewRequest req, AccountPrincipal principal) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        Client client = booking.getEnquiry().getClient();
        if (!client.getAccount().getAccountId().equals(principal.getAccountId())) {
            throw new AccessDeniedException("Only the booking owner can submit a review");
        }
        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new BadRequestException("Review can only be submitted for COMPLETED bookings");
        }
        if (reviewRepository.existsByBookingBookingId(bookingId)) {
            throw new ConflictException("A review has already been submitted for this booking");
        }

        Review review = new Review();
        review.setBooking(booking);
        review.setClient(client);
        review.setRating(req.rating());
        review.setComments(req.comments());
        return ReviewDto.from(reviewRepository.save(review));
    }

    @Transactional(readOnly = true)
    public List<ReviewDto> listAll() {
        return reviewRepository.findAllWithDetails().stream().map(ReviewDto::from).toList();
    }

    record CreateReviewRequest(@NotNull @Min(1) @Max(5) Integer rating, String comments) {}

    record ReviewDto(Long reviewId, Long bookingId, String bookingRef, String clientName, Integer rating, String comments, LocalDateTime submittedAt) {
        static ReviewDto from(Review r) {
            return new ReviewDto(
                    r.getReviewId(),
                    r.getBooking().getBookingId(),
                    r.getBooking().getReferenceCode(),
                    r.getClient().getAccount().getFullName(),
                    r.getRating(),
                    r.getComments(),
                    r.getSubmittedAt()
            );
        }
    }
}

@RestController
@RequestMapping("/api")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/bookings/{bookingId}/review")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<ReviewService.ReviewDto> submit(
            @PathVariable Long bookingId,
            @Valid @RequestBody ReviewService.CreateReviewRequest request,
            @AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.submit(bookingId, request, principal));
    }

    @GetMapping("/reviews")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','PHOTOGRAPHER','VIDEOGRAPHER','EDITOR','ACCOUNTANT')")
    public ResponseEntity<List<ReviewService.ReviewDto>> listAll() {
        return ResponseEntity.ok(reviewService.listAll());
    }
}
