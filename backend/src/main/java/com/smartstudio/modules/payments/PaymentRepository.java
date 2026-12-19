package com.smartstudio.modules.payments;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByBookingBookingIdOrderByPaymentDateDesc(Long bookingId);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.booking.bookingId = :bookingId AND p.paymentStatus = 'PAID'")
    BigDecimal sumPaidByBookingId(@Param("bookingId") Long bookingId);
}
