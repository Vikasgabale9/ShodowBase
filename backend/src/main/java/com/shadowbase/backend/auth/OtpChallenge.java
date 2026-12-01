package com.shadowbase.backend.auth;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "auth_otp_challenges",
        indexes = {
                @Index(name = "idx_otp_email_purpose_created", columnList = "email,purpose,created_at")
        }
)
public class OtpChallenge {
 @Id
 @GeneratedValue(strategy = GenerationType.UUID)
 private UUID id;

 @Column(nullable = false, length = 320)
 private String email;

 @Column(nullable = false, length = 20)
 private String purpose;

 @Column(name = "otp_hash", nullable = false, length = 64)
 private String otpHash;

 @Column(name = "expires_at", nullable = false)
 private LocalDateTime expiresAt;

 @Column(nullable = false)
 private int attempts;

 @Column(nullable = false)
 private boolean consumed;

 @Column(name = "created_at", nullable = false, updatable = false)
 private LocalDateTime createdAt;

 protected OtpChallenge() {}

 public OtpChallenge(String email, String purpose, String otpHash, LocalDateTime expiresAt) {
  this.email = email;
  this.purpose = purpose;
  this.otpHash = otpHash;
  this.expiresAt = expiresAt;
  this.createdAt = LocalDateTime.now();
  this.attempts = 0;
  this.consumed = false;
 }

 public UUID getId() { return id; }
 public String getEmail() { return email; }
 public String getPurpose() { return purpose; }
 public String getOtpHash() { return otpHash; }
 public LocalDateTime getExpiresAt() { return expiresAt; }
 public int getAttempts() { return attempts; }
 public boolean isConsumed() { return consumed; }
 public LocalDateTime getCreatedAt() { return createdAt; }
 public void setAttempts(int attempts) { this.attempts = attempts; }
 public void setConsumed(boolean consumed) { this.consumed = consumed; }
}
