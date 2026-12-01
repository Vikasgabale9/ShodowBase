package com.shadowbase.backend.auth;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static com.shadowbase.backend.auth.AuthDtos.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
 private final AuthService auth;

 public AuthController(AuthService auth) {
  this.auth = auth;
 }

 @PostMapping("/register")
 public ResponseEntity<MessageResponse> register(@Valid @RequestBody RegisterRequest request) {
  return ResponseEntity.ok(auth.register(request));
 }

 @PostMapping("/verify-email")
 public ResponseEntity<AuthResponse> verify(@Valid @RequestBody VerifyOtpRequest request) {
  return ResponseEntity.ok(auth.verify(request));
 }

 @PostMapping("/resend-otp")
 public ResponseEntity<MessageResponse> resend(@RequestParam String email) {
  return ResponseEntity.ok(auth.resend(email));
 }

 @PostMapping("/login")
 public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
  return ResponseEntity.ok(auth.login(request));
 }

 @PostMapping("/forgot-password")
 public ResponseEntity<MessageResponse> forgot(@Valid @RequestBody ForgotPasswordRequest request) {
  return ResponseEntity.ok(auth.forgot(request));
 }

 @PostMapping("/reset-password")
 public ResponseEntity<MessageResponse> reset(@Valid @RequestBody ResetPasswordRequest request) {
  return ResponseEntity.ok(auth.reset(request));
 }
}
