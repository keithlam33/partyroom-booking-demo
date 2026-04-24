package com.woodenstudio.backend.booking.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BookingResponse(Long bookingId, String publicReference, String status,
    String customerName, String email, String phoneNumber, Integer numberOfPeople,
    Integer durationHours, LocalDateTime startTime, LocalDateTime endTime,
    BigDecimal originalTotalPrice, BigDecimal estimatedTotalPrice, BigDecimal originalPricePerPerson,
    BigDecimal pricePerPerson, BigDecimal promotionDiscountAmount,
    BigDecimal couponDiscountAmount, String promotionSummary, String couponCode,
    BigDecimal discountRateApplied, BigDecimal depositAmount, LocalDateTime createdAt,
    LocalDateTime paymentDeadline, String notes, String adminNote) {
}
