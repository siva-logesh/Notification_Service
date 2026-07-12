package com.Projects.NotificationService.controllers.DTOs;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserApiKeyCreationResponse {
    private Long id;
    private String keyId;
    private String nickName;
    private String status;
    private Boolean isActive;

}
