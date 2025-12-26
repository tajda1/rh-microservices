package com.rh.auth_service.dto;

import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class UpdateProfileRequest {

    @Email(message = "Email invalide")
    private String email;

    private String firstName;

    private String lastName;
}
