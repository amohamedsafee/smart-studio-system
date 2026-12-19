package com.smartstudio.modules.bookings;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("SELECT b FROM Booking b JOIN FETCH b.enquiry e JOIN FETCH e.client c JOIN FETCH c.account JOIN FETCH e.serviceType WHERE c.account.accountId = :accountId ORDER BY b.eventDate DESC")
    List<Booking> findByClientAccountId(@Param("accountId") Long accountId);

    @Query("SELECT b FROM Booking b JOIN FETCH b.enquiry e JOIN FETCH e.client c JOIN FETCH c.account JOIN FETCH e.serviceType WHERE (:status IS NULL OR b.status = :status) ORDER BY b.eventDate DESC")
    List<Booking> findAllWithDetails(@Param("status") BookingStatus status);

    boolean existsByReferenceCode(String referenceCode);
    boolean existsByEnquiryEnquiryId(Long enquiryId);
}
