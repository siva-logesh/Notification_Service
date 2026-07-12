package com.Projects.NotificationService.repositories;

import com.Projects.NotificationService.entites.Users;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;

public interface UserRepository extends JpaRepository<Users, Long>{
	@Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Users> findByUserIdAndIsActiveTrue(Long userId);
	
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM Users u WHERE u.userId = :userId")
    Optional<Users> findByIdForUpdate(@Param("userId") Long userId);
    
    Page<Users> findAllByIsActive(boolean isActive, Pageable pageable);
}
