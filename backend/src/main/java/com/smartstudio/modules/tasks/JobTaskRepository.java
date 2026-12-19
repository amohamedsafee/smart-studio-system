package com.smartstudio.modules.tasks;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface JobTaskRepository extends JpaRepository<JobTask, Long> {

    @Query("SELECT t FROM JobTask t JOIN FETCH t.booking b LEFT JOIN FETCH t.assignedStaff s LEFT JOIN FETCH s.account WHERE b.bookingId = :bookingId")
    List<JobTask> findByBookingIdWithDetails(@Param("bookingId") Long bookingId);

    @Query("SELECT t FROM JobTask t JOIN FETCH t.booking b JOIN FETCH t.assignedStaff s JOIN FETCH s.account a WHERE a.accountId = :accountId ORDER BY t.dueAt ASC")
    List<JobTask> findMyTasks(@Param("accountId") Long accountId);
}
