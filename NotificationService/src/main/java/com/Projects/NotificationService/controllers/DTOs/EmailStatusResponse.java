package com.Projects.NotificationService.controllers.DTOs;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EmailStatusResponse {
    private Long emailId;
    private String status;
    private Integer retryCount;
    private String failureReason;
    private String providerResponse;
    private LocalDateTime sentAt;
}
