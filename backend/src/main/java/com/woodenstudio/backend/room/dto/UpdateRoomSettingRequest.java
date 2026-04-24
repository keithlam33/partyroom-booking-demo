package com.woodenstudio.backend.room.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalTime;

public record UpdateRoomSettingRequest(
    @NotBlank(message = "Room name is required.") String roomName,
    @NotNull(message = "Base hourly price is required.") @DecimalMin(value = "0.0",
        inclusive = false, message = "Base hourly price must be greater than 0.") BigDecimal baseHourlyPrice,
    @NotNull(message = "Deposit amount is required.") @DecimalMin(value = "0.0",
        inclusive = false, message = "Deposit amount must be greater than 0.") BigDecimal depositAmount,
    @NotNull(message = "Max capacity is required.") @Min(value = 1,
        message = "Max capacity must be at least 1.") Integer maxCapacity,
    String address, String contactPhone,
    @NotNull(message = "Open 24 hours flag is required.") Boolean open24Hours,
    @NotNull(message = "Business start time is required.") LocalTime businessHoursStart,
    @NotNull(message = "Business end time is required.") LocalTime businessHoursEnd) {
}
