package com.Projects.NotificationService.controllers.DTOs;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LedgerResponse {
    private Long id;
    private String type;
    private Integer amount;
    private String referenceType;
    private String referenceId;
    private String description;
    private LocalDateTime createdAt;

}
