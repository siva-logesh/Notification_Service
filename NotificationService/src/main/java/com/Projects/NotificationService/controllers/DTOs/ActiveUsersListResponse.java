package com.Projects.NotificationService.controllers.DTOs;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ActiveUsersListResponse {
    private Long userId;
    private String userEmail;
    private Boolean isActive;
    private Integer creditsBalance;

}
