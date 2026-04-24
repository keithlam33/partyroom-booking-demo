package com.woodenstudio.backend.auth.service;

import com.woodenstudio.backend.auth.dto.AuthResponse;
import com.woodenstudio.backend.auth.dto.LoginRequest;
import com.woodenstudio.backend.auth.dto.RegisterRequest;

public interface AuthService {

  AuthResponse register(RegisterRequest request);

  AuthResponse login(LoginRequest request);
}