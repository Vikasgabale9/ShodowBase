package com.shadowbase.backend.config;

import com.shadowbase.backend.Entity.User;
import com.shadowbase.backend.Repository.UserRepository;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
 private final JwtService jwt;
 private final UserRepository users;

 public JwtAuthenticationFilter(JwtService jwt, UserRepository users) {
  this.jwt = jwt;
  this.users = users;
 }

 @Override
 protected void doFilterInternal(
         HttpServletRequest request,
         HttpServletResponse response,
         FilterChain chain
 ) throws ServletException, IOException {
  String header = request.getHeader("Authorization");

  if (header != null && header.startsWith("Bearer ")) {
   String token = header.substring(7).trim();
   try {
    String email = jwt.subject(token);
    long tokenVersion = jwt.tokenVersion(token);

    User user = users.findByEmailId(email).orElse(null);
    if (user != null
            && user.isEmailVerified()
            && user.getTokenVersion() == tokenVersion) {
     var authentication = new UsernamePasswordAuthenticationToken(
             user.getEmailId(),
             null,
             List.of(new SimpleGrantedAuthority("ROLE_USER"))
     );
     SecurityContextHolder.getContext().setAuthentication(authentication);
    } else {
     SecurityContextHolder.clearContext();
    }
   } catch (JwtException | IllegalArgumentException ex) {
    SecurityContextHolder.clearContext();
   }
  }

  chain.doFilter(request, response);
 }
}
