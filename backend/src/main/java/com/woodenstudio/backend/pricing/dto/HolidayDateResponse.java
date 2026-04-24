package com.woodenstudio.backend.pricing.dto;

import java.time.LocalDate;

public record HolidayDateResponse(Long id, LocalDate date, String dateLabel, String note,
    boolean active) {
}
