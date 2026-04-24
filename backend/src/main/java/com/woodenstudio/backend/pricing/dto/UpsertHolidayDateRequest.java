package com.woodenstudio.backend.pricing.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record UpsertHolidayDateRequest(
    @NotNull(message = "Holiday date is required.") LocalDate date, String note) {
}
