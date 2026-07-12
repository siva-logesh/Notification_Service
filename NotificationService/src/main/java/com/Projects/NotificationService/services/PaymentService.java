package com.Projects.NotificationService.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.AllArgsConstructor;

import com.Projects.NotificationService.Utilities.PaymentSimulator;
import com.Projects.NotificationService.entites.Order;
import com.Projects.NotificationService.entites.Order.OrderStatus;
import com.Projects.NotificationService.entites.Payments;
import com.Projects.NotificationService.entites.Payments.PaymentStatus;
import com.Projects.NotificationService.repositories.OrderRepository;
import com.Projects.NotificationService.repositories.PaymentRepository;

@Service
@AllArgsConstructor
public class PaymentService {
	private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final PaymentSimulator paymentSimulator;
    @Transactional
    public Payments createPayment(Long orderId, String idempotencyKey, String simulationMode) {

        // 🔹 Step 1: Idempotency check
        var existingPayment = paymentRepository.findByIdempotencyKey(idempotencyKey);
        if (existingPayment.isPresent()) {
            return existingPayment.get();
        }

        // 🔹 Step 2: Fetch Order
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // 🔹 Step 3: Determine attempt number
        int attemptNumber = (int) paymentRepository.countByOrderId(orderId) + 1;
        
        // 🔹 Step 4: Create Payment
        Payments payment = new Payments();
        payment.setOrder(order);
        payment.setAmount(order.getAmount());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setAttemptNumber(attemptNumber);
        payment.setIdempotencyKey(idempotencyKey);
        payment.setSimulationMode(simulationMode);

        Payments savedPayment = paymentRepository.save(payment);
        paymentSimulator.simulate(savedPayment);

        // 🔹 Step 5: Update Order status
        order.setStatus(OrderStatus.PAYMENT_PENDING);
        orderRepository.save(order);

        return savedPayment;

    }
}
