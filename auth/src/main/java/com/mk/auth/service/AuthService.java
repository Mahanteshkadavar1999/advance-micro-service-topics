package com.mk.auth.service;

import com.mk.auth.dto.AuthDto;
import com.mk.auth.entity.OtpLog;
import com.mk.auth.entity.User;
import com.mk.auth.repository.OtpLogRepository;
import com.mk.auth.repository.UserRepository;
import com.mk.auth.util.JwtUtil;
import com.mk.auth.util.OtpUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final OtpLogRepository otpLogRepository;
    private final JwtUtil jwtUtil;
    private final OtpUtil otpUtil;
    private final RedisTemplate<String, String> redisTemplate;

    @Value("${otp.expiry-minutes:5}")
    private int otpExpiryMinutes;

    private static final int MAX_OTP_ATTEMPTS_PER_HOUR = 5;
    private static final String OTP_RATE_LIMIT_PREFIX = "otp:rate:";
    private static final String REFRESH_TOKEN_PREFIX = "refresh:";

    @Transactional
    public AuthDto.SendOtpResponse sendOtp(String mobileNumber) {
        // Rate limiting check
        long recentOtpCount = otpLogRepository.countByMobileNumberAndCreatedAtAfter(
                mobileNumber, LocalDateTime.now().minusHours(1));
        if (recentOtpCount >= MAX_OTP_ATTEMPTS_PER_HOUR) {
            throw new RuntimeException("Too many OTP requests. Please try again after an hour.");
        }

        // Invalidate old OTPs
        otpLogRepository.invalidateAllOtpsForMobile(mobileNumber);

        // Generate new OTP
        String otp = otpUtil.generateOtp();
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(otpExpiryMinutes);

        // Persist OTP log
        OtpLog otpLog = OtpLog.builder()
                .mobileNumber(mobileNumber)
                .otpCode(otp)
                .expiresAt(expiresAt)
                .build();
        otpLogRepository.save(otpLog);

        // Send OTP via SMS
        otpUtil.sendOtp(mobileNumber, otp);

        boolean isNewUser = !userRepository.existsByMobileNumber(mobileNumber);

        log.info("OTP sent successfully to: {}", mobileNumber);

        return AuthDto.SendOtpResponse.builder()
                .message("OTP sent successfully")
                .mobileNumber(mobileNumber)
                .newUser(isNewUser)
                .devOtp(otp) // Remove in production!
                .build();
    }

    @Transactional
    public AuthDto.AuthResponse verifyOtp(String mobileNumber, String otpCode) {
        OtpLog otpLog = otpLogRepository
                .findTopByMobileNumberAndUsedFalseAndExpiresAtAfterOrderByCreatedAtDesc(
                        mobileNumber, LocalDateTime.now())
                .orElseThrow(() -> new RuntimeException("OTP expired or not found. Please request a new OTP."));

        if (!otpLog.getOtpCode().equals(otpCode)) {
            otpLog.setAttemptCount(otpLog.getAttemptCount() + 1);
            otpLogRepository.save(otpLog);
            throw new RuntimeException("Invalid OTP. Please try again.");
        }

        // Mark OTP as used
        otpLog.setUsed(true);
        otpLogRepository.save(otpLog);

        // Upsert user
        boolean isNewUser = !userRepository.existsByMobileNumber(mobileNumber);
        User user = userRepository.findByMobileNumber(mobileNumber)
                .orElseGet(() -> userRepository.save(User.builder()
                        .mobileNumber(mobileNumber)
                        .mobileVerified(true)
                        .build()));

        if (!user.isMobileVerified()) {
            user.setMobileVerified(true);
            userRepository.save(user);
        }

        // Generate tokens
        String accessToken = jwtUtil.generateAccessToken(user.getId(), mobileNumber, user.getRole().name());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), mobileNumber);

        // Store refresh token in Redis
        redisTemplate.opsForValue().set(
                REFRESH_TOKEN_PREFIX + user.getId(),
                refreshToken,
                7, TimeUnit.DAYS
        );

        log.info("User {} authenticated successfully", mobileNumber);

        return AuthDto.AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtUtil.getExpiration() / 1000)
                .userId(user.getId())
                .mobileNumber(mobileNumber)
                .role(user.getRole().name())
                .newUser(isNewUser)
                .build();
    }

    public AuthDto.AuthResponse refreshToken(String refreshToken) {
        if (!jwtUtil.isTokenValid(refreshToken) || !jwtUtil.isRefreshToken(refreshToken)) {
            throw new RuntimeException("Invalid or expired refresh token");
        }

        Long userId = jwtUtil.extractUserId(refreshToken);
        String storedToken = redisTemplate.opsForValue().get(REFRESH_TOKEN_PREFIX + userId);

        if (!refreshToken.equals(storedToken)) {
            throw new RuntimeException("Refresh token mismatch. Please login again.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String newAccessToken = jwtUtil.generateAccessToken(user.getId(), user.getMobileNumber(), user.getRole().name());
        String newRefreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getMobileNumber());

        redisTemplate.opsForValue().set(
                REFRESH_TOKEN_PREFIX + userId,
                newRefreshToken,
                7, TimeUnit.DAYS
        );

        return AuthDto.AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .expiresIn(jwtUtil.getExpiration() / 1000)
                .userId(user.getId())
                .mobileNumber(user.getMobileNumber())
                .role(user.getRole().name())
                .build();
    }

    public void logout(Long userId) {
        redisTemplate.delete(REFRESH_TOKEN_PREFIX + userId);
        log.info("User {} logged out", userId);
    }
}
