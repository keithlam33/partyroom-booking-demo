package com.woodenstudio.backend.pricing.dto;

import java.time.LocalDate;
import java.util.List;

public record PricingCatalogResponse(LocalDate date, String dateLabel, String pricingDayType,
    String guestTier, Integer numberOfPeople, List<PricingPackageResponse> packages) {
}
