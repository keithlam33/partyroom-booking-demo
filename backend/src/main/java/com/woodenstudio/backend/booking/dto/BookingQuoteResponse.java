package com.woodenstudio.backend.booking.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BookingQuoteResponse(Integer numberOfPeople, Integer durationHours,
    LocalDateTime startTime, LocalDateTime endTime, BigDecimal originalTotalPrice,
    BigDecimal estimatedTotalPrice, BigDecimal originalPricePerPerson, BigDecimal pricePerPerson,
    BigDecimal promotionDiscountAmount, BigDecimal couponDiscountAmount, String promotionName,
    String couponCode, BigDecimal discountRateApplied, BigDecimal depositAmount,
    String pricingDayType, String guestTier) {
}
