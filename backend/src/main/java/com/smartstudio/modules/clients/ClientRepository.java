package com.smartstudio.modules.clients;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {
    Optional<Client> findByAccountAccountId(Long accountId);

    @Query("""
            SELECT c FROM Client c JOIN FETCH c.account a
            WHERE (:q IS NULL OR :q = '' OR LOWER(a.fullName) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(a.email) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(COALESCE(a.phone, '')) LIKE LOWER(CONCAT('%', :q, '%')))
            """)
    List<Client> searchClients(@Param("q") String q);
}
