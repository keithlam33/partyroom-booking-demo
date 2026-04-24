package com.woodenstudio.backend.pricing.service;

import com.woodenstudio.backend.pricing.dto.PricingCatalogResponse;
import com.woodenstudio.backend.pricing.dto.PricingQuoteDetails;
import java.time.LocalDate;
import java.time.LocalDateTime;

public interface PricingService {

  PricingCatalogResponse getPricingCatalog(LocalDate date, Integer numberOfPeople, String couponCode);

  PricingQuoteDetails calculatePricing(LocalDateTime startTime, LocalDateTime endTime,
      Integer numberOfPeople, String couponCode);

  boolean isHolidayPricingDate(LocalDate date);

  void markCouponUsed(String couponCode);
}
