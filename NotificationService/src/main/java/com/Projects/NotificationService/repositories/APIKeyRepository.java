package com.Projects.NotificationService.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import com.Projects.NotificationService.entites.*;
public interface APIKeyRepository extends JpaRepository<APIKey, Long>{
    Optional<APIKey> findByKeyId(String keyId);

   // List<APIKey> findByUserId(Long userId);
    List<APIKey> findByUser_UserId(Long userId);
    
    @Modifying
    @Query("UPDATE APIKey a SET a.lastUsedAt = :time WHERE a.id = :id")
    void updateLastUsedAt(Long id, LocalDateTime time);
    
    Page<APIKey> findByUserUserId(Long userId, Pageable pageable);

    Optional<APIKey> findByIdAndUserUserId(Long id, Long userId);

}

