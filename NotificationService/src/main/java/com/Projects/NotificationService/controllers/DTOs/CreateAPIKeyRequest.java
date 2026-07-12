package com.Projects.NotificationService.controllers.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateAPIKeyRequest {
	@NotBlank
	@Size(min = 3, max = 50)
	@Pattern(regexp = "^[a-zA-Z0-9 _-]+$")
	private String NickName;

}
