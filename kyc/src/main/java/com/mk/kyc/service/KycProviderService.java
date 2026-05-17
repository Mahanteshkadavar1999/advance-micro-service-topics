package com.mk.kyc.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Mock KYC Provider Service.
 * In production, replace with actual API calls to:
 * - Karza, IDfy, CAMS, or similar KYC providers
 * - NSDL/CDSL for PAN verification
 * - UIDAI for Aadhaar verification
 */
@Service
@Slf4j
public class KycProviderService {

    // Test PAN numbers that simulate verified PANs
    private static final java.util.Set<String> VALID_TEST_PANS = java.util.Set.of(
            "ABCDE1234F", "PQRST5678G", "LMNOP9012H"
    );

    public PanVerificationResult verifyPan(String panNumber, String dateOfBirth, String fullName) {
        log.info("[MOCK KYC] Verifying PAN: {}", panNumber);

        // Simulate API delay
        simulateApiCall();

        // Mock verification logic
        if (VALID_TEST_PANS.contains(panNumber.toUpperCase())) {
            return PanVerificationResult.builder()
                    .success(true)
                    .panNumber(panNumber)
                    .nameOnPan(fullName)
                    .panStatus("VALID")
                    .category("Individual")
                    .providerResponse("{\"status\":\"VALID\",\"nameMatch\":true}")
                    .build();
        }

        // Simulate standard successful verification for non-test PANs
        // In production this would call the actual API
        return PanVerificationResult.builder()
                .success(true)
                .panNumber(panNumber)
                .nameOnPan(fullName)
                .panStatus("VALID")
                .category("Individual")
                .providerResponse("{\"status\":\"VALID\",\"nameMatch\":true}")
                .build();
    }

    public AadhaarOtpResult sendAadhaarOtp(String aadhaarNumber) {
        log.info("[MOCK KYC] Sending OTP for Aadhaar: {}****", aadhaarNumber.substring(0, 8));
        simulateApiCall();

        String requestId = UUID.randomUUID().toString();
        String maskedMobile = "******" + "1234"; // Mock masked mobile

        return AadhaarOtpResult.builder()
                .success(true)
                .requestId(requestId)
                .maskedMobile(maskedMobile)
                .message("OTP sent to registered mobile")
                .build();
    }

    public AadhaarVerifyResult verifyAadhaarOtp(String aadhaarNumber, String otp, String requestId) {
        log.info("[MOCK KYC] Verifying Aadhaar OTP for requestId: {}", requestId);
        simulateApiCall();

        // Test OTP: 123456 always succeeds
        boolean success = "123456".equals(otp);

        return AadhaarVerifyResult.builder()
                .success(success)
                .aadhaarNumber(aadhaarNumber)
                .message(success ? "Aadhaar verified successfully" : "Invalid OTP")
                .providerResponse(String.format("{\"status\":\"%s\"}", success ? "VERIFIED" : "FAILED"))
                .build();
    }

    private void simulateApiCall() {
        try {
            Thread.sleep(200); // Simulate network latency
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class PanVerificationResult {
        private boolean success;
        private String panNumber;
        private String nameOnPan;
        private String panStatus;
        private String category;
        private String providerResponse;
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class AadhaarOtpResult {
        private boolean success;
        private String requestId;
        private String maskedMobile;
        private String message;
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class AadhaarVerifyResult {
        private boolean success;
        private String aadhaarNumber;
        private String message;
        private String providerResponse;
    }
}
