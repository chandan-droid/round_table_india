package com.devdroid.rti_backend_server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthRegisterResponseDTO {
    private Long userId;
    private String username;
    private String email;
    private String role;
    private String message;
}

