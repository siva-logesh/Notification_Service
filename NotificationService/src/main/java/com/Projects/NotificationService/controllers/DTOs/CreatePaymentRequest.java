package com.Projects.NotificationService.controllers.DTOs;

import lombok.Data;
@Data
public class CreatePaymentRequest {
    private Long orderId;
    private String idempotencyKey;
    private String simulationMode;
}
