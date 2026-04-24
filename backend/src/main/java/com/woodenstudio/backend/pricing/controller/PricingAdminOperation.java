package com.woodenstudio.backend.pricing.controller;

import com.woodenstudio.backend.common.response.ApiResponse;
import com.woodenstudio.backend.pricing.dto.CouponResponse;
import com.woodenstudio.backend.pricing.dto.CreateCouponRequest;
import com.woodenstudio.backend.pricing.dto.CreatePromotionRequest;
import com.woodenstudio.backend.pricing.dto.HolidayDateResponse;
import com.woodenstudio.backend.pricing.dto.PromotionResponse;
import com.woodenstudio.backend.pricing.dto.UpdateActiveStatusRequest;
import com.woodenstudio.backend.pricing.dto.UpsertHolidayDateRequest;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

public interface PricingAdminOperation {

  ApiResponse<List<HolidayDateResponse>> getHolidayDates();

  ApiResponse<HolidayDateResponse> upsertHolidayDate(
      @Valid @RequestBody UpsertHolidayDateRequest request);

  ApiResponse<Void> removeHolidayDate(
      @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date);

  ApiResponse<List<PromotionResponse>> getPromotions();

  ApiResponse<PromotionResponse> createPromotion(
      @Valid @RequestBody CreatePromotionRequest request);

  ApiResponse<PromotionResponse> updatePromotionStatus(@PathVariable Long promotionId,
      @Valid @RequestBody UpdateActiveStatusRequest request);

  ApiResponse<List<CouponResponse>> getCoupons();

  ApiResponse<CouponResponse> createCoupon(@Valid @RequestBody CreateCouponRequest request);

  ApiResponse<CouponResponse> updateCouponStatus(@PathVariable Long couponId,
      @Valid @RequestBody UpdateActiveStatusRequest request);
}
