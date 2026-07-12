package com.Projects.NotificationService.controllers.DTOs;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserAPIKeyList {
    private Long id;
    private String keyId;
    private String nickName;
    private String status;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
