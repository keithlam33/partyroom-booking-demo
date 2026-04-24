package com.woodenstudio.backend.booking.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDateTime;

public record CreateBookingRequest(
    @NotBlank(message = "Customer name is required.") String customerName,
    @Email(message = "Email format is invalid.")
    @NotBlank(message = "Email is required.")
    String email,
    @Pattern(regexp = "^$|^[0-9+\\-() ]{6,20}$", message = "Phone number format is invalid.")
    String phoneNumber,
    @NotNull(message = "Number of people is required.")
    @Min(value = 1, message = "Number of people must be at least 1.")
    @Max(value = 100, message = "Number of people is too large.")
    Integer numberOfPeople,
    @NotNull(message = "Start time is required.")
    @Future(message = "Start time must be in the future.")
    LocalDateTime startTime,
    @NotNull(message = "End time is required.")
    @Future(message = "End time must be in the future.")
    LocalDateTime endTime,
    String notes, String couponCode) {
}