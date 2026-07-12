package com.Projects.NotificationService.controllers;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.Projects.NotificationService.controllers.DTOs.ActiveUsersListResponse;
import com.Projects.NotificationService.controllers.DTOs.AddCreditsRequest;
import com.Projects.NotificationService.controllers.DTOs.UserAPIKeyList;
import com.Projects.NotificationService.services.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public Page<ActiveUsersListResponse> getUsers(Pageable pageable) {
        return adminService.getUsers(pageable);
    }

    @GetMapping("/users/{userId}/api-keys")
    public List<UserAPIKeyList> getUserApiKeys(
            @PathVariable Long userId,
            Pageable pageable) {
        return adminService.getUserApiKeys(userId);
    }

    @PostMapping("/users/{userId}/credits")
    public void addCredits(
            @PathVariable Long userId,
            @Valid @RequestBody AddCreditsRequest request) {
        adminService.addCredits(userId, request.getAmount());
    }

    @PatchMapping("/users/{userId}/deactivate")
    public void deactivateUser(@PathVariable Long userId) {
        adminService.deactivateUser(userId);
    }

    @PatchMapping("/api-keys/{id}/deactivate")
    public void deactivateApiKey(@PathVariable Long id) {
        adminService.deactivateApiKey(id);
    }
}