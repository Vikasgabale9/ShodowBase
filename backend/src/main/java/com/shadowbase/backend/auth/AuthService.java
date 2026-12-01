package com.shadowbase.backend.auth;

import com.shadowbase.backend.Entity.User;
import com.shadowbase.backend.Repository.UserRepository;
import com.shadowbase.backend.config.JwtService;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;

import static com.shadowbase.backend.auth.AuthDtos.*;

@Service
public class AuthService {
 private static final String REGISTER = "REGISTER";
 private static final String RESET = "RESET";
 private static final int OTP_EXPIRY_MINUTES = 5;
 private static final int RESEND_COOLDOWN_SECONDS = 60;
 private static final int MAX_OTP_REQUESTS_PER_HOUR = 5;

 private final UserRepository users;
 private final OtpChallengeRepository otps;
 private final OtpVerificationService otpVerifier;
 private final PasswordEncoder encoder;
 private final JwtService jwt;
 private final JavaMailSender mail;
 private final SecureRandom random = new SecureRandom();
 private final String from;
 private final String otpHashSecret;

 public AuthService(
         UserRepository users,
         OtpChallengeRepository otps,
         OtpVerificationService otpVerifier,
         PasswordEncoder encoder,
         JwtService jwt,
         JavaMailSender mail,
         @Value("${spring.mail.username:}") String from,
         @Value("${shadowbase.otp.hash-secret}") String otpHashSecret
 ) {
  this.users = users;
  this.otps = otps;
  this.otpVerifier = otpVerifier;
  this.encoder = encoder;
  this.jwt = jwt;
  this.mail = mail;
  this.from = from;
  if (otpHashSecret == null || otpHashSecret.getBytes(java.nio.charset.StandardCharsets.UTF_8).length < 32) {
   throw new IllegalArgumentException("OTP hash secret must be at least 32 bytes");
  }
  this.otpHashSecret = otpHashSecret;
 }

 @Transactional
 public MessageResponse register(RegisterRequest request) {
  String email = normalize(request.email());
  if (users.findByEmailId(email).isPresent()) {
   throw new IllegalArgumentException("An account with this email already exists");
  }

  User user = User.builder()
          .emailId(email)
          .password(encoder.encode(request.password()))
          .emailVerified(false)
          .build();

  users.save(user);
  createAndSendOtp(email, REGISTER);
  return new MessageResponse("Verification OTP sent. It expires in 5 minutes.");
 }

 @Transactional
 public MessageResponse resend(String rawEmail) {
  String email = normalize(rawEmail);
  User user = users.findByEmailId(email)
          .orElseThrow(() -> new IllegalArgumentException("Account not found"));

  if (user.isEmailVerified()) {
   throw new IllegalArgumentException("Email is already verified");
  }

  createAndSendOtp(email, REGISTER);
  return new MessageResponse("A new verification OTP has been sent.");
 }

 @Transactional
 public AuthResponse verify(VerifyOtpRequest request) {
  String email = normalize(request.email());
  verifyOtp(email, REGISTER, request.otp());

  User user = users.findByEmailId(email)
          .orElseThrow(() -> new IllegalArgumentException("Account not found"));
  user.setEmailVerified(true);
  users.save(user);
  return createToken(user);
 }

 @Transactional(readOnly = true)
 public AuthResponse login(LoginRequest request) {
  User user = users.findByEmailId(normalize(request.email()))
          .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

  if (!encoder.matches(request.password(), user.getPassword())) {
   throw new IllegalArgumentException("Invalid email or password");
  }
  if (!user.isEmailVerified()) {
   throw new IllegalArgumentException("Verify your email address before logging in");
  }
  return createToken(user);
 }

 @Transactional
 public MessageResponse forgot(ForgotPasswordRequest request) {
  String email = normalize(request.email());
  users.findByEmailId(email).ifPresent(user -> createAndSendOtp(email, RESET));

  // Same response whether the account exists or not, to reduce account enumeration.
  return new MessageResponse("If the account exists, a password-reset OTP has been sent.");
 }

 @Transactional
 public MessageResponse reset(ResetPasswordRequest request) {
  String email = normalize(request.email());
  verifyOtp(email, RESET, request.otp());

  User user = users.findByEmailId(email)
          .orElseThrow(() -> new IllegalArgumentException("Invalid reset request"));

  user.setPassword(encoder.encode(request.newPassword()));
  user.setTokenVersion(user.getTokenVersion() + 1);
  users.save(user);

  return new MessageResponse("Password updated. Please log in again.");
 }

 private void createAndSendOtp(String email, String purpose) {
  LocalDateTime now = LocalDateTime.now();

  if (otps.existsByEmailAndPurposeAndCreatedAtAfter(
          email, purpose, now.minusSeconds(RESEND_COOLDOWN_SECONDS))) {
   throw new IllegalArgumentException("Please wait before requesting another OTP");
  }

  long requests = otps.countByEmailAndPurposeAndCreatedAtAfter(
          email, purpose, now.minusHours(1));
  if (requests >= MAX_OTP_REQUESTS_PER_HOUR) {
   throw new IllegalArgumentException("OTP request limit reached. Try again later.");
  }

  otps.deleteByEmailAndPurpose(email, purpose);

  String code = String.format("%06d", random.nextInt(1_000_000));
  String otpHash = hmacSha256(code);
  otps.save(new OtpChallenge(
          email, purpose, otpHash, now.plusMinutes(OTP_EXPIRY_MINUTES)
  ));

  try {
   SimpleMailMessage message = new SimpleMailMessage();
   if (from != null && !from.isBlank()) message.setFrom(from);
   message.setTo(email);
   message.setSubject("ShadowBase - " +
           (REGISTER.equals(purpose) ? "Email verification" : "Password reset"));
   message.setText("Your ShadowBase OTP is: " + code +
           "\nIt expires in 5 minutes. Do not share this code.");
   mail.send(message);
  } catch (MailException ex) {
   throw new IllegalStateException(
           "Unable to send OTP email. Check SMTP configuration.", ex);
  }
 }

 private void verifyOtp(String email, String purpose, String code) {
  OtpVerificationService.Result result =
          otpVerifier.verifyAndConsume(email, purpose, hmacSha256(code));

  switch (result) {
   case VALID -> { return; }
   case EXPIRED, NOT_FOUND ->
           throw new IllegalArgumentException("OTP is invalid or expired");
   case TOO_MANY_ATTEMPTS ->
           throw new IllegalArgumentException("Too many OTP attempts. Request a new OTP.");
   case INCORRECT ->
           throw new IllegalArgumentException("Incorrect OTP");
  }
 }

 private String hmacSha256(String value) {
  try {
   javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
   byte[] key = otpHashSecret.getBytes(java.nio.charset.StandardCharsets.UTF_8);
   mac.init(new javax.crypto.spec.SecretKeySpec(key, "HmacSHA256"));
   return java.util.HexFormat.of().formatHex(
           mac.doFinal(value.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
  } catch (Exception ex) {
   throw new IllegalStateException("Unable to hash OTP", ex);
  }
 }

 private String normalize(String email) {
  return email.trim().toLowerCase(Locale.ROOT);
 }

 private AuthResponse createToken(User user) {
  return new AuthResponse(
          jwt.generate(user),
          "Bearer",
          jwt.getExpiration() / 1000,
          user.getId().toString(),
          user.getEmailId()
  );
 }
}
