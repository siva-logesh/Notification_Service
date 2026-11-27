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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.Projects.NotificationService.controllers.DTOs.ActiveUsersListResponse;
import com.Projects.NotificationService.controllers.DTOs.AddCreditsRequest;
import com.Projects.NotificationService.controllers.DTOs.ApiKeyResponseDTO;
import com.Projects.NotificationService.services.ApiKeyService;
import com.Projects.NotificationService.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

//    private final AdminService adminService;
    private final ApiKeyService apikeyService;
    private final UserService userService;
	@Operation(
		    summary = "Endpoint for displaying all the users",
		    security = @SecurityRequirement(name = "BEARER_AUTH")
		)
    @GetMapping("/users")
    public Page<ActiveUsersListResponse> getUsers(Pageable pageable) {
        return userService.getUsers(pageable);
    }
	@Operation(
		    summary = "Endpoint for displaying all the api key of a user",
		    security = @SecurityRequirement(name = "BEARER_AUTH")
		)
    @GetMapping("/users/{userId}/api-keys")
    public List<ApiKeyResponseDTO> getUserApiKeys(
            @PathVariable Long userId,
            Pageable pageable) {
    	return apikeyService.listApiKeys(userId);
//        return adminService.getUserApiKeys(userId);
    }
	@Operation(
		    summary = "Endpoint for adding credits to a particular user using user id and the amount of credits",
		    security = @SecurityRequirement(name = "BEARER_AUTH")
		)
    @PostMapping("/users/{userId}/credits")
    public void addCredits(
            @PathVariable Long userId,
            @Valid @RequestBody AddCreditsRequest request) {
        userService.addCredits(userId, request.getAmount());
    }
	@Operation(
		    summary = "Endpoint for deactivating a user using user id",
		    security = @SecurityRequirement(name = "BEARER_AUTH")
		)
    @PatchMapping("/users/{userId}/deactivate")
    public void deactivateUser(@PathVariable Long userId) {
        userService.deactivateUser(userId);
    }
	@Operation(
		    summary = "Endpoint for deactivating API key using user id and apikey id",
		    security = @SecurityRequirement(name = "BEARER_AUTH")
		)
    @PatchMapping("/{userid}/api-keys/{apikeyid}/deactivate")
    public void toggleApiKey(
            @PathVariable Long userid,
            @PathVariable Long apikeyid,
            @RequestParam boolean active) {
    	apikeyService.toggleApiKey(userid, apikeyid, active);
    }
}