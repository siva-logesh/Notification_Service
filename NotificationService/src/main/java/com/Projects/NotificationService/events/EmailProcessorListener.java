package com.Projects.NotificationService.events;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import com.Projects.NotificationService.services.EmailProcessorService;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class EmailProcessorListener {
//	 private final SMTPService deliveryService;
//
//	    @TransactionalEventListener(
//	            phase =
//	            TransactionPhase.AFTER_COMMIT
//	    )
//	    public void handle(
//	            EmailCreatedEvent event
//	    ) {
//
//	        deliveryService.sendEmail(
//	                event.emailId()
//	        );
//	    }
	    private final EmailProcessorService emailProcessorService;
	    @Async
	    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	    public void handle(EmailProcessorEvent event) {
	        emailProcessorService.process(event.emailId());
	    }
}


