package com.smartstudio.modules.equipment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface EquipmentAllocationRepository extends JpaRepository<EquipmentAllocation, Long> {

    @Query("SELECT a FROM EquipmentAllocation a JOIN FETCH a.equipment JOIN FETCH a.booking WHERE a.booking.bookingId = :bookingId")
    List<EquipmentAllocation> findByBookingIdWithDetails(@Param("bookingId") Long bookingId);

    @Query("""
            SELECT COUNT(a) > 0 FROM EquipmentAllocation a
            WHERE a.equipment.equipmentId = :equipmentId
              AND a.issuedAt < :endAt
              AND (a.returnedAt IS NULL OR a.returnedAt > :startAt)
            """)
    boolean existsOverlappingAllocation(
            @Param("equipmentId") Long equipmentId,
            @Param("startAt") LocalDateTime startAt,
            @Param("endAt") LocalDateTime endAt);
}
