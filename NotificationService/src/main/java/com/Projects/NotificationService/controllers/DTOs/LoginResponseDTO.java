package com.Projects.NotificationService.controllers.DTOs;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
public class LoginResponseDTO {
	    private String accessToken;
	    private String refreshToken;

}
