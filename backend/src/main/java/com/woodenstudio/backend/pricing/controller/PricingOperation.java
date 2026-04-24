package com.woodenstudio.backend.pricing.controller;

import com.woodenstudio.backend.common.response.ApiResponse;
import com.woodenstudio.backend.pricing.dto.PricingCatalogResponse;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RequestParam;

public interface PricingOperation {

  ApiResponse<PricingCatalogResponse> getPricingCatalog(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
      @RequestParam Integer numberOfPeople,
      @RequestParam(required = false) String couponCode);
}
