package com.shadowbase.backend.auth;

import jakarta.validation.constraints.*;

public final class AuthDtos {
 private AuthDtos() {}

 public record RegisterRequest(
         @NotBlank @Email @Size(max = 320) String email,
         @NotBlank @Size(min = 8, max = 72) String password
 ) {}

 public record VerifyOtpRequest(
         @NotBlank @Email @Size(max = 320) String email,
         @NotBlank @Pattern(regexp = "\\d{6}") String otp
 ) {}

 public record LoginRequest(
         @NotBlank @Email @Size(max = 320) String email,
         @NotBlank String password
 ) {}

 public record ForgotPasswordRequest(
         @NotBlank @Email @Size(max = 320) String email
 ) {}

 public record ResetPasswordRequest(
         @NotBlank @Email @Size(max = 320) String email,
         @NotBlank @Pattern(regexp = "\\d{6}") String otp,
         @NotBlank @Size(min = 8, max = 72) String newPassword
 ) {}

 public record AuthResponse(
         String accessToken,
         String tokenType,
         long expiresIn,
         String userId,
         String email
 ) {}

 public record MessageResponse(String message) {}
}
