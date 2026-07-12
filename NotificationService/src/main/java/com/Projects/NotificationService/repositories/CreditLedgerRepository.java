package com.Projects.NotificationService.repositories;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.Projects.NotificationService.entites.CreditsLedger;
import com.Projects.NotificationService.entites.CreditsLedger.LedgerType;

public interface CreditLedgerRepository extends JpaRepository<CreditsLedger, Long>{
    //boolean existsByPaymentIdAndType(Long paymentId, LedgerType type);
    boolean existsByReferenceIdAndType(
            String referenceId,
            LedgerType type);
    boolean existsByReferenceTypeAndReferenceId(
            CreditsLedger.ReferenceType referenceType,
            String referenceId
        );
    Page<CreditsLedger> findByUserUserId(
            Long userId,
            Pageable pageable
    );
    @Query("""
    		SELECT l FROM CreditsLedger l
    		WHERE l.user.userId = :userId
    		  AND (:type IS NULL OR l.type = :type)
    		  AND (:fromDate IS NULL OR l.createdAt >= :fromDate)
    		  AND (:toDate IS NULL OR l.createdAt <= :toDate)
    		""")
    		Page<CreditsLedger> findWithFilters(
    		    Long userId,
    		    LedgerType type,
    		    LocalDateTime fromDate,
    		    LocalDateTime toDate,
    		    Pageable pageable
    		);
}