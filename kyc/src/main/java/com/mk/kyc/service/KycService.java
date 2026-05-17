package com.mk.kyc.service;

import com.mk.kyc.client.ProfilingClient;
import com.mk.kyc.dto.KycDto;
import com.mk.kyc.entity.KycRecord;
import com.mk.kyc.repository.KycRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class KycService {

    private final KycRecordRepository kycRecordRepository;
    private final KycProviderService kycProviderService;
    private final ProfilingClient profilingClient;

    @Transactional
    public KycDto.KycResponse initiateKyc(Long userId, String mobileNumber, String panNumber) {
        KycRecord record = kycRecordRepository.findByUserId(userId)
                .orElseGet(() -> kycRecordRepository.save(KycRecord.builder()
                        .userId(userId)
                        .mobileNumber(mobileNumber)
                        .panNumber(panNumber)
                        .overallStatus(KycRecord.KycStatus.INITIATED)
                        .build()));

        log.info("KYC initiated for userId={}", userId);
        return mapToResponse(record);
    }

    @Transactional
    public KycDto.KycResponse verifyPan(Long userId, KycDto.PanVerifyRequest request) {
        KycRecord record = getOrCreateRecord(userId, null);

        KycProviderService.PanVerificationResult result = kycProviderService.verifyPan(
                request.getPanNumber(), request.getDateOfBirth(), request.getFullName());

        record.setPanNumber(request.getPanNumber());
        record.setPanVerificationResponse(result.getProviderResponse());
        record.setOverallStatus(KycRecord.KycStatus.IN_PROGRESS);

        if (result.isSuccess()) {
            record.setPanStatus(KycRecord.PanStatus.VERIFIED);
            record.setPanVerifiedAt(LocalDateTime.now());

            // Notify profiling service
            try {
                profilingClient.markPanVerified(userId);
            } catch (Exception e) {
                log.warn("Failed to notify profiling service: {}", e.getMessage());
            }
        } else {
            record.setPanStatus(KycRecord.PanStatus.FAILED);
            record.setRemarks("PAN verification failed");
        }

        updateOverallStatus(record);
        return mapToResponse(kycRecordRepository.save(record));
    }

    @Transactional
    public KycDto.AadhaarOtpResponse sendAadhaarOtp(Long userId, String aadhaarNumber) {
        KycRecord record = getOrCreateRecord(userId, null);

        KycProviderService.AadhaarOtpResult result = kycProviderService.sendAadhaarOtp(aadhaarNumber);

        record.setAadhaarNumber(aadhaarNumber);
        record.setAadhaarStatus(KycRecord.AadhaarStatus.OTP_SENT);
        kycRecordRepository.save(record);

        return KycDto.AadhaarOtpResponse.builder()
                .requestId(result.getRequestId())
                .message(result.getMessage())
                .otpSent(result.isSuccess())
                .maskedMobile(result.getMaskedMobile())
                .build();
    }

    @Transactional
    public KycDto.KycResponse verifyAadhaarOtp(Long userId, KycDto.AadhaarVerifyRequest request) {
        KycRecord record = getOrCreateRecord(userId, null);

        KycProviderService.AadhaarVerifyResult result = kycProviderService.verifyAadhaarOtp(
                request.getAadhaarNumber(), request.getOtp(), request.getRequestId());

        record.setAadhaarVerificationResponse(result.getProviderResponse());

        if (result.isSuccess()) {
            record.setAadhaarStatus(KycRecord.AadhaarStatus.VERIFIED);
            record.setAadhaarVerifiedAt(LocalDateTime.now());
        } else {
            record.setAadhaarStatus(KycRecord.AadhaarStatus.FAILED);
            record.setRemarks("Aadhaar OTP verification failed");
        }

        updateOverallStatus(record);
        return mapToResponse(kycRecordRepository.save(record));
    }

    @Transactional(readOnly = true)
    public KycDto.KycResponse getKycStatus(Long userId) {
        KycRecord record = kycRecordRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("KYC record not found for userId: " + userId));
        return mapToResponse(record);
    }

    private void updateOverallStatus(KycRecord record) {
        boolean panDone = record.getPanStatus() == KycRecord.PanStatus.VERIFIED;
        boolean aadhaarDone = record.getAadhaarStatus() == KycRecord.AadhaarStatus.VERIFIED;

        if (panDone && aadhaarDone) {
            record.setOverallStatus(KycRecord.KycStatus.COMPLETED);
            record.setKycCompletedAt(LocalDateTime.now());
        } else if (record.getPanStatus() == KycRecord.PanStatus.FAILED
                || record.getAadhaarStatus() == KycRecord.AadhaarStatus.FAILED) {
            record.setOverallStatus(KycRecord.KycStatus.REJECTED);
        }
    }

    private KycRecord getOrCreateRecord(Long userId, String mobileNumber) {
        return kycRecordRepository.findByUserId(userId)
                .orElseGet(() -> kycRecordRepository.save(KycRecord.builder()
                        .userId(userId)
                        .mobileNumber(mobileNumber != null ? mobileNumber : "unknown")
                        .overallStatus(KycRecord.KycStatus.INITIATED)
                        .build()));
    }

    public boolean isKycComplete(Long userId) {
        return kycRecordRepository.findByUserId(userId)
                .map(r -> r.getOverallStatus() == KycRecord.KycStatus.COMPLETED)
                .orElse(false);
    }

    private KycDto.KycResponse mapToResponse(KycRecord r) {
        return KycDto.KycResponse.builder()
                .id(r.getId())
                .userId(r.getUserId())
                .mobileNumber(r.getMobileNumber())
                .panNumber(r.getPanNumber())
                .panStatus(r.getPanStatus())
                .aadhaarNumber(r.getAadhaarNumber() != null ?
                        "XXXX XXXX " + r.getAadhaarNumber().substring(8) : null)
                .aadhaarStatus(r.getAadhaarStatus())
                .overallStatus(r.getOverallStatus())
                .remarks(r.getRemarks())
                .panVerifiedAt(r.getPanVerifiedAt())
                .aadhaarVerifiedAt(r.getAadhaarVerifiedAt())
                .kycCompletedAt(r.getKycCompletedAt())
                .createdAt(r.getCreatedAt())
                .build();
    }
}