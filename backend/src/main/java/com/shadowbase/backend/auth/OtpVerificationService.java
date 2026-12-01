package com.shadowbase.backend.auth;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HexFormat;

@Service
public class OtpVerificationService {
    public enum Result { VALID, NOT_FOUND, EXPIRED, TOO_MANY_ATTEMPTS, INCORRECT }

    private final OtpChallengeRepository otps;

    public OtpVerificationService(OtpChallengeRepository otps) {
        this.otps = otps;
    }

    // Separate bean + REQUIRES_NEW ensures a failed-attempt increment commits
    // before AuthService throws an exception to the controller.
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Result verifyAndConsume(String email, String purpose, String submittedHash) {
        OtpChallenge challenge = otps.findLatestForUpdate(email, purpose).orElse(null);
        if (challenge == null) return Result.NOT_FOUND;

        if (!challenge.getExpiresAt().isAfter(LocalDateTime.now())) {
            challenge.setConsumed(true);
            return Result.EXPIRED;
        }

        if (challenge.getAttempts() >= 5) {
            return Result.TOO_MANY_ATTEMPTS;
        }

        boolean matches = MessageDigest.isEqual(
                challenge.getOtpHash().getBytes(StandardCharsets.UTF_8),
                submittedHash.getBytes(StandardCharsets.UTF_8)
        );

        if (!matches) {
            challenge.setAttempts(challenge.getAttempts() + 1);
            if (challenge.getAttempts() >= 5) {
                challenge.setConsumed(true);
            }
            return Result.INCORRECT;
        }

        challenge.setConsumed(true);
        return Result.VALID;
    }

    public static String sha256Hex(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to hash OTP", ex);
        }
    }
}
