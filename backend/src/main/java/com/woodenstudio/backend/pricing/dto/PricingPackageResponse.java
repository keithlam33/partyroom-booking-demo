package com.woodenstudio.backend.pricing.dto;

import java.math.BigDecimal;
import java.time.LocalTime;

public record PricingPackageResponse(Long pricingRuleId, String label, LocalTime windowStart,
    LocalTime windowEnd, Integer durationHours, Integer baseDurationHours,
    Integer extraHourCount, BigDecimal extraHourChargePerPerson,
    BigDecimal originalPricePerPerson, BigDecimal discountedPricePerPerson,
    BigDecimal originalTotalPrice, BigDecimal discountedTotalPrice, String promotionName,
    String couponCode) {
}
