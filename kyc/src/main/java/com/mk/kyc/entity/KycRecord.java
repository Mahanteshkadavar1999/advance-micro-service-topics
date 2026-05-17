package com.mk.kyc.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "kyc_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KycRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long userId;

    @Column(nullable = false, length = 10)
    private String mobileNumber;

    @Column(length = 10)
    private String panNumber;

    @Enumerated(EnumType.STRING)
    private PanStatus panStatus = PanStatus.PENDING;

    private String panVerificationResponse;

    @Column(length = 12)
    private String aadhaarNumber;

    @Enumerated(EnumType.STRING)
    private AadhaarStatus aadhaarStatus = AadhaarStatus.PENDING;

    private String aadhaarVerificationResponse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private KycStatus overallStatus = KycStatus.INITIATED;

    private String remarks;

    private LocalDateTime panVerifiedAt;
    private LocalDateTime aadhaarVerifiedAt;
    private LocalDateTime kycCompletedAt;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum PanStatus {
        PENDING, VERIFIED, FAILED, INVALID
    }

    public enum AadhaarStatus {
        PENDING, OTP_SENT, VERIFIED, FAILED, INVALID
    }

    public enum KycStatus {
        INITIATED, IN_PROGRESS, COMPLETED, REJECTED, EXPIRED
    }
}