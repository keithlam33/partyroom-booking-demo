package com.woodenstudio.backend.member.dto;

import jakarta.validation.constraints.Pattern;

public record UpdateMemberProfileRequest(
    @Pattern(regexp = "^$|^[0-9+\\-() ]{6,20}$", message = "Phone number format is invalid.")
    String phoneNumber) {
}