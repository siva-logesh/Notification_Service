package com.Projects.NotificationService.services;

import com.Projects.NotificationService.entites.Users;
import com.Projects.NotificationService.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreditService {
	private final UserRepository userRepository;

    public Users lockAndValidateUser(
            Long userId
    ) {

        Users user =
                userRepository
                        .findByUserIdAndIsActiveTrue(userId)
                        .orElseThrow(
                                () -> new RuntimeException("User not found")
                        );

        if (user.getCreditsBalance() < 1) {
            throw new RuntimeException(
                    "Insufficient credits"
            );
        }
        return user;
    }

    public void deductCredit(
            Users user
    ) {
        user.setCreditsBalance(
                user.getCreditsBalance() - 1
        );
    }

    public void refundCredit(
            Users user
    ) {
        user.setCreditsBalance(
                user.getCreditsBalance() + 1
        );
    }
}