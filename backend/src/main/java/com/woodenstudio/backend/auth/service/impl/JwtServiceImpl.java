package com.woodenstudio.backend.auth.service.impl;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.woodenstudio.backend.auth.service.JwtService;

@Service
public class JwtServiceImpl implements JwtService {

  private final String secret;
  private final long expirationMinutes;

  public JwtServiceImpl(@Value("${jwt.secret}") String secret,
      @Value("${jwt.expiration-minutes}") long expirationMinutes) {
    this.secret = secret;
    this.expirationMinutes = expirationMinutes;
  }

  @Override
  public String generateToken(String subject) {
    Instant now = Instant.now();
    return Jwts.builder().subject(subject).issuedAt(Date.from(now))
        .expiration(Date.from(now.plus(this.expirationMinutes, ChronoUnit.MINUTES)))
        .signWith(getSigningKey(), SignatureAlgorithm.HS256).compact();
  }

  @Override
  public String extractUsername(String token) {
    return extractClaims(token).getSubject();
  }

  @Override
  public boolean isTokenValid(String token, String expectedUsername) {
    Claims claims = extractClaims(token);
    return expectedUsername.equals(claims.getSubject()) && claims.getExpiration().after(new Date());
  }

  private Claims extractClaims(String token) {
    return Jwts.parser().verifyWith((javax.crypto.SecretKey) getSigningKey()).build()
        .parseSignedClaims(token).getPayload();
  }

  private Key getSigningKey() {
    try {
      byte[] keyBytes = Decoders.BASE64.decode(this.secret);
      return Keys.hmacShaKeyFor(keyBytes);
    } catch (IllegalArgumentException e) {
      return Keys.hmacShaKeyFor(this.secret.getBytes(StandardCharsets.UTF_8));
    }
  }
}
