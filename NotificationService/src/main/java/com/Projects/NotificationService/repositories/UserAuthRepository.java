package com.Projects.NotificationService.repositories;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import com.Projects.NotificationService.entites.*;
public interface UserAuthRepository extends JpaRepository<Users, Long> {


	    Optional<Users> findByUserEmail(String userEmail);
	    Optional<Users> findByUserId(long userId );
	}