package com.Projects.NotificationService.controllers.DTOs;

	public record ApiKeyResponseDTO(
	        String apiKey, // full key (keyId.secret) shown once
	        String keyId,
	        String name
	) {}

