package com.shadowbase.backend.config;

import com.shadowbase.backend.Entity.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {
 private final SecretKey key;
 private final long expiration;

 public JwtService(
         @Value("${shadowbase.jwt.secret}") String secret,
         @Value("${shadowbase.jwt.expiration-ms:86400000}") long expiration
 ) {
  byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
  if (bytes.length < 32) {
   throw new IllegalArgumentException("JWT secret must be at least 32 bytes");
  }
  if (expiration <= 0) {
   throw new IllegalArgumentException("JWT expiration must be positive");
  }
  this.key = Keys.hmacShaKeyFor(bytes);
  this.expiration = expiration;
 }

 public String generate(User user) {
  Date now = new Date();
  return Jwts.builder()
          .subject(user.getEmailId())
          .claim("ver", user.getTokenVersion())
          .issuedAt(now)
          .expiration(new Date(now.getTime() + expiration))
          .signWith(key)
          .compact();
 }

 public Claims claims(String token) {
  return Jwts.parser()
          .verifyWith(key)
          .build()
          .parseSignedClaims(token)
          .getPayload();
 }

 public String subject(String token) {
  return claims(token).getSubject();
 }

 public long tokenVersion(String token) {
  Number version = claims(token).get("ver", Number.class);
  return version == null ? -1L : version.longValue();
 }

 public long getExpiration() {
  return expiration;
 }
}
