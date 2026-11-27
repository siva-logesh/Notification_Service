package com.Projects.NotificationService.controllers;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import lombok.AllArgsConstructor;
import com.Projects.NotificationService.controllers.DTOs.ApiKeyRequestDTO;
import com.Projects.NotificationService.controllers.DTOs.ApiKeyResponseDTO;
import com.Projects.NotificationService.controllers.DTOs.CreateOrderRequest;
import com.Projects.NotificationService.controllers.DTOs.CreditBalanceResponse;
import com.Projects.NotificationService.controllers.DTOs.EmailHistoryResponse;
import com.Projects.NotificationService.controllers.DTOs.LedgerResponse;
import com.Projects.NotificationService.entites.CreditsLedger.LedgerType;
import com.Projects.NotificationService.entites.EmailNotification.EmailStatus;
import com.Projects.NotificationService.entites.Order;
import com.Projects.NotificationService.entites.Users;
import com.Projects.NotificationService.services.ApiKeyService;
import com.Projects.NotificationService.services.OrderService;
import com.Projects.NotificationService.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@AllArgsConstructor
@RestController
@RequestMapping("/api/user")
@PreAuthorize("hasRole('USER')")
public class UserController {
    private final OrderService orderService;
    private final UserService userService;
    private final ApiKeyService apikeyService;
	@Operation(
		    summary = "Endpoint for creating a order for purchasing credits",
		    security = @SecurityRequirement(name = "BEARER_AUTH")
		)
    @PostMapping("/purchase")
    public Order createOrder(@RequestBody CreateOrderRequest request) {
		return orderService.createOrder(request.getUserId(), request.getAmount());
    }
	@Operation(
		    summary = "Endpoint for displaying all the apikeys of the particular user",
		    security = @SecurityRequirement(name = "BEARER_AUTH")
		)
    @GetMapping("/api-keys")
    public List<ApiKeyResponseDTO> getApiKeys(
            @AuthenticationPrincipal Users user) {
        return apikeyService.listApiKeys(user.getUserId());
    }
	@Operation(
		    summary = "Endpoint for creating APIkey",
		    security = @SecurityRequirement(name = "BEARER_AUTH")
		)
    @PostMapping("/api-keys")
    public ApiKeyResponseDTO createApiKey(
            @AuthenticationPrincipal Users user,
            @Valid @RequestBody ApiKeyRequestDTO request) {
        return apikeyService.createApiKey(user.getUserId(), request);
    }
	@Operation(
		    summary = "Endpoint for disabling a particular apikey",
		    security = @SecurityRequirement(name = "BEARER_AUTH")
		)
    @PatchMapping("/api-keys/{id}")
    public void toggleApiKey(
            @AuthenticationPrincipal Users user,
            @PathVariable Long id,
            @RequestParam boolean active) {
    	apikeyService.toggleApiKey(user.getUserId(), id, active);
    }
	@Operation(
		    summary = "Endpoint for getting available credits balance",
		    security = @SecurityRequirement(name = "BEARER_AUTH")
		)
    @GetMapping("/credits")
    public CreditBalanceResponse getCredits(@AuthenticationPrincipal Users user) {
        return userService.getCredits(user.getUserId());
    }
	@Operation(
		    summary = "Endpoint for displaying all the emails sent under a particular user",
		    security = @SecurityRequirement(name = "BEARER_AUTH")
		)
    @GetMapping("/emails")
    public Page<EmailHistoryResponse> getEmails(
            @AuthenticationPrincipal Users user,
            @RequestParam(required = false) EmailStatus status,
            @RequestParam(required = false) LocalDateTime fromDate,
            @RequestParam(required = false) LocalDateTime toDate,
            Pageable pageable) {

        return userService.getEmails(
                user.getUserId(), status, fromDate, toDate, pageable);
    }
	@Operation(
		    summary = "Endpoint for displaying the credit ledger",
		    security = @SecurityRequirement(name = "BEARER_AUTH")
		)
    @GetMapping("/ledger")
    public Page<LedgerResponse> getLedger(
            @AuthenticationPrincipal Users user,
            @RequestParam(required = false) LedgerType type,
            @RequestParam(required = false) LocalDateTime fromDate,
            @RequestParam(required = false) LocalDateTime toDate,
            Pageable pageable) {

        return userService.getLedger(
                user.getUserId(), type, fromDate, toDate, pageable);
    }

    

}
