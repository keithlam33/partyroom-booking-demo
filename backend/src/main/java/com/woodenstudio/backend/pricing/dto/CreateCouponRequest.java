package com.woodenstudio.backend.pricing.dto;

import com.woodenstudio.backend.pricing.entity.DiscountType;
import com.woodenstudio.backend.pricing.entity.GuestTier;
import com.woodenstudio.backend.pricing.entity.PricingDayType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateCouponRequest(
    @NotBlank(message = "Coupon code is required.") String code,
    @NotBlank(message = "Coupon name is required.") String name,
    String description,
    @NotNull(message = "Discount type is required.") DiscountType discountType,
    @NotNull(message = "Discount value is required.") @DecimalMin(value = "0.0",
        inclusive = false, message = "Discount value must be greater than 0.") BigDecimal discountValue,
    @NotNull(message = "Start date is required.") LocalDate startDate,
    @NotNull(message = "End date is required.") LocalDate endDate, GuestTier guestTier,
    Integer minPeople, Integer minDurationHours, PricingDayType pricingDayType,
    Integer usageLimit, @NotNull(message = "Active flag is required.") Boolean active) {
}
