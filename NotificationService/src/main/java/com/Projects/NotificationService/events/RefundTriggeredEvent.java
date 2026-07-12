package com.Projects.NotificationService.events;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class RefundTriggeredEvent {
	    private final Long emailId;
}
