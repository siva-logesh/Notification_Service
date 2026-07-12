package com.Projects.NotificationService.controllers.DTOs;

import lombok.*;
@Data
public class CreateOrderRequest {
    private Long userId;
    private Double amount;
}
