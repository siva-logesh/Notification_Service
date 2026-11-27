package com.Projects.NotificationService.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.Projects.NotificationService.controllers.DTOs.EmailStatusResponse;
import com.Projects.NotificationService.controllers.DTOs.SendEmailRequest;
import com.Projects.NotificationService.controllers.DTOs.SendEmailResponse;
import com.Projects.NotificationService.entites.Users;
import com.Projects.NotificationService.services.EmailApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/emails")
@RequiredArgsConstructor
public class NotificationController {
	    private final EmailApplicationService emailApplicationService;
		@Operation(
			    summary = "Endpoint for sending email accepts idempotency key and email request",
			    security = @SecurityRequirement(name = "API_KEY_AUTH")
			)
	    @PostMapping
	    public ResponseEntity<SendEmailResponse> sendEmail(
	            @RequestHeader("X-Idempotency-Key") String idempotencyKey,
	            @Valid @RequestBody SendEmailRequest request,
	            @AuthenticationPrincipal Users user
	    ) {
	        Long emailId = emailApplicationService.sendEmail(user, request, idempotencyKey);
	        return ResponseEntity.ok(new SendEmailResponse(emailId,"Processing"));
	    }
		@Operation(
			    summary = "Endpoint for getting email status using email id",
			    security = @SecurityRequirement(name = "API_KEY_AUTH")
			)
	    @GetMapping("/{id}/status")
	    public EmailStatusResponse getStatus(
	            @PathVariable Long id,
	            @AuthenticationPrincipal Users user) {

	        return emailApplicationService.getStatus(id, user.getUserId());
	    }
}
