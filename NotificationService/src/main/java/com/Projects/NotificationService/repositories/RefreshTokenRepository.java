package com.Projects.NotificationService.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import com.Projects.NotificationService.entites.*;
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long>{
	Optional<RefreshToken> findByToken(String token);
}