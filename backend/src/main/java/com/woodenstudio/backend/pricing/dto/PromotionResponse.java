package com.woodenstudio.backend.pricing.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PromotionResponse(Long id, String name, String description, String discountType,
    BigDecimal discountValue, LocalDate startDate, LocalDate endDate, String guestTier,
    Integer minPeople, Integer minDurationHours, String pricingDayType, boolean active) {
}
