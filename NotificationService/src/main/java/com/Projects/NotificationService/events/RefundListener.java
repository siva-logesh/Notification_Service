package com.Projects.NotificationService.events;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.Projects.NotificationService.services.RefundService;

@Component
public class RefundListener {

	public class RefundEventListener {

	    @Autowired
	    private RefundService refundService;
	    @Async
	    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	    public void handleRefundEvent(RefundTriggeredEvent event) {
	        refundService.processRefund(event.getEmailId());
	    }
	}

}
