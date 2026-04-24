package com.woodenstudio.backend.auth.controller.impl;

import com.woodenstudio.backend.auth.controller.AuthOperation;
import com.woodenstudio.backend.auth.dto.AuthResponse;
import com.woodenstudio.backend.auth.dto.LoginRequest;
import com.woodenstudio.backend.auth.dto.RegisterRequest;
import com.woodenstudio.backend.auth.service.AuthService;
import com.woodenstudio.backend.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController implements AuthOperation {

  private final AuthService authService;

  @PostMapping("/register")
  @Override
  public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
    return ApiResponse.success(this.authService.register(request), "Registration successful.");
  }

  @PostMapping("/login")
  @Override
  public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
    return ApiResponse.success(this.authService.login(request), "Login successful.");
  }
}