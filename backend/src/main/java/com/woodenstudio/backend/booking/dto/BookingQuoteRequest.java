package com.woodenstudio.backend.booking.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public record BookingQuoteRequest(
    @NotNull(message = "Date is required.") LocalDate date,
    @NotNull(message = "Start time is required.") LocalTime startTime,
    @NotNull(message = "Duration is required.") @Min(value = 4,
        message = "Minimum booking duration is 4 hours.") @Max(value = 14,
            message = "Maximum booking duration is 14 hours.") Integer durationHours,
    @NotNull(message = "Number of people is required.") @Min(value = 1,
        message = "Number of people must be at least 1.") @Max(value = 100,
            message = "Number of people is too large.") Integer numberOfPeople,
    String couponCode) {
}
