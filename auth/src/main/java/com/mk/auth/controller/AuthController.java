package com.mk.auth.controller;

import com.mk.auth.dto.AuthDto;
import com.mk.auth.service.AuthService;
import com.mk.auth.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "OTP based authentication APIs")
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;

    @PostMapping("/send-otp")
    @Operation(summary = "Send OTP to mobile number")
    public ResponseEntity<AuthDto.ApiResponse<AuthDto.SendOtpResponse>> sendOtp(
            @Valid @RequestBody AuthDto.SendOtpRequest request) {
        AuthDto.SendOtpResponse response = authService.sendOtp(request.getMobileNumber());
        return ResponseEntity.ok(AuthDto.ApiResponse.success("OTP sent successfully", response));
    }

    @PostMapping("/verify-otp")
    @Operation(summary = "Verify OTP and get JWT tokens")
    public ResponseEntity<AuthDto.ApiResponse<AuthDto.AuthResponse>> verifyOtp(
            @Valid @RequestBody AuthDto.VerifyOtpRequest request) {
        AuthDto.AuthResponse response = authService.verifyOtp(request.getMobileNumber(), request.getOtp());
        return ResponseEntity.ok(AuthDto.ApiResponse.success("Login successful", response));
    }

    @PostMapping("/refresh-token")
    @Operation(summary = "Refresh access token")
    public ResponseEntity<AuthDto.ApiResponse<AuthDto.AuthResponse>> refreshToken(
            @Valid @RequestBody AuthDto.RefreshTokenRequest request) {
        AuthDto.AuthResponse response = authService.refreshToken(request.getRefreshToken());
        return ResponseEntity.ok(AuthDto.ApiResponse.success("Token refreshed", response));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout user")
    public ResponseEntity<AuthDto.ApiResponse<Void>> logout(
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtil.extractUserId(token);
        authService.logout(userId);
        return ResponseEntity.ok(AuthDto.ApiResponse.success("Logged out successfully", null));
    }

    @GetMapping("/validate")
    @Operation(summary = "Validate JWT token - used by API Gateway")
    public ResponseEntity<AuthDto.ApiResponse<Boolean>> validateToken(
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        boolean valid = jwtUtil.isTokenValid(token);
        return ResponseEntity.ok(AuthDto.ApiResponse.success("Token validation result", valid));
    }
}
