package com.woodenstudio.backend.pricing.controller.impl;

import com.woodenstudio.backend.common.response.ApiResponse;
import com.woodenstudio.backend.pricing.controller.PricingAdminOperation;
import com.woodenstudio.backend.pricing.dto.CouponResponse;
import com.woodenstudio.backend.pricing.dto.CreateCouponRequest;
import com.woodenstudio.backend.pricing.dto.CreatePromotionRequest;
import com.woodenstudio.backend.pricing.dto.HolidayDateResponse;
import com.woodenstudio.backend.pricing.dto.PromotionResponse;
import com.woodenstudio.backend.pricing.dto.UpdateActiveStatusRequest;
import com.woodenstudio.backend.pricing.dto.UpsertHolidayDateRequest;
import com.woodenstudio.backend.pricing.service.PricingAdminService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/pricing")
@RequiredArgsConstructor
public class PricingAdminController implements PricingAdminOperation {

  private final PricingAdminService pricingAdminService;

  @GetMapping("/holidays")
  @Override
  public ApiResponse<List<HolidayDateResponse>> getHolidayDates() {
    return ApiResponse.success(this.pricingAdminService.getHolidayDates());
  }

  @PostMapping("/holidays")
  @Override
  public ApiResponse<HolidayDateResponse> upsertHolidayDate(
      @Valid @RequestBody UpsertHolidayDateRequest request) {
    return ApiResponse.success(this.pricingAdminService.upsertHolidayDate(request),
        "Holiday pricing date updated.");
  }

  @DeleteMapping("/holidays/{date}")
  @Override
  public ApiResponse<Void> removeHolidayDate(
      @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
    this.pricingAdminService.removeHolidayDate(date);
    return ApiResponse.success(null, "Holiday pricing date removed.");
  }

  @GetMapping("/promotions")
  @Override
  public ApiResponse<List<PromotionResponse>> getPromotions() {
    return ApiResponse.success(this.pricingAdminService.getPromotions());
  }

  @PostMapping("/promotions")
  @Override
  public ApiResponse<PromotionResponse> createPromotion(
      @Valid @RequestBody CreatePromotionRequest request) {
    return ApiResponse.success(this.pricingAdminService.createPromotion(request),
        "Promotion created.");
  }

  @PatchMapping("/promotions/{promotionId}/status")
  @Override
  public ApiResponse<PromotionResponse> updatePromotionStatus(@PathVariable Long promotionId,
      @Valid @RequestBody UpdateActiveStatusRequest request) {
    return ApiResponse.success(
        this.pricingAdminService.updatePromotionStatus(promotionId, request),
        "Promotion status updated.");
  }

  @GetMapping("/coupons")
  @Override
  public ApiResponse<List<CouponResponse>> getCoupons() {
    return ApiResponse.success(this.pricingAdminService.getCoupons());
  }

  @PostMapping("/coupons")
  @Override
  public ApiResponse<CouponResponse> createCoupon(
      @Valid @RequestBody CreateCouponRequest request) {
    return ApiResponse.success(this.pricingAdminService.createCoupon(request),
        "Coupon created.");
  }

  @PatchMapping("/coupons/{couponId}/status")
  @Override
  public ApiResponse<CouponResponse> updateCouponStatus(@PathVariable Long couponId,
      @Valid @RequestBody UpdateActiveStatusRequest request) {
    return ApiResponse.success(this.pricingAdminService.updateCouponStatus(couponId, request),
        "Coupon status updated.");
  }
}
