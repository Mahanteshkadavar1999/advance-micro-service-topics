package com.mk.kyc.dto;

import com.mk.kyc.entity.KycRecord;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;

public class KycDto {

    @Data
    public static class InitiateKycRequest {
        @NotBlank
        @Pattern(regexp = "[A-Z]{5}[0-9]{4}[A-Z]{1}", message = "Invalid PAN format")
        private String panNumber;
    }

    @Data
    public static class PanVerifyRequest {
        @NotBlank
        @Pattern(regexp = "[A-Z]{5}[0-9]{4}[A-Z]{1}", message = "Invalid PAN format")
        private String panNumber;

        @NotBlank
        private String dateOfBirth; // DD-MM-YYYY

        @NotBlank
        private String fullName;
    }

    @Data
    public static class AadhaarOtpRequest {
        @NotBlank
        @Pattern(regexp = "^[2-9]{1}[0-9]{11}$", message = "Invalid Aadhaar number")
        private String aadhaarNumber;
    }

    @Data
    public static class AadhaarVerifyRequest {
        @NotBlank
        private String aadhaarNumber;

        @NotBlank
        @Size(min = 6, max = 6, message = "OTP must be 6 digits")
        private String otp;

        @NotBlank
        private String requestId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KycResponse {
        private Long id;
        private Long userId;
        private String mobileNumber;
        private String panNumber;
        private KycRecord.PanStatus panStatus;
        private String aadhaarNumber;
        private KycRecord.AadhaarStatus aadhaarStatus;
        private KycRecord.KycStatus overallStatus;
        private String remarks;
        private LocalDateTime panVerifiedAt;
        private LocalDateTime aadhaarVerifiedAt;
        private LocalDateTime kycCompletedAt;
        private LocalDateTime createdAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AadhaarOtpResponse {
        private String requestId;
        private String message;
        private boolean otpSent;
        private String maskedMobile; // e.g. ******1234
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ApiResponse<T> {
        private boolean success;
        private String message;
        private T data;

        public static <T> ApiResponse<T> success(String message, T data) {
            return ApiResponse.<T>builder().success(true).message(message).data(data).build();
        }

        public static <T> ApiResponse<T> error(String message) {
            return ApiResponse.<T>builder().success(false).message(message).build();
        }
    }
}
