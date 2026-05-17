package com.mk.auth.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class OtpUtil {

    @Value("${otp.length:6}")
    private int otpLength;

    private static final SecureRandom RANDOM = new SecureRandom();

    public String generateOtp() {
        StringBuilder otp = new StringBuilder();
        for (int i = 0; i < otpLength; i++) {
            otp.append(RANDOM.nextInt(10));
        }
        return otp.toString();
    }

    /**
     * In production, integrate with SMS gateway (e.g., Twilio, MSG91).
     * For development, we log/return the OTP directly.
     */
    public void sendOtp(String mobileNumber, String otp) {
        // TODO: Integrate SMS gateway
        // Example MSG91 integration:
        // msg91Client.sendOtp(mobileNumber, otp);
        System.out.printf("[DEV] Sending OTP %s to mobile: %s%n", otp, mobileNumber);
    }
}
