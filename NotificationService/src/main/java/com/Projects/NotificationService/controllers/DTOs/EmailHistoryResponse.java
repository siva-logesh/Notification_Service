package com.Projects.NotificationService.controllers.DTOs;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EmailHistoryResponse {
    private Long id;
    private String recipient;
    private String subject;
    private String status;
    private Integer retryCount;
    private LocalDateTime sentAt;
    private LocalDateTime createdAt;
}
