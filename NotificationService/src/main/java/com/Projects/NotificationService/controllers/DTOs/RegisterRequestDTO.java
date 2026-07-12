package com.Projects.NotificationService.controllers.DTOs;

import lombok.*;

@Getter
@Setter
public class RegisterRequestDTO {
    private String email;
    private String password;
    private String name;
}