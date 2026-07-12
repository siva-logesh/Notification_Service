package com.Projects.NotificationService.controllers.DTOs;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class AddCreditsRequest {
    @Min(1)
    private Integer amount;
}
