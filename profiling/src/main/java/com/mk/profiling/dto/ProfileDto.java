package com.mk.profiling.dto;

import com.mk.profiling.entity.Address;
import com.mk.profiling.entity.UserProfile;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ProfileDto {

    @Data
    public static class CreateProfileRequest {
        @NotBlank(message = "First name is required")
        private String firstName;

        @NotBlank(message = "Last name is required")
        private String lastName;

        @Email(message = "Invalid email")
        private String email;

        @NotBlank(message = "PAN number is required")
        @Pattern(regexp = "[A-Z]{5}[0-9]{4}[A-Z]{1}", message = "Invalid PAN format")
        private String panNumber;

        @NotNull(message = "Annual income is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Income must be positive")
        private BigDecimal annualIncome;

        @NotNull(message = "Employment type is required")
        private UserProfile.EmploymentType employmentType;

        private String employerName;

        @Valid
        @NotNull(message = "Address is required")
        private AddressRequest address;
    }

    @Data
    public static class UpdateProfileRequest {
        private String firstName;
        private String lastName;
        private String email;
        private BigDecimal annualIncome;
        private UserProfile.EmploymentType employmentType;
        private String employerName;
        private AddressRequest address;
    }

    @Data
    public static class AddressRequest {
        @NotBlank(message = "Address line 1 is required")
        private String addressLine1;

        private String addressLine2;

        @NotBlank(message = "City is required")
        private String city;

        @NotBlank(message = "State is required")
        private String state;

        @NotBlank(message = "Pincode is required")
        @Pattern(regexp = "^[1-9][0-9]{5}$", message = "Invalid Indian pincode")
        private String pincode;

        private Address.AddressType addressType = Address.AddressType.CURRENT;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProfileResponse {
        private Long id;
        private Long userId;
        private String mobileNumber;
        private String firstName;
        private String lastName;
        private String email;
        private String panNumber;
        private BigDecimal annualIncome;
        private UserProfile.EmploymentType employmentType;
        private String employerName;
        private AddressResponse address;
        private UserProfile.ProfileStatus status;
        private boolean panVerified;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AddressResponse {
        private Long id;
        private String addressLine1;
        private String addressLine2;
        private String city;
        private String state;
        private String pincode;
        private String country;
        private Address.AddressType addressType;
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
