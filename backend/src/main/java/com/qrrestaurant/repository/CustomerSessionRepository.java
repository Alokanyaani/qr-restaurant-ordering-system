package com.qrrestaurant.repository;

import com.qrrestaurant.entity.CustomerSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CustomerSessionRepository extends JpaRepository<CustomerSession, Long> {
    Optional<CustomerSession> findBySessionTokenHash(String hash);
    List<CustomerSession> findByTableIdAndStatus(Long tableId, String status);
    boolean existsByTableId(Long tableId);
}
