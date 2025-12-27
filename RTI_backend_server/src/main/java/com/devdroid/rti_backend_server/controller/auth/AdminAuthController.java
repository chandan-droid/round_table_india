package com.devdroid.rti_backend_server.controller.auth;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * ADMIN AUTHENTICATION MODULE
 * Secure endpoints for admin registration and login with secret key verification
 *
 * Features:
 * - Admin Registration with Secret Key
 * - Admin Login with Secret Key
 * - JWT Token Generation
 *
 * Security:
 * - Requires admin.secret.key from environment/properties
 * - Only allows ADMIN, EVENT_ADMIN, and STAFF roles
 */
@RestController
@RequestMapping("/auth/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminAuthController {

    private final AuthService authService;

    /**
     * Register a new admin user
     * POST /api/auth/admin/register
     *
     * Requires: adminSecretKey in request body
     *
     * Request Body:
     * {
     *   "username": "admin_user",
     *   "email": "admin@example.com",
     *   "phoneNumber": "1234567890",
     *   "password": "securePassword123",
     *   "adminSecretKey": "RTI_ADMIN_SECRET_2024_SECURE_KEY_CHANGE_IN_PRODUCTION",
     *   "role": "ADMIN"
     * }
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthRegisterResponseDTO>> registerAdmin(
            @Valid @RequestBody AdminRegisterRequestDTO request) {
        try {
            AuthRegisterResponseDTO response = authService.registerAdmin(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Admin registration successful", response));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Login as admin
     * POST /api/auth/admin/login
     *
     * Requires: adminSecretKey in request body
     *
     * Request Body:
     * {
     *   "email": "admin@example.com",
     *   "password": "securePassword123",
     *   "adminSecretKey": "RTI_ADMIN_SECRET_2024_SECURE_KEY_CHANGE_IN_PRODUCTION"
     * }
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthLoginResponseDTO>> loginAdmin(
            @Valid @RequestBody AdminLoginRequestDTO request) {
        try {
            AuthLoginResponseDTO response = authService.loginAdmin(request);
            return ResponseEntity.ok(ApiResponse.success("Admin login successful", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Admin logout (client-side token removal)
     * POST /api/auth/admin/logout
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout() {
        // JWT is stateless, so logout is handled on client side by removing the token
        return ResponseEntity.ok(ApiResponse.success("Admin logout successful", null));
    }
}

