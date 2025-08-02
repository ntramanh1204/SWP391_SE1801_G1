package com.nishikatakagi.ProductDigital.service_impl;

import com.nishikatakagi.ProductDigital.service.OtpService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpServiceImpl implements OtpService {

    private final SecureRandom random = new SecureRandom();
    private final Map<String, OtpData> otpMap = new ConcurrentHashMap<>();

    @Value("${otp.length:6}")
    private int otpLength;

    @Value("${otp.expiry.minutes:5}")
    private int otpExpiryMinutes;

    @Value("${otp.max.attempts:3}")
    private int maxAttempts;

    @Override
    public String generateOtp(String email) {
        String otp = generateNumericOtp();
        Instant expiryTime = Instant.now().plus(Duration.ofMinutes(otpExpiryMinutes));
        otpMap.put(email, new OtpData(otp, expiryTime));
        return otp;
    }

    @Override
    public boolean verifyOtp(String email, String otp) {
        OtpData otpData = otpMap.get(email);
        if (otpData == null) {
            return false;
        }

        if (Instant.now().isAfter(otpData.expiryTime)) {
            otpMap.remove(email);
            return false;
        }

        if (otpData.attempts >= maxAttempts) {
            otpMap.remove(email);
            return false;
        }

        otpData.attempts++;

        if (otpData.otp.equals(otp)) {
            otpMap.remove(email);
            return true;
        }

        return false;
    }

    private String generateNumericOtp() {
        StringBuilder otp = new StringBuilder();
        for (int i = 0; i < otpLength; i++) {
            otp.append(random.nextInt(10));
        }
        return otp.toString();
    }

    private static class OtpData {
        String otp;
        Instant expiryTime;
        int attempts;

        OtpData(String otp, Instant expiryTime) {
            this.otp = otp;
            this.expiryTime = expiryTime;
            this.attempts = 0;
        }
    }
}