package com.Projects.NotificationService.entites;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EmailSendResult {
    private boolean success;
    private String providerMessage;   // success/failure message
    private String providerMessageId; // SMTP / provider ID (if available)
    private String errorCode;         // optional

}
