package com.Projects.NotificationService.services;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.Projects.NotificationService.entites.CreditsLedger;
import com.Projects.NotificationService.entites.CreditsLedger.LedgerType;
import com.Projects.NotificationService.entites.CreditsLedger.ReferenceType;
import com.Projects.NotificationService.entites.Order;
import com.Projects.NotificationService.entites.Order.OrderStatus;
import com.Projects.NotificationService.entites.Payments;
import com.Projects.NotificationService.entites.Payments.PaymentStatus;
import com.Projects.NotificationService.repositories.CreditLedgerRepository;
import com.Projects.NotificationService.repositories.OrderRepository;
import com.Projects.NotificationService.repositories.PaymentRepository;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@Component
public class WebhookProcessor {

    private final PaymentRepository paymentRepository;
    private final CreditLedgerRepository creditLedgerRepository;
    private final OrderRepository orderRepository;
    @Transactional
    public void handle(Long paymentId, String status) {

        // 🔒 Step 1: Lock payment row
        Payments payment = paymentRepository.findByIdForUpdate(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        // 🔹 Step 2: Idempotency check
        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            return;
        }

        // 🔹 Step 3: Update payment status
        payment.setStatus(PaymentStatus.valueOf(status));

        Order order = payment.getOrder();

        // 🔹 Step 4: Handle SUCCESS
        if ("SUCCESS".equalsIgnoreCase(status)) {

            // 🔹 Check if already credited (extra safety)
            boolean alreadyCredited = creditLedgerRepository.existsByReferenceIdAndType(Long.toString(payment.getId()), LedgerType.CREDIT);
                   // .existsByPaymentIdAndType(payment.getId(), LedgerType.CREDIT);

            if (!alreadyCredited) {

                Integer credits = (int) (payment.getAmount() * 10);

                CreditsLedger ledger = new CreditsLedger();
                ledger.setUser(order.getUser());
                
//                ledger.setOrder(order);
//                ledger.setPayment(payment);
                ledger.setDescription("Payment Successfull");
                ledger.setReferenceId("Order" +order.getId());
                ledger.setType(LedgerType.CREDIT);
                ledger.setAmount(credits);
                ledger.setReferenceType(ReferenceType.PAYMENT);

                creditLedgerRepository.save(ledger);
            }

            // 🔹 Update order
            order.setStatus(OrderStatus.COMPLETED);
            orderRepository.save(order);

        } else {
            // 🔹 FAILED case
            payment.setStatus(PaymentStatus.FAILED);
        }

        paymentRepository.save(payment);
    }
}
