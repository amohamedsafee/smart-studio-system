package com.smartstudio.modules.staff;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface StaffProfileRepository extends JpaRepository<StaffProfile, Long> {
    Optional<StaffProfile> findByAccountAccountId(Long accountId);

    @Query("SELECT s FROM StaffProfile s JOIN FETCH s.account a WHERE a.active = true")
    List<StaffProfile> findAllActiveStaff();
}
