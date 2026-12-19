package com.smartstudio.modules.staff;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface BookingCrewRepository extends JpaRepository<BookingCrew, Long> {

    @Query("SELECT c FROM BookingCrew c JOIN FETCH c.staff s JOIN FETCH s.account WHERE c.booking.bookingId = :bookingId")
    List<BookingCrew> findByBookingIdWithStaff(@Param("bookingId") Long bookingId);

    @Query("""
            SELECT COUNT(c) > 0 FROM BookingCrew c
            WHERE c.staff.staffId = :staffId
              AND c.startAt < :endAt
              AND c.endAt > :startAt
            """)
    boolean existsOverlappingAssignment(
            @Param("staffId") Long staffId,
            @Param("startAt") LocalDateTime startAt,
            @Param("endAt") LocalDateTime endAt);
}
