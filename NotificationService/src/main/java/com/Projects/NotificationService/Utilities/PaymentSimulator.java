package com.Projects.NotificationService.Utilities;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import com.Projects.NotificationService.entites.Payments;
import com.Projects.NotificationService.services.WebhookProcessor;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@Component
public class PaymentSimulator {
	private final WebhookProcessor webhookProcessor;

	@Async
    public void simulate(Payments payment) {

        try {
            // Simulate delay (like real gateway)
            Thread.sleep(3000);

            String result;

            // Manual control
            if ("SUCCESS".equalsIgnoreCase(payment.getSimulationMode())) {
                result = "SUCCESS";
            } else if ("FAILED".equalsIgnoreCase(payment.getSimulationMode())) {
                result = "FAILED";
            } else {
                // fallback (optional)
                result = "SUCCESS";
            }

            webhookProcessor.handle(payment.getId(), result);

            // 👉 Next step: call webhook processor (we'll add this next)

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
