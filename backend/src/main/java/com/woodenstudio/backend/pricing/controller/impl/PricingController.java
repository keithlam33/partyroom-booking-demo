package com.woodenstudio.backend.pricing.controller.impl;

import com.woodenstudio.backend.common.response.ApiResponse;
import com.woodenstudio.backend.pricing.controller.PricingOperation;
import com.woodenstudio.backend.pricing.dto.PricingCatalogResponse;
import com.woodenstudio.backend.pricing.service.PricingService;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pricing")
@RequiredArgsConstructor
public class PricingController implements PricingOperation {

  private final PricingService pricingService;

  @GetMapping("/catalog")
  @Override
  public ApiResponse<PricingCatalogResponse> getPricingCatalog(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
      @RequestParam Integer numberOfPeople,
      @RequestParam(required = false) String couponCode) {
    return ApiResponse.success(
        this.pricingService.getPricingCatalog(date, numberOfPeople, couponCode));
  }
}
