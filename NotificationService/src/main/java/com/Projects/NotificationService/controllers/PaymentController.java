package com.Projects.NotificationService.controllers;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.Projects.NotificationService.controllers.DTOs.CreatePaymentRequest;
import com.Projects.NotificationService.entites.Payments;
import com.Projects.NotificationService.services.PaymentService;

@RestController
@AllArgsConstructor
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public Payments createPayment(@RequestBody CreatePaymentRequest request) {
        return paymentService.createPayment(
                request.getOrderId(),
                request.getIdempotencyKey(),
                request.getSimulationMode()
        );
    }
}

