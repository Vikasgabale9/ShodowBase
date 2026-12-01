package com.shadowbase.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.*;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;

import java.util.Arrays;
import java.util.List;

@Configuration
public class SecurityConfig {
 @Bean
 public PasswordEncoder passwordEncoder() {
  return new BCryptPasswordEncoder();
 }

 @Bean
 public SecurityFilterChain filterChain(
         HttpSecurity http,
         JwtAuthenticationFilter jwtFilter
 ) throws Exception {
  return http
          .csrf(csrf -> csrf.disable())
          .cors(cors -> {})
          .sessionManagement(session ->
                  session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
          .exceptionHandling(ex -> ex
                  .authenticationEntryPoint((request, response, exception) ->
                          response.sendError(401, "Unauthorized")))
          .authorizeHttpRequests(auth -> auth
                  .requestMatchers("/api/auth/**", "/actuator/health", "/error").permitAll()
                  .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                  .anyRequest().authenticated())
          .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
          .build();
 }

 @Bean
 public CorsConfigurationSource corsConfigurationSource(
         @Value("${shadowbase.cors.allowed-origins:http://localhost:5173,http://127.0.0.1:5173}")
         String allowedOrigins
 ) {
  List<String> origins = Arrays.stream(allowedOrigins.split(","))
          .map(String::trim)
          .filter(value -> !value.isBlank())
          .toList();

  CorsConfiguration config = new CorsConfiguration();
  config.setAllowedOrigins(origins);
  config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
  config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
  config.setAllowCredentials(false);

  UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
  source.registerCorsConfiguration("/**", config);
  return source;
 }
}
