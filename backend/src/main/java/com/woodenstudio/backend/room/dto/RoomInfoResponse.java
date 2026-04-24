package com.woodenstudio.backend.room.dto;

import java.math.BigDecimal;
import java.time.LocalTime;

public record RoomInfoResponse(Long id, String roomName, BigDecimal baseHourlyPrice,
    BigDecimal depositAmount, Integer maxCapacity, String address, String contactPhone,
    LocalTime businessHoursStart, LocalTime businessHoursEnd, boolean open24Hours) {
}
