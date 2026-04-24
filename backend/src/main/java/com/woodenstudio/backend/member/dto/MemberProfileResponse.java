package com.woodenstudio.backend.member.dto;

import java.time.LocalDate;

public record MemberProfileResponse(Long userId, String email, String role,
    String phoneNumber, LocalDate joinDate) {
}