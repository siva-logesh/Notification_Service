package com.Projects.NotificationService.repositories;

import com.Projects.NotificationService.entites.EmailNotification;
import com.Projects.NotificationService.entites.EmailNotification.EmailStatus;
import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmailNotificationRepository extends JpaRepository<EmailNotification, Long>{
//    List<EmailNotification> findTop100ByStatusAndNextRetryAtLessThanEqual(EmailStatus status,LocalDateTime now);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        select e
        from EmailNotification e
        where e.status = :status
        and e.nextRetryAt <= :now
        order by e.id
        """)
    List<EmailNotification> findRetryCandidatesForUpdate(
            EmailStatus status,
            LocalDateTime now,
            Pageable pageable
    );
    Page<EmailNotification> findByUserUserId(
            Long userId,
            Pageable pageable
    );

    @Query("""
    		SELECT e FROM EmailNotification e
    		WHERE e.user.userId = :userId
    		  AND (:status IS NULL OR e.status = :status)
    		  AND (:fromDate IS NULL OR e.createdAt >= :fromDate)
    		  AND (:toDate IS NULL OR e.createdAt <= :toDate)
    		""")
    		Page<EmailNotification> findWithFilters(
    		    Long userId,
    		    EmailStatus status,
    		    LocalDateTime fromDate,
    		    LocalDateTime toDate,
    		    Pageable pageable
    		);
    
    Optional<EmailNotification> findByUserUserIdAndIdempotencyKey(Long userId, String key);
    
    @Query("""
            SELECT e FROM EmailNotification e
            WHERE e.status = 'PENDING_RETRY'
              AND e.retryCount < e.maxRetryCount
              AND e.nextRetryAt <= :now
        """)
        List<EmailNotification> findEligibleForRetry(@Param("now") LocalDateTime now, Pageable pageable);
    
    @Query(value = """
    		SELECT * FROM email_notification
    		WHERE status = 'PENDING_RETRY'
    		  AND retry_count < max_retry_count
    		  AND next_retry_at <= NOW()
    		ORDER BY id  
    		LIMIT 100
    		FOR UPDATE SKIP LOCKED
    		""", nativeQuery = true)
    		List<EmailNotification> findEligibleForRetryWithLock(@Param("limit") int limit);
}






