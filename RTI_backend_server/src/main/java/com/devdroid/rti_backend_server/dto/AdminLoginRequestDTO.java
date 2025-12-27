package com.devdroid.rti_backend_server.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for Admin Login
 * Requires secret key verification
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminLoginRequestDTO {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    @NotBlank(message = "Admin secret key is required")
    private String adminSecretKey;
}
