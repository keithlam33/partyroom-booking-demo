package com.woodenstudio.backend.pricing.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CouponResponse(Long id, String code, String name, String description,
    String discountType, BigDecimal discountValue, LocalDate startDate, LocalDate endDate,
    String guestTier, Integer minPeople, Integer minDurationHours, String pricingDayType,
    Integer usageLimit, Integer usedCount, boolean active) {
}
