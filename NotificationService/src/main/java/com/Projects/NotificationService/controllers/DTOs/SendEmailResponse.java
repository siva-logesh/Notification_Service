package com.Projects.NotificationService.controllers.DTOs;

//import com.Projects.NotificationService.controllers.EmailApplicationService;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
public class SendEmailResponse {

	public SendEmailResponse(Long emailId2, String string) {
		emailId=emailId2;
		status=string;
	}

	private Long emailId;

    private String status;
}