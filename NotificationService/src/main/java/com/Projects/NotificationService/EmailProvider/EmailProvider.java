package com.Projects.NotificationService.EmailProvider;

import com.Projects.NotificationService.entites.EmailSendResult;

public interface EmailProvider {

	EmailSendResult send(
            String recipient,
            String subject,
            String body
    );
}