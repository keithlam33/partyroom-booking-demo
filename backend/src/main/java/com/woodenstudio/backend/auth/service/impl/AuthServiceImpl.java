package com.woodenstudio.backend.auth.service.impl;

import com.woodenstudio.backend.auth.dto.AuthResponse;
import com.woodenstudio.backend.auth.dto.LoginRequest;
import com.woodenstudio.backend.auth.dto.RegisterRequest;
import com.woodenstudio.backend.auth.entity.User;
import com.woodenstudio.backend.auth.entity.UserRole;
import com.woodenstudio.backend.auth.repository.UserRepository;
import com.woodenstudio.backend.auth.service.AuthService;
import com.woodenstudio.backend.auth.service.JwtService;
import com.woodenstudio.backend.common.exception.BusinessException;
import com.woodenstudio.backend.member.entity.MemberProfile;
import com.woodenstudio.backend.member.repository.MemberProfileRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

  private final UserRepository userRepository;
  private final MemberProfileRepository memberProfileRepository;
  private final PasswordEncoder passwordEncoder;
  private final AuthenticationManager authenticationManager;
  private final JwtService jwtService;

  @Override
  @Transactional
  public AuthResponse register(RegisterRequest request) {
    String normalizedEmail = normalizeEmail(request.email());
    String normalizedConfirmEmail = normalizeEmail(request.confirmEmail());
    String normalizedPhoneNumber = normalizePhoneNumber(request.phoneNumber());

    if (!normalizedEmail.equalsIgnoreCase(normalizedConfirmEmail)) {
      throw new BusinessException(HttpStatus.BAD_REQUEST, "Email confirmation does not match.");
    }

    if (this.userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
      throw new BusinessException(HttpStatus.CONFLICT, "Email is already registered.");
    }

    User user = this.userRepository.save(User.builder()
        .email(normalizedEmail)
        .passwordHash(this.passwordEncoder.encode(request.password()))
        .role(UserRole.MEMBER)
        .build());

    MemberProfile profile = MemberProfile.builder()
        .user(user)
        .joinDate(LocalDate.now())
        .phoneNumber(normalizedPhoneNumber)
        .discountRate(BigDecimal.ZERO)
        .build();
    this.memberProfileRepository.save(profile);

    String token = this.jwtService.generateToken(user.getEmail());
    return new AuthResponse(user.getId(), user.getEmail(), user.getRole().name(), token);
  }

  @Override
  public AuthResponse login(LoginRequest request) {
    this.authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(request.email(), request.password()));

    User user = this.userRepository.findByEmailIgnoreCase(request.email())
        .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "Invalid login credentials."));

    String token = this.jwtService.generateToken(user.getEmail());
    return new AuthResponse(user.getId(), user.getEmail(), user.getRole().name(), token);
  }

  private String normalizeEmail(String email) {
    return email == null ? "" : email.trim().toLowerCase();
  }

  private String normalizePhoneNumber(String phoneNumber) {
    if (phoneNumber == null) {
      return null;
    }
    String normalized = phoneNumber.trim();
    return normalized.isEmpty() ? null : normalized;
  }
}