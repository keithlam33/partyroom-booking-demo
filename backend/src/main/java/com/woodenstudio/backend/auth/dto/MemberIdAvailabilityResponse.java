package com.woodenstudio.backend.auth.dto;

public record MemberIdAvailabilityResponse(String displayName, boolean available, String message) {
}