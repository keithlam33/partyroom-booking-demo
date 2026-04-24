package com.woodenstudio.backend.booking.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public record AvailabilityResponse(LocalDate date, Integer slotMinutes, LocalTime businessHoursStart,
    LocalTime businessHoursEnd, boolean open24Hours, List<LocalDateTime> blockedSlots,
    List<LocalDateTime> pendingSlots, List<LocalDateTime> confirmedSlots) {
}
