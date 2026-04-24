package com.woodenstudio.backend.auth.controller;

import com.woodenstudio.backend.auth.dto.AuthResponse;
import com.woodenstudio.backend.auth.dto.LoginRequest;
import com.woodenstudio.backend.auth.dto.RegisterRequest;
import com.woodenstudio.backend.common.response.ApiResponse;

public interface AuthOperation {

  ApiResponse<AuthResponse> register(RegisterRequest request);

  ApiResponse<AuthResponse> login(LoginRequest request);
}