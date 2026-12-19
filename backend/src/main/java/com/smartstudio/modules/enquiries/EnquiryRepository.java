package com.smartstudio.modules.enquiries;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface EnquiryRepository extends JpaRepository<Enquiry, Long> {

    @Query("SELECT e FROM Enquiry e JOIN FETCH e.client c JOIN FETCH c.account JOIN FETCH e.serviceType WHERE c.clientId = :clientId ORDER BY e.createdAt DESC")
    List<Enquiry> findByClientIdWithDetails(@Param("clientId") Long clientId);

    @Query("SELECT e FROM Enquiry e JOIN FETCH e.client c JOIN FETCH c.account JOIN FETCH e.serviceType WHERE (:status IS NULL OR e.status = :status) ORDER BY e.createdAt DESC")
    List<Enquiry> findAllWithDetails(@Param("status") EnquiryStatus status);

    boolean existsByReferenceCode(String referenceCode);
}
