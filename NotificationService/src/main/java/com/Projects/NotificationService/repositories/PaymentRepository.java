package com.Projects.NotificationService.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import com.Projects.NotificationService.entites.Payments;
import jakarta.persistence.LockModeType;
import java.util.Optional;
public interface PaymentRepository extends JpaRepository<Payments, Long>{
	
    Optional<Payments> findByIdempotencyKey(String idempotencyKey);
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Payments p WHERE p.id = :id")
    Optional<Payments> findByIdForUpdate(Long id);
    
    long countByOrderId(Long orderId);

}
