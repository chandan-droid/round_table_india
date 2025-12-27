package com.devdroid.rti_backend_server.service;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.entity.User;
import com.devdroid.rti_backend_server.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Value("${admin.secret.key}")
    private String adminSecretKey;

    /**
     * Register a new user with email and password
     */
    public AuthRegisterResponseDTO register(AuthRegisterRequestDTO request) {
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already taken");
        }

        // Check if phone number already exists (if provided)
        if (request.getPhoneNumber() != null && userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new RuntimeException("Phone number already registered");
        }

        // Create new user
        User user = new User();

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole() != null ? request.getRole() : User.UserRole.USER);
        user.setStatus(User.UserStatus.ACTIVE);

        User savedUser = userRepository.save(user);

        return new AuthRegisterResponseDTO(
            savedUser.getUserId(),
            savedUser.getUsername(),
            savedUser.getEmail(),
            savedUser.getRole().name(),
            "User registered successfully"
        );
    }

    /**
     * Login with email and password
     */
    public AuthLoginResponseDTO login(AuthLoginRequestDTO request) {
        // Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        // Check if user is active
        if (user.getStatus() != User.UserStatus.ACTIVE) {
            throw new RuntimeException("Account is inactive. Please contact administrator.");
        }

        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Invalid email or password");
        }

        // Generate JWT token
        String token = jwtService.generateToken(user);
        Long expiresIn = jwtService.getExpirationTime();

        return new AuthLoginResponseDTO(
            token,
            user.getUserId(),
            user.getUsername(),
            user.getEmail(),
            user.getRole().name(),
            expiresIn
        );
    }

    /**
     * Change password for authenticated user
     */
    public void changePassword(Long userId, PasswordChangeDTO request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Verify current password
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Current password is incorrect");
        }

        // Update password
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    /**
     * Request password reset (sends reset link to email)
     */
    public void requestPasswordReset(PasswordResetRequestDTO request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Email not found"));

        // TODO: Generate reset token and send email
        // For now, just throw a message
        throw new RuntimeException("Password reset functionality not yet implemented. Please contact administrator.");
    }

    /**
     * Get current user profile
     */
    public UserDTO getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return convertToDTO(user);
    }

    /**
     * Update user profile
     */
    public UserDTO updateProfile(Long userId, UserDTO userDTO) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Update username with uniqueness check
        if (userDTO.getUsername() != null && !userDTO.getUsername().equals(user.getUsername())) {
            if (userRepository.existsByUsername(userDTO.getUsername())) {
                throw new RuntimeException("Username already taken");
            }
            user.setUsername(userDTO.getUsername());
        }

        //  allow updating email with uniqueness check
        if (userDTO.getEmail() != null && !userDTO.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(userDTO.getEmail())) {
                throw new RuntimeException("Email already registered");
            }
            user.setEmail(userDTO.getEmail());
        }
        // allow updating phone number with uniqueness check
        if (userDTO.getPhoneNumber() != null && !userDTO.getPhoneNumber().equals(user.getPhoneNumber())) {
            if (userRepository.existsByPhoneNumber(userDTO.getPhoneNumber())) {
                throw new RuntimeException("Phone number already registered");
            }
            user.setPhoneNumber(userDTO.getPhoneNumber());
        }

        User updated = userRepository.save(user);
        return convertToDTO(updated);
    }

    /**
     * Register a new admin with secret key verification
     */
    public AuthRegisterResponseDTO registerAdmin(AdminRegisterRequestDTO request) {
        // Verify admin secret key
        if (!adminSecretKey.equals(request.getAdminSecretKey())) {
            throw new RuntimeException("Invalid admin secret key");
        }

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already taken");
        }

        // Check if phone number already exists (if provided)
        if (request.getPhoneNumber() != null && userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new RuntimeException("Phone number already registered");
        }

        // Create new admin user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole() != null ? request.getRole() : User.UserRole.ADMIN);
        user.setStatus(User.UserStatus.ACTIVE);

        User savedUser = userRepository.save(user);

        return new AuthRegisterResponseDTO(
            savedUser.getUserId(),
            savedUser.getUsername(),
            savedUser.getEmail(),
            savedUser.getRole().name(),
            "Admin registered successfully"
        );
    }

    /**
     * Login admin with secret key verification
     */
    public AuthLoginResponseDTO loginAdmin(AdminLoginRequestDTO request) {
        // Verify admin secret key
        if (!adminSecretKey.equals(request.getAdminSecretKey())) {
            throw new RuntimeException("Invalid admin secret key");
        }

        // Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        // Check if user is active
        if (user.getStatus() != User.UserStatus.ACTIVE) {
            throw new RuntimeException("Account is inactive. Please contact administrator.");
        }

        // Verify user has admin role
        if (user.getRole() != User.UserRole.ADMIN &&
            user.getRole() != User.UserRole.EVENT_ADMIN &&
            user.getRole() != User.UserRole.STAFF) {
            throw new RuntimeException("Access denied. Admin privileges required.");
        }

        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Invalid email or password");
        }

        // Generate JWT token
        String token = jwtService.generateToken(user);
        Long expiresIn = jwtService.getExpirationTime();

        return new AuthLoginResponseDTO(
            token,
            user.getUserId(),
            user.getUsername(),
            user.getEmail(),
            user.getRole().name(),
            expiresIn
        );
    }

    private UserDTO convertToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setUserId(user.getUserId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setRole(user.getRole().name());
        dto.setStatus(user.getStatus().name());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        return dto;
    }
}
