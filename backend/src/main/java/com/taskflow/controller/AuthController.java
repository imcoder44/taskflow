package com.taskflow.controller;

import com.taskflow.dto.request.EmailVerificationRequest;
import com.taskflow.dto.request.LoginRequest;
import com.taskflow.dto.request.PasswordResetConfirmRequest;
import com.taskflow.dto.request.PasswordResetRequest;
import com.taskflow.dto.request.RefreshTokenRequest;
import com.taskflow.dto.request.RegisterRequest;
import com.taskflow.dto.response.ApiResponse;
import com.taskflow.dto.response.AuthResponse;
import com.taskflow.security.CustomUserDetails;
import com.taskflow.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "User authentication and account management APIs")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Creates a new user account and returns JWT tokens")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        AuthResponse response = authService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", response));
    }

    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticates user and returns JWT tokens")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token", description = "Get new access token using refresh token")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request) {

        AuthResponse response = authService.refreshToken(request.getRefreshToken());
        return ResponseEntity.ok(ApiResponse.success("Token refreshed successfully", response));
    }

    @PostMapping("/password-reset/request")
    @Operation(summary = "Request password reset", description = "Sends password reset token to user email")
    public ResponseEntity<ApiResponse<Map<String, String>>> requestPasswordReset(
            @Valid @RequestBody PasswordResetRequest request) {

        String token = authService.requestPasswordReset(request);
        // In production, don't return the token - send it via email
        // This is for development/testing purposes
        return ResponseEntity.ok(ApiResponse.success(
                "Password reset instructions sent to your email",
                Map.of("resetToken", token, "note", "In production, this token would be sent via email")
        ));
    }

    @PostMapping("/password-reset/confirm")
    @Operation(summary = "Confirm password reset", description = "Reset password using the reset token")
    public ResponseEntity<ApiResponse<Void>> confirmPasswordReset(
            @Valid @RequestBody PasswordResetConfirmRequest request) {

        authService.confirmPasswordReset(request);
        return ResponseEntity.ok(ApiResponse.success("Password has been reset successfully", null));
    }

    @PostMapping("/email/send-verification")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Send verification email", description = "Sends email verification link to user")
    public ResponseEntity<ApiResponse<Map<String, String>>> sendEmailVerification(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        String token = authService.sendEmailVerification(userDetails.getUsername());
        // In production, don't return the token - send it via email
        return ResponseEntity.ok(ApiResponse.success(
                "Verification email sent",
                Map.of("verificationToken", token, "note", "In production, this token would be sent via email")
        ));
    }

    @PostMapping("/email/verify")
    @Operation(summary = "Verify email", description = "Verify email address using verification token")
    public ResponseEntity<ApiResponse<Void>> verifyEmail(
            @Valid @RequestBody EmailVerificationRequest request) {

        authService.verifyEmail(request.getToken());
        return ResponseEntity.ok(ApiResponse.success("Email verified successfully", null));
    }
}
