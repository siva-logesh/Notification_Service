package com.Projects.NotificationService.controllers.DTOs;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CreateApiKeyResponse {
    private String keyId;
    private String secret; 
}
