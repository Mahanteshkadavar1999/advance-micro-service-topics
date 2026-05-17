package com.mk.kyc.controller;

import com.mk.kyc.dto.KycDto;
import com.mk.kyc.service.KycService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/kyc")
@RequiredArgsConstructor
@Tag(name = "KYC", description = "Know Your Customer verification APIs")
public class KycController {

    private final KycService kycService;

    @PostMapping("/initiate")
    @Operation(summary = "Initiate KYC process")
    public ResponseEntity<KycDto.ApiResponse<KycDto.KycResponse>> initiateKyc(
            @RequestHeader("X-User-Id") Long userId,
            @RequestHeader("X-User-Mobile") String mobile,
            @Valid @RequestBody KycDto.InitiateKycRequest request) {
        KycDto.KycResponse response = kycService.initiateKyc(userId, mobile, request.getPanNumber());
        return ResponseEntity.ok(KycDto.ApiResponse.success("KYC initiated", response));
    }

    @PostMapping("/pan/verify")
    @Operation(summary = "Verify PAN card")
    public ResponseEntity<KycDto.ApiResponse<KycDto.KycResponse>> verifyPan(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody KycDto.PanVerifyRequest request) {
        KycDto.KycResponse response = kycService.verifyPan(userId, request);
        return ResponseEntity.ok(KycDto.ApiResponse.success("PAN verification processed", response));
    }

    @PostMapping("/aadhaar/send-otp")
    @Operation(summary = "Send OTP for Aadhaar verification")
    public ResponseEntity<KycDto.ApiResponse<KycDto.AadhaarOtpResponse>> sendAadhaarOtp(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody KycDto.AadhaarOtpRequest request) {
        KycDto.AadhaarOtpResponse response = kycService.sendAadhaarOtp(userId, request.getAadhaarNumber());
        return ResponseEntity.ok(KycDto.ApiResponse.success("OTP sent for Aadhaar verification", response));
    }

    @PostMapping("/aadhaar/verify-otp")
    @Operation(summary = "Verify Aadhaar OTP")
    public ResponseEntity<KycDto.ApiResponse<KycDto.KycResponse>> verifyAadhaarOtp(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody KycDto.AadhaarVerifyRequest request) {
        KycDto.KycResponse response = kycService.verifyAadhaarOtp(userId, request);
        return ResponseEntity.ok(KycDto.ApiResponse.success("Aadhaar verification processed", response));
    }

    @GetMapping("/status")
    @Operation(summary = "Get KYC status")
    public ResponseEntity<KycDto.ApiResponse<KycDto.KycResponse>> getKycStatus(
            @RequestHeader("X-User-Id") Long userId) {
        KycDto.KycResponse response = kycService.getKycStatus(userId);
        return ResponseEntity.ok(KycDto.ApiResponse.success("KYC status fetched", response));
    }

    @GetMapping("/internal/{userId}/complete")
    @Operation(summary = "Internal: Check if KYC is complete")
    public ResponseEntity<Boolean> isKycComplete(@PathVariable Long userId) {
        return ResponseEntity.ok(kycService.isKycComplete(userId));
    }
}
