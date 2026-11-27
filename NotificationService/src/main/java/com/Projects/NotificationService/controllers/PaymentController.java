package com.Projects.NotificationService.controllers;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.Projects.NotificationService.controllers.DTOs.CreatePaymentRequest;
import com.Projects.NotificationService.entites.Payments;
import com.Projects.NotificationService.services.PaymentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@AllArgsConstructor
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;
	@Operation(
		    summary = "Mock Payment Endpoint for creating a payment",
		    security = @SecurityRequirement(name = "BEARER_AUTH")
		)
    @PostMapping
    public Payments createPayment(@RequestBody CreatePaymentRequest request) {
        return paymentService.createPayment(
                request.getOrderId(),
                request.getIdempotencyKey(),
                request.getSimulationMode()
        );
    }
}

