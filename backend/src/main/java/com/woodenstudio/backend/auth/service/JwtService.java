package com.woodenstudio.backend.auth.service;

public interface JwtService {

  String generateToken(String subject);

  String extractUsername(String token);

  boolean isTokenValid(String token, String expectedUsername);
}
