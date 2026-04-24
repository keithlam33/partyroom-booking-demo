package com.woodenstudio.backend.pricing.dto;

import java.math.BigDecimal;

public record PricingQuoteDetails(String pricingDayType, String guestTier,
    BigDecimal originalPricePerPerson, BigDecimal discountedPricePerPerson,
    BigDecimal originalTotalPrice, BigDecimal discountedTotalPrice,
    BigDecimal promotionDiscountAmount, BigDecimal couponDiscountAmount,
    String promotionName, String couponCode, Integer baseDurationHours,
    Integer extraHourCount, BigDecimal extraHourChargePerPerson) {
}
