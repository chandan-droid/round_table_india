package com.devdroid.rti_backend_server.controller.auth;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * AUTHENTICATION MODULE
 * Public endpoints for user authentication
 *
 * Features:
 * - User Registration with Email/Password
 * - Login with Email/Password
 * - JWT Token Generation
 * - Password Change
 * - Password Reset
 * - Profile Management
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    /**
     * Register a new user
     * POST /api/auth/register
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthRegisterResponseDTO>> register(
            @Valid @RequestBody AuthRegisterRequestDTO request) {
        try {
            AuthRegisterResponseDTO response = authService.register(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Registration successful", response));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Login with email and password
     * POST /api/auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthLoginResponseDTO>> login(
            @Valid @RequestBody AuthLoginRequestDTO request) {
        try {
            AuthLoginResponseDTO response = authService.login(request);
            return ResponseEntity.ok(ApiResponse.success("Login successful", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get current user profile
     * GET /api/auth/profile
     * Requires: JWT Token in Authorization header
     */
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<UserDTO>> getProfile(
            @RequestAttribute("userId") Long userId) {
        try {
            UserDTO user = authService.getCurrentUser(userId);
            return ResponseEntity.ok(ApiResponse.success(user));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Update user profile
     * PUT /api/auth/profile
     * Requires: JWT Token in Authorization header
     */
    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<UserDTO>> updateProfile(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody UserDTO userDTO) {
        try {
            UserDTO updated = authService.updateProfile(userId, userDTO);
            return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", updated));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Change password
     * POST /api/auth/change-password
     * Requires: JWT Token in Authorization header
     */
    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody PasswordChangeDTO request) {
        try {
            authService.changePassword(userId, request);
            return ResponseEntity.ok(ApiResponse.success("Password changed successfully", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Request password reset
     * POST /api/auth/forgot-password
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(
            @Valid @RequestBody PasswordResetRequestDTO request) {
        try {
            authService.requestPasswordReset(request);
            return ResponseEntity.ok(ApiResponse.success("Password reset instructions sent to email", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Logout (client-side token removal)
     * POST /api/auth/logout
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout() {
        // JWT is stateless, so logout is handled on client side by removing the token
        return ResponseEntity.ok(ApiResponse.success("Logout successful.", null));
    }
}
