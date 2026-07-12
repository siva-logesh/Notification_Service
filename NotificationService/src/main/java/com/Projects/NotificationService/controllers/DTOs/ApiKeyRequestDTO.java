package com.Projects.NotificationService.controllers.DTOs;

import java.time.LocalDateTime;
public record ApiKeyRequestDTO (
	String name,
    LocalDateTime expiresAt)
{}