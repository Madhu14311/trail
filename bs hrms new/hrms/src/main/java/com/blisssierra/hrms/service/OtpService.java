package com.blisssierra.hrms.service;

import com.blisssierra.hrms.entity.OtpRecord;
import com.blisssierra.hrms.repository.OtpRepository;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OtpService {

    private static final Logger log = LoggerFactory.getLogger(OtpService.class);
    private static final int OTP_VALIDITY_MINUTES = 10;

    @Autowired
    private OtpRepository otpRepository;

    @Autowired
    private EmailService emailService;

    public String generateAndSendOtp(String email, String employeeName) {
        String normalizedEmail = normalizeEmail(email);

        otpRepository.markAllUsedByEmail(normalizedEmail);

        String otp = generateSixDigitOtp();

        OtpRecord record = new OtpRecord();
        record.setEmail(normalizedEmail);
        record.setOtp(otp);
        record.setExpiresAt(LocalDateTime.now().plusMinutes(OTP_VALIDITY_MINUTES));
        record.setUsed(false);
        otpRepository.save(record);

        log.info("Generated OTP for {}: {} (expires in {} min)", normalizedEmail, otp, OTP_VALIDITY_MINUTES);
        emailService.sendOtpEmail(normalizedEmail, employeeName, otp);
        return otp;
    }

    public boolean validateOtp(String email, String submittedOtp) {
        String normalizedEmail = normalizeEmail(email);
        String normalizedOtp = normalizeOtp(submittedOtp);

        var optionalRecord = otpRepository.findTopByEmailAndUsedFalseOrderByCreatedAtDesc(normalizedEmail);

        if (optionalRecord.isEmpty()) {
            log.warn("No active OTP found for email: {}", normalizedEmail);
            return false;
        }

        OtpRecord record = optionalRecord.get();

        if (record.isExpired()) {
            log.warn("OTP expired for email: {}", normalizedEmail);
            return false;
        }

        if (!record.getOtp().equals(normalizedOtp)) {
            log.warn("OTP mismatch for email: {} - expected {} got {}", normalizedEmail, record.getOtp(), normalizedOtp);
            return false;
        }

        record.setUsed(true);
        otpRepository.save(record);
        log.info("OTP verified for email: {}", normalizedEmail);
        return true;
    }

    private String generateSixDigitOtp() {
        SecureRandom random = new SecureRandom();
        int num = 100000 + random.nextInt(900000);
        return String.valueOf(num);
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    private String normalizeOtp(String otp) {
        return otp == null ? "" : otp.replaceAll("\\s+", "").trim();
    }
}
