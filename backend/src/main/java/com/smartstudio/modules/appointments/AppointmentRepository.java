package com.smartstudio.modules.appointments;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    @Query("SELECT a FROM Appointment a JOIN FETCH a.enquiry e JOIN FETCH e.client c WHERE c.account.accountId = :accountId ORDER BY a.startAt DESC")
    List<Appointment> findByClientAccountId(@Param("accountId") Long accountId);

    @Query("SELECT a FROM Appointment a JOIN FETCH a.enquiry e JOIN FETCH e.client c JOIN FETCH c.account ORDER BY a.startAt DESC")
    List<Appointment> findAllWithEnquiry();
}
